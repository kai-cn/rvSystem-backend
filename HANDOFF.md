# 交接文档 —— Oracle 11g → openGauss 7.0 迁移

> **给下一个会话/接手人**：本文只回答"现在到哪了、怎么接、别踩什么"。
> 方案细节见 `db-migration/docs/`，决策与心路见 `WORKLOG.md`。

**交接时间**：2026-12-04
**分支**：`feature/opengauss-7.0-lts-migration`
**提交历史**：见第 8 节；最新 HEAD 请以 `git log --oneline -7` 为准
**状态**：🟢 **迁移完成、验收通过、代码已推送、CI 端到端已实跑通过（80/80）**

---

## 0. 接手第一件事（5 分钟自检）

```bash
cd /workspace/rvSystem-backend
git status                    # 应为 clean
git log --oneline -6          # 应看到下面第 8 节的 5 个提交

# 容器若还在跑，直接重跑验收；期望 45/45 + 35/35
cd db-migration
export JAVA_HOME=/root/.sdkman/candidates/java/8.0.514.0+1-tem
export PATH=$JAVA_HOME/bin:$PATH
OUT=/tmp/parity bash scripts/run_parity.sh
echo $?                       # 0 = 双库行为一致
```

若容器不在了：

```bash
cd db-migration/docker && docker compose up -d
# 详见 db-migration/README.md 第 1 节
```

---

## 1. 任务现状

| 维度 | 状态 | 证据 |
|---|---|---|
| 需求理解 | ✅ 完成 | 全量 schema 迁移 + 生产级适配 + 双库行为一致 + CI + 文档 |
| 环境搭建 | ✅ 完成 | Oracle 11g XE / openGauss 7.0 / Redis / MongoDB / JDK8 均可运行 |
| Schema 转换 | ✅ 完成 | 203 表 / 193 PK·UK / 60 FK / 27 索引 / 16 序列，DDL 零报错 |
| 数据迁移 | ✅ 完成 | 203 表 / 1910 行，内容哈希 0 差异 |
| 应用适配 | ✅ 完成 | 只改方言相关代码，业务逻辑零改动 |
| 双库对比 | ✅ 完成 | 只读 45/45 + 读写 35/35 = **80/80**，连续 3 轮稳定 |
| CI/CD | ✅ 完成 | `.github/workflows/db-migration.yml`，3 个 job |
| 文档 | ✅ 完成 | README + 4 份 docs + WORKLOG + 本交接文档 |
| Git 提交 | ✅ 完成 | 5 个逻辑提交 |
| Git 推送 | ✅ 完成 | 已推送至 `origin/feature/opengauss-7.0-lts-migration` |

---

## 2. 验收结果（最终一次实测）

```
迁移完成：203 张表 / 1910 行，耗时 1.1s
序列对齐完成：16/16
校验通过：全部表行数与内容哈希一致

只读用例：45/45 通过
读写用例：35/35 通过
[PASS] 双库接口行为一致
```

稳定性验证：同一脚本连续执行 **3 轮**，均 80/80 全绿。

证据快照已入库：`db-migration/evidence/`。

> **2026-12-04 晚补充（WSL 环境二次复现）**：在本机 WSL（openEuler 24.03）从 clone 开始重跑，同样 80/80（3 轮）。
> 环境参数与上文不同：Oracle 用既有容器 `oracle11g`（`1521/helowin`，`RVSYSTEM/oracle`），
> openGauss 7.0 用 `og7` 容器（宿主 **15432** → 容器 5432，超级用户 `omm`），Redis 用 `6380`。
> 过程中发现并修复了 **对象时间快照过期** 导致的 `tool/gen/db/list` 排序差异（`meta/objects_full.tsv` 已按当前源库重抽）。
> 完整记录见 [`db-migration/docs/05-WSL环境迁移验收记录.md`](db-migration/docs/05-WSL环境迁移验收记录.md)。

---

## 3. 环境速查

| 组件 | 地址 | 账号 |
|---|---|---|
| Oracle 11g XE | `127.0.0.1:1521/XE`（容器 `ora11g`） | `RVSYSTEM / password123` |
| openGauss 7.0.0-RC3 | `127.0.0.1:5432/rvsystem`（容器 `og7`） | `rvsystem / RvSystem_Og#2024` |
| Redis 7 | `127.0.0.1:6379` | `redis321`，目标库用 db=2 |
| MongoDB 6 | `127.0.0.1:27017` | `mongo / Mongo#2023` |
| 应用 A（基线） | `http://127.0.0.1:8091` | profile `oracle-local,druid-oracle-local` |
| 应用 B（目标） | `http://127.0.0.1:8092` | profile `opengauss,druid-opengauss` |

