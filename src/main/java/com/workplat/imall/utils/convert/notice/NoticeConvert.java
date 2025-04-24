package com.workplat.imall.utils.convert.notice;


import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.utils.TimeUtil;
import com.workplat.imall.vo.notice.ProjectRequireDetailVO;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StringUtils;

import java.text.SimpleDateFormat;

public class NoticeConvert {


    /**
     * 将项目信息转成项目需求公告详情
     * @param projectPublic
     * @return
     */
    public static ProjectRequireDetailVO convertLoginInfoVO(ProjectPublic projectPublic){
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        ProjectRequireDetailVO projectRequireDetailVO = new ProjectRequireDetailVO();
        BeanUtils.copyProperties(projectPublic.getAgencyRegisterBase(),projectRequireDetailVO);
        BeanUtils.copyProperties(projectPublic,projectRequireDetailVO);
        Qualification qualification = projectPublic.getQualification();
        if(!StringUtils.isEmpty(qualification)){
            projectRequireDetailVO.setQualificationName(qualification.getQualityName());
        }
        String qualificationLevel = projectPublic.getQualificationLevel();
        if(org.apache.commons.lang.StringUtils.isNotBlank(qualificationLevel)){
            projectRequireDetailVO.setQualificationLevel(CacheDict.dictMap.get(DictionaryConstants.ZJCS_QUALIFICATION_LEVEL).get(qualificationLevel));
        }
        String selectMode = projectPublic.getSelectionMode();
        if(org.apache.commons.lang.StringUtils.isNotBlank(selectMode)){
            projectRequireDetailVO.setSelectionMode(CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE).get(selectMode));
        }
        String timeUnit = projectPublic.getTimeUnit();
        if(org.apache.commons.lang.StringUtils.isNotBlank(timeUnit)){
            projectRequireDetailVO.setTimeUnit(CacheDict.dictMap.get(DictionaryConstants.ZJCS_COMPLETE_TIME_LIMIT).get(timeUnit));
        }
        AgencyItem agencyItem = projectPublic.getAgencyItem();
        if(!StringUtils.isEmpty(agencyItem)){
            projectRequireDetailVO.setAgencyItemName(agencyItem.getServiceName());
        }
        projectRequireDetailVO.setDeadline(TimeUtil.timeCalculation(projectPublic));
        projectRequireDetailVO.setReleaseTime(dateTimeFormat.format(projectPublic.getProjectPublicAudit().getAuditTime()));
        return projectRequireDetailVO;
    }

}
