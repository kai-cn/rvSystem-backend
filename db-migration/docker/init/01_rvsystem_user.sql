-- =============================================================================
-- Oracle 11g XE 首次初始化：创建 RVSYSTEM 的业务用户与表空间
--
-- 由 gvenzl/oracle-xe 在容器「首次」启动时以 SYS 身份执行（仅一次）。
-- 数据卷已存在时不会重复执行，因此 impdp 之前必须先有这个用户。
-- =============================================================================

CREATE TABLESPACE RVSYSTEM
  DATAFILE '/u01/app/oracle/oradata/XE/rvsystem.dbf' SIZE 200M
  AUTOEXTEND ON NEXT 50M MAXSIZE UNLIMITED;

CREATE TEMPORARY TABLESPACE RVSYSTEM_TEMP
  TEMPFILE '/u01/app/oracle/oradata/XE/rvsystem_temp.dbf' SIZE 100M
  AUTOEXTEND ON NEXT 50M MAXSIZE UNLIMITED;

CREATE USER RVSYSTEM IDENTIFIED BY password123
  DEFAULT TABLESPACE RVSYSTEM
  TEMPORARY TABLESPACE RVSYSTEM_TEMP;

GRANT CONNECT, RESOURCE TO RVSYSTEM;
GRANT DBA TO RVSYSTEM;
GRANT UNLIMITED TABLESPACE TO RVSYSTEM;
GRANT DATAPUMP_IMP_FULL_DATABASE TO RVSYSTEM;
GRANT READ, WRITE ON DIRECTORY DATA_PUMP_DIR TO RVSYSTEM;

EXIT;