```bash
export JAVA_HOME=/root/.sdkman/candidates/java/8.0.514.0+1-tem
export PATH=$JAVA_HOME/bin:$PATH

bash /workspace/_db/app/restart.sh          # 重启双实例（不重新构建）
bash /workspace/_db/app/restart.sh build    # 重新构建 + 重启
bash /workspace/_db/app/stop.sh             # 停止双实例
```

**关键约束**：两端跑的是**同一份 jar**，只有 profile 不同——这是"行为等价"结论的前提。

---

## 4. 常用命令

```bash
cd /workspace/rvSystem-backend/db-migration

# 全量迁移（会重建目标库，必须先停应用）
STOP_APP_CMD="bash /workspace/_db/app/stop.sh" \
  WORKDIR=/workspace/_db/final bash scripts/run_migration.sh all

# 单步
bash scripts/run_migration.sh reset | schema | data | verify | syncseq | alignseq | cleanup

# 双库验收
OUT=/tmp/parity bash scripts/run_parity.sh

# DDL 重新生成（改了 ora2og.py 之后必做）
python3 tools/ora2og.py meta opengauss/generated

# 静态检查（CI 同源）
python3 tools/check_mappers.py
```

⚠️ **`alignseq` 只允许在验收环境执行**：它会读取源库 `nextval`，使源库序列前进一个号。生产切换用 `syncseq`。

---

## 5. 接手必须知道的 5 条

1. **序列必须用 `CACHE 1`**
   openGauss 的序列缓存是**会话级**，Oracle 是**实例级**。照搬源库 `CACHE 20` 会导致：
   ①不同连接发出的 id 段交叉，"id 递增≈时间递增"的业务假设失效；
   ②`setval` 对连接池里已持有缓存块的连接无效，验收时主键随机差 1~2。
   这是本次最隐蔽的坑，已固化成 CI 检查。

2. **`INSERT ALL` 没有"两边都能用"的写法**
   Oracle 11g 不支持多值 `VALUES`，openGauss 不支持 `INSERT ALL`。
   4 个 Mapper 用 MyBatis `databaseIdProvider` 做了双实现。新增批量 SQL 时必须同时写两份。

3. **主键回填只留 `selectKey`**
   `useGeneratedKeys` + `selectKey` 并存时，openGauss 驱动会用 `getGeneratedKeys` 二次覆盖 `postId`，导致接口返回的 id 与入库 id 不同。已删除 4 处。

4. **双库对跑才能发现应用层缺陷**
   `GenController.columnList` 漏写 `@PathVariable`，`tableId` 恒 null：
   Oracle 驱动对 `setNull(OTHER)` 抛 `TypeException`（500），PG 驱动接受后返回空数组。
   单端测试永远看不到这种"一端 500、一端空"的差异。

5. **不要照搬源库的任何 DDL 参数**
   `VARCHAR2(n)` 字节语义 → ×4；`NUMBER(28)` 序列 → 收敛到 bigint；
   `DATE` 含时分秒 → `timestamp(0)`；`CACHE 20` → `CACHE 1`。

---

## 6. 待办（按优先级）

### P0 —— 上线前必须完成

