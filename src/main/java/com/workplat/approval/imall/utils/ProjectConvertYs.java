package com.workplat.approval.imall.utils;

import com.workplat.approval.imall.vo.ProjectPublicVOYs;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.projectmanage.ProjectPublicAudit;
import com.workplat.imall.imallenum.StateEnum;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StringUtils;

import java.text.SimpleDateFormat;

public class ProjectConvertYs {
    /**
     * 发布信息转换成VO
     * @param projectPublic
     * @return
     */
    public static ProjectPublicVOYs convertProjectPublicVO(ProjectPublic projectPublic){
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        ProjectPublicVOYs projectPublicVO = new ProjectPublicVOYs();
        BeanUtils.copyProperties(projectPublic, projectPublicVO);
        //审核状态
        ProjectPublicAudit projectPublicAudit =projectPublic.getProjectPublicAudit();
        if(!StringUtils.isEmpty(projectPublicAudit)){
            projectPublicVO.setAuditState(CacheDict.dictMap.get(DictionaryConstants.ZJCS_AUDIT_STATE).get(projectPublicAudit.getAdopt()));
        }
        projectPublicVO.setCreateTime(dateFormat.format(projectPublic.getCreateDate()));
        Qualification qualification = projectPublic.getQualification();
        if(!StringUtils.isEmpty(qualification)){
            projectPublicVO.setQualificationName(qualification.getQualityName());
            projectPublicVO.setQualificationId(qualification.getId());
        }
        //选取模式
        String selectMode = projectPublic.getSelectionMode();
        if(org.apache.commons.lang.StringUtils.isNotBlank(selectMode)){
            projectPublicVO.setSelectionModeName(CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE).get(selectMode));
        }
        //项目状态
        String state = projectPublicVO.getState();
        if(state.equals(StateEnum.IN_PROCESS.getState())){
            projectPublicVO.setStateName(StateEnum.IN_PROCESS.getName());
        }else if(state.equals(StateEnum.CLOSE_PROJECT.getState())){
            projectPublicVO.setStateName(StateEnum.CLOSE_PROJECT.getName());
        }else if(state.equals(StateEnum.WAIT_SELECT.getState())){
            projectPublicVO.setStateName(StateEnum.WAIT_SELECT.getName());
        }else if(state.equals(StateEnum.SIGNED.getState())){
            projectPublicVO.setStateName(StateEnum.SIGNED.getName());
        } else{
            projectPublicVO.setStateName(StateEnum.EXPIRE.getName());
        }
        //选取时间
        if(!StringUtils.isEmpty(projectPublic.getSelectTime())){
            projectPublicVO.setSelectTime(dateFormat.format(projectPublic.getSelectTime()));
        }
        //显示事项名称
        AgencyItem agencyItem = projectPublic.getAgencyItem();
        if(!StringUtils.isEmpty(agencyItem)){
            projectPublicVO.setAgencyItemName(agencyItem.getServiceName());
        }
        //显示发布时间
        if(projectPublic.getProjectPublicAudit()!=null){
            projectPublicVO.setCreateTime(dateFormat.format(projectPublic.getProjectPublicAudit().getAuditTime()));
        }else {
            projectPublicVO.setCreateTime(dateFormat.format(projectPublic.getCreateDate()));
        }

        Boolean localCompany = projectPublic.getLocalCompany();
        if (null!=localCompany){
            if(localCompany){
                projectPublicVO.setIsLocalCompany(true);
            }else {
                projectPublicVO.setIsLocalCompany(false);
            }
        }
        Boolean isRecordedCompany = projectPublic.getIsRecordedCompany();
        if (null!=isRecordedCompany){
            if(isRecordedCompany){
                projectPublicVO.setIsRecordedCompany(true);
            }else {
                projectPublicVO.setIsRecordedCompany(false);
            }
        }
        //显示业主名称
        if(projectPublic.getAgencyRegisterBase() != null) {
            projectPublicVO.setEntrustName(projectPublic.getAgencyRegisterBase().getUnitName());
        }
        projectPublicVO.setRemark(projectPublic.getRemark());
        projectPublicVO.setStarRating(projectPublic.getStarRating());
        if(projectPublic.getShowSelectInfo()){
            projectPublicVO.setShowSelectInfo("1");
        }else {
            projectPublicVO.setShowSelectInfo("0");
        }
        return projectPublicVO;
    }
}
