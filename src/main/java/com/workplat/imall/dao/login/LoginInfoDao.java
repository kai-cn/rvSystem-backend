package com.workplat.imall.dao.login;

import com.workplat.approval.dao.BaseDao;
import com.workplat.common.Page;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.vo.accountmanage.AccountVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
public class LoginInfoDao extends BaseDao<LoginInfo> {
    /**
     * 时间格式化 - 时间日期格式化
     */
    protected SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");


    public List<AccountVO> queryForPageSql(Page page, Map<String, Object> params){
        String sql = " select id," +
                " username," +
                " name," +
                " relationType," +
                " accountState," +
                " createDate " +
                " FROM (select a.id as id , " +
                " a.username as username, " +
                " b.name as name, " +
                " a.relation_type as relationType," +
                " a.state as accountState," +
                " a.create_date as createDate " +
                " from imall_login a " +
                " LEFT join imall_agency_base_info b on b.id = a.relation_id where a.relation_type = '0' AND b.IS_DELETED = '0' and a.IS_DELETED = '0' " +
                " UNION  " +
                " select a.id as id ," +
                " a.username as username," +
                " b.unit_Name as name,  " +
                " a.relation_type as relationType," +
                " a.state as accountState," +
                " a.create_date as createDate" +
                " from imall_login a " +
                " LEFT join imall_agency_register_info b on b.id = a.relation_id where a.relation_type = '1' and b.IS_DELETEd = '0' and a.IS_DELETED = '0' )" +
                " where 1=1";
        if(params.containsKey("name")){
            sql+=" and name like '%"+params.get("name")+"%'";
        }
        if(params.containsKey("relationType")){
            sql+=" and relationType = '"+params.get("relationType")+"'";
        }
        if(params.containsKey("accountState")){
            sql+=" and accountState = '"+params.get("accountState")+"'";
        }
        sql+=  " order by createDate desc ";
        if (page !=null){
            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sql+")a1)a2 where rn<='"+(page.getCurPage()*page.getPer())+"' AND rn> '"+(page.getCurPage()-1)*page.getPer()+"'";
        }

        List list = em.createNativeQuery(sql).getResultList();
        List<AccountVO> accountVOS = new ArrayList<>();
        for(Object o : list){
            AccountVO accountVO = new AccountVO();
            Object[] objs = (Object[]) o;
            accountVO.setId(objs[1] == null ? "" : objs[1].toString());
            accountVO.setUsername(objs[2] == null ? "" : objs[2].toString());
            accountVO.setName(objs[3] == null ? "" : objs[3].toString());
            accountVO.setRelationType(objs[4] == null ? "" : objs[4].toString());
            accountVO.setAccountState(objs[5] == null ? "" : objs[5].toString());
            accountVO.setCreateDate(dateTimeFormat.format(objs[6]));
            accountVOS.add(accountVO);
        }
        return accountVOS;
    }

