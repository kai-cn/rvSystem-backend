package com.workplat.approval.manage.system;

import com.workplat.approval.dao.BaseDao;
import com.workplat.approval.entity.WorkCalendar;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2018/2/1  16:06
 */
@Repository
public class WorkCalendarDao extends BaseDao<WorkCalendar> {

    public boolean removeWorkCalendar(String year, String month, String day){

        String hql = "from WorkCalendar x where x.year = :year and x.month = :month and x.date = :day";

        List<WorkCalendar> calendar = em.createQuery(hql).setParameter("year",year).setParameter("month",month).setParameter("day",day).getResultList();

        if(calendar.size() == 0){
            return false;
        }else{
            this.remove(calendar.get(0));
            return true;
        }
    }

    public List<String> listHoliday(int startYear, int startMonth, int endYear, int endMonth){
        String hql = "select VACATION_YEAR, VACATION_MONTH, VACATION_DATE\n" +
                "from CONF_WORK_CALENDAR\n" +
                "where VACATION_YEAR >= "+ startYear + " and VACATION_MONTH >= " + startMonth +
                "and VACATION_YEAR <= "+ endYear + " and VACATION_MONTH <= " + endMonth;

        List calendar = em.createNativeQuery(hql).getResultList();
        List<String> resultList = new ArrayList<>();
        for(Object o : calendar){
            Object[] obj = (Object[]) o;
            String year = obj[0].toString();
            String month = obj[1].toString();
            String date = obj[2].toString();
            String holidayDate = year + "-" + (month.length() == 1 ? "0" + month : month) + "-" + (date.length() == 1 ? "0" + date : date);
            resultList.add(holidayDate);
        }
        return resultList;

    }

    public List<String> newListHoliday(int startYear, int startMonth, int endYear, int endMonth){
        String hql = "select VACATION_YEAR, VACATION_MONTH, VACATION_DATE " +
                "from CONF_WORK_CALENDAR " +
                "where ((to_number(VACATION_YEAR) = " + startYear + " and to_number(VACATION_MONTH) >= " +  startMonth + ") or (to_number(VACATION_YEAR) > " + startYear + ")) " +
                "and ((to_number(VACATION_YEAR) = " + endYear + " and to_number(VACATION_MONTH) <= " + endMonth + ") or (to_number(VACATION_YEAR) < " + endYear + "))";

        List calendar = em.createNativeQuery(hql).getResultList();
        List<String> resultList = new ArrayList<>();
        for(Object o : calendar){
            Object[] obj = (Object[]) o;
            String year = obj[0].toString();
            String month = obj[1].toString();
            String date = obj[2].toString();
            String holidayDate = year + "-" + (month.length() == 1 ? "0" + month : month) + "-" + (date.length() == 1 ? "0" + date : date);
            resultList.add(holidayDate);
        }
        return resultList;

    }
}
