package com.workplat.form.dao;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Repository;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2018/3/29  16:45
 */
@Repository
public class EformDao extends JdbcDaoSupport {


    /**
     * 根据表别名获取表名
     *
     * @param alias
     * @return
     */
    public String getTableNameByAlias(String alias) {
        init();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String tableName = "";

        String tableDefineSQL = "select DBTABLENAME from usertabledefine_sys t where t.alias=?";

        try {
            conn = getConn();
            pstmt = conn.prepareStatement(tableDefineSQL);
            pstmt.setString(1, alias);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                tableName = rs.getString("DBTABLENAME");
            }
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, rs);
        }

        return tableName;
    }

    /**
     * 获取表单数据
     *
     * @param tableName
     * @param guid
     * @return
     */
    public boolean hasFormData(String tableName, String guid) {
        init();
        boolean result = false;

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "select * from " + tableName + " t where t.guid = ?";

        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, guid);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                result = true;
            }
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, rs);
        }

        return result;
    }


    /**
     * 获取表单数据
     *
     * @param tableName
     * @param guid
     * @return
     */
    public Map<String, Object> getFormData(String tableName, String guid) {
        init();
        boolean result = false;

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "select * from " + tableName + " t where t.guid = ?";
        Map<String, Object> dataMap = new HashMap<String, Object>();
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, guid);
            rs = pstmt.executeQuery();

            ResultSetMetaData rsmd = rs.getMetaData();
            int count = rsmd.getColumnCount();
            while (rs.next()){
                for (int i = 1; i <= count; i++) {
                    String key = rsmd.getColumnLabel(i);
                    Object value = rs.getObject(i) == null ? "":rs.getObject(i);
                    dataMap.put(key.toLowerCase(), value);
                }
            }
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, rs);
        }

        return dataMap;
    }

    /**
     * 根据declareSN获取数据
     * @param tableName
     * @param declareSN
     * @return
     */
    public List<Map<String, Object>> getFormDataByDeclareSN(String tableName, String declareSN) {
        init();
        boolean result = false;

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "select * from " + tableName + " t where t.declareSN = ?";
        List<Map<String, Object>> dataMapList = new ArrayList<>();
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, declareSN);
            rs = pstmt.executeQuery();

            ResultSetMetaData rsmd = rs.getMetaData();
            int count = rsmd.getColumnCount();
            while (rs.next()){
                Map<String, Object> dataMap = new HashMap<>();
                for (int i = 1; i <= count; i++) {
                    String key = rsmd.getColumnLabel(i);
                    Object value = rs.getObject(i) == null ? "":rs.getObject(i);
                    dataMap.put(key.toLowerCase(), value);
                }
                dataMapList.add(dataMap);
            }
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, rs);
        }

        return dataMapList;
    }

    /**
     * 根据declareSN获取数据
     * @param tableName
     * @param declareSN
     * @return
     */
    public List<Map<String, Object>> getFormDataBySqh(String tableName, String declareSN) {
        init();
        boolean result = false;

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "select * from " + tableName + " t where t.SQH = ?";
        List<Map<String, Object>> dataMapList = new ArrayList<>();
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, declareSN);
            rs = pstmt.executeQuery();

            ResultSetMetaData rsmd = rs.getMetaData();
            int count = rsmd.getColumnCount();
            while (rs.next()){
                Map<String, Object> dataMap = new HashMap<>();
                for (int i = 1; i <= count; i++) {
                    String key = rsmd.getColumnLabel(i);
                    Object value = rs.getObject(i) == null ? "":rs.getObject(i);
                    dataMap.put(key.toLowerCase(), value);
                }
                dataMapList.add(dataMap);
            }
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, rs);
        }

        return dataMapList;
    }

    /**
     * 根据declareSN获取数据(排序)
     * @param tableName
     * @param declareSN
     * @return
     */
    public List<Map<String, Object>> getFormDataByDeclareSNSort(String tableName, String declareSN) {
        init();
        boolean result = false;

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "select * from " + tableName + " t where t.declareSN = ?" + "order by to_number(t.pxh) asc";
        List<Map<String, Object>> dataMapList = new ArrayList<>();
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, declareSN);
            rs = pstmt.executeQuery();

            ResultSetMetaData rsmd = rs.getMetaData();
            int count = rsmd.getColumnCount();
            while (rs.next()){
                Map<String, Object> dataMap = new HashMap<>();
                for (int i = 1; i <= count; i++) {
                    String key = rsmd.getColumnLabel(i);
                    Object value = rs.getObject(i) == null ? "":rs.getObject(i);
                    dataMap.put(key.toLowerCase(), value);
                }
                dataMapList.add(dataMap);
            }
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, rs);
        }

        return dataMapList;
    }

    /**
     * 更新打证号
     *
     * @param tableName
     * @param guid
     * @param dzh
     */
    public boolean updateDzNo(String tableName, String guid, String dzh) {
        boolean isTrue = false;
        String sql = "update " + tableName + " x set x.dzh = '" + dzh + "' where x.guid = '" + guid + "'";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.execute();
            isTrue = true;
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }
        return isTrue;
    }

    /**
     * 根据字段名修改内容
     * @param tableName
     * @param guid
     * @param fieldName
     * @param fieldValue
     * @return
     */
    public boolean updateField(String tableName,String guid,String fieldName,String fieldValue){
        boolean isTrue = false;
        String sql = "update " + tableName + " x set x." + fieldName + " = '" + fieldValue + "' where x.guid = '" + guid + "'";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.execute();
            isTrue = true;
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }
        return isTrue;
    }

    /**
     * 根据表名修改内容
     * @param tableName 表名称
     * @param formGuid 表单Id
     * @param value1 值1
     * @param value2 值2
     * @return
     */
    public boolean updateByTableName(String tableName,String formGuid,String value1,String value2){
        boolean isTrue = false;
        String sql = "update " + tableName + " x set x.xkrq ='"  + value1.trim() + "' ,x.xkzh='"  + "建字第320583"+value2.trim()+"号"+  "' where x.guid = '" + formGuid + "'";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.execute();
            isTrue = true;
        } catch (Exception e) {
            logger.error("根据表名修改内容失败{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }
        return isTrue;
    }

    /**
     * 根据guid和表名修改数据
     * @param tableName
     * @param guid
     * @param jsonArray
     * @return
     */
    public boolean updateRow(String tableName, String guid, JSONArray jsonArray){
        boolean isTrue = false;
        StringBuilder editString = new StringBuilder();
        for (int i = 0; i < jsonArray.size(); i++){
            editString.append("x.").append(jsonArray.getJSONObject(i).get("name").toString()).append("='").append(jsonArray.getJSONObject(i).get("value").toString()).append("'");
            if (i < (jsonArray.size() - 1)){
                editString.append(",");
            }
        }
        String sql = "update " + tableName + " x set " + editString.toString()+ " where x.guid = '" + guid + "'";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.execute();
            isTrue = true;
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }
        return isTrue;
    }

    /**
     * 根据guid和表名修改数据
     * @param tableName
     * @param guid
     * @param jsonArray
     * @return
     */
    public boolean updateRow1(String tableName, String guid, JSONArray jsonArray, String declareSN){
        boolean isTrue = false;
        StringBuilder editString = new StringBuilder();
        for (int i = 0; i < jsonArray.size(); i++){
            editString.append("x.").append(jsonArray.getJSONObject(i).get("name").toString()).append("='").append(jsonArray.getJSONObject(i).get("value").toString()).append("'");
            if (i < (jsonArray.size() - 1)){
                editString.append(",");
            }
            if ("jsgcmc".equals(jsonArray.getJSONObject(i).get("name").toString())){
                //更新申报信息的工程名称字段
//                    updateProjectNameKs(declareSN,jsonArray.getJSONObject(i).get("value").toString());
//                    updateProjectNameSp(declareSN,jsonArray.getJSONObject(i).get("value").toString());
            }
        }
        String sql = "update " + tableName + " x set " + editString.toString()+ " where x.guid = '" + guid + "'";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.execute();
            isTrue = true;
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }
        return isTrue;
    }

    public boolean hasFieldValue(String tableName, String guid,String fieldName) {

        String sql = "select x."+fieldName+" from " + tableName + " x where x.guid = '" + guid + "'";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String dzh = "";
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                dzh = rs.getString("dzh");
            }
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }

        if (StringUtils.isNotBlank(dzh)) {
            return true;
        }

        return false;
    }

    /**
     * 更新打证号
     *
     * @param tableName
     * @param guid
     * @param dzh
     */
    public void updateDzNo(String tableName, String guid, String dzh, String dzh2) {

        String sql = "update " + tableName + " x set x.dzh = '" + dzh + "' ,x.dzh2 = '" + dzh2 + "'where x.guid = '" + guid + "'";

        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.execute();
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }

    }

    public boolean hasDzNo(String tableName, String guid) {

        String sql = "select x.dzh from " + tableName + " x where x.guid = '" + guid + "'";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String dzh = "";
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                dzh = rs.getString("dzh");
            }
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }

        if (StringUtils.isNotBlank(dzh)) {
            return true;
        }

        return false;
    }

    public boolean importTableValue(String tableName,String entityName, List<Object> rowList,String declareSN) throws Exception{
        // 根据实体名获取所有字段
        Class<?> model = Class.forName(entityName);
        Object object = new Object();
        Field[] fields = model.getDeclaredFields();
        // 拼接sql
        StringBuilder sql = new StringBuilder();
        sql.append("insert into "+ tableName +"(");
        for(Field field : fields){
            sql.append(field.getName()+",");
        }
//        sql.replace(sql.length() - 1,sql.length(),") values(");
        sql.append("PXH) values(");
        for(int i = 0; i < fields.length; i++){
            sql.append("?,");
        }
//        sql.replace(sql.length() - 1,sql.length(),")");
        sql.append("?)");

        Connection conn = null;
        // 删除之前的所有相关绑定的值
        StringBuilder deleteSql = new StringBuilder();
        deleteSql.append("delete from " + tableName + " where declareSN=?");
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(deleteSql.toString());
            pstmt.setString(1,declareSN);
            pstmt.executeUpdate();
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }
        // 新增所有证照相关的内容
        for(int j =0; j< rowList.size(); j++){
            PreparedStatement pstmt = null;
            ResultSet rs = null;
            try {
                conn = getConn();
                pstmt = conn.prepareStatement(sql.toString());
                for(int i = 0; i < fields.length + 1; i++){
                    if (i == fields.length){
                        pstmt.setString(i + 1 , (j + 1)+"");
                    }else{
                        Method m = model.getDeclaredMethod("get" + fields[i].getName().substring(0, 1).toUpperCase()
                                + fields[i].getName().substring(1));
                        if ("DSCS".equals(fields[i].getName()) || "DXCS".equals(fields[i].getName())){
                            if (StringUtils.isNotBlank(m.invoke(rowList.get(j)).toString())){
                                pstmt.setString(i + 1, Double.valueOf(m.invoke(rowList.get(j)).toString()).intValue()+"");
                            }else {
                                pstmt.setString(i + 1, m.invoke(rowList.get(j)).toString());
                            }
                            continue;
                        }
                        pstmt.setString(i + 1, m.invoke(rowList.get(j)).toString());
                    }
                }
                pstmt.executeUpdate();
            } catch (Exception e) {
                logger.error("{}", e.getMessage());
                e.printStackTrace();
            } finally {
                closeAll(conn, pstmt, null);
            }

        }

        return true;
    }

    public boolean insertNullValue(String tableName,String guid) throws Exception{
        // 拼接sql
        StringBuilder sql = new StringBuilder();
        sql.append("insert into "+ tableName +"(guid) values('"+ guid +"')");
        Connection conn = null;
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql.toString());
            pstmt.executeUpdate();
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }

        return true;
    }


    /**
     * 修改昆山instance表项目名称
     * @param instanceId
     * @param
     * @return
     * @throws Exception
     */
    public boolean updateProjectNameKs(String instanceId, String value1, String value2){
        // 拼接sql
        String sql = "update p_project_approval_instance" + " x set x.projectName = '" + value1 + "' ,x.projectAddress ='"+ value2 + "' where x.id = '" + instanceId + "'";
        Connection conn = null;
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.executeUpdate();
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }
        return true;
    }

    /**
     * 修改审批declareInfo表项目名称
     * @param declareId
     * @param
     * @return
     * @throws Exception
     */
    public boolean updateProjectNameSp(String declareId, String value1, String value2){
        // 拼接sql
        String sql = "update spm_declareinfo" + " x set x.engineeName = '" + value1 + "' ,x.projectAddress ='"+ value2 + "' where x.id = '" + declareId + "'";
        Connection conn = null;
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.executeUpdate();
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }
        return true;
    }

    /**
     * 修改业务表单数据
     * @param declareSN
     * @param tableName
     * @return
     * @throws Exception
     */
    public boolean updateBusinessForm(String declareSN, String tableName, Map<String,Object> map){
        String sql = "";
        // 拼接sql
        if ("kssp_gyllk".equals(tableName)){
             sql = "update kssp_jsgcghxkgyspb"
                    + " x set x.JZMJ = '" + map.get("jzmj") + "'"
                    + " ,  x.JRMJ = '" + map.get("jrmj") + "'"
                    + " ,  x.FSCXJZYDMJ = '" + map.get("fscydmj") + "'"
                    + " ,  x.FSCXJZMJ = '" + map.get("fscjzmj") + "'"
                    + " ,  x.CFJZMJ = '" + map.get("cfmj") + "'"
                    + " ,  x.XZJZMJ = '" + map.get("xzjzmj") + "'"
                    +  " where x.SQH = '" + declareSN + "'";
        }else if ("kssp_fgylk".equals(tableName)){
            sql = "update kssp_jsgcghxkfgyspb"
                    + " x set x.JZMJ = '" + map.get("jzmj") + "'"
                    + " ,  x.JRMJ = '" + map.get("jrmj") + "'"
                    + " ,  x.SQYFMJ = '" + map.get("sqmj") + "'"
                    + " ,  x.WYYFMJ = '" + map.get("wymj") + "'"
                    + " ,  x.YLFWYFJZMJ = '" + map.get("ylfw") + "'"
                    +  " where x.SQH = '"+ declareSN +"'";
        }
        Connection conn = null;
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.executeUpdate();
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }
        return true;
    }

    //根据表名称和表id删除一条数据
    public boolean deleteRow(String tableName,String guid) throws Exception{
        // 拼接sql
        String sql = "delete from "  + tableName +  " x where x.guid ='"+guid+ "'";
        Connection conn = null;
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.executeUpdate();
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
        } finally {
            closeAll(conn, pstmt, null);
        }

        return true;
    }

    public boolean updateGreenData(String guid, JSONObject map){
        String sql = "";
        String type = map.getString("businessType");
        if ("0".equals(type)){
            sql = "update kssp_ldkwzy"
                    + " set kwzyyy = '" + map.get("kwzyyy") + "'"
                    + " ,   kwdd = '" + map.get("kwdd") + "'"
                    + " ,   sqdw = '" + map.get("sqdw") + "'"
                    + " ,   sggq = '" + map.get("sggq") + "'"
                    + " ,   xcfzr = '" + map.get("xcfzr") + "'"
                    + " ,   zzymj = '" + map.get("zzymj") + "'"
                    + " ,   yhdw = '" + map.get("yhdw") + "'"
                    + " ,   yhxcfzr = '" + map.get("yhxcfzr") + "'"
                    + " ,   lszymj = '" + map.get("lszymj") + "'"
                    + " ,   yjzymj = '" + map.get("yjzymj") + "'"
                    +  " where GUID = '"+ guid +"'";
        }
        if ("1".equals(type)){
            sql = "update kssp_wjdlxkz"
                    + " set kwmj = '" + map.get("kwmj") + "'"
                    + " ,   dlxz = '" + map.get("dlxz") + "'"
                    +  " where GUID = '"+ guid +"'";
        }
        Connection conn = null;
        try {
            conn = getConn();
            pstmt = conn.prepareStatement(sql);
            pstmt.executeUpdate();
        } catch (Exception e) {
            logger.error("{}", e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeAll(conn, pstmt, null);
        }
        return true;
    }

    public boolean updateLicenseSn(String declareSN, String isTableName,String jsgcmc,String licenseSN,String xkrq){
        String sql = "";
        if ("kssp_szlk".equals(isTableName)){
            sql = "update kssp_szlk set xkzh = '" + licenseSN + "',"
                    +"  xkrq = '" + xkrq + "'"
                    + " where declaresn = '" + declareSN + "'"
                    + " and jsgcmc = '" + jsgcmc + "'";

        }
        if ("kssp_gyllk".equals(isTableName)){
            sql = "update kssp_gyllk set xkzh = '" + licenseSN + "',"
                    +"  xkrq = '" + xkrq + "'"
                    + " where declaresn = '" + declareSN + "'"
                    + " and jsgcmc = '" + jsgcmc + "'";

        }
        if ("kssp_fgylk".equals(isTableName)){
            sql = "update kssp_fgylk set xkzh = '" + licenseSN + "',"
                    +"  xkrq = '" + xkrq + "'"
                    + " where declaresn = '" + declareSN + "'"
                    + " and jsgcmc = '" + jsgcmc + "'";

        }
        Connection con = null;
        try{
            init();
            con = getConn();
            pstmt = con.prepareStatement(sql);
            pstmt.executeUpdate();
        } catch (Exception e) {
            logger.error("{}",e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            closeAll(con,pstmt,null);
        }
        return  true;
    }
}
