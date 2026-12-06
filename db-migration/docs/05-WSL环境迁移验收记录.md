# 05 · WSL 环境重跑迁移与一致性验收记录

> 本文记录 **2026-12-04 在 WSL（openEuler 24.03 LTS SP4）环境**从零重跑
> `Oracle 11g RVSYSTEM → openGauss 7.0 LTS` 全量迁移与双库验收的**实际过程与实测结果**。
> 与 `04-验收报告.md` 的区别：04 是上一轮（容器化一次性环境）的结论快照，本文是**在本机 WSL 上复现**的记录，
> 包含环境差异、踩到的新坑、以及对仓库的实际改动。**所有数字均为本次实测**。

**执行时间**：2026-12-04 16:43 ~ 17:07（CST）
**执行人**：AI Agent（WorkBuddy），环境 owner：dev
**代码版本**：`master` @ `40791ad`（clone 自 `https://github.com/kai-cn/rvSystem-backend.git`）
**结论**：🟢 **迁移通过、一致性验收通过（80/80，连续 3 轮）**

---

## 1. 结果速览（实测）

| 项 | 结果 | 取证方式 |
|---|---|---|
| 表 / 行 | **203 表 / 1910 行**，耗时 1.4s | `run/migration-20261204-170321.log` |
| 序列对齐 | **16/16** | 同上 |
| 数据一致性 | **203/203 表行数与内容哈希一致** | `verify-report.wsl-20261204.json` |
| 目标库对象 | 表 204（含 `dual`）/ PK·UK 193 / FK 60 / CHECK 0 / 序列 16 / 索引 220（显式 27 + 主键唯一 193） | `information_schema` + `pg_constraint` 实查 |
| 接口一致性 | 只读 **45/45** + 读写 **35/35** = **80/80**，连续 **3 轮**全绿 | `evidence/parity-*.wsl-20261204.md` |
| 静态检查 | `check_mappers.py`：19 个 Mapper，R1/R2/R3 全部满足 | 本次执行 |
| DDL 可复现 | `ora2og.py` 重跑与入库生成物 **零差异** | 本次执行 |

---

## 2. 本次环境（与 04 报告环境的差异）

| 组件 | 04 报告（上一轮） | 本次 WSL | 说明 |
|---|---|---|---|
| 宿主 | 一次性容器环境 | WSL2 openEuler 24.03 LTS SP4，dev 用户，内存 3.8 GiB | 与既有 car-monit 服务共存 |
| Oracle | `gvenzl/oracle-xe:11-slim`，`1521/XE`，`RVSYSTEM/password123` | 既有容器 `oracle11g`（helowin 镜像），**`1521/helowin`**，**`RVSYSTEM/oracle`** | 复用既有库，`RVSYSTEM` 已有 203 表 / 16 序列 |
| openGauss | `opengauss/opengauss:7.0.0-RC3` + 补 `libopenblas`，容器 `og7`，`5432` | 本地镜像 `docker.1ms.run/apecloud/opengauss:7.0.0`，容器 `og7`，**`--network host` 监听 `15432`** | 5432/5433 均被既有 `gauss3.0` 占用 |
| openGauss 超级用户 | `gaussdb` | **`omm`** | apecloud 镜像以 omm 为初始用户 |
| Redis | `redis:7-alpine` + `requirepass redis321`，6379 | 独立容器 `redis-rv`，**宿主 6380**（既有 6379 无密码，未改动） | 启动加 `--spring.redis.port=6380` |
| MongoDB | `mongo:6`，27017，`mongo/Mongo#2023` | 容器 `mongo-rv`（`mongo:9.0.8` 镜像），27017，同账号 | 配置未改 |
| JDK | `/root/.sdkman/.../8.0.514` | `/usr/lib/jvm/java-1.8.0-openjdk-1.8.0.502.b07-1.oe2403sp4.x86_64` | 系统 BiSheng 8 |
| 应用 | `scripts/runtime.sh`（**已入库**，一键启停） | `target/ruoyi.jar`，systemd-run 托管 `rvapp-a` / `rvapp-b` | 同一份 jar，仅 profile 不同 |

