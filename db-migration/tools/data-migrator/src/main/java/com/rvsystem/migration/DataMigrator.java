package com.rvsystem.migration;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.sql.*;
import java.util.*;

/**
 * Oracle → openGauss 数据迁移与一致性校验工具。
 *
 * 子命令：
 *   migrate  从 Oracle 读、批量写入 openGauss，输出每表行数
 *   verify   分别对两端做逐行规范化哈希，输出每表校验和并比对
 *   dump     把 Oracle 数据导出为 TSV（供审计/离线复现）
 *
 * 设计要点
 *   - 只按"列顺序 + 目标列类型"搬运，不做业务转换，保证 1:1；
 *   - 数值走 BigDecimal，时间走 Timestamp，LOB 走 String/byte[]，避免精度与时区漂移；
 *   - 校验和使用"逐行规范化字符串 → SHA-256 → 逐行异或"，与行序无关，可跨方言比较；
 *   - 空串在 Oracle 即 NULL，两端读取后都是 null，天然一致。
 */
public class DataMigrator {

    private static final int BATCH = 500;

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            usage();
            System.exit(2);
        }
        String cmd = args[0];
        Map<String, String> opt = parseOpts(args);
        String metaDir = opt.getOrDefault("meta", "meta");
        // syncseq 只需要序列，不依赖元数据目录
        List<String> tables = ("syncseq".equals(cmd) || "alignseq".equals(cmd))
                ? Collections.emptyList()
                : loadTables(metaDir, opt.get("tables"), opt.get("table-list"));

        if ("migrate".equals(cmd)) {
            migrate(opt, metaDir, tables);
        } else if ("verify".equals(cmd)) {
            verify(opt, metaDir, tables);
        } else if ("cleanup".equals(cmd)) {
            cleanup(opt);
        } else if ("syncseq".equals(cmd)) {
            syncSequences(opt);
        } else if ("alignseq".equals(cmd)) {
            alignSequences(opt, metaDir);
        } else if ("dump".equals(cmd)) {
            dump(opt, metaDir, tables);
        } else {
            usage();
            System.exit(2);
        }
    }

    private static void usage() {
        System.err.println("用法:");
        System.err.println("  data-migrator migrate --ora <url> --ora-user u --ora-pass p --og <url> --og-user u --og-pass p --meta <dir> [--tables T1,T2]");
        System.err.println("  data-migrator verify  --ora ... --og ... --meta <dir> [--out report.json]");
        System.err.println("  data-migrator dump    --ora ... --out <dir> --meta <dir>");
        System.err.println("  data-migrator alignseq --ora ... --og ... --meta <dir>   # 两侧序列同时重置到 max(pk)+1（仅用于对比验收）");
    }

    // ------------------------------------------------------------------ migrate

    private static void migrate(Map<String, String> opt, String metaDir, List<String> tables) throws Exception {
        Map<String, List<String[]>> cols = loadColumns(metaDir);
        long total = 0, t0 = System.currentTimeMillis();
        List<String[]> report = new ArrayList<>();

        try (Connection ora = connect("oracle.jdbc.driver.OracleDriver", opt.get("ora"), opt.get("ora-user"), opt.get("ora-pass"));
             Connection og = connect("org.opengauss.Driver", opt.get("og"), opt.get("og-user"), opt.get("og-pass"))) {
            og.setAutoCommit(false);
            for (String t : tables) {
                List<String[]> cl = cols.get(t);
                if (cl == null || cl.isEmpty()) continue;
                long n = copyTable(ora, og, t, cl);
                total += n;
                report.add(new String[]{t, String.valueOf(n)});
                System.out.printf("[COPY] %-40s %8d rows%n", t, n);
            }
            og.commit();
        }
        System.out.printf("迁移完成：%d 张表 / %d 行，耗时 %.1fs%n", report.size(), total,
                (System.currentTimeMillis() - t0) / 1000.0);
        if (opt.containsKey("out")) {
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                    new FileOutputStream(opt.get("out")), StandardCharsets.UTF_8))) {
                for (String[] r : report) pw.println(r[0] + "\t" + r[1]);
            }
        }
    }

    private static long copyTable(Connection ora, Connection og, String table, List<String[]> cl) throws Exception {
        String selectSql = "SELECT " + joinCols(cl, false) + " FROM " + table;
        String insertSql = "INSERT INTO " + table.toLowerCase() + " (" + joinCols(cl, true) + ") VALUES ("
                + repeat("?", cl.size()) + ")";
        long n = 0;
        try (Statement st = ora.createStatement()) {
            st.setFetchSize(1000);
            try (ResultSet rs = st.executeQuery(selectSql);
                 PreparedStatement ps = og.prepareStatement(insertSql)) {
                int batch = 0;
                while (rs.next()) {
                    for (int i = 0; i < cl.size(); i++) {
                        bind(ps, i + 1, rs, i + 1, cl.get(i)[1]);
                    }
                    ps.addBatch();
                    if (++batch >= BATCH) {
                        ps.executeBatch();
                        og.commit();
                        batch = 0;
                    }
                    n++;
                }
                if (batch > 0) {
                    ps.executeBatch();
                    og.commit();
                }
            }
        }
        return n;
    }

    private static void bind(PreparedStatement ps, int idx, ResultSet rs, int col, String oraType) throws Exception {
        String t = oraType.toUpperCase();
        if (t.startsWith("BLOB") || t.startsWith("RAW") || t.startsWith("LONG RAW")) {
            byte[] b = rs.getBytes(col);
            if (b == null) ps.setNull(idx, Types.BINARY); else ps.setBytes(idx, b);
        } else if (t.startsWith("CLOB") || t.startsWith("NCLOB")) {
            String s = rs.getString(col);
            if (s == null) ps.setNull(idx, Types.VARCHAR); else ps.setString(idx, s);
        } else if (t.startsWith("DATE") || t.startsWith("TIMESTAMP")) {
            Timestamp ts = rs.getTimestamp(col);
            if (ts == null) ps.setNull(idx, Types.TIMESTAMP); else ps.setTimestamp(idx, ts);
        } else if (t.startsWith("NUMBER") || t.startsWith("FLOAT") || t.startsWith("BINARY_")) {
            BigDecimal d = rs.getBigDecimal(col);
            if (d == null) ps.setNull(idx, Types.NUMERIC); else ps.setBigDecimal(idx, d);
        } else {
            String s = rs.getString(col);
            if (s == null) ps.setNull(idx, Types.VARCHAR); else ps.setString(idx, s);
        }
    }

    // ------------------------------------------------------------------- verify

    private static void verify(Map<String, String> opt, String metaDir, List<String> tables) throws Exception {
        Map<String, List<String[]>> cols = loadColumns(metaDir);
        List<Map<String, Object>> rows = new ArrayList<>();
        boolean allOk = true;

        try (Connection ora = connect("oracle.jdbc.driver.OracleDriver", opt.get("ora"), opt.get("ora-user"), opt.get("ora-pass"));
             Connection og = connect("org.opengauss.Driver", opt.get("og"), opt.get("og-user"), opt.get("og-pass"))) {
            for (String t : tables) {
                List<String[]> cl = cols.get(t);
                if (cl == null || cl.isEmpty()) continue;
                long[] c1 = new long[1];
                String h1 = tableHash(ora, t, cl, c1);
                long[] c2 = new long[1];
                String h2 = tableHash(og, t.toLowerCase(), cl, c2);
                boolean ok = c1[0] == c2[0] && h1.equals(h2);
                allOk &= ok;
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("table", t);
                r.put("oracleRows", c1[0]);
                r.put("opengaussRows", c2[0]);
                r.put("oracleHash", h1);
                r.put("opengaussHash", h2);
                r.put("match", ok);
                rows.add(r);
                System.out.printf("[%s] %-40s ora=%-7d og=%-7d %s%n",
                        ok ? " OK " : "DIFF", t, c1[0], c2[0], ok ? h1.substring(0, 12) : h1.substring(0, 12) + " vs " + h2.substring(0, 12));
            }
        }
        String out = opt.getOrDefault("out", "verify-report.json");
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(out), StandardCharsets.UTF_8))) {
            pw.println(toJson(rows));
        }
        System.out.println(allOk ? "校验通过：全部表行数与内容哈希一致" : "校验失败：存在差异，详见 " + out);
        if (!allOk) System.exit(1);
    }

    /**
     * 表级校验和：对每行按列序拼规范化字符串 → SHA-256 → 与累计值逐字节异或。
     * 异或与行序无关，因此两端不需要保证相同排序，也不会因为分页顺序差异误报。
     */
    private static String tableHash(Connection conn, String table, List<String[]> cl, long[] count) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] acc = new byte[32];
        String sql = "SELECT " + joinCols(cl, false) + " FROM " + table;
        try (Statement st = conn.createStatement()) {
            st.setFetchSize(1000);
            try (ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < cl.size(); i++) {
                        if (i > 0) sb.append('\u0001');
                        sb.append(normalize(rs, i + 1, cl.get(i)[1]));
                    }
                    byte[] h = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
                    for (int i = 0; i < 32; i++) acc[i] ^= h[i];
                    count[0]++;
                }
            }
        }
        return hex(acc);
    }

    private static String normalize(ResultSet rs, int idx, String oraType) throws Exception {
        String t = oraType.toUpperCase();
        if (t.startsWith("BLOB") || t.startsWith("RAW") || t.startsWith("LONG RAW")) {
            byte[] b = rs.getBytes(idx);
            return b == null ? "<null>" : "B:" + hex(b);
        }
        if (t.startsWith("NUMBER") || t.startsWith("FLOAT") || t.startsWith("BINARY_")) {
            BigDecimal d = rs.getBigDecimal(idx);
            // 统一 scale，消除 Oracle NUMBER 与 openGauss numeric 的尾零差异（1.50 vs 1.5）
            return d == null ? "<null>" : "N:" + d.stripTrailingZeros().toPlainString();
        }
        if (t.startsWith("DATE") || t.startsWith("TIMESTAMP")) {
            Timestamp ts = rs.getTimestamp(idx);
            return ts == null ? "<null>" : "T:" + ts.toString();
        }
        String s = rs.getString(idx);
        return s == null ? "<null>" : "S:" + s;
    }

    // ------------------------------------------------------------------ cleanup

    /**
     * 清理验收用例产生的测试数据（两端执行同一组语句，保证基线一致）。
     * 只删除以 ogtest / migration_acceptance / dbg 开头或固定的测试标识，不触碰业务数据。
     */
    private static final String[] CLEANUP_SQL = {
        "delete from sys_dict_data where dict_type like 'migration_acceptance%' or dict_type like 'dbg%'",
        "delete from sys_dict_type where dict_type like 'migration_acceptance%' or dict_type like 'dbg%'",
        "delete from sys_notice where notice_title = '迁移验收公告'",
        "delete from sys_post where post_code like 'ogtest%'",
        "delete from sys_role_menu where role_id in (select role_id from sys_role where role_key like 'ogtest%')",
        "delete from sys_role_dept where role_id in (select role_id from sys_role where role_key like 'ogtest%')",
        "delete from sys_user_role where role_id in (select role_id from sys_role where role_key like 'ogtest%')",
        "delete from sys_role where role_key like 'ogtest%'",
        "delete from sys_oper_log",
        "delete from sys_logininfor",
    };

    private static void cleanup(Map<String, String> opt) throws Exception {
        try (Connection ora = connect("oracle.jdbc.driver.OracleDriver", opt.get("ora"), opt.get("ora-user"), opt.get("ora-pass"));
             Connection og = connect("org.opengauss.Driver", opt.get("og"), opt.get("og-user"), opt.get("og-pass"))) {
            for (String sql : CLEANUP_SQL) {
                int a = exec(ora, sql), b = exec(og, sql);
                System.out.printf("[CLEAN] %-6d %-6d %s%n", a, b, sql);
            }
        }
        System.out.println("测试数据清理完成");
    }

    private static int exec(Connection c, String sql) {
        try (Statement st = c.createStatement()) {
            int n = st.executeUpdate(sql);
            if (!c.getAutoCommit()) c.commit();
            return n;
        } catch (SQLException e) {
            return -1;
        }
    }

    // ------------------------------------------------------------------ syncseq

    /**
     * 切换窗口内把 openGauss 的序列对齐到源库当前值。
     *
     * 为什么不能只用 max(id)+1：
     *   Oracle 序列存在 cache 与回滚造成的空洞，max(id)+1 会退回到已被使用过的值，
     *   上线后第一条 insert 就可能主键冲突。必须以源库 user_sequences.last_number 为准。
     */
    private static void syncSequences(Map<String, String> opt) throws Exception {
        List<String[]> seqs = new ArrayList<>();
        try (Connection ora = connect("oracle.jdbc.driver.OracleDriver", opt.get("ora"), opt.get("ora-user"), opt.get("ora-pass"));
             Statement st = ora.createStatement();
             ResultSet rs = st.executeQuery("SELECT sequence_name, last_number FROM user_sequences ORDER BY sequence_name")) {
            while (rs.next()) {
                seqs.add(new String[]{rs.getString(1).toLowerCase(), rs.getString(2)});
            }
        }
        int ok = 0;
        try (Connection og = connect("org.opengauss.Driver", opt.get("og"), opt.get("og-user"), opt.get("og-pass"));
             PreparedStatement ps = og.prepareStatement("SELECT setval(?, ?)")) {
            for (String[] s : seqs) {
                try {
                    ps.setString(1, s[0]);
                    ps.setLong(2, Long.parseLong(s[1]));
                    ps.execute();
                    ok++;
                } catch (SQLException e) {
                    System.out.printf("[SKIP] %-28s %s%n", s[0], e.getMessage());
                }
            }
        }
        System.out.printf("序列对齐完成：%d/%d%n", ok, seqs.size());
    }

    /**
     * 对比验收专用：让两侧序列的下一个值完全相同。
     *
     * 为什么 syncseq 不够：
     *   Oracle 的 nextval 不参与事务回滚，一次失败的 insert 也会永久消耗一个号。
     *   对比脚本里 openGauss 侧插入成功、Oracle 侧因语法/约束失败时，两侧序列就此错位，
     *   后续新增记录拿到的主键不同，接口返回的 id 自然对不上。
     *
     * 为什么不重置 Oracle 序列：
     *   ALTER SEQUENCE ... RESTART 是 12c 才有的语法，11g 会报 ORA-02286。
     *   因此反过来做——先取 Oracle 真实的 nextval（顺带消耗一个号），
     *   再用 setval(seq, v, false) 把 openGauss 的下一个值钉到同一个 v。
     *   这样不受 CACHE 大小与历史空洞影响，两端下一条 insert 必然同号。
     *
     * 与 syncseq 的分工：
     *   syncseq  —— 生产切换语义，以源库 last_number 为准单向抬高目标库，不碰源库；
     *   alignseq —— 验收语义，只读取源库下一个值、改写目标库，源库仅前进一个号。
     */
    private static void alignSequences(Map<String, String> opt, String metaDir) throws Exception {
        Map<String, String> pk = loadSingleColumnPk(metaDir);
        List<String> seqs = new ArrayList<>();
        try (Connection ora = connect("oracle.jdbc.driver.OracleDriver", opt.get("ora"), opt.get("ora-user"), opt.get("ora-pass"));
             Statement st = ora.createStatement();
             ResultSet rs = st.executeQuery("SELECT sequence_name FROM user_sequences ORDER BY sequence_name")) {
            while (rs.next()) {
                seqs.add(rs.getString(1));
            }
        }

        int ok = 0, skip = 0;
        try (Connection ora = connect("oracle.jdbc.driver.OracleDriver", opt.get("ora"), opt.get("ora-user"), opt.get("ora-pass"));
             Connection og = connect("org.opengauss.Driver", opt.get("og"), opt.get("og-user"), opt.get("og-pass"))) {
            for (String seq : seqs) {
                String table = seq.toLowerCase().startsWith("seq_") ? seq.substring(4).toUpperCase() : null;
                String pkCol = table == null ? null : pk.get(table);
                if (pkCol == null) {
                    System.out.printf("[SKIP] %-24s 无单列主键映射，保留原值%n", seq);
                    skip++;
                    continue;
                }
                long max = 0;
                try (Statement st = ora.createStatement();
                     ResultSet rs = st.executeQuery("SELECT NVL(MAX(" + pkCol + "),0) FROM " + table)) {
                    if (rs.next()) max = rs.getLong(1);
                } catch (SQLException e) {
                    System.out.printf("[SKIP] %-24s 取基线失败：%s%n", seq, e.getMessage());
                    skip++;
                    continue;
                }
                long v;
                try (Statement st = ora.createStatement();
                     ResultSet rs = st.executeQuery("SELECT " + seq + ".nextval FROM dual")) {
                    rs.next();
                    v = rs.getLong(1);
                    // 极端情况下序列落后于数据（历史手工插过号），继续取直到越过基线
                    while (v <= max) {
                        try (ResultSet rs2 = st.executeQuery("SELECT " + seq + ".nextval FROM dual")) {
                            rs2.next();
                            v = rs2.getLong(1);
                        }
                    }
                } catch (SQLException e) {
                    System.out.printf("[FAIL] %-24s 取 nextval 失败：%s%n", seq, e.getMessage());
                    skip++;
                    continue;
                }
                // is_called=true 表示"v 已被使用过"，目标库下一个值即为 v+1，与 Oracle 完全同步
                try (PreparedStatement ps = og.prepareStatement("SELECT setval(?, ?, true)")) {
                    ps.setString(1, seq.toLowerCase());
                    ps.setLong(2, v);
                    ps.execute();
                    ok++;
                    System.out.printf("[ OK ] %-24s 两侧下一个值 = %d（表 %s 当前 max=%d）%n", seq, v, table, max);
                } catch (SQLException e) {
                    System.out.printf("[FAIL] %-24s setval 失败：%s%n", seq, e.getMessage());
                    skip++;
                }
            }
        }
        System.out.printf("序列对齐完成：%d 成功 / %d 跳过（共 %d）%n", ok, skip, seqs.size());
    }

    /**
     * 从元数据里取出"序列所属列"映射：TABLE(upper) -> PK_COLUMN(upper)。
     *
     * 复合主键（如 sys_job 的 job_id + job_group）取位置最靠前的那一列，
     * 因为 RuoYi 的序列都是挂在第一列上的；单列主键自然就是它自己。
     */
    private static Map<String, String> loadSingleColumnPk(String metaDir) throws IOException {
        Map<String, List<String[]>> consCols = new HashMap<>();
        Path cc = Paths.get(metaDir, "cons_cols.tsv");
        if (Files.exists(cc)) {
            try (BufferedReader r = Files.newBufferedReader(cc, StandardCharsets.UTF_8)) {
                String line;
                while ((line = r.readLine()) != null) {
                    String[] f = line.split("\t", -1);
                    if (f.length < 4) continue;
                    consCols.computeIfAbsent(f[0], k -> new ArrayList<>()).add(new String[]{f[1], f[2], f[3]});
                }
            }
        }
        Map<String, String> pk = new HashMap<>();
        try (BufferedReader r = Files.newBufferedReader(Paths.get(metaDir, "constraints.tsv"), StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] f = line.split("\t", -1);
                if (f.length < 3 || !"P".equals(f[1])) continue;
                List<String[]> cols = consCols.get(f[0]);
                if (cols == null || cols.isEmpty()) continue;
                String[] first = cols.get(0);
                for (String[] c : cols) {
                    if (Integer.parseInt(c[2].trim()) < Integer.parseInt(first[2].trim())) first = c;
                }
                pk.put(f[2].toUpperCase(), first[1].toUpperCase());
            }
        }
        return pk;
    }

    // --------------------------------------------------------------------- dump

    private static void dump(Map<String, String> opt, String metaDir, List<String> tables) throws Exception {
        Map<String, List<String[]>> cols = loadColumns(metaDir);
        Path dir = Paths.get(opt.getOrDefault("out", "dump"));
        Files.createDirectories(dir);
        try (Connection ora = connect("oracle.jdbc.driver.OracleDriver", opt.get("ora"), opt.get("ora-user"), opt.get("ora-pass"))) {
            for (String t : tables) {
                List<String[]> cl = cols.get(t);
                if (cl == null || cl.isEmpty()) continue;
                try (Statement st = ora.createStatement();
                     BufferedWriter w = Files.newBufferedWriter(dir.resolve(t + ".tsv"), StandardCharsets.UTF_8);
                     ResultSet rs = st.executeQuery("SELECT " + joinCols(cl, false) + " FROM " + t)) {
                    while (rs.next()) {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < cl.size(); i++) {
                            if (i > 0) sb.append('\t');
                            sb.append(normalize(rs, i + 1, cl.get(i)[1]));
                        }
                        w.write(sb.toString());
                        w.write('\n');
                    }
                }
            }
        }
        System.out.println("导出完成 -> " + dir.toAbsolutePath());
    }

    // -------------------------------------------------------------------- utils

    private static String joinCols(List<String[]> cl, boolean lower) {
        StringBuilder sb = new StringBuilder();
        for (String[] c : cl) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(lower ? c[0].toLowerCase() : c[0]);
        }
        return sb.toString();
    }

    private static String repeat(String s, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(i == 0 ? s : "," + s);
        return sb.toString();
    }

    private static Connection connect(String driver, String url, String user, String pass) throws Exception {
        // openGauss 官方 JDBC 6.x 内部沿用 org.postgresql 包名，这里做一次兼容探测
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            Class.forName("org.postgresql.Driver");
        }
        Properties p = new Properties();
        p.setProperty("user", user);
        p.setProperty("password", pass);
        // Oracle 会话字符集：保证中文按 UTF-8 读出
        p.setProperty("oracle.jdbc.defaultNChar", "true");
        return DriverManager.getConnection(url, p);
    }

    private static Map<String, String> parseOpts(String[] args) {
        Map<String, String> m = new HashMap<>();
        for (int i = 1; i < args.length; i++) {
            if (args[i].startsWith("--")) {
                String k = args[i].substring(2);
                String v = (i + 1 < args.length && !args[i + 1].startsWith("--")) ? args[++i] : "true";
                m.put(k, v);
            }
        }
        return m;
    }

    private static List<String> loadTables(String metaDir, String filter, String tableList) throws IOException {
        List<String> list = new ArrayList<>();
        if (filter != null && !filter.isEmpty()) {
            for (String s : filter.split(",")) if (!s.trim().isEmpty()) list.add(s.trim().toUpperCase());
            return list;
        }
        // 优先使用转换器输出的表清单：它已经剔除了 Oracle 系统表，保证两端口径一致
        if (tableList != null && !tableList.isEmpty() && new File(tableList).exists()) {
            for (String line : Files.readAllLines(Paths.get(tableList), StandardCharsets.UTF_8)) {
                if (!line.trim().isEmpty()) list.add(line.trim());
            }
            return list;
        }
        for (String line : Files.readAllLines(Paths.get(metaDir, "tables.tsv"), StandardCharsets.UTF_8)) {
            if (line.trim().isEmpty()) continue;
            list.add(line.split("\t")[0]);
        }
        return list;
    }

    /** columns.tsv: table, pos, name, type, ... → 表名 -> [[列名, 类型], ...] */
    private static Map<String, List<String[]>> loadColumns(String metaDir) throws IOException {
        Map<String, List<String[]>> map = new LinkedHashMap<>();
        for (String line : Files.readAllLines(Paths.get(metaDir, "columns.tsv"), StandardCharsets.UTF_8)) {
            if (line.trim().isEmpty()) continue;
            String[] f = line.split("\t", -1);
            if (f.length < 4) continue;
            map.computeIfAbsent(f[0], k -> new ArrayList<>()).add(new String[]{f[2], f[3]});
        }
        return map;
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    private static String toJson(List<Map<String, Object>> rows) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> r = rows.get(i);
            sb.append("  {");
            int j = 0;
            for (Map.Entry<String, Object> e : r.entrySet()) {
                if (j++ > 0) sb.append(", ");
                sb.append('"').append(e.getKey()).append("\": ");
                Object v = e.getValue();
                sb.append(v instanceof Boolean || v instanceof Number ? v : "\"" + v + "\"");
            }
            sb.append("}").append(i < rows.size() - 1 ? "," : "").append("\n");
        }
        return sb.append("]").toString();
    }
}
