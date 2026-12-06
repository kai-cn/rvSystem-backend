# Oracle 11g → openGauss 7.0 LTS 迁移工具包

把 `RVSYSTEM` schema 从 Oracle 11g 迁到 openGauss 7.0，并用**双库接口对跑**证明行为一致。

| 指标 | 结果 |
|---|---|
| 表 / 行 | 203 表 / 1910 行 |
| 约束 / 索引 / 序列 | 193 PK·UK / 60 FK / 27 索引 / 16 序列 |
| 数据一致性 | 203/203 表哈希零差异 |
| 接口一致性 | 80/80 用例逐字段一致（只读 45 + 读写 35） |
| DDL 错误 | 0 |

> 完整方案见 [docs/01-迁移方案.md](docs/01-迁移方案.md)，兼容性对照见 [docs/02-兼容性矩阵.md](docs/02-兼容性矩阵.md)，踩坑记录见 [docs/03-坑点清单.md](docs/03-坑点清单.md)，实测数据见 [docs/04-验收报告.md](docs/04-验收报告.md)，WSL 环境二次复现记录见 [docs/05-WSL环境迁移验收记录.md](docs/05-WSL环境迁移验收记录.md)。

---

## 1. 快速开始

### 1.1 起环境

```bash
cd db-migration/docker
docker compose up -d
docker compose ps          # 等到 oracle / opengauss 都是 healthy
```

