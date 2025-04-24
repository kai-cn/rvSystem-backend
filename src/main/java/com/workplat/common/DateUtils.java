package com.workplat.common;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

/**
 * DateUtils
 *
 * @author zhuxiao
 * @description 电子证照工具类
 * @date 2020/9/25
 */
public class DateUtils {

    private static Logger logger = LoggerFactory.getLogger(DateUtils.class);
    private static final String DEFAULT_FORMATE_YMDHMS = "yyyy-MM-dd HH:mm:ss";
    private static final String FORMATE_YMD = "yyyy-MM-dd";

    public static String getFormateDateString(Date date, String pattern) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
            return dateFormat.format(date);
        } catch (Exception e) {
            logger.info(e.getMessage());
        }
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat(DEFAULT_FORMATE_YMDHMS);
            return dateFormat.format(date);
        } catch (Exception e) {
            logger.info(e.getMessage());
            return "";
        }
    }

    public static String getDefaultFormate(Date date) {
        return getFormateDateString(date, DEFAULT_FORMATE_YMDHMS);
    }

    public static String getCurrentDate() {
        return getFormateDateString(new Date(), FORMATE_YMD);
    }

    public static String getCurrentDateTime() {
        return getFormateDateString(new Date(), DEFAULT_FORMATE_YMDHMS);
    }

    public static String getFormateDateString(String dateStr, String pattern) {
        try {
            Date date = DateFormat.getDateInstance().parse(dateStr);
            SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
            return dateFormat.format(date);
        } catch (Exception e) {
            logger.info(e.getMessage());
            return "";
        }
    }

    public static String getStartTimeStr() {
        return LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(DateTimeFormatter.ofPattern(DEFAULT_FORMATE_YMDHMS));
    }

    public static String getEndTimeStr() {
        return LocalDateTime.of(LocalDate.now(), LocalTime.MAX).format(DateTimeFormatter.ofPattern(DEFAULT_FORMATE_YMDHMS));
    }

    /**
     * 获取今天开始时间
     */
    public static Date getStartTime() {
        Calendar todayStart = Calendar.getInstance();
        todayStart.set(Calendar.HOUR, 0);
        todayStart.set(Calendar.MINUTE, 0);
        todayStart.set(Calendar.SECOND, 0);
        todayStart.set(Calendar.MILLISECOND, 0);
        return todayStart.getTime();
    }

    /**
     * 获取今天结束时间
     */
    public static Date getEndTime() {
        Calendar todayEnd = Calendar.getInstance();
        todayEnd.set(Calendar.HOUR, 23);
        todayEnd.set(Calendar.MINUTE, 59);
        todayEnd.set(Calendar.SECOND, 59);
        todayEnd.set(Calendar.MILLISECOND, 999);
        return todayEnd.getTime();
    }

    /**
     * 获取本周开始日期
     *
     * @param now
     * @return
     */
    public static Date getBeginDayOfWeek(Date now) {

        if (now == null) {
            return null;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        int dayofweek = calendar.get(Calendar.DAY_OF_WEEK);
        if (dayofweek == 1) {
            dayofweek += 7;
        }
        calendar.add(Calendar.DATE, 2 - dayofweek);

        return getDayStartTime(calendar.getTime());
    }

    /**
     * 获取本周结束日期
     *
     * @return
     */
    public static Date getEndDayOfWeek(Date now) {

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(getBeginDayOfWeek(now));
        calendar.add(Calendar.DAY_OF_WEEK, 6);
        Date weekEndSta = calendar.getTime();
        return getDayEndTime(weekEndSta);
    }

    /**
     * 获取某个日期的开始时间
     *
     * @param d
     * @return
     */
    public static Timestamp getDayStartTime(Date d) {
        Calendar calendar = Calendar.getInstance();
        if (null != d) {
            calendar.setTime(d);
        }
        calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return new Timestamp(calendar.getTimeInMillis());
    }

    /**
     * 获取某个日期的结束时间
     *
     * @param d
     * @return
     */
    public static Timestamp getDayEndTime(Date d) {
        Calendar calendar = Calendar.getInstance();
        if (null != d) {
            calendar.setTime(d);
        }
        calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH), 23, 59, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return new Timestamp(calendar.getTimeInMillis());
    }

    /**
     * 获取本月的开始时间
     *
     * @param now
     * @return
     */
    public static Date getBeginDayOfMonth(Date now) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(getNowYear(now), getNowMonth(now) - 1, 1);
        return getDayStartTime(calendar.getTime());
    }


    /**
     * 获取本月结束时间
     *
     * @param now
     * @return
     */
    public static Date getEndDayOfMonth(Date now) {
        Calendar calendar = Calendar.getInstance();
        int day = calendar.getActualMaximum(Calendar.DATE);
        calendar.set(getNowYear(now), getNowMonth(now) - 1, day);
        return getDayEndTime(calendar.getTime());
    }

    /**
     * 获取本年度开始时间
     *
     * @param now
     * @return
     */
    public static Date getBeginDayOfYear(Date now) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, getNowYear(now));
        calendar.set(Calendar.MONTH, Calendar.JANUARY);
        calendar.set(Calendar.DATE, 1);
        return getDayStartTime(calendar.getTime());
    }

    /**
     * 获取本年度结束时间
     *
     * @param now
     * @return
     */
    public static Date getEndDayOfYear(Date now) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, getNowYear(now));
        calendar.set(Calendar.MONTH, Calendar.DECEMBER);
        calendar.set(Calendar.DATE, 31);
        return getDayEndTime(calendar.getTime());
    }

    /**
     * 获取当年
     *
     * @param now
     * @return
     */
    public static Integer getNowYear(Date now) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        return calendar.get(Calendar.YEAR);
    }

    /**
     * 获取本月是哪一个月
     *
     * @param date
     * @return
     */
    public static int getNowMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return calendar.get(Calendar.MONTH) + 1;
    }

    /**
     * 获取该月的第一天
     *
     * @param year
     * @param month
     * @return
     */
    public static String getFirstDayOfMonth(int year, int month) {
        Calendar cal = Calendar.getInstance();
        //设置年份
        cal.set(Calendar.YEAR, year);
        //设置月份
        cal.set(Calendar.MONTH, month - 1);
        //获取某月最小天数
        int firstDay = cal.getMinimum(Calendar.DATE);
        //设置日历中月份的最小天数
        cal.set(Calendar.DAY_OF_MONTH, firstDay);
        //格式化日期
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATE_YMD);
        return sdf.format(cal.getTime()) + " 00:00:00";
    }

    /**
     * 获取该月的最后一天
     *
     * @param year
     * @param month
     * @return
     */
    public static String getLastDayOfMonth(int year, int month) {
        Calendar cal = Calendar.getInstance();
        //设置年份
        cal.set(Calendar.YEAR, year);
        //设置月份
        cal.set(Calendar.MONTH, month - 1);
        //获取某月最大天数
        int lastDay = cal.getActualMaximum(Calendar.DATE);
        //设置日历中月份的最大天数
        cal.set(Calendar.DAY_OF_MONTH, lastDay);
        //格式化日期
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATE_YMD);
        return sdf.format(cal.getTime()) + " 23:59:59";
    }

    /**
     * 判断当前时间是否在[startTime, endTime]区间，注意时间格式要一致
     *
     * @param nowTime   当前时间
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return
     * @author jqlin
     */
    public static boolean isEffectiveDate(Date nowTime, Date startTime, Date endTime) {
        if (nowTime.getTime() == startTime.getTime()
                || nowTime.getTime() == endTime.getTime()) {
            return true;
        }

        Calendar date = Calendar.getInstance();
        date.setTime(nowTime);

        Calendar begin = Calendar.getInstance();
        begin.setTime(startTime);

        Calendar end = Calendar.getInstance();
        end.setTime(endTime);

        if (date.after(begin) && date.before(end)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 当前季度的开始时间
     *
     * @return
     */
    public static String  getCurrentQuarterStartTime() {
        Calendar c = Calendar.getInstance();
        String now = "";
        int currentMonth = c.get(Calendar.MONTH);
        try {
            if (currentMonth >= 1 && currentMonth <= 3) {
                c.set(Calendar.MONTH, 1);
            } else if (currentMonth >= 4 && currentMonth <= 6) {
                c.set(Calendar.MONTH, 3);
            } else if (currentMonth >= 7 && currentMonth <= 9) {
                c.set(Calendar.MONTH, 4);
            } else if (currentMonth >= 10 && currentMonth <= 12) {
                c.set(Calendar.MONTH, 9);
            }
            c.set(Calendar.DATE, 1);
            now = getFormateDateString(c.getTime(), FORMATE_YMD) + " 00:00:00";
        } catch (Exception e) {
            logger.info(e.getMessage());
        }
        return now;
    }

    /**
     * 当前季度的结束时间
     *
     * @return
     */
    public static String getCurrentQuarterEndTime() {
        Calendar c = Calendar.getInstance();
        int currentMonth = c.get(Calendar.MONTH) + 1;
        String now = "";
        try {
            if (currentMonth >= 1 && currentMonth <= 3) {
                c.set(Calendar.MONTH, 2);
                c.set(Calendar.DATE, 31);
            } else if (currentMonth >= 4 && currentMonth <= 6) {
                c.set(Calendar.MONTH, 5);
                c.set(Calendar.DATE, 30);
            } else if (currentMonth >= 7 && currentMonth <= 9) {
                c.set(Calendar.MONTH, 8);
                c.set(Calendar.DATE, 30);
            } else if (currentMonth >= 10 && currentMonth <= 12) {
                c.set(Calendar.MONTH, 11);
                c.set(Calendar.DATE, 31);
            }
            now = getFormateDateString(c.getTime(), FORMATE_YMD) + " 23:59:59";
        } catch (Exception e) {
            logger.info(e.getMessage());
        }
        return now;
    }

}
