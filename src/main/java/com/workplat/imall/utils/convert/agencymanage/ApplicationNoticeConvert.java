package com.workplat.imall.utils.convert.agencymanage;

import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.utils.TimeUtil;
import com.workplat.imall.vo.agencymanage.ApplicationNoticeVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;

import java.text.SimpleDateFormat;

public class ApplicationNoticeConvert {


    /**
     * 转成选取项目公告VO
     * @param projectPublic
     * @return
     */
    public static ApplicationNoticeVO convertApplicationNoticeVO(ProjectPublic projectPublic) {
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        ApplicationNoticeVO applicationNoticeVO = new ApplicationNoticeVO();
        BeanUtils.copyProperties(projectPublic, applicationNoticeVO);
        if(projectPublic.getQualification() != null) {
            applicationNoticeVO.setQualificationName(projectPublic.getQualification().getQualityName());
        }
        String selectionMode = projectPublic.getSelectionMode();
        applicationNoticeVO.setSelectionModeName(CacheDict.dictMap.get(DictionaryConstants.ZJCS_SELECT_MODE).get(selectionMode));
        applicationNoticeVO.setStartPickTime(dateTimeFormat.format(projectPublic.getProjectPublicAudit().getAuditTime()));
        applicationNoticeVO.setSignUpDeadline(TimeUtil.timeCalculation(projectPublic));
        if(StringUtils.isNotBlank(projectPublic.getQualificationLevel())) {
            applicationNoticeVO.setQualificationLevel(CacheDict.dictMap.get(DictionaryConstants.ZJCS_QUALIFICATION_LEVEL).get(projectPublic.getQualificationLevel()));
        }
        String timeUnit = projectPublic.getTimeUnit();
        if(StringUtils.isNotBlank(timeUnit)){
            applicationNoticeVO.setTimeUnit(CacheDict.dictMap.get(DictionaryConstants.ZJCS_COMPLETE_TIME_LIMIT).get(timeUnit));
        }
        AgencyItem agencyItem = projectPublic.getAgencyItem();
        if(agencyItem!=null){
            applicationNoticeVO.setAgencyItemName(agencyItem.getServiceName());
        }

        return applicationNoticeVO;
    }

}
