package com.rvsystem.migration;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

/**
 * Oracle 字典元数据导出工具。
 *
 * 用途：把 RVSYSTEM schema 的全部结构信息导出为 UTF-8 TSV，供 ora2og.py 生成 openGauss DDL。
 * 相比 SQL*Plus 的 spool，JDBC 方式不会出现列宽截断、中文乱码、colsep 冲突等问题。
 *
 * 用法：
 *   java -cp ojdbc6.jar:. com.rvsystem.migration.SchemaExtractor \
 *        jdbc:oracle:thin:@//host:1521/XE RVSYSTEM password123 /out/dir
 */
public class SchemaExtractor {

    private static final String[] QUERIES = {
        // name, sql
        "tables",
        "SELECT t.table_name, NVL(t.tablespace_name,' '), NVL(t.temporary,'N'), NVL(t.partitioned,'NO'), NVL(t.compression,'DISABLED'), NVL(t.dropped,'NO') FROM user_tables t ORDER BY t.table_name",

        "columns",
        "SELECT c.table_name, c.column_id, c.column_name, c.data_type, c.data_length, " +
        "NVL(c.char_length,0), NVL(c.char_used,' '), NVL(TO_CHAR(c.data_precision),' '), NVL(TO_CHAR(c.data_scale),' '), " +
        "c.nullable, c.data_default " +
        "FROM user_tab_columns c ORDER BY c.table_name, c.column_id",

        "constraints",
        "SELECT c.constraint_name, c.constraint_type, c.table_name, c.search_condition, " +
        "NVL(c.r_constraint_name,' '), NVL(c.delete_rule,' '), c.status, NVL(c.index_name,' '), c.generated, " +
        "NVL(c.deferrable,' '), NVL(c.validated,' ') " +
        "FROM user_constraints c ORDER BY c.table_name, c.constraint_type, c.constraint_name",

        "cons_cols",
        "SELECT constraint_name, table_name, column_name, position FROM user_cons_columns ORDER BY constraint_name, position",

        "indexes",
        "SELECT i.index_name, i.table_name, i.uniqueness, i.index_type, NVL(i.tablespace_name,' '), " +
        "NVL(i.compression,'DISABLED'), NVL(TO_CHAR(i.prefix_length),' ') " +
        "FROM user_indexes i ORDER BY i.table_name, i.index_name",

        "ind_cols",
        "SELECT index_name, table_name, column_position, column_name, descend FROM user_ind_columns ORDER BY index_name, column_position",

        "sequences",
        "SELECT sequence_name, min_value, max_value, increment_by, cycle_flag, order_flag, cache_size, last_number " +
        "FROM user_sequences ORDER BY sequence_name",

        "tab_comments",
        "SELECT table_name, comments FROM user_tab_comments WHERE comments IS NOT NULL ORDER BY table_name",

        "col_comments",
        "SELECT table_name, column_name, comments FROM user_col_comments WHERE comments IS NOT NULL ORDER BY table_name, column_name",

        "objects",
        "SELECT object_name, object_type, status FROM user_objects " +
        "WHERE object_type IN ('FUNCTION','PROCEDURE','VIEW','TRIGGER','PACKAGE','PACKAGE BODY','TYPE') ORDER BY object_type, object_name",

        "lobs",
        "SELECT table_name, column_name, segment_name, NVL(chunk,0), NVL(cache,' '), NVL(logging,' ') FROM user_lobs ORDER BY table_name, column_name",

        "objects_full",
        "SELECT object_name, object_type, TO_CHAR(created,'YYYY-MM-DD HH24:MI:SS'), " +
        "TO_CHAR(last_ddl_time,'YYYY-MM-DD HH24:MI:SS') FROM user_objects " +
        "WHERE object_type IN ('TABLE','VIEW','SEQUENCE') ORDER BY object_name",

        "part_tables",
        "SELECT table_name, partitioning_type, NVL(subpartitioning_type,' ') FROM user_part_tables",

        "col_stats",
        "SELECT table_name, column_name, num_distinct, NVL(num_nulls,0) FROM user_tab_col_statistics WHERE num_distinct IS NOT NULL ORDER BY table_name"
    };

    public static void main(String[] args) throws Exception {
        if (args.length < 4) {
            System.err.println("usage: SchemaExtractor <jdbcUrl> <user> <password> <outDir>");
            System.exit(2);
        }
        String url = args[0], user = args[1], pwd = args[2];
        File outDir = new File(args[3]);
        if (!outDir.exists() && !outDir.mkdirs()) {
            throw new IOException("cannot create " + outDir);
        }
        Class.forName("oracle.jdbc.driver.OracleDriver");
        try (Connection conn = DriverManager.getConnection(url, user, pwd)) {
            conn.setAutoCommit(false);
            // 统一会话 NLS，保证中文注释与日期格式稳定
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER SESSION SET NLS_DATE_FORMAT='YYYY-MM-DD HH24:MI:SS'");
                st.execute("ALTER SESSION SET NLS_TIMESTAMP_FORMAT='YYYY-MM-DD HH24:MI:SS.FF6'");
            }
            for (int i = 0; i < QUERIES.length; i += 2) {
                String name = QUERIES[i];
                String sql = QUERIES[i + 1];
                File f = new File(outDir, name + ".tsv");
                try {
                    int rows = dump(conn, sql, f);
                    System.out.printf("[OK] %-14s %6d rows -> %s%n", name, rows, f.getName());
                } catch (SQLException e) {
                    // 11g 部分字典视图列不存在，降级跳过而不是中断整个导出
                    System.out.printf("[SKIP] %-12s %s%n", name, e.getMessage());
                    try (Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8)) {
                        w.write("");
                    }
                }
            }
        }
        System.out.println("done.");
    }

    private static int dump(Connection conn, String sql, File out) throws Exception {
        int n = 0;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql);
             Writer w = new OutputStreamWriter(new FileOutputStream(out), StandardCharsets.UTF_8)) {
            int cols = rs.getMetaData().getColumnCount();
            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.setLength(0);
                for (int c = 1; c <= cols; c++) {
                    if (c > 1) sb.append('\t');
                    String v = rs.getString(c);
                    sb.append(v == null ? "" : v.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim());
                }
                w.write(sb.toString());
                w.write('\n');
                n++;
            }
        }
        return n;
    }
}
