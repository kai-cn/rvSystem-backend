package com.workplat.approval.manage.system.impl;

import com.workplat.approval.entity.WorkCalendar;
import com.workplat.approval.manage.system.WorkCalendarDao;
import com.workplat.approval.manage.system.WorkCalendarService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2018/2/2  13:44
 */
@Service
@Transactional
public class WorkCalendarServiceImpl implements WorkCalendarService {

    @Resource
    private WorkCalendarDao workCalendarDao;

    @Override
    public void addWorkCalendar(WorkCalendar calendar) {
        workCalendarDao.save(calendar);
    }

    @Override
    public boolean removeWorkCalendar(String year, String month, String day) {
        return workCalendarDao.removeWorkCalendar(year,month,day);
    }


    @Override
    public List<WorkCalendar> listWorkCalendar(Map<String, Object> param) {
        return workCalendarDao.queryForList(param);
    }

    @Override
    public int countWorkCalendar(Map<String, Object> param) {
        return workCalendarDao.queryForCount(param);
    }

    @Override
    public List<String> listHoliday(Date startTime, Date endTime) {
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(startTime);
        Calendar endCal = Calendar.getInstance();
        endCal.setTime(endTime);
        return workCalendarDao.listHoliday(startCal.get(Calendar.YEAR), startCal.get(Calendar.MONTH) + 1, endCal.get(Calendar.YEAR), endCal.get(Calendar.MONTH) + 1);
    }

    @Override
    public List<String> newListHoliday(Date startTime, Date endTime) {
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(startTime);
        Calendar endCal = Calendar.getInstance();
        endCal.setTime(endTime);
        return workCalendarDao.newListHoliday(startCal.get(Calendar.YEAR), startCal.get(Calendar.MONTH) + 1, endCal.get(Calendar.YEAR), endCal.get(Calendar.MONTH) + 1);
    }
}