> 关键约束未变：**两个实例跑同一份 jar**，A=`oracle-local,druid-oracle-local`，B=`opengauss,druid-opengauss`，
> 只有数据源地址/驱动/profile 不同，业务逻辑零改动。

---

## 3. 执行步骤（可复现）

### 3.1 起目标库

```bash
docker run -d --name og7 --network host \
  -e GS_PASSWORD='RvSystem_Og#2024' \
  -e single=1 -e instance_type=normal -e dbport=15432 -e TZ=UTC \
  --privileged -v og7-data:/var/lib/opengauss \
  docker.1ms.run/apecloud/opengauss:7.0.0

# 该镜像把 openGauss 装在 /usr/local/opengauss/app，脚本约定 GAUSSHOME=/usr/local/opengauss
docker exec -u root og7 bash -lc \
  "ln -sfn /usr/local/opengauss/app/bin /usr/local/opengauss/bin; \
   ln -sfn /usr/local/opengauss/app/lib /usr/local/opengauss/lib"

# 端口写入 postgresql.conf（改端口后需重启实例）
docker exec -u omm og7 bash -lc \
  "export GAUSSHOME=/usr/local/opengauss/app; export LD_LIBRARY_PATH=\$GAUSSHOME/lib; \
   \$GAUSSHOME/bin/gs_guc set -D /var/lib/opengauss/data -c 'port=15432'"
docker restart og7
```

> **为什么用 `--network host`**：镜像网络下 Docker **bridge** 的发布端口不会镜像到 Windows（实测 `127.0.0.1:15432` 不通），
> 而 host 网络容器直接占用 WSL 主机网络栈，Windows 才能用 `127.0.0.1` 访问。与既有 `mysql8.0` / `gauss3.0` 的做法一致。
> 端口改成 15432 是为了避开既有 `gauss3.0`（5432）和它内部的 5433。

### 3.2 迁移（脚本零改动，仅用环境变量覆盖连接参数）

```bash
cd db-migration
export ORA_URL="jdbc:oracle:thin:@//127.0.0.1:1521/helowin"
export ORA_USER=RVSYSTEM ORA_PASS=oracle
export OG_PORT=15432
export OG_URL="jdbc:postgresql://127.0.0.1:15432/rvsystem?currentSchema=rvsystem"
export OG_USER=rvsystem OG_PASS='RvSystem_Og#2024'
export OG_CONTAINER=og7
export WORKDIR=/home/dev/rvsystem-migration/run
bash scripts/run_migration.sh all
```

### 3.3 起双实例 + 验收

```bash
bash scripts/runtime.sh start            # 一键：容器 + 后端 B(8092)
bash scripts/runtime.sh start all       # 再加后端 A(8091，Oracle 对照)
export OUT=/home/dev/rvsystem-migration/parity
bash scripts/run_parity.sh                                  # 退出码 0 = 全一致
```

---

## 4. 本次新踩的坑（已修复，供后来人）

### 坑 21 · openGauss 拒绝远程 trust 认证

首次 `data` 步骤直接 `EOFException`，服务端日志：`no pg_hba.conf entry for host "172.17.0.1"`。
原因是容器走 bridge 网络，JDBC 从 docker 网关进来，不在 `pg_hba.conf` 的 `127.0.0.1/32` 内。
补 `host all all 172.17.0.0/16 trust` 后报 **`Forbid remote connection with trust method!`** ——
openGauss 不允许非本地连接用 trust。最终改为 `sha256` 并 `gs_ctl reload`：

```
host    all             all             172.17.0.0/16           sha256
```

> 若把容器改为 `--network host` 并用非 5432 端口，则 127.0.0.1 走 trust 也可，本次未采用（端口被既有实例占用）。

### 坑 22 · apecloud 镜像的入口参数是「小写环境变量」

`docker logs` 报 `Primary host is empty, at least one primary and one standby host are needed.`。
该镜像面向 KubeBlocks 集群，入口脚本读的是 `$single` / `$instance_type` / `$dbport` 三个**小写**变量，
必须显式传 `-e single=1 -e instance_type=normal -e dbport=5432` 才会走单机模式并跳过主备主机校验。

### 坑 23 · 对象创建时间快照会「过期」

