package com.workplat.form.service;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2018/3/29  16:44
 */
public interface EformService {

    /**
     * 判断表单是否存在记录
     * @param temp_Id
     * @param guid
     * @return
     */
    boolean hasFormData(String temp_Id,String guid);

    boolean hasFormDataByTable(String tableName,String guid);

    /**
     * 通过表guid获取表名 add by cmc 2020/06/27
     * @param temp_Id
     * @return
     */
    String getTableName(String temp_Id);

    /**
     * 更新打证号
     * @param tableName
     * @param guid
     * @param dzh
     */
    boolean updateDzNo(String tableName,String guid,String dzh);

    /**
     * 更新字段内容
     * @param tableName
     * @param guid
     * @param fieldName
     * @param fieldValue
     * @return
     */
    boolean updateField(String tableName,String guid,String fieldName,String fieldValue);

    /**
     * 根据字段名获取内容
     * @param tableName
     * @param guid
     * @param fieldName
     * @return
     */
    boolean hasFieldValue(String tableName, String guid,String fieldName);

    /**
     *
     * @param tableName
     * @param guid
     * @param dzh
     */
    void updateDzNo(String tableName,String guid,String dzh,String dzh2);

    /**
     *
     * @param table
     * @param guid
     */
    boolean hasDzNo(String table,String guid);

    /**
     * 获取表单数据 add by cmc 2019/03/27
     * @param temp_Id
     * @param guid
     * @return
     */
    Map<String,Object> getFormData(String temp_Id,String guid) throws SQLException;

    /**
     * 根据表名获取数据
     * @param tableName
     * @param guid
     * @return
     * @throws SQLException
     */
    Map<String,Object> getFormDataByTableName(String tableName,String guid) throws SQLException;

    /**
     * 根据declareSN获取数据
     * @param tableName
     * @param declareSN
     * @return
     */
    List<Map<String, Object>> getFormDataByDeclareSN(String tableName, String declareSN);

    /**
     * 根据declareSN获取数据(排序)
     * @param tableName
     * @param declareSN
     * @return
     */
    List<Map<String, Object>> getFormDataByDeclareSNSort(String tableName, String declareSN);

    /**
     * 根据declareSN获取数据(排序)
     * @param tableName
     * @param declareSN
     * @return
     */
    List<Map<String, Object>> getFormDataBySqh(String tableName, String declareSN);

    /**
     * 更新一条记录
     * @param tableName
     * @param guid
     * @param jsonArray
     * @return
     */
    boolean updateRow(String tableName, String guid, JSONArray jsonArray);

    /**
     * 更新一条记录
     * @param tableName
     * @param guid
     * @param jsonArray
     * @return
     */
    boolean updateRow(String tableName, String guid, JSONArray jsonArray, String declareSN);

    /**
     * 修改昆山instance表项目名称
     * @param instanceId
     * @param
     * @return
     */
    boolean updateProjectNameKs(String instanceId, String value1, String value2);

    /**
     * 修改审批declareInfo表项目名称
     * @param declareId
     * @param
     * @return
     */
    boolean updateProjectNameSp(String declareId, String value1, String value2);

    /**
     * 新增一条空数据
     * @param tableName
     * @param guid
     * @return
     */
    boolean insertNullValue(String tableName,String guid) throws Exception;

    boolean deleteRow(String tableName,String guid) throws Exception;

    /**
     * 修改占用绿地数据
     * @param guid
     * @param jsonObject
     * @return
     */
    boolean updateGreenData(String guid, JSONObject jsonObject);

    /**
     * 更新市政类证书编号
     * @return
     */
    boolean updateLicenseSn(String declareSN,String isTableName,String projectName,String licenseSN,String xkrq);
}
