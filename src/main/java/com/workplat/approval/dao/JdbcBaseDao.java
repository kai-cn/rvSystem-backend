package com.workplat.approval.dao;

import com.workplat.approval.sync.utils.FieldsUtils;
import com.workplat.common.Page;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @ClassName JdbcBaseDao
 * @Description 适用JDBC调用
 * @Author 朱孝
 * @Date 2021/7/30 13:58
 * @Version 1.0
 */
@Slf4j
public class JdbcBaseDao {

    public final static String ORACLE_DRIVER = "oracle.jdbc.driver.OracleDriver";
    public final static String MYSQL_DRIVER = "com.mysql.jdbc.Driver";
    public final static String SQLSERVER_DRIVER = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

    public final static String DBTYPE = "oracle";
    public final static String URL = "jdbc:oracle:thin:@10.35.203.178:1521:sxqzk";
    public final static String DBNAME = "tyzfqzk";
    public final static String DBPASS = "Risesoft135!@!@";


    public static Connection getConn() throws ClassNotFoundException, SQLException {
        if (DBTYPE.equals("oracle")) {
            Class.forName(ORACLE_DRIVER);
        } else if (DBTYPE.equals("mysql")) {
            Class.forName(MYSQL_DRIVER);
        } else if (DBTYPE.equals("sqlserver")) {
            Class.forName(SQLSERVER_DRIVER);
        }
        return DriverManager.getConnection(URL, DBNAME, DBPASS);
    }

    /**
     * 获取连接
     *
     * @param dbType 数据库类型
     * @param url    链接方式
     * @param dbName 用户名
     * @param dbPass 密码
     * @return
     * @throws ClassNotFoundException
     * @throws SQLException
     */
    public static Connection getConn(String dbType, String url, String dbName, String dbPass) throws ClassNotFoundException, SQLException {
        if (dbType.equals("oracle")) {
            Class.forName(ORACLE_DRIVER);
        } else if (dbType.equals("mysql")) {
            Class.forName(MYSQL_DRIVER);
        } else if (dbType.equals("sqlserver")) {
            Class.forName(SQLSERVER_DRIVER);
        }
        return DriverManager.getConnection(url, dbName, dbPass);
    }