首轮验收 45 个只读用例里 **`tool/gen/db/list` 失败**：A 端首行是 `sys_role_menu`，B 端是 `agency_theme_catalog_item`。
根因不是 SQL 方言，而是 `12_dict_object_meta.sql` 里固化的 `USER_OBJECTS.CREATED` 是**上一轮环境**的导入时间
（2026-12-03 15:27），与当前源库真实创建时间（2026-02-11 16:52~17:05）不符；
`selectDbTableList` 是 `order by create_time desc, table_name`，快照时间全部相同就退化成按表名排序，两端顺序自然不同。

修复：从**当前源库**重新导出 `user_objects`（203 表 + 16 序列 = 219 行）→ 覆盖 `meta/objects_full.tsv`
→ `python3 tools/ora2og.py meta opengauss/generated` 重新生成。
**其余 10 个生成物字节级零差异**，说明 DDL 转换本身可复现，漂移只在这份时间快照。

> 结论：**换环境重跑迁移时，`meta/objects_full.tsv` 必须重新抽取**，不能沿用上一次的提交物。

### 观察 · 验收跑完后 `SYS_USER` 必然漂移（不是缺陷）

三轮验收结束、实例停掉后再跑一次 `verify`，203 张表里只有 `SYS_USER` 哈希不一致（行数仍都是 66）。
原因：登录接口会更新 `login_date` / `login_ip`，两端各自写入自己的库，秒级时间不可能完全相同。
这不是迁移问题，但**验收与"数据零差异"不能同时成立**——要留干净基线，验收后重跑一次 `run_migration.sh all` 即可（本次已执行，最终状态 203/203 一致）。

### 坑 24 · 自动化登录需要先关验证码

`api-parity/compare.py` 用空验证码登录，而源库 `sys_config` 里 `sys.account.captchaEnabled=true`，
登录直接抛 `CaptchaExpireException`。处理：源库置 `false` 后**重新迁移**，保证两端一致（该值随数据一起迁移）。
这是**验收环境前置条件**，不属于迁移改动；生产库如开启验证码，自动化验收需改为先取验证码再登录。

---

## 5. 本次对仓库的改动

| 文件 | 改动 | 原因 |
|---|---|---|
| `db-migration/meta/objects_full.tsv` | 用当前源库的 219 行对象时间覆盖 | 坑 23，快照过期 |
| `db-migration/opengauss/generated/12_dict_object_meta.sql` | 由 `ora2og.py` 重新生成 | 同上 |
| `db-migration/opengauss/12_dict_object_meta.sql` | 同步（`run_migration.sh` 实际加载的是这一份） | 同上 |
| `db-migration/evidence/parity-readonly.wsl-20261204.md` | 新增 | 本次只读 45/45 报告 |
| `db-migration/evidence/parity-write.wsl-20261204.md` | 新增 | 本次读写 35/35 报告 |
| `db-migration/evidence/verify-report.wsl-20261204.json` | 新增 | 本次 203 表逐表哈希 |
| `db-migration/docs/05-WSL环境迁移验收记录.md` | 新增 | 本文 |
| `db-migration/scripts/run_migration.sh` | 新增 `OG_PORT`（默认 5432），`gsql -p` 不再写死 | 容器实例端口改为 15432 后仍需可跑 |

**未改动**：`tools/`、`meta/` 其余 12 类 TSV、`generated/` 其余 10 个 SQL、应用代码。

---

## 6. 与 04 报告的结论对照

| 指标 | 04 报告 | 本次实测 | 一致 |
|---|---|---|---|
| 表 / 行 | 203 / 1910 | 203 / 1910 | ✅ |
| PK·UK / FK / 索引 / 序列 | 193 / 60 / 27 / 16 | 193 / 60 / 27 / 16 | ✅ |
| 数据哈希 | 0 差异 | 0 差异 | ✅ |
| 接口用例 | 80/80 | 80/80（3 轮） | ✅ |
| DDL 报错 | 0 | 0 | ✅ |

---

## 7. 仍未做（P0，与 HANDOFF 第 6 节一致）

- [ ] 并发压测（50/100/200 并发新增，观察序列、锁、连接池）
- [ ] 大数据量验证（当前源库仅 1910 行）
- [ ] 割接演练（按 `01-迁移方案.md` 5.2 的停写窗口）
- [ ] CI 的 `ORA_DUMP_URL` secret 配置后手动触发 `workflow_dispatch`

