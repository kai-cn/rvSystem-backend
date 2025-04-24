package com.workplat.imall.dao.login;

import com.workplat.approval.dao.BaseDao;
import com.workplat.common.Page;
import com.workplat.imall.entity.login.LoginRecord;
import com.workplat.imall.vo.login.LoginRecordVo;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Repository
public class LoginRecordDao extends BaseDao<LoginRecord> {

    public List<LoginRecordVo> list(Page<LoginRecordVo> page, Map<String, Object> params) {
        String sqlq = "SELECT DISTINCT t.login_info_id, i.username account, C.name unitName, t.ip_addr ipAddr, to_char(t.create_date, 'yyyy-MM-dd hh24:mi:ss') da, i.IS_DELETED \n" +
                "FROM IMALL_LOGIN_RECORD t\n" +
                "INNER JOIN IMALL_LOGIN i ON t.login_info_id = i.id\n" +
                "INNER JOIN IMALL_AGENCY_BASE_INFO C ON i.RELATION_ID = C.ID \n";

        String sqly = "SELECT DISTINCT t.login_info_id, i.username account, C.unit_name unitName, t.ip_addr ipAddr, to_char(t.create_date, 'yyyy-MM-dd hh24:mi:ss') da, i.IS_DELETED\n" +
                "FROM IMALL_LOGIN_RECORD t\n" +
                "INNER JOIN IMALL_LOGIN i ON t.login_info_id = i.id\n" +
                "INNER JOIN imall_agency_register_info C ON i.RELATION_ID = C.ID \n";

        String sql = "SELECT DISTINCT login_info_id, account, unitName, ipAddr, da, IS_DELETED FROM ( \n" + sqlq + " \n UNION ALL \n" + sqly + ") t \n" +
                "WHERE IS_DELETED = 0 \n ";
        if (params.containsKey("like(loginInfo.username)")) {
            sql += "AND account LIKE '" + params.get("like(loginInfo.username)") + "' \n";
        }
        if (params.containsKey("like(unitName)")) {
            sql += "AND unitName LIKE '" + params.get("like(unitName)") + "' \n";
        }
        if (params.containsKey("like(ipAddr)")) {
            sql += "AND ipAddr LIKE '" + params.get("like(ipAddr)") + "' \n";
        }
        sql += "ORDER BY t.da DESC";

        List list = em.createNativeQuery(sql).setFirstResult((page.getCurPage() - 1) * page.getPer()).setMaxResults(page.getPer()).getResultList();
        List<LoginRecordVo> loginRecordVoList = new ArrayList<>();
        LoginRecordVo loginRecordVo = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        try {
            if(list.size()>0) {
                for (Object result : list) {
                    loginRecordVo = new LoginRecordVo();
                    Object[] objs = (Object[]) result;
                    loginRecordVo.setAccount(objs[1] == null ? "" : objs[1].toString());
                    loginRecordVo.setUnitName(objs[2] == null ? "" : objs[2].toString());
                    loginRecordVo.setIpAddr(objs[3] == null ? "" : objs[3].toString());
                    loginRecordVo.setCreateDate(objs[4] == null ? new Date() :sdf.parse(objs[4].toString()));
                    loginRecordVoList.add(loginRecordVo);
                }
                return loginRecordVoList;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public int queryCount(Map<String, Object> params) {
        String sql = "select DISTINCT count(*) from (\n" +
                "\tselect DISTINCT t.login_info_id, i.USERNAME, C.name unitName, t.ip_addr, to_char(t.create_date, 'yyyy-MM-dd hh24:mi:ss') da, i.IS_DELETED\n" +
                "\tfrom IMALL_LOGIN_RECORD t\n" +
                "\tINNER join IMALL_LOGIN i on t.login_info_id = i.id\n" +
                "\tINNER JOIN IMALL_AGENCY_BASE_INFO C ON i.RELATION_ID = C.ID\n" +
                "\tUNION ALL\n" +
                "\tselect DISTINCT t.login_info_id, i.USERNAME, C.unit_name unitName, t.ip_addr, to_char(t.create_date, 'yyyy-MM-dd hh24:mi:ss') da, i.IS_DELETED\n" +
                "\tfrom IMALL_LOGIN_RECORD t\n" +
                "\tINNER join IMALL_LOGIN i on t.login_info_id = i.id\n" +
                "\tINNER JOIN imall_agency_register_info C ON i.RELATION_ID = C.ID\n" +
                ") k \n" +
                "where IS_DELETED = 0\n";
        if (params.containsKey("like(loginInfo.username)")) {
            sql += "AND k.username LIKE '" + params.get("like(loginInfo.username)") + "' \n";
        }
        if (params.containsKey("like(unitName)")) {
            sql += "AND k.unitName LIKE '" + params.get("like(unitName)") + "' \n";
        }
        if (params.containsKey("like(ipAddr)")) {
            sql += "AND k.ip_addr LIKE '" + params.get("like(ipAddr)") + "' \n";
        }

        List resultList = em.createNativeQuery(sql).getResultList();
        if (!resultList.isEmpty()) {
            BigDecimal result = (BigDecimal) resultList.get(0);
            return result.intValue();
        }
        return 0;
    }

}
