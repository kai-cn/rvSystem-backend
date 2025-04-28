package com.workplat.approval.manage.system;

import com.workplat.approval.entity.WorkCalendar;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Descrption: 工作日历
 * @Author: zhanghui
 * @Data: 2018/2/2  13:41
 */
public interface WorkCalendarService {

    /**
     * 添加日历
     * @param calendar
     */
    void addWorkCalendar(WorkCalendar calendar);

    /**
     *
     * @param year
     * @param month
     * @param day
     */
    boolean removeWorkCalendar(String year,String month,String day);

    /**
     * 工作日历集合
     * @param param
     * @return
     */
    List<WorkCalendar> listWorkCalendar(Map<String,Object> param);

    /**
     * 日历集合
     * @param param
     * @return
     */
    int countWorkCalendar(Map<String,Object> param);

    /**
     * 节假日集合（yyyy-MM-dd)
     * @param startTime
     * @param endTime
     * @return
     */
    List<String> listHoliday(Date startTime, Date endTime);

    /**
     * 节假日集合（yyyy-MM-dd)
     * @param startTime
     * @param endTime
     * @return
     */
    List<String> newListHoliday(Date startTime, Date endTime);
}