> 生产切换务必用 `syncseq`（只读源库序列值），**不要用 `alignseq`**（会消耗源库序列号，仅验收环境可用）。

---

## 8. 本次运行环境清单（便于复现/清理）

| 资源 | 名称 | 端口 | 备注 |
|---|---|---|---|
| openGauss 7.0 | 容器 `og7` | 15432（`--network host`） | 数据卷 `og7-data` |
| Redis | 容器 `redis-rv` | 6380 | `--requirepass redis321` |
| MongoDB | 容器 `mongo-rv` | 27017（`--network host`） | `mongo / Mongo#2023` |
| 应用 A（Oracle） | systemd `rvapp-a` | 8091 | `oracle-local,druid-oracle-local` |
| 应用 B（openGauss） | systemd `rvapp-b` | 8092 | `opengauss,druid-opengauss` |

运行产物：`/home/dev/rvsystem-migration/{run,logs,parity*}`；**启停脚本已入库**：`scripts/runtime.sh`（`start [all]` / `stop` / `status` / `restart`）。
清理：`bash scripts/runtime.sh stop && docker rm -f og7 redis-rv mongo-rv`。

---

## 9. Windows 侧客户端连接（Navicat）

### 9.1 前提：容器必须是 host 网络

镜像网络（`networkingMode=mirrored`）下，**Docker bridge 的发布端口不会镜像到 Windows**：
实测 `og7` 用 `-p 15432:5432` 时，Windows `Test-NetConnection 127.0.0.1 -Port 15432` 为 `False`；
改成 `--network host` 后为 `True`（与既有 `mysql8.0` / `gauss3.0` 一致）。Mongo 同理。

| 服务 | 容器 | Windows 地址 | 账号 |
|---|---|---|---|
| openGauss 7.0（本次目标库） | `og7` | `127.0.0.1:15432`，库 `rvsystem` | `rvsystem / RvSystem_Og#2024` |
| MongoDB | `mongo-rv` | `127.0.0.1:27017`，认证库 `admin` | `mongo / Mongo#2023` |
| openGauss 3.0（既有，**别连错**） | `gauss3.0` | `127.0.0.1:5432`，库 `RuoYi` | `gaussdb / OpenGauss@123` |
| Redis | `redis-rv` | `127.0.0.1:6380` | `redis321`（6379 是原生无密码实例） |
| MySQL | `mysql8.0` | `127.0.0.1:3307` | `root / root` |
| Oracle | `oracle11g` | `127.0.0.1:1521/helowin` | `RVSYSTEM / oracle` |

### 9.2 openGauss 用 Navicat 的「PostgreSQL」类型连

- 主机 `127.0.0.1`、端口 `15432`、初始数据库 `rvsystem`、用户 `rvsystem`、密码 `RvSystem_Og#2024`、**SSL 关闭**。
- `pg_hba.conf` 里 `127.0.0.1/32` 是 `trust`，密码实际不校验——这一点很关键：
  Navicat 的 libpq 驱动**不支持 openGauss 的 sha256 认证**，正是靠 loopback 的 trust 才连得上。
- 若把 `127.0.0.1` 改成 `sha256`，Navicat 会报 `Invalid username/password`。要保留密码校验又让 Navicat 能连：
  `gs_guc set -c "password_encryption_type=1"` + `pg_hba` 改 `md5` + 重设该用户密码（重新以 md5 存储）。
- Navicat 对 openGauss 是**非官方支持**：表/字段浏览、查询一般可用，但函数、自定义类型、DDL 同步可能识别不全。
  需要完整能力用 DBeaver（选 PostgreSQL 驱动）或容器内 `gsql`。

### 9.3 MongoDB 用 Navicat 的「MongoDB」类型连

- 主机 `127.0.0.1`、端口 `27017`、认证数据库 `admin`、用户 `mongo`、密码 `Mongo#2023`。
- 需要 **Navicat Premium 15+** 或 **Navicat for MongoDB**；`Navicat for MySQL` 这类单品没有 Mongo 连接类型，
  可改用 MongoDB Compass / Studio 3T。

### 9.4 重启 WSL 之后

