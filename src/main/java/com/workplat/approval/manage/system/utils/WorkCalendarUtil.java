package com.workplat.approval.manage.system.utils;

import com.workplat.approval.base.ApplicationContextFactory;
import com.workplat.approval.base.SpringContextHolder;
import com.workplat.approval.entity.WorkCalendar;
import com.workplat.approval.manage.system.WorkCalendarService;
import com.workplat.utils.DateTimeUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * @Descrption: 工作日计算工具
 * @Author: zhanghui
 * @Data: 2018/2/5  9:12
 */
public class WorkCalendarUtil {

    private WorkCalendarUtil(){}

    /**
     * 节假日集合
     */
    private static final List<Calendar> holidayList = new ArrayList<>();

    private static final Logger logger = LoggerFactory.getLogger(WorkCalendarUtil.class);

    private static void init() {

        WorkCalendarService workCalendarService = SpringContextHolder.getBean("workCalendarServiceImpl");

        Map<String,Object> params = new HashMap<>(16);
        List<WorkCalendar> workCalendars = workCalendarService.listWorkCalendar(params);

        for(WorkCalendar workCalendar : workCalendars){
            Calendar calendar = Calendar.getInstance();
            String dateStr = workCalendar.getYear() + "-" + workCalendar.getMonth() + "-" + workCalendar.getDate();
            Date formatDate = DateTimeUtils.parse(dateStr, DateTimeUtils.YYYYMD_EN);
            calendar.setTime(formatDate);
            holidayList.add(calendar);
        }

        logger.debug("holidayList长度为{}",holidayList.size());

    }

    private static void destory(){
        //清除缓存
        holidayList.clear();
    }

    /**
     * 缓存节假日集合
     */
    public static void cache() {
        WorkCalendarUtil.destory();
        WorkCalendarUtil.init();
    }

    /**
     * 时间计算
     * @param calendar 初始日期
     * @param day 工作日
     * @return
     */
    public static Calendar calculateDate(Calendar calendar,int day){

        for (int i = 0; i < day; i++) {
            //日期加1
            calendar.add(Calendar.DAY_OF_MONTH,1);
            if(checkHoliday(calendar)){
                i--;
            }
        }

        return calendar;
    }

    /**
     * 获取即办件承诺时间
     * @param calendar
     * @return
     */
    public static Calendar getJbjPromiseTime(Calendar calendar){

        String currentTime = DateTimeUtils.format(calendar.getTime(), DateTimeUtils.YYYYMMDDHHMMSS_EN);

        String promiseTimeContent = currentTime.substring(0,10) + " 23:59:59";

        Calendar promiseTime = Calendar.getInstance();
        promiseTime.setTime(DateTimeUtils.parse(promiseTimeContent, DateTimeUtils.YYYYMMDDHHMMSS_EN));
        return promiseTime;
    }

    /**
     * 检查当天是否未工作日
     * @param calendar
     * @return
     */
    public static boolean checkHoliday(Calendar calendar){

        boolean result = false;


        for(Calendar holiday : holidayList){
            if(holiday.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) && holiday.get(Calendar.MONTH) == calendar.get(Calendar.MONTH) && holiday.get(Calendar.DAY_OF_MONTH) == calendar.get(Calendar.DAY_OF_MONTH)){
                result = true;
            }
        }
        return result;
    }

    /**
     * 获取本月非工作日时间
     * @param calendar
     * @param calcDays
     * @return
     */
    public static List getHolidayList(Calendar calendar,int calcDays){

        List list = new ArrayList<>();

        Calendar start = calendar;

        Calendar end = Calendar.getInstance();
        end.add(Calendar.DAY_OF_YEAR,calcDays);

        while(start.before(end)){
            //判断当天是否为节假日
            if(checkHoliday(start)){
                list.add(DateTimeUtils.format(start.getTime(), DateTimeUtils.YYYYMMDD_EN));
            }
            start.add(Calendar.DAY_OF_YEAR,1);
        }

        return list;
    }

    /**
     * 计算两个日期间的天数
     * @param start
     * @param end
     * @return
     */
    public static List<String> calcDate(Calendar start,Calendar end){
        List<String> result = new ArrayList<>();
        //天数加1
        start.add(Calendar.DATE, 1);
        while (start.before(end)) {
            if(!checkHoliday(start)){
                result.add(DateTimeUtils.format(start.getTime(), DateTimeUtils.YYYYMMDD_EN));
            }
            start.add(Calendar.DAY_OF_MONTH,1);
        }
        return result;
    }

    /**
     * 计算某月工作日时间
     * @param month
     * @return
     */
    public static List calculateWorkDate(String month) {
        List<Calendar> workDates = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        Calendar cal = Calendar.getInstance();
        try{
            Date date = DateUtils.parseDate(month,DateTimeUtils.YYYYM_EN);
            cal.setTime(date);
        }catch (Exception e){ }
        Date searchMonth = DateTimeUtils.getBeginDayOfMonth(cal.getTime());
        calendar.setTime(searchMonth);
        int maxDate = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        int minDate = calendar.getActualMinimum(Calendar.DAY_OF_MONTH);
        //循环当月天数
        for (int i = minDate;i <= maxDate ; i++){
            Calendar saveTime = Calendar.getInstance();
            saveTime.set(Calendar.YEAR,calendar.get(Calendar.YEAR));
            saveTime.set(Calendar.MONTH,calendar.get(Calendar.MONTH));
            saveTime.set(Calendar.DAY_OF_MONTH,i);
            //判断是否为节假日，若不是加入工作日集合
            if(!WorkCalendarUtil.checkHoliday(saveTime)){
                workDates.add(saveTime);
            }
        }
        return workDates;
    }

    /**
     * 计算某个时间段的工作日时间
     * @param startTime
     * @param endTime
     * @return
     */
    public static List calculateWorkDate(String startTime,String endTime){
        List<Calendar> workDates = new ArrayList<>();
        Calendar tempStart = Calendar.getInstance();
        tempStart.setTime(DateTimeUtils.parse(startTime,DateTimeUtils.YYYYMMDD_EN));
        tempStart.add(Calendar.DAY_OF_YEAR, 1);
        Calendar tempEnd = Calendar.getInstance();
        tempEnd.setTime(DateTimeUtils.parse(endTime,DateTimeUtils.YYYYMMDD_EN));
        while (tempStart.before(tempEnd)) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(tempStart.getTime());
            //判断是否为节假日，若不是加入工作日集合
            if(!WorkCalendarUtil.checkHoliday(calendar)){
                workDates.add(calendar);
            }
            tempStart.add(Calendar.DAY_OF_YEAR, 1);
        }
        return workDates;
    }

    public static Date calculateDaysBeforeWorkDays(int days, Date date){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        for (int i = 0; i < days; i++) {
            //日期加1
            calendar.add(Calendar.DAY_OF_MONTH,-1);
            if(WorkCalendarUtil.checkHoliday(calendar)){
                i--;
            }
        }
        return calendar.getTime();

    }

}
