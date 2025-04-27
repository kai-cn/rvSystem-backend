package com.workplat.form.dao;

import com.workplat.approval.sync.utils.FieldsUtils;
import com.workplat.cache.CacheProperties;
import com.workplat.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * jdbc数据驱动
 * @author 张辉     E-mail:zhanghui@workplat.com
 * @package net.risesoft.util
 * @className JdbcDaoSupport
 * @date 2017年1月16日 下午1:21:04
 * @version v1.0
 * @description:
 */
public class JdbcDaoSupport {
	protected static final Logger logger = LoggerFactory.getLogger(JdbcDaoSupport.class);

	private static String driver = "";
	private static String url = "";
	private static String dbName = "";
	private static String dbPass = "";
	/**
	 * 数据库连接
 	 */
	protected static Connection conn = null;
	/**
	 * 创建PreparedStatement对象
	 */
	protected static PreparedStatement pstmt = null;
	/**
	 * 创建结果集对象
 	 */
	protected static ResultSet rs = null;

	public void init(){
		driver = CacheProperties.propertiesMap.get("EFORM.DATABASE.DRIVER");
		url = CacheProperties.propertiesMap.get("EFORM.DATABASE.URL");
		dbName = CacheProperties.propertiesMap.get("EFORM.DATABASE.DBNAME");
		dbPass = CacheProperties.propertiesMap.get("EFORM.DATABASE.DBPASS");
	}
	
	/**
	 * 得到数据库连接
	 * 
	 * @throws ClassNotFoundException
	 * @throws SQLException
	 * @return 数据库连接
	 */
	public static Connection getConn() throws ClassNotFoundException,
			SQLException {
		// 注册驱动
		Class.forName(driver);
		// 获得数据库连接并返回
		return DriverManager.getConnection(url, dbName, dbPass);
	}

	/**
	 * 释放资源
	 * 
	 * @param conn
	 *            数据库连接
	 * @param stmt
	 *            PreparedStatement对象
	 * @param rs
	 *            结果集
	 */
	public static void closeAll(Connection conn, Statement stmt, ResultSet rs) {
		/* 如果rs不空，关闭rs */
		if (rs != null) {
			try {
				rs.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		/* 如果pstmt不空，关闭pstmt */
		if (stmt != null) {
			try {
				stmt.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		/* 如果conn不空，关闭conn */
		if (conn != null) {
			try {
				conn.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public int executeSQL(String sql, String[] param) {
		init();
		Connection conn = null;
		PreparedStatement pstmt = null;
		int num = 0;
		/* 处理SQL,执行SQL */
		try {
			// 得到数据库连接
			conn = getConn();
			// 得到PreparedStatement对象
			pstmt = conn.prepareStatement(sql);
			if (param != null) {
				for (int i = 0; i < param.length; i++) {
					// 为预编译sql设置参数
					pstmt.setString(i + 1, param[i]);
				}
			}
			// 执行SQL语句
			logger.debug("sql:{}"+sql);
			num = pstmt.executeUpdate();
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			closeAll(conn, pstmt, null);
		}
		return num;
	}


	/**
	 * 插入数据
	 * @param tableName
	 * @param obj
	 * @throws Exception
	 */
	public void insertDatas(String tableName,Object obj) throws Exception {
		init();
		insertData(tableName,obj);
	}

	/**
	 * 插入数据
	 * @param tableName
	 * @param object
	 * @throws Exception
	 */
	public void insertData(String tableName, Object object) throws Exception {
		init();
		logger.debug("{}",tableName);
		Connection conn = null;
		PreparedStatement pstmt = null;

		Map<String,String> parems = FieldsUtils.getFields(object);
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
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			closeAll(conn, pstmt, null);
		}

	}

	/**
	 * 获取单条数据
	 * @param tableName
	 * @param params
	 * @param cls
	 * @param <T>
	 * @return
	 */
	public <T> T getDataInfo(String tableName, Map<String,Object> params, Class<T> cls){
		init();
		String sql = "SELECT * FROM  "+tableName +" where 1=1";
		List paramList = FieldsUtils.caculateSqlParamList(params);
		String sql_ = paramList.get(paramList.size()-1)+"";
		sql = sql+sql_;
		paramList.remove(paramList.size()-1);
		T resultObject  = null;
		try {
			conn = getConn();
			pstmt = conn.prepareStatement(sql);
			for (int i = 0; i < paramList.size(); i++) {
				pstmt.setString(i+1,paramList.get(i)+"");
			}
			logger.debug("sql:{}",sql);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				Map<String,Object> resultMap = FieldsUtils.getResutSetVal(rs,cls);
				resultObject = FieldsUtils.encapsulationResult(cls,resultMap);
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			closeAll(conn, pstmt, rs);
		}
		return resultObject;
	}

	/**
	 * 查询分页list
	 * @param page
	 * @param tableName
	 * @param params
	 * @param cls
	 * @param <T>
	 * @return
	 */
	public <T> List listDataInfoPage(Page page, String tableName, Map<String,Object> params, Class<T> cls){
		init();
		List resultList = new ArrayList();
		String sql = "SELECT * FROM  "+tableName +" where 1=1";
		sql = sql + FieldsUtils.caculateSqlParams(params);

		//封装分页语句
		// mysql 与oracle 分页格式不同
		if (driver.indexOf("mysql")>-1){
			sql += " LIMIT "+(page.getCurPage()-1)+","+page.getPer()+";";
		}else{
			sql  = "select * from ("+sql+" rownum <="+(page.getCurPage()-1) * page.getPer()+") a1 where rn >="+page.getCurPage() * page.getPer();
		}

		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		T resultObject  = null;
		try {
			conn = getConn();
			pstmt = conn.prepareStatement(sql);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Map<String,Object> resultMap = FieldsUtils.getResutSetVal(rs,cls);
				resultObject = FieldsUtils.encapsulationResult(cls,resultMap);
				resultList.add(resultObject);
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			closeAll(conn, pstmt, rs);
		}

		return resultList;
	}

	/**
	 * 查询分页总数
	 * @param tableName
	 * @param params
	 * @param <T>
	 * @return
	 */
	public <T> int countDataInfoPage(String tableName,Map<String,Object> params){
		init();
		String sql = "SELECT count(*) FROM  "+tableName +" where 1=1";
		sql = sql + FieldsUtils.caculateSqlParams(params);
		logger.info("sql:{}",sql);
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

		}  catch (Exception e) {
			e.printStackTrace();
			logger.error("{}",e.getMessage());
		} finally {
			// 释放资源
			closeAll(conn, pstmt, rs);
		}
		return num;
	}
	
}
