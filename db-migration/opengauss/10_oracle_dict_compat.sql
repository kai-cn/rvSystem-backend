-- =============================================================================
-- Oracle 数据字典兼容视图层（openGauss 7.0 LTS）
--
-- 背景：
--   本项目"代码生成"模块（com.ruoyi.project.tool.gen）直接用 SQL 查询
--   USER_TABLES / USER_TAB_COLUMNS / USER_CONS_COLUMNS / USER_CONSTRAINTS /
--   USER_OBJECTS 等 Oracle 数据字典视图。openGauss 没有这套视图。
--
-- 两种做法：
--   A. 改 MyBatis Mapper，用 databaseId 区分两套 SQL；
--   B. 在目标库建一层 Oracle 字典兼容视图，应用 SQL 零改动。
--
--   本文件采用 B。理由：字典视图的字段语义在 Oracle 侧是稳定的公开契约，
--   用视图复刻的维护成本远低于在 Mapper 里维护两套 SQL；同时这些视图
--   也能被其他遗留报表 SQL 复用。
--
-- 注意：
--   * 视图全部建在业务 schema 下，作用域等价于 Oracle 的 USER_*（当前用户）。
--   * 类型名做了反向映射（varchar -> VARCHAR2、numeric -> NUMBER ...），
--     让代码生成器产出的 Java 类型与 Oracle 侧保持一致。
--   * openGauss 的 DATE 与 TIMESTAMP(0) 在存储层是同一类型，
--     这里按 atttypmod=0 判定为 DATE；若源库存在 TIMESTAMP(0) 列会误判为 DATE，
--     本项目源库无此情况（见 db-migration/docs/03-坑点清单.md）。
-- =============================================================================

SET search_path TO rvsystem, public;

-- ---------------------------------------------------------------- 表 / 视图
CREATE OR REPLACE VIEW user_tables AS
SELECT upper(c.relname)::varchar2(64)              AS table_name,
       'RVSYSTEM'::varchar2(30)             AS tablespace_name,
       'N'::varchar2(1)                     AS temporary,
       'NO'::varchar2(3)                    AS partitioned,
       'DISABLED'::varchar2(8)              AS compression,
       'NO'::varchar2(3)                    AS dropped,
       (SELECT count(*) FROM pg_attribute a
         WHERE a.attrelid = c.oid AND a.attnum > 0 AND NOT a.attisdropped) AS num_rows
  FROM pg_class c
  JOIN pg_namespace n ON n.oid = c.relnamespace
 WHERE n.nspname = current_schema()
   AND c.relkind = 'r'
   -- DUAL 是 Oracle 的系统对象（属于 SYS），不会出现在普通用户的 USER_TABLES 里；
   -- openGauss 侧的 dual 是迁移时补的兼容表，这里按同样口径排除
   AND c.relname <> 'dual';

CREATE OR REPLACE VIEW user_tab_comments AS
SELECT upper(c.relname)::varchar2(64) AS table_name,
       CASE c.relkind WHEN 'r' THEN 'TABLE' WHEN 'v' THEN 'VIEW' ELSE 'OTHER' END::varchar2(11) AS table_type,
       d.description::varchar2(4000) AS comments
  FROM pg_class c
  JOIN pg_namespace n ON n.oid = c.relnamespace
  LEFT JOIN pg_description d ON d.objoid = c.oid AND d.objsubid = 0
 WHERE n.nspname = current_schema() AND c.relkind IN ('r', 'v');

CREATE OR REPLACE VIEW user_col_comments AS
SELECT upper(c.relname)::varchar2(64)  AS table_name,
       upper(a.attname)::varchar2(64)  AS column_name,
       d.description::varchar2(4000) AS comments
  FROM pg_class c
  JOIN pg_namespace n ON n.oid = c.relnamespace
  JOIN pg_attribute a ON a.attrelid = c.oid AND a.attnum > 0 AND NOT a.attisdropped
  LEFT JOIN pg_description d ON d.objoid = c.oid AND d.objsubid = a.attnum
 WHERE n.nspname = current_schema() AND c.relkind IN ('r', 'v');

