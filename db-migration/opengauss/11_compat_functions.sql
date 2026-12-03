-- =============================================================================
-- Oracle 兼容函数补齐（openGauss 7.0 LTS，A 兼容模式）
--
-- openGauss A 模式已经内置了绝大部分 Oracle 函数（NVL / DECODE / SYSDATE /
-- TO_DATE / TO_CHAR / ROWNUM / (+) 外连接 / CONNECT BY / LISTAGG / MINUS ...），
-- 但仍有一小批常用函数缺失。这些函数在源码中被直接调用，与其改 Java 代码，
-- 不如在目标库补齐，保持应用 SQL 零改动。
--
-- 已实测缺失（见 db-migration/docs/02-兼容性矩阵.md）：
--   NVL2 / MONTHS_BETWEEN / SYS_GUID / WM_CONCAT / FIND_IN_SET
-- =============================================================================

SET search_path TO rvsystem, public;

-- ------------------------------------------------------------------ NVL2
-- Oracle: NVL2(expr, value_if_not_null, value_if_null)
CREATE OR REPLACE FUNCTION nvl2(expr anyelement, v_notnull anyelement, v_null anyelement)
RETURNS anyelement AS $$
BEGIN
    IF expr IS NULL THEN
        RETURN v_null;
    ELSE
        RETURN v_notnull;
    END IF;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- 文本重载：应对 NVL2(col, 'Y', 'N') 这类字面量推导为 unknown 的场景
CREATE OR REPLACE FUNCTION nvl2(expr text, v_notnull text, v_null text)
RETURNS text AS $$
BEGIN
    IF expr IS NULL THEN
        RETURN v_null;
    ELSE
        RETURN v_notnull;
    END IF;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

CREATE OR REPLACE FUNCTION nvl2(expr anyelement, v_notnull text, v_null text)
RETURNS text AS $$
BEGIN
    IF expr IS NULL THEN
        RETURN v_null;
    ELSE
        RETURN v_notnull;
    END IF;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- ------------------------------------------------------- MONTHS_BETWEEN
-- Oracle 语义：(年差*12 + 月差) + 日差/31，日差按 31 天月归一化
CREATE OR REPLACE FUNCTION months_between(d1 timestamp, d2 timestamp)
RETURNS numeric AS $$
DECLARE
    y1 int; m1 int; y2 int; m2 int;
    base numeric;
    frac numeric;
BEGIN
    IF d1 IS NULL OR d2 IS NULL THEN
        RETURN NULL;
    END IF;
    y1 := EXTRACT(YEAR FROM d1);  m1 := EXTRACT(MONTH FROM d1);
    y2 := EXTRACT(YEAR FROM d2);  m2 := EXTRACT(MONTH FROM d2);
    base := (y1 - y2) * 12 + (m1 - m2);
    -- 同月同日直接返回整数月差
    IF EXTRACT(DAY FROM d1) = EXTRACT(DAY FROM d2)
       OR (EXTRACT(DAY FROM d1) = EXTRACT(DAY FROM (date_trunc('month', d1) + interval '1 month - 1 day'))
           AND EXTRACT(DAY FROM d2) = EXTRACT(DAY FROM (date_trunc('month', d2) + interval '1 month - 1 day'))) THEN
        RETURN base;
    END IF;
    frac := (EXTRACT(DAY FROM d1) - EXTRACT(DAY FROM d2)) / 31.0;
    RETURN round(base + frac, 12);
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- 说明：openGauss 的 DATE 与 TIMESTAMP(0) 是同一类型，因此不需要（也不能）
-- 再声明一个 months_between(date, date) 重载——那会覆盖掉上面的实现并造成无限递归。

-- ---------------------------------------------------------------- SYS_GUID
-- Oracle 返回 32 位大写十六进制、无分隔符的全局唯一串
CREATE OR REPLACE FUNCTION sys_guid()
RETURNS varchar2 AS $$
BEGIN
    -- openGauss 无 gen_random_uuid()，用 md5(随机数+时钟) 生成 32 位十六进制串
    RETURN upper(md5(random()::text || clock_timestamp()::text || pg_backend_pid()::text));
END;
$$ LANGUAGE plpgsql VOLATILE;

-- --------------------------------------------------------------- WM_CONCAT
-- Oracle 11g 的 WM_CONCAT 返回逗号拼接的字符串（顺序不保证）
-- 注意：openGauss 的 PL/pgSQL 不允许使用 internal 作为聚合中间态，
--       这里用 text 作为 STYPE，代价是无法支持并行聚合，对本项目数据量无影响。
CREATE OR REPLACE FUNCTION wm_concat_trans(text, anyelement)
RETURNS text AS $$
BEGIN
    IF $1 IS NULL THEN
        RETURN $2::text;
    END IF;
    RETURN $1 || ',' || $2::text;
END;
$$ LANGUAGE plpgsql;

DROP AGGREGATE IF EXISTS wm_concat(anyelement);
CREATE AGGREGATE wm_concat(anyelement) (
    SFUNC = wm_concat_trans,
    STYPE = text
);

-- --------------------------------------------------------------- FIND_IN_SET
-- openGauss A 模式内置 find_in_set(text, anyset)，但它把第二个参数当作"集合"解析，
-- 遇到 ancestors 这种逗号串会报 "invalid input value for set anyset"，
-- 且首参为数值时行为与 Oracle 自定义函数不一致。
-- 因此这里按项目自带的 Oracle 实现重建一个 (varchar2, varchar2) 版本；
-- 两个参数都是 varchar 时精确匹配优先，不会与内置版本产生歧义。
CREATE OR REPLACE FUNCTION find_in_set(arg1 varchar2, arg2 varchar2)
RETURNS numeric AS $$
BEGIN
    RETURN instr(',' || arg2 || ',', ',' || arg1 || ',');
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- 验证：
--   Oracle:    select find_in_set('101','0,100,101') from dual;  -> 7
--   openGauss: select find_in_set('101'::varchar2,'0,100,101'::varchar2); -> 7