- [ ] **并发压测**：50/100/200 并发新增，观察序列、锁、连接池（当前只做了顺序用例）
- [ ] **大数据量验证**：源库仅 1910 行，需造 100 万行对比执行计划与深分页性能
- [ ] **割接演练**：按 `docs/01-迁移方案.md` 5.2 的完整停写窗口走一遍
- [x] **配置 CI 的 e2e secret 并实跑通过**：`ORA_DUMP_URL` 已写入仓库。给出的值是一次性令牌/句柄而非 http(s) 地址，流水线告警后回退到仓库内 dmp。完整 e2e 运行 [47256285228](https://github.com/kai-cn/rvSystem-backend/actions/runs/47256285228) 已 green：203 表哈希零差异 + 45/45 只读 + 35/35 读写，耗时 9m41s。若以后要用外部 dmp，需把该 Secret 改成完整 http(s) 下载 URL。

### P1 —— 建议做

- [ ] 序列使用率监控（接近 bigint 上限告警）
- [ ] `dual` 表监控（被误删会全站 500）
- [ ] 定时任务调度验证（`sys_job` cron 两端触发时间一致）
- [ ] 确认业务无"依赖字段超长报错"的校验（因为 `varchar` 放宽了 4 倍）

### P2 —— 可选优化

- [ ] `wm_concat` 换 `string_agg`（当前字符串拼接 O(n²)，小集合无感）
- [ ] 用 `GENERATED AS IDENTITY` 替代序列 + `selectKey`（更简洁但改动面大）
- [ ] 数据校验加"抽样逐行比对"（当前哈希只能定位到表）

---

## 7. 已知未修（不是遗漏，是有意为之）

| 项 | 说明 |
|---|---|
| `sys_temp_fbt` 与 `TEST_SEQUENCE` | 源库遗留对象，保留以求对象清单与源库严格对齐 |
| `USER_OBJECTS.CREATED` | 是迁移时的快照值，迁移后新建对象该字段为 `NULL`（openGauss 无 `pg_stat_file()`） |
| `sys_guid()` | 用 `md5(random())` 实现，非标准 UUID v4；与源库 `SYS_GUID()` 行为一致 |
| 事务/崩溃恢复/死锁 | 未覆盖，属运维预案范畴 |

---

## 8. 提交与推送

关键提交如下（**最新状态以 `git log --oneline` 为准**；CI 落地后又追加了多条 `ci(db)/fix(db)` 提交）：

```
1ec100c docs: 补充会话交接文档与验收证据快照
781fdda chore(db): 忽略迁移工具的编译产物与运行报告
4d63722 ci: 新增数据库迁移流水线与工作记忆
daddce1 test(db): 新增 Oracle→openGauss 迁移工具链与双库验收
b52b5d8 feat(db): 适配 openGauss 7.0 数据源与 SQL 方言
31cfa1b 表结构：oracle11g dmp  ← 基线（未改动）
```

分支：`feature/opengauss-7.0-lts-migration`
远程：`https://github.com/kai-cn/rvSystem-backend.git`

四个提交的职责：

| 提交 | 内容 |
|---|---|
| `b52b5d8` | 应用适配：pom、4 个 profile、MyBatisConfig、GenController、17 个 Mapper |
| `daddce1` | 迁移工具链：meta、generated DDL、4 个工具、4 份文档、docker 复现环境 |
| `4d63722` | CI 流水线 + WORKLOG |
| `781fdda` | .gitignore 修补（移除误提交的 .class） |
| `1ec100c` | HANDOFF.md + 验收证据快照 + WORKLOG 状态更新 |

可移植产物（在本地文件系统，不在仓库）：
- `/workspace/opengauss-migration.bundle` —— 完整历史 bundle（15MB）
- `/workspace/opengauss-migration-thin.bundle` —— 瘦 bundle（191KB，基于 31cfa1b）
- `/workspace/patches/*.patch` —— 4 个补丁文件

---

## 9. 文件地图

```
rvSystem-backend/
├── HANDOFF.md                      ← 本文
├── WORKLOG.md                      ← 工作记忆（时间线 / 决策 / 待办）
├── .github/workflows/db-migration.yml
├── pom.xml
├── src/main/java/.../
│   ├── framework/config/MyBatisConfig.java       ← databaseIdProvider
│   └── tool/gen/controller/GenController.java    ← @PathVariable
├── src/main/resources/
│   ├── application-{opengauss,druid-opengauss}.yml
│   ├── application-{oracle-local,druid-oracle-local}.yml
│   └── mybatis/                                   ← 方言适配
└── db-migration/
    ├── README.md                   ← 工具包快速上手
    ├── docker/                     ← 一键复现环境
    ├── docs/
    │   ├── 01-迁移方案.md
    │   ├── 02-兼容性矩阵.md
    │   ├── 03-坑点清单.md
    │   └── 04-验收报告.md
    ├── evidence/                   ← 验收报告快照
    ├── meta/                       ← 13 类元数据 TSV
    ├── opengauss/                  ← DDL 生成物 + 兼容对象
    ├── scripts/                    ← 迁移与验收编排
    └── tools/                      ← 4 个工具 + 静态检查
```

---

## 10. 一句话总结

**迁移已完成并验证通过，代码已推送。下一个会话不需要重新做任何迁移工作，只需要：**
**①跑一遍 `run_parity.sh` 确认 80/80；②推进 P0 的并发压测、大数据量与割接演练。**