首次启动 openGauss 需要 1~2 分钟初始化实例。若 `og7` 反复重启，看 [坑点 #1](docs/03-坑点清单.md)（缺 `libopenblas`）。

### 1.2 导入源库

仓库内已有 `sql/RVSYSTEM-20261203.dmp`（1.8MB）。`DATA_PUMP_DIR` 实际指向
`/u01/app/oracle/admin/XE/dpdump/`，所以必须拷到这个目录，拷到 `/tmp` 后 `impdp` 会找不到文件：

```bash
docker cp sql/RVSYSTEM-20261203.dmp \
  ora11g:/u01/app/oracle/admin/XE/dpdump/rvsystem.dmp
docker exec -it ora11g bash -lc "
  impdp RVSYSTEM/password123 DIRECTORY=DATA_PUMP_DIR DUMPFILE=rvsystem.dmp \
    REMAP_SCHEMA=RVSYSTEM:RVSYSTEM TABLE_EXISTS_ACTION=REPLACE EXCLUDE=USER
"
```

首次启动容器时 `docker/init/01_rvsystem_user.sql` 会自动建好 RVSYSTEM 用户、表空间和
数据泵目录权限；数据卷已存在时该脚本不会重跑。

CI 端到端流水线默认也用仓库内 dmp。若要用外部 dmp，把仓库 Secret
`ORA_DUMP_URL` 配成 **http(s) 下载地址**（不是令牌）——流水线会优先下载它；
配成其他形式的值会告警并回退到仓库文件。

### 1.3 全量迁移

```bash
export JAVA_HOME=/path/to/jdk8
cd db-migration

# 目标库被应用占用时，必须先停应用，否则删库会失败（坑点 #20）
STOP_APP_CMD="bash /path/to/stop-app.sh" bash scripts/run_migration.sh all
```

输出：

```
== 重置 openGauss 目标库 rvsystem ==
== 创建前置对象（schema / DUAL） ==
== 创建序列 ==
== 创建表 ==
== 装载数据（Oracle -> openGauss，JDBC 批量） ==
[COPY] SYS_USER  345 rows
...
迁移完成：203 张表 / 1910 行，耗时 1.0s
== 序列对齐 ==
序列对齐完成：16/16
== 逐表一致性校验（行数 + 内容哈希） ==
校验通过：全部表行数与内容哈希一致
```

### 1.4 双库验收

```bash
# 先起两个应用实例：8091 连 Oracle，8092 连 openGauss
OUT=/tmp/parity bash scripts/run_parity.sh
echo $?      # 0 = 全部一致
```

---

## 2. 子命令

```bash
bash scripts/run_migration.sh [all|reset|schema|data|verify|syncseq|alignseq|cleanup]
```

| 子命令 | 作用 | 是否写源库 |
|---|---|---|
| `all` | 全流程：重建 + 结构 + 数据 + 约束 + 校验 | 否 |
| `reset` | 只重建空库 | 否 |
| `schema` | 只建结构（序列/表/约束/索引/注释/兼容对象） | 否 |
| `data` | 只搬数据 | 否 |
| `verify` | 只做一致性校验 | 否 |
| `syncseq` | 序列对齐到源库 `last_number`（**切换窗口执行**） | 否 |
| `alignseq` | 两侧序列对齐到同一个下一个值（**仅验收环境**） | **是**（消耗一个号） |
| `cleanup` | 清理验收产生的测试数据 | 是（删测试行） |

> `alignseq` 会读取源库 `nextval`，使源库序列前进一个号。生产环境**禁止使用**，切换请用 `syncseq`。

---

## 3. 环境变量

| 变量 | 默认值 | 说明 |
|---|---|---|
| `ORA_URL` | `jdbc:oracle:thin:@//127.0.0.1:1521/XE` | 源库 JDBC |
| `ORA_USER` / `ORA_PASS` | `RVSYSTEM` / `password123` | 源库账号 |
| `OG_URL` | `jdbc:postgresql://127.0.0.1:5432/rvsystem?currentSchema=rvsystem` | 目标库 JDBC |
| `OG_PORT` | `5432` | 容器内实例端口（`gsql -p` 用；实例改过端口时覆盖，如 `15432`） |
| `OG_USER` / `OG_PASS` | `rvsystem` / `RvSystem_Og#2024` | 目标库账号 |
| `OG_CONTAINER` | `og7` | openGauss 容器名（用 `gsql` 执行 DDL） |
| `META_DIR` | `./meta` | 元数据目录 |
| `DDL_DIR` | `./opengauss/generated` | DDL 目录 |
| `WORKDIR` | `../../_db/run` | 运行产物目录 |
| `STOP_APP_CMD` | 空 | 重置前执行的停应用命令 |
| `BASE_A` / `BASE_B` | `:8091` / `:8092` | 验收时的两个实例 |

---

## 4. 工具链

### 4.1 `tools/oracle-extract` —— 元数据抽取

JDBC 读 Oracle 数据字典，导出 13 类 TSV 到 `meta/`：

| 文件 | 内容 |
|---|---|
| `tables.tsv` | 表清单 |
| `columns.tsv` | 列定义（类型、长度、精度、可空） |
| `constraints.tsv` / `cons_cols.tsv` | 约束及约束列 |
| `indexes.tsv` / `ind_cols.tsv` | 索引及索引列 |
| `sequences.tsv` | 序列（含 `last_number`、`cache_size`） |
| `objects.tsv` / `objects_full.tsv` | 对象清单（含创建时间） |
| `lobs.tsv` / `part_tables.tsv` / `col_stats.tsv` | LOB、分区、统计信息 |
| `tab_comments.tsv` / `col_comments.tsv` | 注释 |

```bash
mvn -f tools/oracle-extract/pom.xml package
java -cp tools/oracle-extract/target/oracle-extract.jar \
  com.rvsystem.migration.SchemaExtractor \
  --url "jdbc:oracle:thin:@//127.0.0.1:1521/XE" --user RVSYSTEM --pass password123 --out meta
```

### 4.2 `tools/ora2og.py` —— DDL 转换

纯文本转换，不连库。输入 `meta/`，输出 `opengauss/generated/00~12.sql`。

```bash
python3 tools/ora2og.py meta opengauss/generated
# tables=203 pk_uk=193 fk=60 checks=0 indexes=27 sequences=16
```

| 文件 | 内容 |
|---|---|
| `00_pre.sql` | schema、`dual` 表 |
| `01_sequences.sql` | 序列（`CACHE 1`，见坑点 #17） |
| `02_tables.sql` | 建表 |
| `03_constraints_pk_uk.sql` | 主键 / 唯一 |
| `04_indexes.sql` | 索引 |
| `05_constraints_fk.sql` | 外键 |
| `06_constraints_check.sql` | CHECK（源库为空） |
| `07_comments.sql` | 注释 |
| `08_analyze.sql` | 统计信息 |
| `09_sync_sequences.sql` | 序列对齐（按数据最大值） |
| `12_dict_object_meta.sql` | 对象创建时间快照 |

> 生成物**入库并纳入 CI**：`converter-check` job 会重新生成并 `diff`，防止"改了转换器忘了提交生成物"。

### 4.3 `tools/data-migrator` —— 数据搬运与校验

```bash
java -cp tools/data-migrator/target/data-migrator.jar com.rvsystem.migration.DataMigrator <cmd> [opts]
```

| 子命令 | 作用 |
|---|---|
| `migrate` | Oracle 读 → openGauss 批量写，输出每表行数 |
| `verify` | 两端逐行规范化哈希，输出 `verify-report.json` |
| `dump` | 导出 Oracle 数据为 TSV（离线审计用） |
| `syncseq` | 目标库序列抬到源库 `last_number` |
| `alignseq` | 两侧序列对齐到同一个下一个值（仅验收） |
| `cleanup` | 清理验收测试数据 |

哈希算法：逐行拼 `col1\u0001col2...`，NULL 记 `\N`，时间统一 `yyyy-MM-dd HH:mm:ss.SSSSSS`，逐行 SHA-256 后**按字节异或**。异或与行序无关，适合跨方言比对；失败时降级为逐行比对定位差异。

### 4.4 `tools/api-parity` —— 接口比对

```bash
python3 tools/api-parity/compare.py \
  --cases tools/api-parity/cases.json \
  --base-a http://127.0.0.1:8091 --base-b http://127.0.0.1:8092 \
  --out /tmp/parity
```

判定标准：HTTP 码 + 业务 `code` + JSON **全部字段与顺序**一致，仅忽略白名单易变字段（token、验证码、服务端时间戳）。

用例文件：

- `cases.json` —— 45 个只读用例
- `cases-write.json` —— 35 个读写用例（新增→查询→修改→删除）

用例格式：

```json
{
  "name": "[写] 新增角色",
  "method": "POST",
  "path": "/system/role",
  "body": { "roleName": "验收角色", "roleKey": "ogtest{runid}", "menuIds": [1, 100] },
  "capture": { "roleId": "$.data.roleId" }
}
```

`{runid}` 每次运行自动替换为时间戳后缀，保证用例可重复执行、不留残留。`capture` 捕获的值会同时校验**两端必须相同**——这是发现序列问题（坑点 #17/#18）的关键。

---

## 5. 应用侧改动清单

迁移只改方言相关代码，**未改任何业务逻辑**：

| 文件 | 改动 |
|---|---|
| `pom.xml` | + `org.opengauss:opengauss-jdbc:6.0.0` |
| `MyBatisConfig.java` | + `databaseIdProvider`（Oracle / openGauss 分流） |
| `GenController.java` | + `@PathVariable`（原代码漏写，`tableId` 恒 null） |
| `application-opengauss.yml` 等 4 个 | 新增 profile |
| `SysRoleMenuMapper` 等 4 个 | 批量插入双实现（`INSERT ALL` ↔ 多值 `VALUES`） |
| `SysPostMapper` 等 4 个 | 去掉 `useGeneratedKeys`，主键回填只留 `selectKey` |
| 8 个 Mapper | `ORDER BY` 补主键兜底 |

---

## 6. 常见问题

**Q：`run_migration.sh reset` 报 "Database is being accessed by other users"**

应用连接池会立刻重连，`terminate` 无效。用 `STOP_APP_CMD` 先停应用：

```bash
STOP_APP_CMD="bash /path/to/stop-app.sh" bash scripts/run_migration.sh reset
```

**Q：`verify` 报某表哈希不一致，但行数相同**

```bash
java -cp tools/data-migrator/target/data-migrator.jar com.rvsystem.migration.DataMigrator \
  verify --tables THE_TABLE --ora ... --og ... --meta meta
```

工具会自动降级为逐行比对并打印差异行。常见原因：时间字段时区、数值精度、`CHAR` 尾部空格。

**Q：新增记录在两端主键不同**

见 [坑点 #17 / #18](docs/03-坑点清单.md)。检查：①序列是否 `CACHE 1`；②`alignseq` 是否在应用重启后执行；③`setval` 第三参是否为 `true`。

**Q：接口一端 500 一端空数组**

大概率是应用层传了 `null` 给 Oracle 驱动（`setNull(OTHER)` 会抛 `TypeException`），而 PG 驱动接受。见 [坑点 #19](docs/03-坑点清单.md)。

---

## 7. 目录

```
db-migration/
├── README.md
├── docker/                     # 一键复现环境
│   ├── docker-compose.yml
│   └── Dockerfile.opengauss
├── docs/
│   ├── 01-迁移方案.md
│   ├── 02-兼容性矩阵.md
│   ├── 03-坑点清单.md
│   └── 04-验收报告.md
├── meta/                       # 元数据 TSV（13 类）
├── opengauss/
│   ├── generated/              # DDL 生成物（入库，CI 校验）
│   ├── 10_oracle_dict_compat.sql
│   ├── 11_compat_functions.sql
│   └── 12_dict_object_meta.sql
├── scripts/
│   ├── run_migration.sh
│   └── run_parity.sh
└── tools/
    ├── ora2og.py
    ├── oracle-extract/
    ├── data-migrator/
    └── api-parity/
```