    public int countForAccount(Map<String, Object> params){
        String sql = " select COUNT(*) as num from (" +
                " select a.id as id, " +
                " b.name as name, " +
                " a.relation_type as relationType," +
                " a.state as accountState " +
                " from imall_login a  " +
                " LEFT join imall_agency_base_info b on b.id = a.relation_id where a.relation_type = '0' AND b.IS_DELETEd = '0'  and a.IS_DELETED = '0' " +
                " UNION  " +
                " select a.id as id, " +
                " b.unit_Name as name,  " +
                " a.relation_type as relationType," +
                " a.state as accountState " +
                " from imall_login a " +
                " LEFT join imall_agency_register_info b on b.id = a.relation_id where a.relation_type = '1' and b.IS_DELETEd = '0'  and a.IS_DELETED = '0' "+
                " ) WHERE 1=1 ";
        if(params.containsKey("name")){
            sql+=" and name like '%"+params.get("name")+"%'";
        }
        if(params.containsKey("relationType")){
            sql+=" and relationType = '"+params.get("relationType")+"'";
        }
        if(params.containsKey("accountState")){
            sql+=" and accountState = '"+params.get("accountState")+"'";
        }
        if(params.containsKey("isLocalCompany")){
            String isLocalCompany = (String)params.get("isLocalCompany");
            if("0".equals(isLocalCompany)){
                sql+=" and (isLocalCompany is null or isLocalCompany = '"+params.get("isLocalCompany")+"')";
            }else {
                sql+=" and isLocalCompany = '"+params.get("isLocalCompany")+"'";
            }
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }


    /**
     * 玉山项目账号管理 新增一个字段 isLocalCompany
     * @param page
     * @param params
     * @return
     */
    public List<AccountVO> queryForPageSqlYs(Page page, Map<String, Object> params){
        String sql = " select id," +
                " username," +
                " name," +
                " relationType," +
                " accountState," +
                " createDate," +
                " isLocalCompany," +
                " isRecordedCompany," +
                " baseId " +
                " FROM (select a.id as id , " +
                " a.username as username, " +
                " b.name as name, " +
                " b.is_local_company as isLocalCompany," +
                " b.is_recorded_company as isRecordedCompany," +
                " a.relation_type as relationType," +
                " a.state as accountState," +
                " a.create_date as createDate, " +
                " a.relation_id as baseId " +
                " from imall_login a " +
                " LEFT join imall_agency_base_info b on b.id = a.relation_id where a.relation_type = '0' AND b.IS_DELETED = '0' and a.IS_DELETED = '0' " +
                " UNION  " +
                " select a.id as id ," +
                " a.username as username," +
                " b.unit_Name as name, " +
                " 0 as isLocalCompany, " +
                " 0 as isRecordedCompany, " +
                " a.relation_type as relationType," +
                " a.state as accountState," +
                " a.create_date as createDate, " +
                " a.relation_id as baseId " +
                " from imall_login a " +
                " LEFT join imall_agency_register_info b on b.id = a.relation_id where a.relation_type = '1' and b.IS_DELETEd = '0' and a.IS_DELETED = '0' )" +
                " where 1=1";
        if(params.containsKey("name")){
            sql+=" and name like '%"+params.get("name")+"%'";
        }
        if(params.containsKey("relationType")){
            sql+=" and relationType = '"+params.get("relationType")+"'";
        }
        if(params.containsKey("accountState")){
            sql+=" and accountState = '"+params.get("accountState")+"'";
        }
        if(params.containsKey("isLocalCompany")){
            String isLocalCompany = (String)params.get("isLocalCompany");
            if("0".equals(isLocalCompany)){
                sql+=" and (isLocalCompany is null or isLocalCompany = '"+params.get("isLocalCompany")+"')";
            }else {
                sql+=" and isLocalCompany = '"+params.get("isLocalCompany")+"'";
            }
        }
        if(params.containsKey("isRecordedCompany")){
            String isRecordedCompany = (String)params.get("isRecordedCompany");
            if("0".equals(isRecordedCompany)){
                sql+=" and (isRecordedCompany is null or isRecordedCompany = '"+params.get("isRecordedCompany")+"')";
            }else {
                sql+=" and isRecordedCompany = '"+params.get("isRecordedCompany")+"'";
            }
        }
        sql+=  " order by createDate desc ";
        if (page !=null){
            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sql+")a1)a2 where rn<='"+(page.getCurPage()*page.getPer())+"' AND rn> '"+(page.getCurPage()-1)*page.getPer()+"'";
        }

        List list = em.createNativeQuery(sql).getResultList();
        List<AccountVO> accountVOS = new ArrayList<>();
        for(Object o : list){
            AccountVO accountVO = new AccountVO();
            Object[] objs = (Object[]) o;
            accountVO.setId(objs[1] == null ? "" : objs[1].toString());
            accountVO.setUsername(objs[2] == null ? "" : objs[2].toString());
            accountVO.setName(objs[3] == null ? "" : objs[3].toString());
            accountVO.setRelationType(objs[4] == null ? "" : objs[4].toString());
            accountVO.setAccountState(objs[5] == null ? "" : objs[5].toString());
            accountVO.setCreateDate(dateTimeFormat.format(objs[6]));
            BigDecimal isLocal = (BigDecimal)objs[7];
            accountVO.setIsLocalCompany(objs[7] == null ? false : isLocal.compareTo(new BigDecimal("1"))==0);
            BigDecimal isRecorded = (BigDecimal)objs[8];
            accountVO.setIsRecordedCompany(objs[8] == null ? false : isRecorded.compareTo(new BigDecimal("1"))==0);
            accountVO.setBaseId(objs[9] == null ? "" : objs[9].toString());
            accountVOS.add(accountVO);
        }
        return accountVOS;
    }

    public int countForAccountYs(Map<String, Object> params){
        String sql = " select COUNT(*) as num from (" +
                " select id, " +
                " username," +
                " name," +
                " relationType," +
                " accountState," +
                " createDate," +
                " isLocalCompany," +
                " isRecordedCompany," +
                " baseId " +
                " FROM (select a.id as id , " +
                " a.username as username, " +
                " b.name as name, " +
                " b.is_local_company as isLocalCompany," +
                " b.is_recorded_company as isRecordedCompany," +
                " a.relation_type as relationType," +
                " a.state as accountState," +
                " a.create_date as createDate, " +
                " a.relation_id as baseId " +
                " from imall_login a " +
                " LEFT join imall_agency_base_info b on b.id = a.relation_id where a.relation_type = '0' AND b.IS_DELETED = '0' and a.IS_DELETED = '0' " +
                " UNION  " +
                " select a.id as id ," +
                " a.username as username," +
                " b.unit_Name as name, " +
                " 0 as isLocalCompany, " +
                " 0 as isRecordedCompany, " +
                " a.relation_type as relationType," +
                " a.state as accountState," +
                " a.create_date as createDate, " +
                " a.relation_id as baseId " +
                " from imall_login a " +
                " LEFT join imall_agency_register_info b on b.id = a.relation_id where a.relation_type = '1' and b.IS_DELETEd = '0' and a.IS_DELETED = '0' )" +
                " ) WHERE 1=1 ";
        if(params.containsKey("name")){
            sql+=" and name like '%"+params.get("name")+"%'";
        }
        if(params.containsKey("relationType")){
            sql+=" and relationType = '"+params.get("relationType")+"'";
        }
        if(params.containsKey("accountState")){
            sql+=" and accountState = '"+params.get("accountState")+"'";
        }
        if(params.containsKey("isLocalCompany")){
            String isLocalCompany = (String)params.get("isLocalCompany");
            if("0".equals(isLocalCompany)){
                sql+=" and (isLocalCompany is null or isLocalCompany = '"+params.get("isLocalCompany")+"')";
            }else {
                sql+=" and isLocalCompany = '"+params.get("isLocalCompany")+"'";
            }
        }
        if(params.containsKey("isRecordedCompany")){
            String isRecordedCompany = (String)params.get("isRecordedCompany");
            if("0".equals(isRecordedCompany)){
                sql+=" and (isRecordedCompany is null or isRecordedCompany = '"+params.get("isRecordedCompany")+"')";
            }else {
                sql+=" and isRecordedCompany = '"+params.get("isRecordedCompany")+"'";
            }
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    public int getUsernameLength(String username) {
        String sql = "select max(t.nl) nl from " +
                "(select t.username, LENGTH(t.username) nl, t.is_deleted, '" + username + "' li " +
                "from imall_login t where t.username like '" + username + "%' and t.is_deleted = 0) t " +
                "group by t.li ";
        log.info(sql);
        List resultList = em.createNativeQuery(sql).getResultList();
        if(null != resultList && !resultList.isEmpty())
        {
            Object[] o = ( Object[])resultList.get(0);
            return Integer.parseInt(o[0].toString());
        }
        return 0;
    }
}