端口已固化在 `og7` 的 `postgresql.conf`（`port = 15432`），直接 `docker start og7 mongo-rv` 即可，
不需要重新 `docker run`，也不需要重新迁移。

---

## 10. 前端联调（2026-12-05）

用真实前端连本机 openGauss 7.0 后端做页面级验证。**实际在用的前端是 `D:/work/IdeaProjects/rvSystem-web`（8080，基于 ys-supermarket 演进而来的最新代码）**；`ys-supermarket`（3002）保留为对照。两套前端都指向同一个后端 8092，详见第 10.6 节。

- 前端 dev server `3002`，`/api/**` 代理到 `127.0.0.1:8092`（`webpack.dev.js`），`baseURL` 开发环境改为 `/`（`src/config/index.js`）；
  机构端/委托方端两个子应用（`backstage/*`）先 `npm run build` 再由主应用 copy 到 `/organizationbackstage`、`/backstage`。
- 后端为联调做了 **两处最小改动**（不是迁移要求，上生产需按实际鉴权方案确认）：
  `ImallLoginApiYs.logon/logon2` 加 `@Anonymous`（否则登录接口 401）；
  `SecurityConfig` 增加 `.antMatchers("/api/**").permitAll()`（前台 API 用 imall 自己的 JWT，RuoYi 过滤器只认 `login_user_key`）。
- 实测：登录返回 token；`/api/agency/statistics` 返回 `numberOfEntryAgencies=55`；`/api/agency/show/pageInfo` 返回 `sum=54` 机构列表。
- 登录账号 `srtjzj / 111111`（`imall_login`，relation_type=0 → 机构端）。

前端侧改动与排错清单见前端仓库 `docs/本地联调-openGauss7后端.md`。

### 10.1 联调中发现并修复的问题（2026-12-05 晚）

| 现象 | 根因 | 修复 |
|---|---|---|
| 登录后大量 `接口异常`，请求打到 `zjcs.zgys.gov.cn` 被拒 | 子应用是 **production 构建**，`NODE_ENV=production` 走了生产分支 URL | 子应用 `src/config/index.js` 支持 `VUE_APP_BASE_API` 覆盖，构建时传 `VUE_APP_BASE_API=/`；主应用 dev 分支 `imgURL` 一并改为 `/api/attachment/download` |
| 构建出的 baseURL 变成 `D:/work/.../PortableGit/` | Git Bash 把环境变量值 `"/"` 当成路径转换了 | 构建时加 `MSYS_NO_PATHCONV=1`，并用 Windows 风格路径调用 npm-cli.js |
| 消息中心报 `TypeError: Cannot read properties of undefined (reading 'resultList')`，接口返回 `{"msg":"/ by zero"}` | `/api/imall/message/list` 里 `setPer(getPerPage())`，前端只传 `per` 不传 `perPage`（基本类型默认 0），分页计算除零 | `MessageInfoYsApi` 改为 `perPage > 0` 时才覆盖 `per` |
| 门户首页 `Cannot read properties of undefined (reading 'activeIndex')` | 分类数据为空时 `new Swiper()` 返回 undefined，且 `onTransitionStart` 在实例赋值前触发 | 先判断容器有 slide 再实例化；回调内改用 `this` 而非闭包变量；无实例时给空实现兜底 |
| 机构端 `userInfo` 页资质状态图标报错 | `aptitudeStatus[item.state]` 中 `state` 不在 0~4 映射内 | 模板改为 `(aptitudeStatus[item.state] || {}).imgURL` |

**验证方式**：Chrome CDP 驱动真实浏览器登录后逐页遍历，统计 `Network.responseReceived(status>=400)` 与 `Runtime.exceptionThrown`。

- 机构端 6 个路由（`/`、`/userInfo`、`/infoCentre`、`/complateForm`、`/beChosen`、`/finishProject`）：**0 错误**
- 门户 5 个页面（`index`、`businessNotice`、`inprocessNotice`、`advisoryAi`、`blacklist`）：**0 错误**
- 登录流程：**0 失败请求**