CREATE OR REPLACE VIEW user_tab_columns AS
SELECT upper(c.relname)::varchar2(64) AS table_name,
       a.attnum::numeric(38)   AS column_id,
       upper(a.attname)::varchar2(64) AS column_name,
       CASE t.typname
            WHEN 'varchar'    THEN 'VARCHAR2'
            WHEN 'bpchar'     THEN 'CHAR'
            WHEN 'numeric'    THEN 'NUMBER'
            WHEN 'int4'       THEN 'NUMBER'
            WHEN 'int8'       THEN 'NUMBER'
            WHEN 'float4'     THEN 'BINARY_FLOAT'
            WHEN 'float8'     THEN 'BINARY_DOUBLE'
            WHEN 'clob'       THEN 'CLOB'
            WHEN 'blob'       THEN 'BLOB'
            WHEN 'raw'        THEN 'RAW'
            WHEN 'nvarchar2'  THEN 'NVARCHAR2'
            WHEN 'text'       THEN 'CLOB'
            WHEN 'timestamp'  THEN CASE WHEN a.atttypmod <= 0 THEN 'DATE'
                                        ELSE 'TIMESTAMP(' || a.atttypmod || ')' END
            ELSE upper(t.typname)
       END::varchar2(106) AS data_type,
       CASE WHEN t.typname IN ('varchar', 'bpchar', 'nvarchar2') THEN a.atttypmod - 4
            WHEN t.typname = 'numeric' THEN 22
            WHEN t.typname = 'timestamp' THEN CASE WHEN a.atttypmod <= 0 THEN 7 ELSE 11 END
            WHEN t.typname IN ('clob', 'blob', 'text') THEN 4000
            WHEN t.typname = 'raw' THEN a.atttypmod
            ELSE 22 END::numeric(38) AS data_length,
       CASE WHEN t.typname IN ('varchar', 'bpchar', 'nvarchar2') THEN a.atttypmod - 4
            WHEN t.typname = 'raw' THEN a.atttypmod
            ELSE 0 END::numeric(38) AS char_length,
       CASE WHEN t.typname IN ('varchar', 'bpchar', 'nvarchar2', 'raw') THEN 'B' ELSE NULL END::varchar2(1) AS char_used,
       CASE WHEN t.typname = 'numeric' THEN
                 COALESCE(substring(format_type(a.atttypid, a.atttypmod) from 'numeric\((\d+)'), '')::numeric
            ELSE NULL END::numeric(38) AS data_precision,
       CASE WHEN t.typname = 'numeric' THEN
                 COALESCE(substring(format_type(a.atttypid, a.atttypmod) from 'numeric\(\d+,(\d+)\)'), '0')::numeric
            ELSE NULL END::numeric(38) AS data_scale,
       CASE WHEN a.attnotnull THEN 'N' ELSE 'Y' END::varchar2(1) AS nullable,
       pg_get_expr(ad.adbin, ad.adrelid)::varchar2(4000) AS data_default,
       a.attnum::numeric(38) AS column_id_alias
  FROM pg_class c
  JOIN pg_namespace n ON n.oid = c.relnamespace
  JOIN pg_attribute a ON a.attrelid = c.oid AND a.attnum > 0 AND NOT a.attisdropped
  JOIN pg_type t ON t.oid = a.atttypid
  LEFT JOIN pg_attrdef ad ON ad.adrelid = c.oid AND ad.adnum = a.attnum
 WHERE n.nspname = current_schema() AND c.relkind IN ('r', 'v');

-- ---------------------------------------------------------------- 约束
CREATE OR REPLACE VIEW user_constraints AS
SELECT upper(co.conname)::varchar2(64) AS constraint_name,
       CASE co.contype WHEN 'p' THEN 'P' WHEN 'u' THEN 'U' WHEN 'f' THEN 'R' WHEN 'c' THEN 'C' ELSE 'C' END::varchar2(1) AS constraint_type,
       upper(c.relname)::varchar2(64)  AS table_name,
       pg_get_constraintdef(co.oid)::varchar2(4000) AS search_condition,
       CASE WHEN co.contype = 'f' THEN
            (SELECT upper(co2.conname) FROM pg_constraint co2
              WHERE co2.conrelid = co.confrelid AND co2.contype IN ('p', 'u') LIMIT 1)
       END::varchar2(64) AS r_constraint_name,
       CASE co.confdeltype WHEN 'c' THEN 'CASCADE' WHEN 'n' THEN 'SET NULL' ELSE 'NO ACTION' END::varchar2(9) AS delete_rule,
       'ENABLED'::varchar2(7) AS status,
       (SELECT upper(ci.relname) FROM pg_index i JOIN pg_class ci ON ci.oid = i.indexrelid
         WHERE i.indrelid = co.conrelid AND i.indisprimary AND co.contype = 'p' LIMIT 1)::varchar2(64) AS index_name,
       'GENERATED NAME'::varchar2(30) AS generated,
       'NOT DEFERRABLE'::varchar2(14) AS deferrable,
       'VALIDATED'::varchar2(9) AS validated
  FROM pg_constraint co
  JOIN pg_class c ON c.oid = co.conrelid
  JOIN pg_namespace n ON n.oid = c.relnamespace
 WHERE n.nspname = current_schema();

CREATE OR REPLACE VIEW user_cons_columns AS
SELECT upper(co.conname)::varchar2(64) AS constraint_name,
       upper(c.relname)::varchar2(64)  AS table_name,
       upper(a.attname)::varchar2(64)  AS column_name,
       k.ord::numeric(38)       AS position
  FROM pg_constraint co
  JOIN pg_class c ON c.oid = co.conrelid
  JOIN pg_namespace n ON n.oid = c.relnamespace
  JOIN LATERAL unnest(co.conkey) WITH ORDINALITY AS k(attnum, ord) ON true
  JOIN pg_attribute a ON a.attrelid = c.oid AND a.attnum = k.attnum
 WHERE n.nspname = current_schema() AND co.contype IN ('p', 'u', 'f');

