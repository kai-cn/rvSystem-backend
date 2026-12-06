# WORKLOG —— Oracle 11g → openGauss 7.0 迁移工作记忆

> 这份文件是给"下一个接手的人"看的：现在做到哪、为什么这么做、怎么接着做。
> 详细方案见 `db-migration/docs/`，本文只记**状态、决策、坑、下一步**。

**最后更新**：2026-12-04
**分支**：`feature/opengauss-7.0-lts-migration`（已推送至 origin）
**状态**：🟢 **迁移完成、验收通过、代码已推送、CI 端到端实跑 80/80 通过、交接文档已就绪**

> 接手请先读仓库根目录的 [`HANDOFF.md`](HANDOFF.md)，本文偏"为什么这么做"，交接文档偏"现在到哪了、怎么接"。

---

## 1. 一句话现状

Oracle 11g 的 `RVSYSTEM` schema 已完整迁到 openGauss 7.0 LTS：**203 表 / 1910 行 / 零哈希差异**，双实例跑同一份 jar，**80 个接口用例逐字段一致，连续 3 轮全绿**。

---

## 2. 时间线

| 时间 | 阶段 | 产出 |
|---|---|---|
| D1 上午 | 环境搭建 | Oracle 11g XE 容器导入 dmp；openGauss 7.0 容器修复动态库；Redis/Mongo 起好；JDK8 + Maven 打通 |
| D1 下午 | 元数据抽取 | `SchemaExtractor.java`，导出 13 类 TSV 到 `meta/` |
| D1 晚 | DDL 转换 | `ora2og.py`，生成 `generated/00~12.sql`；203 表 / 193 PK·UK / 60 FK / 27 索引 / 16 序列，零报错 |
| D1 深夜 | 数据迁移 | `DataMigrator.java`；203 表 1910 行；哈希校验 0 差异；解决序列 bigint 上限、字符主键、序列 cache 空洞 |
| D2 上午 | 应用适配 | openGauss JDBC + 4 个 profile + 8 处 ORDER BY 兜底 + 13 个字典视图 + 兼容函数 |
| D2 中午 | 首次双库对比 | 只读 45/45，读写 23/35（卡在 `INSERT ALL`、序列错位、主键回填） |
| D2 下午 | 攻坚三个阻塞 | `databaseIdProvider` 双实现；`setval` 语义修正；去掉 `useGeneratedKeys` |
| D2 傍晚 | 发现序列缓存坑 | 定位到 `CACHE 20` 会话级语义，改 `CACHE 1` |
| D2 晚 | 全量重跑 + 验收 | 从零迁移通过；80/80；连续 3 轮稳定 |
| D2 夜 | 文档 + CI | 4 份文档 + WORKLOG + GitHub Actions |
| D2 深夜 | 交接 + 推送 | HANDOFF.md + 证据快照入库；5 个提交推送到 origin |

---

## 3. 关键决策记录（ADR 简版）

### D1：不用 ora2pg，自研转换器

**背景**：ora2pg 是 Oracle→PG 的主流工具。
**否决理由**：它面向纯 PostgreSQL，会把 `varchar2` 转成 `varchar` 丢掉字节语义；也无法处理本项目特有的 `wm_concat`、数据字典视图依赖。
**代价**：多写了 ~1200 行工具代码。
**收益**：中间产物 `generated/*.sql` 可人工 review、可 diff、可局部重放。

### D2：目标库用 `DBCOMPATIBILITY='A'`

**理由**：空串即 NULL、`(+)`、`NVL`、`DECODE`、`ROWNUM`、`CONNECT BY` 原生可用，改写量最小。
**代价**：`DATE` 语义、部分函数行为与 PG 生态不同，ORM 方言需显式指定。

### D3：`varchar(n)` 放宽 4 倍而不是收紧

**理由**：收紧会让原本合法的数据插不进去，属于功能倒退；放宽只影响"超长校验"这一非核心行为。
**兜底**：原始长度写入列注释。

### D4：批量插入用 `databaseId` 双实现，而不是统一改写

**背景**：Oracle 11g 不支持多值 `VALUES`，openGauss 不支持 `INSERT ALL`，无交集语法。
**否决方案**：用存储过程封装（动态 SQL 有注入风险、无法预编译）。
**收益**：两端都用各自最快的写法，零运行时开销。

### D5：序列统一 `CACHE 1`

**理由**：Oracle 序列缓存是实例级共享，openGauss 是会话级。保留 20 会让 id 与提交顺序不一致，破坏"id 递增≈时间递增"的隐含假设；同时让 `setval` 无法即时生效。
**代价**：每次取号多一条 WAL。当前 QPS 下可忽略。