**已知遗留（非功能阻塞）**：附件图片 `/api/attachment/download` 报 `文件不存在`——文件本体未随数据库迁移，仅迁移了元数据行；
启动时 Hibernate 报 `relation "all_sequences" does not exist`，属 JPA 读取序列元信息，openGauss 无该视图，不影响查询。

### 10.2 验证码图片 `base64,undefined`（2026-12-06）

- **根因**：为了跑自动化验收（`compare.py` 用空验证码登录），当时把源库 `sys.account.captchaEnabled` 从 `true` 改成 `false` 并重新迁移；前端手动登录时后端返回 `captchaEnabled:false` 且无 `img` 字段，被拼成 `data:image/gif;base64,undefined`。
- **修复**：Oracle 与 openGauss 两侧都恢复为 `true`；删除 Redis（`redis-rv` db1/db2）缓存 key `sys_config:sys.account.captchaEnabled`，让后端重新从库里读。
- **验证**：`/captchaImage` 返回真实 base64（`img_len≈4028`、`uuid` 正常），经 8080 代理同样正常。
- **附带**：页面操作会在 `IMALL_LOGIN_RECORD` 写入记录导致 verify 出现 1 表差异（源 0 / 目标 20），已清理目标库该表，复核 203/203 哈希一致。
- **注意**：验证码恢复后，依赖空验证码登录的自动化脚本 `run_parity.sh` 不能直接用；若重跑验收需按 docs/04 的验收前置临时关闭。

### 10.3 前端 8080 两个接口 404（2026-12-06）

- **现象**：`http://localhost:8080/agency/audit/ys/detail/index?...` 与 `/imall/message/index?...` 返回 Spring Boot 404 JSON。
- **排查**：这两个是**后端 API**（`AgencyAuditControllerYs.detail/index`、`MessageInfoControllerYs.index`），后端一直有对应 mapping 且进程自 12-05 17:34 起未重启，日志中无对应 404。
  直接调 `127.0.0.1:8092` 两个路径均为 200；经 8080 代理也正常（未带 token 时 401，带 token 时 200）。
- **根因**：前端 `rvSystem-web`（Vue CLI，`D:\work\IdeaProjects\rvSystem-web`）的代理目标在 `static/config.js`，
  用户改成 `http://localhost:8092` 后**没有重启 dev server**，Vue CLI 启动时就固化了代理目标，旧进程仍指向原地址 → 404。
- **处理**：无需改代码；**重启前端 dev server** 让新 `static/config.js` 生效即可。
- **验证**：重启后两个接口经 8080 代理均返回 200。

### 10.4 前端 rvSystem-web 两个接口 404 的真正原因（2026-12-06 晚）

> 修正 10.3 的结论：当时判断为「dev server 未重启」是**错误的**。用 RuoYi token 复现后定位到真正的后端 SQL 方言问题。

- **环境**：前端 `D:\work\IdeaProjects\rvSystem-web`（Vue CLI，8080，基于 ys-supermarket），代理目标 `static/config.js` 已指向 `http://localhost:8092`。
- **复现**：用机构账号 `srtjzj/111111` 走 RuoYi `/login` 拿 token，带 token 请求：
  - `/agency/audit/ys/detail/index?id=...` → 404，日志 `operator does not exist: character varying = bytea`（用 admin 登录时 agencyId 为 null，属错误账号场景）
  - `/imall/message/index?curPage=1&perPage=10` → 404，日志 `invalid reference to FROM-clause entry for table "a"`，字段 `neirong`
- **根因**：`PrincipalQualificationDao` 通用查询在非机构账号下 null 参数类型推断失败；
  `MessageInfoDao.listCount` 里 Oracle 写法 `A ."CONTENT" AS neirong` 在 openGauss 中被解析为外层表引用，作用域错误。
- **修复**：`MessageInfoDao.java` 第 71 行 `A .\"CONTENT\" AS neirong` → `a.content AS neirong`。
  注意：这两个接口必须用**机构账号**（sys_user 中有 agency_id，如 srtjzj）访问，用 admin 会触发另一类错误。
- **验证**：机构 token 下两个接口均返回正常业务数据（机构详情 / 消息分页）。
- **数据**：页面操作与登录会写入 `IMALL_LOGIN_RECORD` / `SYS_LOGININFOR` / `SYS_USER.login_date`，已重跑全量迁移恢复干净基线：203 表 / 1910 行 / 16 序列 / 哈希全一致。
- **验证码**：排查中多次临时关闭以取 token，最终已恢复 `true`，`/captchaImage` 返回真实 base64。