-- ---------------------------------------------------------------- 索引
CREATE OR REPLACE VIEW user_indexes AS
SELECT upper(i.relname)::varchar2(64) AS index_name,
       upper(c.relname)::varchar2(64) AS table_name,
       CASE WHEN x.indisunique THEN 'UNIQUE' ELSE 'NONUNIQUE' END::varchar2(9) AS uniqueness,
       'NORMAL'::varchar2(11)  AS index_type,
       'RVSYSTEM'::varchar2(30) AS tablespace_name,
       'DISABLED'::varchar2(8) AS compression,
       x.indnatts::numeric(38) AS prefix_length
  FROM pg_index x
  JOIN pg_class i ON i.oid = x.indexrelid
  JOIN pg_class c ON c.oid = x.indrelid
  JOIN pg_namespace n ON n.oid = c.relnamespace
 WHERE n.nspname = current_schema();

CREATE OR REPLACE VIEW user_ind_columns AS
SELECT upper(i.relname)::varchar2(64) AS index_name,
       upper(c.relname)::varchar2(64) AS table_name,
       upper(a.attname)::varchar2(64) AS column_name,
       k.ord::numeric(38)      AS column_position,
       'ASC'::varchar2(4)      AS descend
  FROM pg_index x
  JOIN pg_class i ON i.oid = x.indexrelid
  JOIN pg_class c ON c.oid = x.indrelid
  JOIN pg_namespace n ON n.oid = c.relnamespace
  JOIN LATERAL unnest(x.indkey) WITH ORDINALITY AS k(attnum, ord) ON true
  JOIN pg_attribute a ON a.attrelid = c.oid AND a.attnum = k.attnum
 WHERE n.nspname = current_schema();

-- ---------------------------------------------------------------- 序列
CREATE OR REPLACE VIEW user_sequences AS
SELECT upper(sq.sequence_name)::varchar2(64) AS sequence_name,
       sq.minimum_value::numeric(38)  AS min_value,
       sq.maximum_value::numeric(38)  AS max_value,
       sq.increment::numeric(38)      AS increment_by,
       CASE WHEN sq.cycle_option = 'YES' THEN 'Y' ELSE 'N' END::varchar2(1) AS cycle_flag,
       'N'::varchar2(1)               AS order_flag,
       1::numeric(38)                 AS cache_size,
       COALESCE((pg_sequence_last_value((quote_ident(sq.sequence_schema) || '.' || quote_ident(sq.sequence_name))::regclass)).last_value::numeric,
                sq.start_value::numeric)::numeric(38) AS last_number
  FROM information_schema.sequences sq
 WHERE sq.sequence_schema = current_schema();

-- ---------------------------------------------------------------- 对象
CREATE OR REPLACE VIEW user_objects AS
SELECT upper(c.relname)::varchar2(64) AS object_name,
       CASE c.relkind WHEN 'r' THEN 'TABLE' WHEN 'v' THEN 'VIEW'
                      WHEN 'S' THEN 'SEQUENCE' WHEN 'i' THEN 'INDEX'
                      WHEN 'f' THEN 'FOREIGN TABLE' ELSE 'OTHER' END::varchar2(12) AS object_type,
       'VALID'::varchar2(7) AS status,
       -- 创建时间来自迁移时固化的 rvsys_meta.object_meta（源库 USER_OBJECTS 快照）；
       -- 缺失时退化为当前时间，保证列类型与排序行为稳定
       COALESCE(m.created, now()::timestamp(0))       AS created,
       COALESCE(m.last_ddl_time, now()::timestamp(0)) AS last_ddl_time
  FROM pg_class c
  JOIN pg_namespace n ON n.oid = c.relnamespace
  LEFT JOIN rvsys_meta.object_meta m ON upper(m.object_name) = upper(c.relname)
 WHERE n.nspname = current_schema() AND c.relkind IN ('r', 'v', 'S', 'i');

CREATE OR REPLACE VIEW user_views AS
SELECT upper(c.relname)::varchar2(64) AS view_name,
       pg_get_viewdef(c.oid)::varchar2(4000) AS text
  FROM pg_class c
  JOIN pg_namespace n ON n.oid = c.relnamespace
 WHERE n.nspname = current_schema() AND c.relkind = 'v';

CREATE OR REPLACE VIEW user_synonyms AS
SELECT NULL::varchar2(64) AS synonym_name, NULL::varchar2(64) AS table_name WHERE 1 = 0;

CREATE OR REPLACE VIEW user_triggers AS
SELECT NULL::varchar2(64) AS trigger_name, NULL::varchar2(64) AS table_name WHERE 1 = 0;