    /**
     * 关闭连接
     *
     * @param conn
     * @param stmt
     * @param rs
     */
    protected static void closeAll(Connection conn, Statement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                log.info(e.toString());
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                log.info(e.toString());
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                log.info(e.toString());
            }
        }
    }

    /**
     * 执行sql
     *
     * @param sql
     * @param param
     * @return
     */
    protected static int executeSQL(String sql, String[] param) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        int num = 0;
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            if (param != null) {
                for (int i = 0; i < param.length; i++) {
                    pstmt.setString(i + 1, param[i]);
                }
            }
            num = pstmt.executeUpdate();
        } catch (ClassNotFoundException e) {
            log.info(e.toString());
        } catch (SQLException e) {
            log.info(e.toString());
        } finally {
            closeAll(conn, pstmt, null);
        }
        return num;
    }

    /**
     * 插入数据
     *
     * @param tableName
     * @param object
     * @throws Exception
     */
    public void insertData(String tableName, Object object) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;

        Map<String, String> parems = FieldsUtils.getFields(object);
        String columns = parems.get("columns");
        String values = parems.get("values");

        String sql = "insert into " + tableName + " ( " + columns + " ) VALUES(" + values + ")";

        /*  处理SQL,执行SQL  */
        try {
            // 得到数据库连接
            conn = getConn();
            // 得到PreparedStatement对象
            pstmt = conn.prepareStatement(sql);
            pstmt.executeUpdate();

        } catch (ClassNotFoundException e) {
            log.info(e.toString());
        } catch (SQLException e) {
            log.info(e.toString());
        } finally {
            // 释放资源
            closeAll(conn, pstmt, null);
        }
    }

    public void insertDatas(String tableName, Object obj) throws Exception {
        insertData(tableName, obj);
    }

    /**
     * 根据表明和参数获取数据
     *
     * @param tableName
     * @param params
     * @param cls
     * @param <T>
     * @return
     */
    public <T> T getDataInfo(String tableName, Map<String, Object> params, Class<T> cls) {
        String sql = "SELECT * FROM  " + tableName + " where 1=1";
        sql = sql + FieldsUtils.caculateSqlParams(params);
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        T resultObject = null;
        try {
            // 得到数据库连接
            conn = getConn();
            // 得到PreparedStatement对象
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                Map<String, Object> resultMap = FieldsUtils.getResutSetVal(rs, cls);
                resultObject = FieldsUtils.encapsulationResult(cls, resultMap);
            }
        } catch (ClassNotFoundException e) {
            log.info(e.toString());
        } catch (SQLException e) {
            log.info(e.toString());
        } catch (Exception e) {
            log.info(e.toString());
        } finally {
            // 释放资源
            closeAll(conn, pstmt, rs);
        }

        return resultObject;
    }


    /**
     * 根据表名和参数获取分页列表
     *
     * @param page
     * @param tableName
     * @param params
     * @param cls
     * @param <T>
     * @return
     */
    public <T> List listDataInfoPage(Page page, String tableName, Map<String, Object> params, Class<T> cls) {
        List resultList = new ArrayList();
        String sql = "SELECT * FROM  " + tableName + " where 1=1";
        sql = sql + FieldsUtils.caculateSqlParams(params);

        //封装分页语句
        // mysql 与oracle 分页格式不同
        if (DBTYPE.indexOf("mysql") > -1) {
            sql += " LIMIT " + (page.getCurPage() - 1) + "," + page.getPer() + ";";
        } else {
            sql = "select * from (" + sql + " rownum <=" + (page.getCurPage() - 1) * page.getPer() + ") a1 where rn >=" + page.getCurPage() * page.getPer();
        }

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        T resultObject = null;
        try {
            // 得到数据库连接
            conn = getConn();
            // 得到PreparedStatement对象
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> resultMap = FieldsUtils.getResutSetVal(rs, cls);
                resultObject = FieldsUtils.encapsulationResult(cls, resultMap);
                resultList.add(resultObject);
            }

        } catch (ClassNotFoundException e) {
            log.info(e.toString());
        } catch (SQLException e) {
            log.info(e.toString());
        } catch (Exception e) {
            log.info(e.toString());
        } finally {
            // 释放资源
            closeAll(conn, pstmt, rs);
        }

        return resultList;
    }

    /**
     * 根据表明和参数获取总数
     *
     * @param tableName
     * @param params
     * @param <T>
     * @return
     */
    public <T> int countDataInfoPage(String tableName, Map<String, Object> params) {
        String sql = "SELECT count(*) FROM  " + tableName + " where 1=1";
        sql = sql + FieldsUtils.caculateSqlParams(params);
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int num = 0;
        try {
            // 得到数据库连接
            conn = getConn();
            // 得到PreparedStatement对象
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                num = rs.getInt(1);
            }

        } catch (ClassNotFoundException e) {
            log.info(e.toString());
        } catch (SQLException e) {
            log.info(e.toString());
        } catch (Exception e) {
            log.info(e.toString());
        } finally {
            // 释放资源
            closeAll(conn, pstmt, rs);
        }
        return num;
    }

    /**
     * 根据表名和参数获取列表(单表查询)
     *
     * @param tableName 表名
     * @param params    参数名
     * @param cls       类
     * @param <T>       返回类型
     * @return
     */
    public <T> List getDataInfoList(String tableName, Map<String, Object> params, Class<T> cls) {
        List resultList = new ArrayList();
        String sql = "SELECT * FROM  " + tableName + " where 1=1";
        sql = sql + FieldsUtils.caculateSqlParams(params);
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        T resultObject = null;
        try {
            // 得到数据库连接
            conn = getConn();
            // 得到PreparedStatement对象
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> resultMap = FieldsUtils.getResutSetVal(rs, cls);
                resultObject = FieldsUtils.encapsulationResult(cls, resultMap);
                resultList.add(resultObject);
            }

        } catch (ClassNotFoundException e) {
            log.info(e.toString());
        } catch (SQLException e) {
            log.info(e.toString());
        } catch (Exception e) {
            log.info(e.toString());
        } finally {
            // 释放资源
            closeAll(conn, pstmt, rs);
        }
        return resultList;
    }

    /**
     * 执行sql
     *
     * @param sql sql语句
     * @return
     */
    public <T> List<T> executeSQL(String sql, Class<T> cls) {
        List<T> resultList = new ArrayList();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        T resultObject = null;
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> resultMap = FieldsUtils.getResutSetVal(rs, cls);
                resultObject = FieldsUtils.encapsulationResult(cls, resultMap);
                resultList.add(resultObject);
            }
        } catch (ClassNotFoundException e) {
            log.info(e.toString());
        } catch (SQLException e) {
            log.info(e.toString());
        } catch (Exception e) {
            log.info(e.toString());
        } finally {
            // 释放
            closeAll(conn, pstmt, null);
        }
        return resultList;
    }


}