### 10.5 admin agency_id / Oracle 日期写法 / Navicat 认证（2026-12-06 晚）

1. **admin 的 agency_id**：Oracle 与 openGauss 两侧 `sys_user` 都把 admin 的 `agency_id` 设为
   `7f0000010000000072c7c80f000001d6`（玉山县人民政府办公室），这样用 admin 登录也能访问机构端接口
   `/agency/audit/ys/detail/index`、`/imall/message/index`。
2. **Oracle 日期写法规范化**：`ProjectPublicDaoYs.java` 两处 SQL 的
   `A . ID`/`A .STATE` 改为 `a.id`/`a.state`；
   `a.CREATE_DATE + to_number(a.COMPLETE_TIME_LIMIT) + 8 < sysdate` 改为
   `(a.create_date + to_number(a.complete_time_limit) * interval '1 day' + interval '8 hours') < now()`，
   不再依赖 Oracle 兼容模式的日期+数字语义。
3. **Navicat 连 15432 报 `none of the server's SASL authentication mechanisms are supported`**：
   根因是 openGauss 默认 `password_encryption_type=2`（仅 sha256/SCRAM），Navicat 的 libpq 不支持。
   处理：
   - `postgresql.conf` 改 `password_encryption_type=1`（sha256+md5 双格式）；
   - `pg_hba.conf` 给 docker 网段与通用网段改成 `md5`，并 reload；
   - 用过渡密码重设 `rvsystem` 密码；因 `password_reuse_time=60` 阻止重用旧密码，临时设 `password_reuse_time=0`，
     改回 `RvSystem_Og#2024` 后恢复为 60；
   - 最终 `pg_authid.rolpassword` 长 244（含 md5 段），Navicat 可用 md5 方式连接。
   - **备份**：`pg_hba.conf.bak-navicat`、`pg_hba.conf.pre-navicat`。
- **基线**：重跑全量迁移，203 表 / 1910 行 / 16 序列 / 哈希全一致；验证码恢复 `true`，admin agency_id 保留。

### 10.6 前端现状与启动脚本入库（2026-12-06）

**两套前端都指向同一个后端 8092**：

| 前端 | 路径 | 端口 | 角色 | 登录方式 |
|---|---|---|---|---|
| `rvSystem-web` | `D:\work\IdeaProjects\rvSystem-web` | **8080** | **实际在用**（基于 ys-supermarket 演进而来的最新代码） | RuoYi `/login`，机构账号 `srtjzj/111111`，token 存 cookie `xmgl-zbgl-token` |
| `ys-supermarket` | `D:\work\IdeaProjects\ys-supermarket` | 3002 | 对照 | imall `/api/imall/login/ys/logon`，AES 加密密码 |

- `rvSystem-web` 的代理目标在 `static/config.js`（`baseUrl = 'http://localhost:8092'`）；
  `VUE_APP_BASE_API=''` 意味着**所有请求都被代理**，包括页面 URL，所以后端必须有对应 mapping。
  改完 `static/config.js` **必须重启 dev server**（Vue CLI 启动时固化代理），否则请求仍打到旧地址。
- 前端文档见 `ys-supermarket/docs/本地联调-openGauss7后端.md`。

**启动脚本已入库**：`scripts/runtime.sh`（仓库根目录），替代此前散落在 `/home/dev/rvsystem-migration/app/` 与 `/workspace/_db/app/` 的临时脚本。

```bash
cd /home/dev/IdeaProjects/rvSystem-backend
bash scripts/runtime.sh status     # 容器 / systemd 实例 / 端口
bash scripts/runtime.sh start      # 启动 4 个容器 + 后端 B(8092)
bash scripts/runtime.sh start all  # 再加后端 A(8091)
bash scripts/runtime.sh restart    # 改完 jar 后重启
bash scripts/runtime.sh stop       # 仅停 Java 实例
```

脚本特性：幂等（已运行的容器/实例跳过）、按序等待端口就绪、探测 `8092/captchaImage` 返回 200 才算启动成功。
