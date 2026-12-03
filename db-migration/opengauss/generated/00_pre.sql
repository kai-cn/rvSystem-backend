-- 迁移前置对象：schema 与 DUAL
-- 说明：openGauss 不内置 DUAL，Oracle 兼容层必须显式提供，否则所有 SELECT ... FROM DUAL 失效

CREATE SCHEMA IF NOT EXISTS rvsystem AUTHORIZATION rvsystem;
GRANT USAGE, CREATE ON SCHEMA rvsystem TO rvsystem;
SET search_path TO rvsystem, public;

DROP TABLE IF EXISTS rvsystem.dual;
CREATE TABLE rvsystem.dual (dummy varchar2(1));
INSERT INTO rvsystem.dual VALUES ('X');
