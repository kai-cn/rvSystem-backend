package com.workplat.imall.utils.convert.projectmanage;

import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.projectmanage.ProjectPublicAudit;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StringUtils;

import java.text.SimpleDateFormat;

public class ProjectConvert {


    /**
     * 发布表转换成实体
     * @param projectPublicVO
     * @return
     */
    public static ProjectPublic convertProjectPublicDao(ProjectPublicVO projectPublicVO) {
        ProjectPublic projectPublic = new ProjectPublic();
        BeanUtils.copyProperties(projectPublicVO, projectPublic);
        return projectPublic;
    }

    /**
     * 发布信息转换成VO
     * @param projectPublic
     * @return
     */
    public static ProjectPublicVO convertProjectPublicVO(ProjectPublic projectPublic){
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        ProjectPublicVO projectPublicVO = new ProjectPublicVO();
        BeanUtils.copyProperties(projectPublic, projectPublicVO);
        Boolean showSelectInfo = projectPublic.getShowSelectInfo();
        if(showSelectInfo != null && showSelectInfo) {
            projectPublicVO.setShowSelectInfo("1");
        }else {
            projectPublicVO.setShowSelectInfo("0");
        }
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
        }
//        else if(state.equals(StateEnum.SIGNED.getState())){
//            projectPublicVO.setStateName(StateEnum.SIGNED.getName());
//        }
        else{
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
            String reason = projectPublic.getProjectPublicAudit().getReason();
            projectPublicVO.setReason(reason);
        }else {
            projectPublicVO.setCreateTime(dateFormat.format(projectPublic.getCreateDate()));
        }

        Boolean localCompany = projectPublic.getLocalCompany();
        if (null!=localCompany){
            if(localCompany){
                projectPublicVO.setIsLocalCompany("1");
            }else {
                projectPublicVO.setIsLocalCompany("0");
            }
        }

        //显示业主名称
        if(projectPublic.getAgencyRegisterBase() != null) {
            projectPublicVO.setEntrustName(projectPublic.getAgencyRegisterBase().getUnitName());
        }
        projectPublicVO.setRemark(projectPublic.getRemark());
        return projectPublicVO;
    }

    /**
     * 附件信息转成实体
     * @param projectAnnexVO
     * @return
     */
    public static ProjectAnnex convertProjectAnnexDao(ProjectAnnexVO projectAnnexVO){
        ProjectAnnex projectAnnex = new ProjectAnnex();
        BeanUtils.copyProperties(projectAnnexVO,projectAnnex);
        return projectAnnex;
    }

    /**
     * 附件信息转成VO对象
     * @param projectAnnex
     * @return
     */
    public static ProjectAnnexVO convertProjectAnnexVO(ProjectAnnex projectAnnex){
        ProjectAnnexVO projectAnnexVO = new ProjectAnnexVO();
        BeanUtils.copyProperties(projectAnnex,projectAnnexVO);
        return projectAnnexVO;
    }


}

