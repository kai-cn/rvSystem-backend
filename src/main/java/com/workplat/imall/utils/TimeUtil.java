package com.workplat.imall.utils;

import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.entity.projectmanage.ProjectPublicAudit;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;
import org.apache.commons.lang.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * 处理时间的工具类
 */
public class TimeUtil {

    /**
     * 报名截止时间=项目审核通过时间+事项中指定的天数+推迟时间
     * @param projectPublic
     * @return
     */
    public static String timeCalculation(ProjectPublic projectPublic){
        String days = "";
        AgencyItem agencyItem = projectPublic.getAgencyItem();
        ProjectPublicAudit projectPublicAudit = projectPublic.getProjectPublicAudit();
        if(projectPublicAudit == null){
            return days;
        }
        Date date = projectPublicAudit.getAuditTime();
        String entryClose;
        if(agencyItem!=null && StringUtils.isNotBlank(entryClose = agencyItem.getEntryClose())){
            days = entryClose;
        }
        int addDay = 0;
        if(StringUtils.isNotBlank(days)){
            addDay = Integer.parseInt(days);
        }
        //如果存在推迟时间
        String delayDay = projectPublic.getDelayDay();
        if(StringUtils.isNotBlank(delayDay)){
            addDay = addDay+Integer.parseInt(delayDay);
        }
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.add(calendar.DATE,addDay);
        Date newDate = calendar.getTime();
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        String dateStr = dateTimeFormat.format(newDate);
        return dateStr;
    }

    /**
     * 报名截止时间=项目审核时间+事项中指定的天数(返回date类型)
     * @param projectPublic
     * @return
     */
    public static Date timeCalculationDate(ProjectPublic projectPublic){
        Date date = projectPublic.getProjectPublicAudit().getAuditTime();
        AgencyItem agencyItem = projectPublic.getAgencyItem();
        String days = "";
        String entryClose;
        if(agencyItem!=null && org.apache.commons.lang.StringUtils.isNotBlank(entryClose = agencyItem.getEntryClose())){
            days = entryClose;
        }
        int addDay = 0;
        if(StringUtils.isNotBlank(days)){
            addDay = Integer.parseInt(days);
        }
        //如果存在推迟时间
        String delayDay = projectPublic.getDelayDay();
        if(StringUtils.isNotBlank(delayDay)){
            addDay = addDay+Integer.parseInt(delayDay);
        }
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.add(calendar.DATE,addDay);
        Date newDate = calendar.getTime();
        return newDate;
    }

    /**
     * 报名截止时间=项目审核时间+事项中指定的天数
     * @param projectPublic
     * @return
     */
    public static String timeCalculationStr(ProjectPublic projectPublic){
        String days = projectPublic.getAgencyItem().getEntryClose();
        Date date = projectPublic.getProjectPublicAudit().getAuditTime();
        int addDay = 0;
        if(StringUtils.isNotBlank(days)){
            addDay = Integer.parseInt(days);
        }
        //如果存在推迟时间
        String delayDay = projectPublic.getDelayDay();
        if(StringUtils.isNotBlank(delayDay)){
            addDay = addDay+Integer.parseInt(delayDay);
        }
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.add(calendar.DATE,addDay);
        Date newDate = calendar.getTime();
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH");
        String dateStr = dateTimeFormat.format(newDate);
        return dateStr;
    }

    /**
     * 报名截止时间=项目审核时间+事项中指定的天数
     * @param projectPublicVO
     * @return
     */
    public static String timeCalculationStr(ProjectPublicVO projectPublicVO){
        String days = projectPublicVO.getRegistTimeLimit();
        Date date = projectPublicVO.getPublishTime();
        int addDay = 0;
        if(StringUtils.isNotBlank(days)){
            addDay = Integer.parseInt(days);
        }
        //如果存在推迟时间
        String delayDay = projectPublicVO.getDelayTime();
        if(StringUtils.isNotBlank(delayDay)){
            addDay = addDay+Integer.parseInt(delayDay);
        }
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(date);
        calendar.add(calendar.DATE,addDay);
        Date newDate = calendar.getTime();
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd");
        String dateStr = dateTimeFormat.format(newDate);
        return dateStr;
    }

}
