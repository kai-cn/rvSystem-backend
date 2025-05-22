package com.workplat.imall.dao.projectmanage;

import com.workplat.approval.dao.BaseDao;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.imallenum.TimeEnum;
import com.workplat.imall.vo.BusinessNoticeDetailVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicPageVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Repository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Repository
public class ProjectPublicDao extends BaseDao<ProjectPublic> {

    /**
     * 时间格式化 - 时间日期格式化
     */
    protected SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    protected SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");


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
        sql+= "order by a.CREATE_DATE DESC";
        if (page !=null){
            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sql+")a1)a2 where rn<='"+(page.getCurPage()*page.getPer())+"' AND rn> '"+(page.getCurPage()-1)*page.getPer()+"'";
        }
        List list = em.createNativeQuery(sql).getResultList();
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

    public List<ProjectPublicVO> expireProjectSql(ProjectPublicPageVO projectPublicPageVO){
        //必须是审核通过，已经被报名的项目
        String sql ="select DISTINCT a.id," +
                "a.project_name as projectName, " +
                "a.selection_mode as selectionMode," +
                "iqi.quality_name as qualityName, " +
                "a.create_date as createDate, " +
                "(SELECT ipi.id FROM imall_project_invite ipi WHERE ipi.win_bid = '1' AND ipi.project_public_id = a.id and ipi.is_deleted = '0' ) as inviteId, " +
                "(SELECT ipi.enrollment_status FROM imall_project_invite ipi WHERE ipi.win_bid = '1' AND ipi.project_public_id = a.id and ipi.is_deleted = '0' ) as enrollmentStatus, " +
                "a.state as state, " +
                "(SELECT ipi.agency_id FROM imall_project_invite ipi WHERE ipi.win_bid = '1' AND ipi.project_public_id = a.id and ipi.is_deleted = '0') AS agencyId," +
                "a.effect_time as effectTime," +
                "a.select_time as selectTime, " +
                "c.audit_time as auditTime," +
                "igi.ENTRY_CLOSE as entryClose," +
                "a.delay_day as delayDay  " +
                "from imall_project_public a " +
                "left join imall_qualification_info iqi on a.qualification_id = iqi.id " +
                "left join imall_agency_register_info iari on a.register_base_id = iari.id " +
                "left join imall_agency_item igi on a.agency_item_id = igi.id " +
                "left join imall_public_audit c on a.public_audit_id = c.id " +
                "where c.is_adopt='1' and a.is_deleted='0' and a.state = '4'  ";
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            sql+=" and a.project_name like '%"+projectName+"%'";
        }
        String selectionMode = projectPublicPageVO.getSelectionMode();
        if(StringUtils.isNotBlank(selectionMode)){
            sql+=" and a.selection_mode = '"+selectionMode+"'";
        }
        String qualificationName = projectPublicPageVO.getQualificationName();
        if(StringUtils.isNotBlank(qualificationName)){
            sql+=" and iqi.quality_name like '%"+qualificationName+"%'";
        }
        String entrustId = projectPublicPageVO.getEntrustId();
        if(StringUtils.isNotBlank(entrustId)){
            sql+=" and iari.id = '"+entrustId+"'";
        }
//        String projectState = projectPublicPageVO.getState();
//        if(StringUtils.isNotBlank(projectState)){
//            sql+=" and a.state = '"+projectState+"'";
//        }
        sql+= "order by a.CREATE_DATE DESC";
        if (projectPublicPageVO !=null){
            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sql+")a1)a2 where rn<='"+(projectPublicPageVO.getCurPage()*projectPublicPageVO.getPer())+"' AND rn> '"+(projectPublicPageVO.getCurPage()-1)*projectPublicPageVO.getPer()+"'";
        }
        List list = em.createNativeQuery(sql).getResultList();
        List<ProjectPublicVO> projectPublicVOS = new ArrayList<>();
        for(Object o : list){
            ProjectPublicVO projectPublicVO = new ProjectPublicVO();
            Object[] objs = (Object[]) o;
            projectPublicVO.setId(objs[1] == null ? "" : objs[1].toString());
            projectPublicVO.setProjectName(objs[2] == null ? "" : objs[2].toString());
            projectPublicVO.setSelectionMode(objs[3] == null ? "" : objs[3].toString());
            projectPublicVO.setSelectionModeName(objs[3] == null ? "" :CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE).get(objs[3].toString()));
            projectPublicVO.setQualificationName(objs[4] == null ? "" : objs[4].toString());
            projectPublicVO.setProjectInviteId(objs[6] == null ? "" :objs[6].toString());
            projectPublicVO.setEnrollmentStatus(objs[7] == null ? "" :objs[7].toString());
            String state = objs[8].toString();
            projectPublicVO.setState(state);
            if(state.equals(StateEnum.IN_PROCESS.getState())){
                projectPublicVO.setStateName(StateEnum.IN_PROCESS.getName());
            }else if(state.equals(StateEnum.CLOSE_PROJECT.getState())){
                projectPublicVO.setStateName(StateEnum.CLOSE_PROJECT.getName());
            }else if(state.equals(StateEnum.WAIT_SELECT.getState())){
                projectPublicVO.setStateName(StateEnum.WAIT_SELECT.getName());
            }else if(state.equals(StateEnum.SIGNED.getState())){
                projectPublicVO.setStateName(StateEnum.SIGNED.getName());
            }else {
                projectPublicVO.setStateName(StateEnum.EXPIRE.getName());
            }
            projectPublicVO.setAgencyId(objs[9] == null ? "" :objs[9].toString());
            projectPublicVO.setEffectTime(objs[10] == null ? "" :format.format(objs[10]));
            projectPublicVO.setSelectTime(objs[11] == null ? "" :dateTimeFormat.format(objs[11]));
            projectPublicVO.setPublishTime((Date)objs[12]);
            projectPublicVO.setRegistTimeLimit(objs[13] == null ? "" :objs[13].toString());
            projectPublicVO.setDelayTime(objs[14] == null ? "" :objs[14].toString());
            projectPublicVOS.add(projectPublicVO);
        }
        return projectPublicVOS;
    }

    public Integer countExpireProject(ProjectPublicPageVO projectPublicPageVO){
        String sql ="select count(distinct a.id) " +
                "from imall_project_public a " +
                "left join imall_qualification_info iqi on a.qualification_id = iqi.id " +
                "left join imall_agency_register_info iari on a.register_base_id = iari.id " +
                "left join imall_project_invite b on a.id = b.project_public_id " +
                "left join imall_public_audit c on a.public_audit_id = c.id " +
                "where c.is_adopt='1' and a.is_deleted='0' and a.state = '4' ";
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            sql+=" and a.project_name like '%"+projectName+"%'";
        }
        String selectionMode = projectPublicPageVO.getSelectionMode();
        if(StringUtils.isNotBlank(selectionMode)){
            sql+=" and a.selection_mode = '"+selectionMode+"'";
        }
        String qualificationName = projectPublicPageVO.getQualificationName();
        if(StringUtils.isNotBlank(qualificationName)){
            sql+=" and iqi.quality_name like '%"+qualificationName+"%'";
        }
        String entrustId = projectPublicPageVO.getEntrustId();
        if(StringUtils.isNotBlank(entrustId)){
            sql+=" and iari.id = '"+entrustId+"'";
        }

        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    public List<ProjectPublicVO> selectedProjectSql(ProjectPublicPageVO projectPublicPageVO){
        //必须是审核通过，已经被报名的项目
        String sql = "";
        String sqlSelect ="select DISTINCT a.id," +
                "a.project_name as projectName, " +
                "a.selection_mode as selectionMode," +
                "iqi.quality_name as qualityName, " +
                "a.create_date as createDate, " +
                "b.enrollment_status as enrollmentStatus, " +
                "a.state as state, " +
                "a.effect_time as effectTime," +
                "a.select_time as selectTime, " +
                "c.audit_time as auditTime," +
                "igi.ENTRY_CLOSE as entryClose," +
                "a.delay_day as delayDay," +
                "a.push_state as pushState," +
                "a.project_number as projectNumber, a.IS_LOCAL_COMPANY isLocalCompany ";
        String sqlMiddle = " ,b.agency_id AS agencyId, b.id as inviteId" ;
        String sqlFrom = "from imall_project_public a " +
                "left join imall_qualification_info iqi on a.qualification_id = iqi.id " +
                "left join imall_agency_register_info iari on a.register_base_id = iari.id " +
                "left join imall_agency_item igi on a.agency_item_id = igi.id " +
                "left join imall_project_invite b on a.id = b.project_public_id " +
                "left join imall_public_audit c on a.public_audit_id = c.id " +
                "where c.is_adopt='1' and a.is_deleted='0' AND b.enrollment_status = '1'  AND b.is_deleted = '0' ";

        String projectState = projectPublicPageVO.getState();
        if(StringUtils.isNotBlank(projectState)){
            sqlFrom += " and a.state = '"+projectState+"'";
            if(!(StateEnum.WAIT_SELECT.getState().equals(projectState))){
                sqlSelect += sqlMiddle;
                sqlFrom += " and b.win_bid = '1' ";
            }
        }
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            sqlFrom+=" and a.project_name like '%"+projectName+"%'";
        }
        String selectionMode = projectPublicPageVO.getSelectionMode();
        if(StringUtils.isNotBlank(selectionMode)){
            sqlFrom+=" and a.selection_mode = '"+selectionMode+"'";
        }
        String qualificationName = projectPublicPageVO.getQualificationName();
        if(StringUtils.isNotBlank(qualificationName)){
            sqlFrom+=" and iqi.quality_name like '%"+qualificationName+"%'";
        }
        String entrustId = projectPublicPageVO.getEntrustId();
        if(StringUtils.isNotBlank(entrustId)){
            sqlFrom+=" and iari.id = '"+entrustId+"'";
        }

        sqlFrom+= "order by a.CREATE_DATE DESC";
        if (projectPublicPageVO !=null){
            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sqlSelect+sqlFrom+")a1)a2 where rn<='"+(projectPublicPageVO.getCurPage()*projectPublicPageVO.getPer())+"' AND rn> '"+(projectPublicPageVO.getCurPage()-1)*projectPublicPageVO.getPer()+"'";
        }
        List list = em.createNativeQuery(sql).getResultList();
        List<ProjectPublicVO> projectPublicVOS = new ArrayList<>();
        for(Object o : list){
            ProjectPublicVO projectPublicVO = new ProjectPublicVO();
            Object[] objs = (Object[]) o;
            projectPublicVO.setId(objs[1] == null ? "" : objs[1].toString());
            projectPublicVO.setProjectName(objs[2] == null ? "" : objs[2].toString());
            projectPublicVO.setSelectionMode(objs[3] == null ? "" : objs[3].toString());
            projectPublicVO.setSelectionModeName(objs[3] == null ? "" :CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE).get(objs[3].toString()));
            projectPublicVO.setQualificationName(objs[4] == null ? "" : objs[4].toString());
            projectPublicVO.setCreateTime(dateTimeFormat.format(objs[5]));

            projectPublicVO.setEnrollmentStatus(objs[6] == null ? "" :objs[6].toString());
            String state = objs[7].toString();
            projectPublicVO.setState(state);
            if(state.equals(StateEnum.IN_PROCESS.getState())){
                projectPublicVO.setStateName(StateEnum.IN_PROCESS.getName());
            }else if(state.equals(StateEnum.CLOSE_PROJECT.getState())){
                projectPublicVO.setStateName(StateEnum.CLOSE_PROJECT.getName());
            }else if(state.equals(StateEnum.WAIT_SELECT.getState())){
                projectPublicVO.setStateName(StateEnum.WAIT_SELECT.getName());
            }else if(state.equals(StateEnum.SIGNED.getState())){
                projectPublicVO.setStateName(StateEnum.SIGNED.getName());
            }else {
                projectPublicVO.setStateName(StateEnum.EXPIRE.getName());
            }
            projectPublicVO.setEffectTime(objs[8] == null ? "" :format.format(objs[8]));
            projectPublicVO.setSelectTime(objs[9] == null ? "" :dateTimeFormat.format(objs[9]));
            projectPublicVO.setPublishTime((Date)objs[10]);
            projectPublicVO.setRegistTimeLimit(objs[11] == null ? "" :objs[11].toString());
            projectPublicVO.setDelayTime(objs[12] == null ? "" :objs[12].toString());
            projectPublicVO.setPushState(objs[13] == null ? "" :objs[13].toString());
            projectPublicVO.setProjectNumber(objs[14] == null ? "" :objs[14].toString());
            projectPublicVO.setIsLocalCompany(objs[15] == null ? "" :objs[15].toString());
            if(!(StateEnum.WAIT_SELECT.getState().equals(projectState))){
                projectPublicVO.setAgencyId(objs[16] == null ? "" :objs[16].toString());
                projectPublicVO.setProjectInviteId(objs[17] == null ? "" :objs[17].toString());
            }
            projectPublicVOS.add(projectPublicVO);
        }
        return projectPublicVOS;
    }


    public Integer countSelectedProject(ProjectPublicPageVO projectPublicPageVO){
        String sql ="select count(distinct a.id) " +
                "from imall_project_public a " +
                "left join imall_qualification_info iqi on a.qualification_id = iqi.id " +
                "left join imall_agency_register_info iari on a.register_base_id = iari.id " +
                "left join imall_project_invite b on a.id = b.project_public_id " +
                "left join imall_public_audit c on a.public_audit_id = c.id " +
                "where c.is_adopt='1' and a.is_deleted='0' AND b.enrollment_status='1' AND b.is_deleted = '0' ";
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            sql+=" and a.project_name like '%"+projectName+"%'";
        }
        String selectionMode = projectPublicPageVO.getSelectionMode();
        if(StringUtils.isNotBlank(selectionMode)){
            sql+=" and a.selection_mode = '"+selectionMode+"'";
        }
        String qualificationName = projectPublicPageVO.getQualificationName();
        if(StringUtils.isNotBlank(qualificationName)){
            sql+=" and iqi.quality_name like '%"+qualificationName+"%'";
        }
        String entrustId = projectPublicPageVO.getEntrustId();
        if(StringUtils.isNotBlank(entrustId)){
            sql+=" and iari.id = '"+entrustId+"'";
        }
        String projectState = projectPublicPageVO.getState();
        if(StringUtils.isNotBlank(projectState)){
            sql+=" and a.state = '"+projectState+"'";
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    public List<ProjectPublicVO> selectRandomSelectProject(ProjectPublicPageVO projectPublicPageVO){

        String sql ="select a.id," +
                "a.project_name as projectName, " +
                "a.purchase_number as purchaseNumber, " +
                "iqi.quality_name as qualityName,  " +
                "a.qualification_level as qualificationLevel, " +
                "(select count(*) from imall_project_invite ipi where ipi.project_public_id = a.id and ipi.enrollment_status = '1' AND ipi.is_deleted = '0' )  as enrollmentNum, " +
                "(select id from imall_project_invite ipi where  ipi.project_public_id = a.id and ipi.win_bid = '1' AND ipi.is_deleted = '0' ) as inviteId, " +
                "a.state as state " +
                " from imall_project_public a " +
                " left join imall_qualification_info iqi on iqi.id = a.qualification_id " +
                " left join imall_public_audit c on a.public_audit_id = c.id " +
                " left join imall_agency_register_info iari on a.register_base_id = iari.id " +
                " where c.is_adopt='1' " +
                " and a.is_deleted='0' " +
                " and a.selection_mode='1'" +
                " and iari.state='0' " +
                " and iari.id = '"+projectPublicPageVO.getEntrustId()+"'";
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            sql+=" and a.project_name like '%"+projectName+"%'";
        }
        String purchaseNumber = projectPublicPageVO.getPurchaseNumber();
        if(StringUtils.isNotBlank(purchaseNumber)){
            sql+=" and a.purchase_number like '%"+purchaseNumber+"%'";
        }
        sql+= "order by a.CREATE_DATE DESC";
        if (projectPublicPageVO !=null){
            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sql+")a1)a2 where rn<='"+(projectPublicPageVO.getCurPage()*projectPublicPageVO.getPer())+"' AND rn> '"+(projectPublicPageVO.getCurPage()-1)*projectPublicPageVO.getPer()+"'";
        }
        List list = em.createNativeQuery(sql).getResultList();
        List<ProjectPublicVO> projectPublicVOS = new ArrayList<>();
        for(Object o : list){
            ProjectPublicVO projectPublicVO = new ProjectPublicVO();
            Object[] objs = (Object[]) o;
            projectPublicVO.setId(objs[1] == null ? "" : objs[1].toString());
            projectPublicVO.setProjectName(objs[2] == null ? "" : objs[2].toString());
            projectPublicVO.setPurchaseNumber(objs[3] == null ? "" : objs[3].toString());
            projectPublicVO.setQualificationName(objs[4] == null ? "" : objs[4].toString());
            projectPublicVO.setQualificationLevel(objs[5] == null ? "" : CacheDict.dictMap.get(DictionaryConstants.ZJCS_QUALIFICATION_LEVEL).get(objs[5].toString()));
            projectPublicVO.setEnrollmentNum(Integer.valueOf(objs[6].toString()));
            projectPublicVO.setProjectInviteId(objs[7] == null ? "" : objs[7].toString());
            projectPublicVO.setState(objs[8] == null ? "" : objs[8].toString());
            projectPublicVOS.add(projectPublicVO);
        }
        return projectPublicVOS;

    }

    public Integer countRandomSelectProject(ProjectPublicPageVO projectPublicPageVO){
        String sql =" select count(a.id)  " +
                " from imall_project_public a " +
                " left join imall_qualification_info iqi on iqi.id = a.qualification_id " +
                " left join imall_public_audit c on a.public_audit_id = c.id " +
                " left join imall_agency_register_info iari on a.register_base_id = iari.id " +
                " where c.is_adopt='1' " +
                " and a.is_deleted='0' " +
                " and a.selection_mode='1' " +
                " and iari.state='0' "+
                " and iari.id = '"+projectPublicPageVO.getEntrustId()+"'";
        String projectName = projectPublicPageVO.getProjectName();
        if(StringUtils.isNotBlank(projectName)){
            sql+=" and a.project_name like '%"+projectName+"%'";
        }
        String purchaseNumber = projectPublicPageVO.getPurchaseNumber();
        if(StringUtils.isNotBlank(purchaseNumber)){
            sql+=" and a.purchase_number like '%"+purchaseNumber+"%'";
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    public BusinessNoticeDetailVO businessNoticeDetail(String projectId,String state){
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
                " iari.mobilePhone as mobilePhone," +
                " a.remark as remark, " +
                " iabi.shxydm as shxydm,  " +
                " a.time_unit as timeUnit,  " +
                " a.complete_time_limit as completeTimeLimit," +
                " a.unit_link_man_phone as unitLinkManPhone  " +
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
            businessNoticeDetailVOS.add(businessNoticeDetailVO);
        }
        return businessNoticeDetailVOS.get(0);


    }

    public List<ProjectPublic> projectsInProgressByAgency(String agencyId){
        String sql =" select  " +
                " a.id as id " +
                " from imall_project_public a " +
                " left join imall_project_invite ipi on ipi.project_public_id = a.id  " +
                " left join imall_agency_base_info iabi on iabi.id = ipi.agency_id " +
                " where  " +
                " a.is_deleted='0' " +
                " and (a.state = '1' " +
                " or a.state = '3') " +
                " and ipi.is_deleted='0'" ;
        sql+=" and iabi.id = '"+agencyId+"'";
        List list = em.createNativeQuery(sql).getResultList();
        List<ProjectPublic> projectPublics = new ArrayList<>();
        for(Object o : list){
            ProjectPublic projectPublic = new ProjectPublic();
            projectPublic.setId(o.toString());
            projectPublics.add(projectPublic);
        }
        return projectPublics;
    }




    /**
     * 项目发布数量
     * @param keyWord
     * @return
     */
    public Integer projectPublishNum(String keyWord){
        String sql =" select  " +
                " count(a.id) " +
                " from imall_project_public a " +
                " left join imall_public_audit c on a.public_audit_id = c.id " +
                " where  " +
                " a.is_deleted='0' " +
                " and c.is_adopt='1' ";
        if (TimeEnum.TODAY.getCode().equals(keyWord)) {
            sql += "and TO_CHAR(c.audit_time,'YYYY-MM-DD')= TO_CHAR(SYSDATE,'YYYY-MM-DD')";
        } else if (TimeEnum.MOUTH.getCode().equals(keyWord)) {
            sql += "and TO_CHAR(c.audit_time,'YYYY-MM') = TO_CHAR(SYSDATE,'YYYY-MM')";
        } else if (TimeEnum.YEAR.getCode().equals(keyWord)) {
            sql += "and TO_CHAR(c.audit_time,'YYYY')= TO_CHAR(SYSDATE,'YYYY')";
        } else if (TimeEnum.LAST_YEAR.getCode().equals(keyWord)) {
            sql += "and TO_CHAR(c.audit_time,'YYYY')= TO_CHAR(add_months(SYSDATE,-12),'YYYY')";
        } else if (TimeEnum.YEAR_BEFORE.getCode().equals(keyWord)) {
            sql += "and TO_CHAR(c.audit_time,'YYYY')= TO_CHAR(add_months(SYSDATE,-24),'YYYY')";
        } else if (TimeEnum.GRAND_TOTAL.equals(keyWord)) {

        }

        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    /**
     * 项目选取数量
     * @param keyWord
     * @return
     */
    public Integer projectSelectedNum(String keyWord){
        String sql =" select  " +
                " count(a.id) " +
                " from imall_project_public a " +
                " left join imall_public_audit c on a.public_audit_id = c.id " +
                " where  " +
                " a.is_deleted='0' " +
                " and c.is_adopt='1' " +
                " and (a.state = '1' or a.state = '2' or a.state = '3') " ;
        if (TimeEnum.TODAY.getCode().equals(keyWord)) {
            sql += "and TO_CHAR(a.select_time,'YYYY-MM-DD')= TO_CHAR(SYSDATE,'YYYY-MM-DD')";
        } else if (TimeEnum.MOUTH.getCode().equals(keyWord)) {
            sql += "and TO_CHAR(a.select_time,'YYYY-MM')= TO_CHAR(SYSDATE,'YYYY-MM')";
        } else if (TimeEnum.YEAR.getCode().equals(keyWord)) {
            sql += "and TO_CHAR(a.select_time,'YYYY')= TO_CHAR(SYSDATE,'YYYY')";
        } else if (TimeEnum.LAST_YEAR.getCode().equals(keyWord)) {
            sql += "and TO_CHAR(a.select_time,'YYYY')= TO_CHAR(add_months(SYSDATE,-12),'YYYY')";
        } else if (TimeEnum.YEAR_BEFORE.getCode().equals(keyWord)) {
            sql += "and TO_CHAR(a.select_time,'YYYY')= TO_CHAR(add_months(SYSDATE,-24),'YYYY')";
        }else if(TimeEnum.GRAND_TOTAL.getCode().equals(keyWord)){

        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }


    /**
     * 项目签约数量
     * @param keyWord
     * @return
     */
    public Integer signProjectNum(String keyWord){
        String sql =" select  " +
                " count(a.id) " +
                " from imall_project_public a " +
                " left join imall_public_audit c on a.public_audit_id = c.id " +
                " where  " +
                " a.is_deleted='0' " +
                " and c.is_adopt='1' " +
                " and a.state = '3'  " ;
        if(TimeEnum.TODAY.getCode().equals(keyWord)){
            sql+="and TO_CHAR(a.effect_time,'YYYY-MM-DD')= TO_CHAR(SYSDATE,'YYYY-MM-DD')";
        }
        if(TimeEnum.MOUTH.getCode().equals(keyWord)){
            sql+="and TO_CHAR(a.effect_time,'YYYY-MM')= TO_CHAR(SYSDATE,'YYYY-MM')";
        }
        if(TimeEnum.YEAR.getCode().equals(keyWord)){
            sql+="and TO_CHAR(a.effect_time,'YYYY')= TO_CHAR(SYSDATE,'YYYY')";
        }
        if(TimeEnum.LAST_YEAR.getCode().equals(keyWord)){
            sql+="and TO_CHAR(a.effect_time,'YYYY')= TO_CHAR(add_months(SYSDATE,-12),'YYYY')";
        }
        if(TimeEnum.YEAR_BEFORE.getCode().equals(keyWord)){
            sql+="and TO_CHAR(a.effect_time,'YYYY')= TO_CHAR(add_months(SYSDATE,-24),'YYYY')";
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    /**
     * 项目完结数量
     * @param keyWord
     * @return
     */
    public Integer finishProjectNum(String keyWord){
        String sql =" select  " +
                " count(a.id) " +
                " from imall_project_public a " +
                " left join imall_public_audit c on a.public_audit_id = c.id " +
                " where  " +
                " a.is_deleted='0' " +
                " and c.is_adopt='1' " +
                " and a.state = '2'  " ;
        if(TimeEnum.TODAY.getCode().equals(keyWord)){
            sql+="and TO_CHAR(a.finish_time,'YYYY-MM-DD')= TO_CHAR(SYSDATE,'YYYY-MM-DD')";
        }
        if(TimeEnum.MOUTH.getCode().equals(keyWord)){
            sql+="and TO_CHAR(a.finish_time,'YYYY-MM')= TO_CHAR(SYSDATE,'YYYY-MM')";
        }
        if(TimeEnum.YEAR.getCode().equals(keyWord)){
            sql+="and TO_CHAR(a.finish_time,'YYYY')= TO_CHAR(SYSDATE,'YYYY')";
        }
        if(TimeEnum.LAST_YEAR.getCode().equals(keyWord)){
            sql+="and TO_CHAR(a.finish_time,'YYYY')= TO_CHAR(add_months(SYSDATE,-12),'YYYY')";
        }
        if(TimeEnum.YEAR_BEFORE.getCode().equals(keyWord)){
            sql+="and TO_CHAR(a.finish_time,'YYYY')= TO_CHAR(add_months(SYSDATE,-24),'YYYY')";
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }


    /**
     * 获取最小的
     * @return
     */
    public List<ProjectPublic> getMin(){
    String sql =" select  p.* " +
            "from imall_project_public p," +
            "     imall_public_audit a," +
            "     imall_agency_item i" +
            " where p.PUBLIC_AUDIT_ID = a.ID" +
            "  and p.AGENCY_ITEM_ID = i.ID" +
            "  and a.IS_ADOPT = '1'" +
            "  and p.selection_mode = '3' " +
            "  and p.state = '0' " +
            "  and p.is_deleted = '0' " +
            "  and to_char(a.AUDIT_TIME + i.ENTRY_CLOSE + NVL(p.delay_day,'0') , 'yyyy-mm-dd hh24:mi:ss') < to_char(sysdate,'yyyy-mm-dd hh24:mi:ss')";

        List result = em.createNativeQuery(sql,ProjectPublic.class).getResultList();
        return result;
    }


    public List<ProjectPublic> getRandomProjects(){
        String sql =" select  p.* " +
                "from imall_project_public p," +
                "     imall_public_audit a," +
                "     imall_agency_item i" +
                " where p.PUBLIC_AUDIT_ID = a.ID" +
                "  and p.AGENCY_ITEM_ID = i.ID" +
                "  and a.IS_ADOPT = '1'" +
                "  and p.selection_mode = '1' " +
                "  and p.state = '0' " +
                "  and p.is_deleted = '0' " +
                "  and to_char(a.AUDIT_TIME + i.ENTRY_CLOSE + NVL(p.delay_day,'0'), 'yyyy-mm-dd hh24:mi:ss') < to_char(sysdate,'yyyy-mm-dd hh24:mi:ss')";

        List result = em.createNativeQuery(sql,ProjectPublic.class).getResultList();
        return result;
    }





}