### D6：验收用"双实例 + 同 jar + 逐字段比对"，而不是抽样

**理由**：数据比对只能证明"存对了"，证明不了"算对了"。只有同请求双端对跑才能发现 SQL 语义差异（如 `ORDER BY` 稳定性、`setNull(OTHER)` 行为差异）。
**成本**：需要维护 80 个用例。

---

## 4. 环境速查

```bash
# 容器
ora11g   127.0.0.1:1521/XE          RVSYSTEM/password123
og7      127.0.0.1:5432/rvsystem    rvsystem/RvSystem_Og#2024
redis-rv 127.0.0.1:6379             password: redis321
mongo-rv 127.0.0.1:27017            mongo/Mongo#2023

# JDK
export JAVA_HOME=/root/.sdkman/candidates/java/8.0.514.0+1-tem
export PATH=$JAVA_HOME/bin:$PATH

# 应用
bash /workspace/_db/app/restart.sh          # 重启（不重建）
bash /workspace/_db/app/restart.sh build    # 重建 + 重启
bash /workspace/_db/app/stop.sh             # 停止
# 8091 = Oracle 基线，8092 = openGauss 目标

# 迁移
cd /workspace/rvSystem-backend/db-migration
STOP_APP_CMD="bash /workspace/_db/app/stop.sh" bash scripts/run_migration.sh all

# 验收
OUT=/workspace/_db/parity bash scripts/run_parity.sh
```

**注意**：`run_migration.sh reset` 会删库，必须先停应用，否则连接池会立刻重连导致删不掉。脚本已支持 `STOP_APP_CMD` 钩子。

---

## 5. 踩坑速查（详见 `docs/03-坑点清单.md`）

按"如果重来一次，我会先检查什么"排序：

1. **序列 `CACHE`**：先确认目标库序列的 `CACHE` 值。`CACHE 20` 在 openGauss 上是会话级，会让 id 与时间顺序脱钩，也让 `setval` 失效。
2. **`INSERT ALL`**：全局搜 `insert all`，一个不留。用 `databaseId` 分叉。
3. **`useGeneratedKeys` + `selectKey` 并存**：全局搜，有 `selectKey` 就删 `useGeneratedKeys`。
4. **`ORDER BY` 没主键兜底**：所有分页 SQL 检查一遍。
5. **`setval` 第三参**：读源库 `nextval` 后对齐目标库，必须 `is_called=true`。
6. **`DUAL`**：建库第一步就建，别等报错。
7. **驱动类名**：`org.postgresql.Driver`，不是 `org.opengauss.Driver`。
8. **时区**：JVM `-Duser.timezone=UTC` + 容器 `TZ=UTC`，两边一起锁。
9. **`@PathVariable` 漏写**：这类应用缺陷在 Oracle 上是 500、在 PG 上是空数组，只有双端对跑才看得见。

---

## 6. 待办

### 必须做（上线前）

- [ ] **并发压测**：50/100/200 并发新增，观察序列、锁、连接池
- [ ] **大数据量验证**：造 100 万行，对比执行计划与分页深度性能
- [ ] **定时任务调度验证**：`sys_job` 的 cron 在两端触发时间一致
- [ ] **割接演练**：按 `docs/01-迁移方案.md` 5.2 走一遍完整停写窗口

### 应该做

- [x] 把 `db-migration/` 接入 CI（`.github/workflows/db-migration.yml`，build + converter-check + e2e）
- [x] 配置端到端 CI 的 `ORA_DUMP_URL` secret 并实跑通过（run 47256285228，80/80；值非 http(s) 地址，流水线回退到仓库内 dmp，见坑点 #21）
- [ ] 补 `dual` 表的监控告警（被误删会导致全站 500）
- [ ] 序列使用率监控（接近 `bigint` 上限时告警）
- [ ] `varchar` 放宽的影响面确认（是否有业务依赖"超长报错"）

### 可选

- [ ] `wm_concat` 换 `string_agg`（性能更好，但需改 SQL）
- [ ] 用 `GENERATED AS IDENTITY` 替代序列 + `selectKey`（更简洁，但改动面大）
- [ ] 数据校验加"抽样逐行比对"模式（当前哈希只能定位到表）

---

## 7. 已知但未修的问题

