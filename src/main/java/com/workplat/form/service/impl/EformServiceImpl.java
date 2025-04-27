package com.workplat.form.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.workplat.approval.exception.BusinessException;
import com.workplat.form.dao.EformDao;
import com.workplat.form.service.EformService;
import net.business.engine.DataEngine;
import net.business.engine.Template;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2018/3/29  16:46
 */
@Service
@Transactional
public class EformServiceImpl implements EformService {

    @Resource
    private EformDao eformDao;

    @Override
    public boolean hasFormData(String temp_Id, String guid) {

        DataEngine de = DataEngine.getInstance();
        Template template = de.getTemplate(Integer.parseInt(temp_Id));

        //字段别名
        String fieldAlias = "";
        if (template.getFieldByName("guid") != null) {
            // 获取模板的guid字段别名
            fieldAlias = template.getFieldByName("guid").getFieldAlias();
        }else{
            throw new BusinessException("表单中未绑定字段名guid的属性");
        }
        // 模板绑定的表的别名
        fieldAlias = fieldAlias.replace(".", ":");
        String tableAlias = fieldAlias.split(":")[0];

        //获取表别名
        String tableName = eformDao.getTableNameByAlias(tableAlias);

        boolean result = eformDao.hasFormData(tableName,guid);

        return result;
    }

    @Override
    public boolean hasFormDataByTable(String tableName,String guid){
        boolean result = eformDao.hasFormData(tableName,guid);
        return result;
    }

    @Override
    public String getTableName(String temp_Id) {
        DataEngine de = DataEngine.getInstance();
        Template template = de.getTemplate(Integer.parseInt(temp_Id));

        //字段别名
        String fieldAlias = "";
        if (template.getFieldByName("guid") != null) {
            // 获取模板的guid字段别名
            fieldAlias = template.getFieldByName("guid").getFieldAlias();
        }else{
            throw new BusinessException("表单中未绑定字段名guid的属性");
        }
        // 模板绑定的表的别名
        fieldAlias = fieldAlias.replace(".", ":");
        String tableAlias = fieldAlias.split(":")[0];

        //获取表别名
        String tableName = eformDao.getTableNameByAlias(tableAlias);
        return tableName;
    }

    public boolean hasFieldValue(String tableName, String guid,String fieldName) {
        return eformDao.hasFieldValue(tableName,guid,fieldName);
    }

    @Override
    public boolean updateDzNo(String tableName, String guid, String dzh) {
        return eformDao.updateDzNo(tableName,guid,dzh);
    }

    @Override
    public boolean updateField(String tableName,String guid,String fieldName,String fieldValue){
        return eformDao.updateField(tableName,guid,fieldName,fieldValue);
    }

    @Override
    public void updateDzNo(String tableName, String guid, String dzh, String dzh2) {
        eformDao.updateDzNo(tableName,guid,dzh,dzh2);
    }

    @Override
    public boolean hasDzNo(String tableName, String guid) {
        return eformDao.hasDzNo(tableName,guid);
    }

    @Override
    public Map<String, Object> getFormData(String temp_Id, String guid) throws SQLException {
        DataEngine de = DataEngine.getInstance();
        Template template = de.getTemplate(Integer.parseInt(temp_Id));

        //字段别名
        String fieldAlias = "";
        if (template.getFieldByName("guid") != null) {
            // 获取模板的guid字段别名
            fieldAlias = template.getFieldByName("guid").getFieldAlias();
        }else{
            throw new BusinessException("表单中未绑定字段名guid的属性");
        }
        // 模板绑定的表的别名
        fieldAlias = fieldAlias.replace(".", ":");
        String tableAlias = fieldAlias.split(":")[0];

        //获取表别名
        String tableName = eformDao.getTableNameByAlias(tableAlias);

        Map<String,Object> dataMap = eformDao.getFormData(tableName,guid);

        return dataMap;
    }

    @Override
    public Map<String,Object> getFormDataByTableName(String tableName,String guid) throws SQLException{
        Map<String,Object> dataMap = eformDao.getFormData(tableName,guid);
        return dataMap;
    }


    @Override
    public List<Map<String, Object>> getFormDataByDeclareSN(String tableName, String declareSN){
        return eformDao.getFormDataByDeclareSN(tableName,declareSN);

    }
    @Override
    public List<Map<String, Object>> getFormDataByDeclareSNSort(String tableName, String declareSN){
        return eformDao.getFormDataByDeclareSNSort(tableName,declareSN);
    }

    @Override
    public List<Map<String, Object>> getFormDataBySqh(String tableName, String declareSN){
        return eformDao.getFormDataBySqh(tableName,declareSN);
    }

    @Override
    public boolean updateRow(String tableName, String guid, JSONArray jsonArray) {
        return eformDao.updateRow(tableName, guid, jsonArray);
    }

    @Override
    public boolean updateRow(String tableName, String guid, JSONArray jsonArray, String declareSN) {
        return eformDao.updateRow1(tableName, guid, jsonArray, declareSN);
    }

    @Override
    public boolean updateProjectNameKs(String instanceId, String value1, String value2) {
        return eformDao.updateProjectNameKs(instanceId,value1,value2);
    }

    @Override
    public boolean updateProjectNameSp(String declareId, String value1, String value2) {
        return eformDao.updateProjectNameSp(declareId,value1,value2);
    }

    @Override
    public boolean insertNullValue(String tableName,String guid) throws Exception {
        return eformDao.insertNullValue(tableName, guid);
    }

    @Override
    public boolean deleteRow(String tableName,String guid) throws Exception {
        return eformDao.deleteRow(tableName, guid);
    }

    @Override
    public boolean updateGreenData(String guid, JSONObject jsonObject) {
        return eformDao.updateGreenData(guid,jsonObject);
    }

    @Override
    public boolean updateLicenseSn(String declareSN,String isTableName,String projectName,String licenseSN,String xkrq){
        return eformDao.updateLicenseSn(declareSN,isTableName,projectName,licenseSN,xkrq);
    }
}
