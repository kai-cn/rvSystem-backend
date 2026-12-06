package com.workplat.approval.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.approval.imall.vo.ProjectPublicVOYs;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.AgencyEnum;
import com.workplat.imall.vo.BusinessNoticeDetailVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import javax.persistence.Query;
import java.text.SimpleDateFormat;
import java.util.*;

@Repository
public class ProjectPublicDaoYs extends BaseDao<ProjectPublic> {

    /**
     * 时间格式化 - 时间日期格式化
     */
    protected SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    protected SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

    public List<ProjectPublicVOYs> overdueProject(Page page, Map<String, String> params){
        String sql = "SELECT " +
                "a.id," +
                "a.purchase_number as purchaseNumber," +
                "a.project_name as projectName, " +
                "a.selection_mode as selectionMode," +
                "a.state as state," +
                "c.name as bidAgencyName " +
                "FROM " +
                "IMALL_PROJECT_PUBLIC A " +
                "LEFT JOIN IMALL_PROJECT_INVITE B ON a.id = b.project_public_id " +
                "LEFT JOIN IMALL_AGENCY_BASE_INFO C on b.agency_id = c.id " +
                "LEFT JOIN IMALL_PUBLIC_AUDIT D on D.id = A.public_audit_id " +
                "LEFT JOIN IMALL_AGENCY_REGISTER_INFO E on E.id = A.register_base_id " +
                "WHERE " +
                "b.WIN_BID = '1' and a.COMPLETE_TIME_LIMIT is not null AND E.STATE = '"+AgencyEnum.ENABLE.getState()+"'" +
                "AND a.state NOT IN ( '4', '5','2') and (a.create_date + to_number(a.complete_time_limit) * interval '1 day' + interval '8 hours') < now()";
        if(params.containsKey("projectName")){
            sql+=" and a.project_name like '%"+params.get("projectName")+"%'";
        }
        if(params.containsKey("purchaseNumber")){
            sql+=" and a.purchase_number like '%"+params.get("purchaseNumber")+"%'";
        }
        if(params.containsKey("state")){
            sql+=" and a.state = '"+params.get("state")+"'";
        }
        if(params.containsKey("startTime")){
            sql+=" and d.audit_time >= to_date('"+params.get("startTime")+"','yyyy-MM-dd')";
        }
        if(params.containsKey("endTime")){
            sql+=" and d.audit_time <= to_date('"+params.get("endTime")+"','yyyy-MM-dd')";
        }
        if(params.containsKey("agencyName")){
            sql+=" and c.name like '%"+params.get("agencyName")+"%'";
        }
        List list = em.createNativeQuery(sql).setFirstResult((page.getCurPage()-1)*page.getPer()).setMaxResults(page.getPer()).getResultList();
        List<ProjectPublicVOYs> projectPublicVOYsList = new ArrayList<>();
        for(Object o : list) {
            ProjectPublicVOYs projectPublicVO = new ProjectPublicVOYs();
            Object[] objs = (Object[]) o;
            projectPublicVO.setId(objs[0] == null ? "" : objs[0].toString());
            projectPublicVO.setPurchaseNumber(objs[1] == null ? "" : objs[1].toString());
            projectPublicVO.setProjectName(objs[2] == null ? "" : objs[2].toString());
            projectPublicVO.setSelectionMode(objs[3] == null ? "" : objs[3].toString());
            projectPublicVO.setState(objs[4] == null ? "" : objs[4].toString());
            projectPublicVO.setSelectionModeName((objs[3] == null ? "" :CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE).get(objs[3].toString())));
            projectPublicVO.setBidAgencyName(objs[5] == null ? "" :objs[5].toString());
            projectPublicVOYsList.add(projectPublicVO);
        }
        params.put("agencyRegisterBase.state", AgencyEnum.ENABLE.getState());
        return projectPublicVOYsList;
    }

    public int overdueProjectCount(Map<String, String> params){
        String sql = "SELECT count(1) " +
                "FROM " +
                "IMALL_PROJECT_PUBLIC A " +
                "LEFT JOIN IMALL_PROJECT_INVITE B ON a.id = b.project_public_id " +
                "LEFT JOIN IMALL_AGENCY_BASE_INFO C on b.agency_id = c.id " +
                "LEFT JOIN IMALL_PUBLIC_AUDIT D on D.id = A.public_audit_id " +
                "WHERE " +
                "b.WIN_BID = '1' and a.COMPLETE_TIME_LIMIT is not null " +
                "AND a.state NOT IN ( '4', '5') and (a.create_date + to_number(a.complete_time_limit) * interval '1 day' + interval '8 hours') < now()";
        if(params.containsKey("projectName")){
            sql+=" and a.project_name like '%"+params.get("projectName")+"%'";
        }
        if(params.containsKey("purchaseNumber")){
            sql+=" and a.purchase_number like '%"+params.get("purchaseNumber")+"%'";
        }
        if(params.containsKey("state")){
            sql+=" and a.state = '"+params.get("state")+"'";
        }
        if(params.containsKey("startTime")){
            sql+=" and d.audit_time >= to_date('"+params.get("startTime")+"','yyyy-MM-dd')";
        }
        if(params.containsKey("endTime")){
            sql+=" and d.audit_time <= to_date('"+params.get("endTime")+"','yyyy-MM-dd')";
        }
        if(params.containsKey("agencyName")){
            sql+=" and c.name like '%"+params.get("agencyName")+"%'";
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    public List<ProjectPublicVO> optionalProjectSql(Page page, Map<String, String> params){
        String sql ="select a.id," +
                "a.purchase_number as purchaseNumber," +
                "a.project_name as projectName, " +
                "a.selection_mode as selectionMode," +
                "a.state as state," +
                "b.id as inviteId, " +
                "b.enrollment_status as enrollmentStatus," +
                "a.service_amount as serviceAmount," +
                "a.effect_time as effectTime," +
                "a.push_state as pushState " +
                "from imall_project_public a " +
                "left join imall_project_invite b on a.id = b.project_public_id " +
                "left join imall_public_audit c on a.public_audit_id = c.id " +
                "left join imall_agency_register_info d on a.register_base_id = d.id " +
                "where c.is_adopt='1' and a.is_deleted='0' and a.state!='5' and d.state = '0' AND b.is_deleted = '0' ";
        Map<Integer,String> map = new HashMap<>();
        int i =0;
        if(params.containsKey("agencyId")){
            sql+=" and b.agency_id = ? ";
            i++;
            map.put(i,params.get("agencyId"));
        }
        if(params.containsKey("projectName")){
            sql+=" and a.project_name like ? ";
            i++;
            map.put(i,"%"+params.get("projectName")+"%");
        }
        if(params.containsKey("purchaseNumber")){
            sql+=" and a.purchase_number like ? ";
            i++;
            map.put(i,"%"+params.get("purchaseNumber")+"%");
        }
        sql+= "order by c.AUDIT_TIME DESC";
        if (page !=null){
            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sql+")a1)a2 where rn<='"+(page.getCurPage()*page.getPer())+"' AND rn> '"+(page.getCurPage()-1)*page.getPer()+"'";
        }
        Query nativeQuery = em.createNativeQuery(sql);
        if(i>0){
            Set<Integer> integers = map.keySet();
            for (Integer index : integers) {
                nativeQuery.setParameter(index.intValue(),map.get(index));
            }
        }
        List list = nativeQuery.getResultList();
        List<ProjectPublicVO> projectPublicVOS = new ArrayList<>();
        for(Object o : list){
            ProjectPublicVO projectPublicVO = new ProjectPublicVO();
            Object[] objs = (Object[]) o;
            projectPublicVO.setId(objs[1] == null ? "" : objs[1].toString());
            projectPublicVO.setPurchaseNumber(objs[2] == null ? "" : objs[2].toString());
            projectPublicVO.setProjectName(objs[3] == null ? "" : objs[3].toString());
            projectPublicVO.setSelectionMode(objs[4] == null ? "" : objs[4].toString());
            projectPublicVO.setState(objs[5] == null ? "" : objs[5].toString());
            projectPublicVO.setSelectionModeName((objs[4] == null ? "" :CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE).get(objs[4].toString())));
            projectPublicVO.setProjectInviteId(objs[6] == null ? "" :objs[6].toString());
            projectPublicVO.setEnrollmentStatus(objs[7] == null ? "" :objs[7].toString());
            projectPublicVO.setServiceAmount(objs[8] == null ? "" :objs[8].toString());
            projectPublicVO.setEffectTime(objs[9] == null ? "" :format.format(objs[9]));
            projectPublicVO.setPushState(objs[10] == null ? "" :objs[10].toString());
            projectPublicVOS.add(projectPublicVO);
        }
        return projectPublicVOS;
    }

    public Integer countOptionalProject(Map<String, String> params){
        String sql ="select count(DISTINCT a.id) as count " +
                "from imall_project_public a " +
                "left join imall_project_invite b on a.id = b.project_public_id " +
                "left join imall_public_audit c on a.public_audit_id = c.id " +
                "left join imall_agency_register_info d on a.register_base_id = d.id " +
                "where c.is_adopt='1' and a.is_deleted='0' and d.state = '0' AND b.is_deleted = '0' ";
        if(params.containsKey("agencyId")){
            sql+=" and b.agency_id = '"+params.get("agencyId")+"'";
        }
        if(params.containsKey("winBid")){
            sql+=" and b.win_bid = '"+params.get("winBid")+"'";
        }
        if(params.containsKey("state")){
            sql+=" and a.state = '"+params.get("state")+"'";
        }
        if(params.containsKey("projectName")){
            sql+=" and a.project_name like '%"+params.get("projectName")+"%'";
        }
        if(params.containsKey("purchaseNumber")){
            sql+=" and a.purchase_number like '%"+params.get("purchaseNumber")+"%'";
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));

    }

    public BusinessNoticeDetailVO businessNoticeDetail(String projectId, String state){
        StringBuilder sql =new StringBuilder(" select  " +
                " a.project_number as projectNumber, " +
                " iari.unit_Name as projectOwner," +
                " a.project_address as projectAddress," +
                " a.budget_amount as budgetAmount," +
                " a.project_name as projectName," +
                " iai.SERVICE_NAME as serviceName," +
                " a.select_time as selectTime," +
                " a.service_amount as serviceAmount, " +
                " a.Service_amount_explain as serviceAmountExplain, " +
                " a.selection_mode as selectionMode, " +
                " iabi.name as agencyName, " +
                " iabi.BG_ADDR as registerAddr, " +
                " ipi.quoted_price as quotedPrice, " +
                " a.unit_link_man_phone as mobilePhone," +
                " a.remark as remark, " +
                " iabi.shxydm as shxydm,  " +
                " a.time_unit as timeUnit,  " +
                " a.complete_time_limit as completeTimeLimit," +
                " iari.mobilePhone as unitLinkManPhone," +
                " a.show_select_info as showSelectInfo, " +
                " a.purchase_number as purchaseNumber " +
                " from imall_project_public a " +
                " left join imall_agency_register_info iari on a.register_base_id = iari.id " +
                " left join imall_agency_item iai on a.agency_item_id = iai.id " +
                " left join imall_project_invite ipi on ipi.project_public_id = a.id  " +
                " left join imall_agency_base_info iabi on iabi.id = ipi.agency_id " +
                " where  " +
                " a.is_deleted='0' " +
                " and a.state = ? " +
                " and ipi.win_bid = '1' ");
        sql.append(" and a.id = ?") ;
        List list = em.createNativeQuery(sql.toString()).setParameter(1,state).setParameter(2,projectId).getResultList();
        if(CollectionUtils.isEmpty(list)){
            return new BusinessNoticeDetailVO();
        }
        List<BusinessNoticeDetailVO> businessNoticeDetailVOS = new ArrayList<>();
        for(Object o : list){
            BusinessNoticeDetailVO businessNoticeDetailVO = new BusinessNoticeDetailVO();
            Object[] objs = (Object[]) o;
            businessNoticeDetailVO.setProjectNumber(objs[0] == null ? "" : objs[0].toString());
            businessNoticeDetailVO.setProjectOwner(objs[1] == null ? "" : objs[1].toString());
            businessNoticeDetailVO.setProjectAddress(objs[2] == null ? "" : objs[2].toString());
            businessNoticeDetailVO.setBudgetAmount(objs[3] == null ? "" : objs[3].toString());
            businessNoticeDetailVO.setProjectName(objs[4] == null ? "" : objs[4].toString());
            businessNoticeDetailVO.setAgencyItemName(objs[5] == null ? "" : objs[5].toString());
            businessNoticeDetailVO.setSelectTime(objs[6] == null ? "" :dateTimeFormat.format(objs[6]));
            businessNoticeDetailVO.setServiceAmount(objs[7] == null ? "" : objs[7].toString());
            businessNoticeDetailVO.setServiceAmountExplain(objs[8] == null ? "" : objs[8].toString());
            businessNoticeDetailVO.setSelectionMode(objs[9] == null ? "" :CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE).get(objs[9].toString()));
            businessNoticeDetailVO.setAgencyName(objs[10] == null ? "" : objs[10].toString());
            businessNoticeDetailVO.setRegisterAddr(objs[11] == null ? "" : objs[11].toString());
            businessNoticeDetailVO.setQuotedPrice(objs[12] == null ? "" : objs[12].toString());
            businessNoticeDetailVO.setMobilePhone(objs[13] == null ? "" : objs[13].toString());
            businessNoticeDetailVO.setRemark(objs[14] == null ? "" : objs[14].toString());
            businessNoticeDetailVO.setAgencyShxydm(objs[15] == null ? "" : objs[15].toString());
            businessNoticeDetailVO.setTimeUnit(objs[16] == null ? "" : CacheDict.dictMap.get(DictionaryConstants.ZJCS_COMPLETE_TIME_LIMIT).get(objs[16].toString()));
            businessNoticeDetailVO.setCompleteTimeLimit(objs[17] == null ? "" : objs[17].toString());
            businessNoticeDetailVO.setUnitLinkManPhone(objs[18] == null ? "" : objs[18].toString());
            businessNoticeDetailVO.setShowSelectInfo(objs[19] == null ? "" : objs[19].toString());
            businessNoticeDetailVO.setPurchaseNumber(objs[20] == null ? "" : objs[20].toString());
            businessNoticeDetailVOS.add(businessNoticeDetailVO);
        }
        return businessNoticeDetailVOS.get(0);


    }
}