| 问题 | 影响 | 为什么不修 |
|---|---|---|
| `sys_temp_fbt` 是 Oracle 内部临时表 | 占一个表位，业务不访问 | 保持对象清单与源库严格对齐，便于审计 |
| `TEST_SEQUENCE` 是源库遗留对象 | 无用 | 同上，迁移求"全"不求"净" |
| `USER_OBJECTS.CREATED` 为快照值 | 迁移后新对象该字段为 NULL | openGauss 无 `pg_stat_file()`，无替代方案 |
| `sys_guid()` 非标准 UUID v4 | 外部系统若按版本位解析会不兼容 | 源库 `SYS_GUID()` 同样无版本位，行为一致 |

---

## 8. 提交与推送记录

| 提交 | 内容 |
|---|---|
| `b52b5d8` | 应用适配：pom、4 个 profile、MyBatisConfig、GenController、17 个 Mapper |
| `daddce1` | 迁移工具链：meta、DDL、4 个工具、4 份文档、docker 复现环境 |
| `4d63722` | CI 流水线 + WORKLOG |
| `781fdda` | .gitignore 修补（移除误提交的 `.class`） |
| 交接提交 | HANDOFF.md + evidence/ 验收快照 + WORKLOG 状态更新 |

基线：`31cfa1b 表结构：oracle11g dmp`（未改动）
分支：`feature/opengauss-7.0-lts-migration`，已推送到 `origin`。

给下一个会话的完整交接见 [`HANDOFF.md`](HANDOFF.md)。

---

## 9. 文件地图

```
rvSystem-backend/
├── HANDOFF.md                          ← 交接文档（接手先读）
├── WORKLOG.md                          ← 本文件
├── pom.xml                             ← + opengauss-jdbc
├── pom.xml                             ← + opengauss-jdbc
├── src/main/java/com/ruoyi/framework/config/MyBatisConfig.java   ← + databaseIdProvider
├── src/main/java/com/ruoyi/project/tool/gen/controller/GenController.java  ← + @PathVariable
├── src/main/resources/
│   ├── application-opengauss.yml       ← 新增
│   ├── application-druid-opengauss.yml ← 新增
│   ├── application-oracle-local.yml    ← 新增（对比基线）
│   ├── application-druid-oracle-local.yml
│   └── mybatis/                        ← 8 处 ORDER BY + 4 处批量插入 + 4 处主键回填
├── .github/workflows/db-migration.yml  ← CI
└── db-migration/
    ├── README.md
    ├── docs/{01..04}-*.md
    ├── evidence/                       ← 验收报告快照（入库供复核）
    ├── meta/                           ← 13 类元数据 TSV
    ├── opengauss/{generated,10,11,12}
    ├── scripts/{run_migration.sh,run_parity.sh}
    └── tools/{ora2og.py,oracle-extract,data-migrator,api-parity}
```

---

## 10. 给下一个人的三句话

1. **别信"数据类型对上了就没问题"**——真正的差异在 SQL 语义（排序稳定性、NULL 绑定、序列缓存）。
2. **别照搬源库的 DDL 参数**——`CACHE 20`、`VARCHAR2(n)`、`DATE` 在两种库上语义都不同。
3. **双库对跑是唯一可信的验收方式**——单端测试永远发现不了"一端 500、一端空"这类差异。

---

## 11. 2026-12-04 晚 · WSL 环境重跑（第二次独立复现）

在 WSL（openEuler 24.03 SP4，dev 用户）上从 clone 开始重跑了整条链路：起 openGauss 7.0 容器 → 全量迁移 → 起双实例 → 双库验收。

- **结果**：203 表 / 1910 行，16/16 序列，203/203 表哈希一致；接口 45/45 + 35/35 = **80/80，连续 3 轮**。
- **换环境踩到 4 个新坑**：openGauss 拒绝远程 trust（改 sha256）、apecloud 镜像入口参数是小写变量、
  **对象时间快照会过期**（导致 `tool/gen/db/list` 排序不一致）、自动化登录需先关验证码。
- **仓库改动**：只动了 `meta/objects_full.tsv` + 两份 `12_dict_object_meta.sql`（按当前源库重新生成，其余 10 个生成物零差异），
  新增 `docs/05-WSL环境迁移验收记录.md` 与三份 `evidence/*.wsl-20261204.*` 证据。

> 教训补充第 4 条：**迁移产物里的"源库快照类数据"（对象创建时间、序列 last_number）换环境必须重抽**，
> 否则 DDL 看着一样，排序/分页这类隐式依赖会翻车。

详细记录见 [`db-migration/docs/05-WSL环境迁移验收记录.md`](db-migration/docs/05-WSL环境迁移验收记录.md)。
