# Oracle 初始化脚本目录

`docker-compose.yml` 把本目录挂到 Oracle 容器的 `/container-entrypoint-initdb.d`，
容器**首次**初始化时按文件名顺序执行（仅执行一次，数据卷已存在时跳过）。

建议放：

- `01_tablespace.sql` —— 业务表空间
- `02_user.sql` —— `CREATE USER RVSYSTEM ...`

数据本身请用 `impdp` 导入（见 `db-migration/README.md` 1.2），不要在这里做 `INSERT`，
否则每次重建环境都要改脚本。
