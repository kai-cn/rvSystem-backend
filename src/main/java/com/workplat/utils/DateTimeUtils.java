package com.workplat.utils;

import lombok.extern.slf4j.Slf4j;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * @author 陆燚恺
 * @ClassName DateTimeUtils
 * @Description 日期时间工具类
 * @Date 2020/11/25 9:38 上午
 * @Version 1.0.0
 **/
@Slf4j
public class DateTimeUtils {

    private DateTimeUtils() {
    }

    /**
     * MM-dd
     */
    public static final String MMDD_EN = "MM-dd";
    /**
     * HH:mm:ss
     */
    public static final String HHMMSS_EN = "HH:mm:ss";
    /**
     * yyyy-MM-dd
     */
    public static final String YYYYMM_EN = "yyyy-MM";

    public static final String YYYYM_EN = "yyyy-M";
    /**
     * yyyy-M-d
     */
    public static final String YYYYMD_EN = "yyyy-M-d";
    /**
     * yyyy-MM-dd
     */
    public static final String YYYYMMDD_EN = "yyyy-MM-dd";
    /**
     * yyyy-MM-dd HH
     */
    public static final String YYYYMMDDHH_EN = "yyyy-MM-dd HH";
    /**
     * yyyy-MM-dd HH:mm
     */
    public static final String YYYYMMDDHHMM_EN = "yyyy-MM-dd HH:mm";
    /**
     * yyyy-MM-dd HH:mm:ss
     */
    public static final String YYYYMMDDHHMMSS_EN = "yyyy-MM-dd HH:mm:ss";

    /**
     * yyyyMMddHHmmss
     */
    public static final String YYYYMMDDHHMMSS_NOTCHAR_EN = "yyyyMMddHHmmss";
    /**
     * yyyyMMddHHmmssSSSSSS
     */
    public static final String YYYYMMDDHHMMSSSSSSSS_NOTCHAR_EN = "yyyyMMddHHmmssSSSSSS";

    /**
     * MM月-dd日
     */
    public static final String MMDD_CN = "MM月dd日";
    /**
     * HH时mm分ss秒
     */
    public static final String HHMMSS_CN = "HH时mm分ss秒";
    /**
     * yyyy年MM月
     */
    public static final String YYYYMM_CN = "yyyy年MM月";
    /**
     * yyyy年M月d日
     */
    public static final String YYYYMD_CN = "yyyy年M月d日";
    /**
     * yyyy年MM月dd日
     */
    public static final String YYYYMMDD_CN = "yyyy年MM月dd日";
    /**
     * yyyy年MM月dd日HH时
     */
    public static final String YYYYMMDDHH_CN = "yyyy年MM月dd日HH时";
    /**
     * yyyy年MM月dd日HH时mm分
     */
    public static final String YYYYMMDDHHMM_CN = "yyyy年MM月dd日HH时mm分";
    /**
     * yyyy年MM月dd日HH时mm分ss秒
     */
    public static final String YYYYMMDDHHMMSS_CN = "yyyy年MM月dd日HH时mm分ss秒";


    /**
     * 根据日期格式获取当前时间
     *
     * @param pattern 日期格式
     * @return
     */
    public static String getTime(String pattern) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 格式化日期为字符串
     *
     * @param date    date
     * @param pattern 格式
     * @return 日期字符串
     */
    public static String format(Date date, String pattern) {
        Calendar dateCal = Calendar.getInstance();
        dateCal.setTime(date);
        Instant instant = dateCal.toInstant();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        return localDateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 解析字符串日期为Date
     *
     * @param dateStr 日期字符串
     * @param pattern 格式
     * @return Date
     */
    public static Date parse(String dateStr, String pattern) {
        LocalDateTime localDateTime;
        try {
            localDateTime = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern(pattern));
        } catch (Exception e) {
            localDateTime = LocalDateTime.of(LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(pattern)), LocalTime.MIN);
        }
        Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
        return Date.from(instant);
    }

    /**
     * 获取当天开始时间字符串
     *
     * @param pattern 时间格式
     * @return
     */
    public static String getStartTimeStr(String pattern) {
        return LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 获取当天结束时间字符串
     *
     * @param pattern 时间格式
     * @return
     */
    public static String getEndTimeStr(String pattern) {
        return LocalDateTime.of(LocalDate.now(), LocalTime.MAX).format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 获取某个日期的开始时间
     *
     * @param date
     * @return
     */
    public static Date getDayStartTime(Date date) {
        LocalDate day = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(LocalDateTime.of(day, LocalTime.MIN).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取某个日期的结束时间
     *
     * @param date
     * @return
     */
    public static Date getDayEndTime(Date date) {
        LocalDate day = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(LocalDateTime.of(day, LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取给予日期的月份的第一天
     *
     * @param date 日期
     * @return
     */
    public static Date getBeginDayOfMonth(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(localDate.with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取给予日期的月份的第一天
     *
     * @param dateStr
     * @return
     */
    public static Date getBeginDayOfMonth(String dateStr) {
        Date date = parse(dateStr, YYYYMMDDHHMMSS_EN);
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(localDate.with(TemporalAdjusters.firstDayOfMonth()).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取给予日期的月份的最后一天
     *
     * @param date
     * @return
     */
    public static Date getEndDayOfMonth(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(LocalDateTime.of(localDate.with(TemporalAdjusters.lastDayOfMonth()), LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取给予日期的月份的最后一天
     *
     * @param dateStr
     * @return
     */
    public static Date getEndDayOfMonth(String dateStr) {
        Date date = parse(dateStr, YYYYMMDDHHMMSS_EN);
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(LocalDateTime.of(localDate.with(TemporalAdjusters.lastDayOfMonth()), LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取给予日期的年份的第一天
     *
     * @param date 日期
     * @return
     */
    public static Date getFirstDayOfYear(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(localDate.with(TemporalAdjusters.firstDayOfYear()).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取给予日期的年份的最后一天
     *
     * @param date
     * @return
     */
    public static Date getEndDayOfYear(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(LocalDateTime.of(localDate.with(TemporalAdjusters.lastDayOfYear()), LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取当前日期所属周的每一天
     *
     * @param dateStr
     * @return
     */
    public static List<String> getDateToWeek(String dateStr) {
        Date date = parse(dateStr, YYYYMMDD_EN);
        List<String> dateWeekList = new ArrayList<>();
        String time = "";
        //count 用来存取与当天日期的相差数
        int count = 0;
        for (int i = 1; i < 8; i++) {
            //新建日历
            Calendar cal = Calendar.getInstance();
            //在日历中找到当前日期
            cal.setTime(date);
            //当前日期是本周第几天，默认按照中国习惯星期一为一周的第一天(末尾的+1的由来)
            count = -cal.get(Calendar.DAY_OF_WEEK) + 1;
            //循环。当天与本周周一到周日相差的天数
            cal.add(Calendar.DATE, count + i);
            //转化格式
            time = format(cal.getTime(), YYYYMMDD_EN);
            //存入list
            dateWeekList.add(time);
        }
        return dateWeekList;
    }

    /**
     * 获取当前日期所属周的每一天
     *
     * @param dateStr
     * @return
     */
    public static List<String> getDateToMonth(String dateStr) {
        List list = new ArrayList();
        Calendar aCalendar = Calendar.getInstance(Locale.CHINA);
        aCalendar.setTime(parse(dateStr, YYYYMMDD_EN));
        int year = aCalendar.get(Calendar.YEAR);//年份
        int month = aCalendar.get(Calendar.MONTH) + 1;//月份
        int day = aCalendar.getActualMaximum(Calendar.DATE);
        for (int i = 1; i <= day; i++) {
            String aDate = null;
            if (month < 10 && i < 10) {
                aDate = String.valueOf(year) + "-0" + month + "-0" + i;
            }
            if (month < 10 && i >= 10) {
                aDate = String.valueOf(year) + "-0" + month + "-" + i;
            }
            if (month >= 10 && i < 10) {
                aDate = String.valueOf(year) + "-" + month + "-0" + i;
            }
            if (month >= 10 && i >= 10) {
                aDate = String.valueOf(year) + "-" + month + "-" + i;
            }

            list.add(aDate);
        }
        return list;
    }

    /**
     * 获取本周的开始时间
     *
     * @param dateStr
     * @return
     */
    public static String getWeekStart(String dateStr) {
        // 当周开始时间
        Calendar currentDate = Calendar.getInstance();
        currentDate.setTime(parse(dateStr, YYYYMMDD_EN));
        currentDate.setFirstDayOfWeek(Calendar.MONDAY);
        currentDate.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        return format(currentDate.getTime(), YYYYMMDD_EN);
    }

    /**
     * 获取本周的结束时间
     *
     * @param dateStr
     * @return
     */
    public static String getWeekEnd(String dateStr) {
        // 当周结束时间
        Calendar currentDate = Calendar.getInstance();
        currentDate.setTime(parse(dateStr, YYYYMMDD_EN));
        currentDate.setFirstDayOfWeek(Calendar.MONDAY);
        currentDate.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        return format(currentDate.getTime(), YYYYMMDD_EN);
    }

    /**
     * 获取当前日期前N周和后N周的区间列表
     *
     * @param dateStr
     * @return
     */
    public static List<String> getWeeks(String dateStr, Integer prev, Integer next) {
        Date date = parse(dateStr.split("~")[0], YYYYMMDD_EN);
        List<String> dateWeekList = new ArrayList<>();
        for (int i = prev; i <= next; i++) {
            dateWeekList.add(getWeekStart(format(getDaysBeforeDate(date, -i * 7), YYYYMMDD_EN)) + "~" + getWeekEnd(format(getDaysBeforeDate(date, -i * 7), YYYYMMDD_EN)));
        }
        return dateWeekList;
    }

    public static List<String> getMonths(String dateStr, Integer prev, Integer next) {
        Date date = parse(dateStr + "-01", YYYYMMDD_EN);
        List<String> dateMonthList = new ArrayList<>();
        for (int i = prev; i <= next; i++) {
            Calendar calendar = Calendar.getInstance();//得到Calendar实例
            calendar.setTime(date);
            calendar.add(Calendar.MONTH, i);
            dateMonthList.add(format(calendar.getTime(), YYYYMM_EN));
        }
        return dateMonthList;
    }

    /**
     * 获取给予日期的n天前
     *
     * @param date
     * @return
     */
    public static Date getDaysBeforeDate(Date date, long days) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(LocalDateTime.of(localDate, LocalTime.MIN).minusDays(days).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取给予日期的n天后
     *
     * @param date
     * @return
     */
    public static Date getDaysAfterDate(Date date, long days) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(LocalDateTime.of(localDate, LocalTime.MIN).plusDays(days).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取当前时间的前N个月的第一天
     *
     * @param date
     * @param month
     * @return
     */
    public static Date getBeforeMonthFirstDay(Date date, long month) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(localDate.with(TemporalAdjusters.firstDayOfMonth()).minusMonths(month).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取当前时间的前N个月的最后一天
     *
     * @param date
     * @param month
     * @return
     */
    public static Date getBeforeMonthEndDay(Date date, long month) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(LocalDateTime.of(localDate.with(TemporalAdjusters.lastDayOfMonth()), LocalTime.MAX).minusMonths(month).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取当前季度
     */
    public static Integer getQuarter(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int month = c.get(c.MONTH) + 1;
        int quarter = 0;
        if (month >= 1 && month <= 3) {
            quarter = 1;
        } else if (month >= 4 && month <= 6) {
            quarter = 2;
        } else if (month >= 7 && month <= 9) {
            quarter = 3;
        } else {
            quarter = 4;
        }
        return quarter;
    }

    /**
     * 获取某季度的第一天和最后一天
     *
     * @param num
     * @return
     */
    public static String[] getCurrQuarter(int num) {
        String[] s = new String[2];
        String str = "";
        // 设置本年的季
        Calendar quarterCalendar = null;
        switch (num) {
            case 1: // 本年到现在经过了一个季度，在加上前4个季度
                quarterCalendar = Calendar.getInstance();
                quarterCalendar.set(Calendar.MONTH, 3);
                quarterCalendar.set(Calendar.DATE, 1);
                quarterCalendar.add(Calendar.DATE, -1);
                str = format(quarterCalendar.getTime(), YYYYMMDD_EN);
                s[0] = str.substring(0, str.length() - 5) + "01-01";
                s[1] = str;
                break;
            case 2: // 本年到现在经过了二个季度，在加上前三个季度
                quarterCalendar = Calendar.getInstance();
                quarterCalendar.set(Calendar.MONTH, 6);
                quarterCalendar.set(Calendar.DATE, 1);
                quarterCalendar.add(Calendar.DATE, -1);
                str = format(quarterCalendar.getTime(), YYYYMMDD_EN);
                s[0] = str.substring(0, str.length() - 5) + "04-01";
                s[1] = str;
                break;
            case 3:// 本年到现在经过了三个季度，在加上前二个季度
                quarterCalendar = Calendar.getInstance();
                quarterCalendar.set(Calendar.MONTH, 9);
                quarterCalendar.set(Calendar.DATE, 1);
                quarterCalendar.add(Calendar.DATE, -1);
                str = format(quarterCalendar.getTime(), YYYYMMDD_EN);
                s[0] = str.substring(0, str.length() - 5) + "07-01";
                s[1] = str;
                break;
            case 4:// 本年到现在经过了四个季度，在加上前一个季度
                quarterCalendar = Calendar.getInstance();
                str = format(quarterCalendar.getTime(), YYYYMMDD_EN);
                s[0] = str.substring(0, str.length() - 5) + "10-01";
                s[1] = str.substring(0, str.length() - 5) + "12-31";
                break;
        }
        return s;
    }

    /**
     * 格式化时间显示格式   xx天xx小时
     *
     * @param timeMillis 时间戳
     * @return
     */
    public static String formatTimeMills(long timeMillis) {
        String timeMillsString = "";
        if (timeMillis != 0) {
            long day = timeMillis / (1000 * 60 * 60 * 24);
            long hour = (timeMillis / (1000 * 60 * 60) - day * 24);
            long min = ((timeMillis / (60 * 1000)) - day * 24 * 60 - hour * 60);
            long s = (timeMillis / 1000 - day * 24 * 60 * 60 - hour * 60 * 60 - min * 60);
            if (day > 0) {
                timeMillsString = day + "天" + hour + "小时" + min + "分" + s + "秒";
            } else if (day == 0 && hour > 0) {
                timeMillsString = hour + "小时" + min + "分" + s + "秒";
            } else {
                timeMillsString = min + "分" + s + "秒";
            }
        }
        return timeMillsString;
    }

    /**
     * 比较时间大小
     *
     * @param time1
     * @param time2
     * @return
     */
    public static int compare(String time1, String time2) {
        Date date1 = parse(time1, YYYYMMDDHHMMSS_EN);
        Date date2 = parse(time2, YYYYMMDDHHMMSS_EN);
        if (date1.getTime() - date2.getTime() < 0) {
            return -1;
        } else if (date1.getTime() - date2.getTime() == 0) {
            return 0;
        }
        return 1;
    }

    /**
     * 比较时间大小
     *
     * @param date1
     * @param time2
     * @return
     */
    public static int compare(Date date1, String time2) {
        Calendar aCalendar = Calendar.getInstance(Locale.CHINA);
        Date date2 = parse(time2, YYYYMMDD_EN);
        if (date1.getTime() - date2.getTime() < 0) {
            return -1;
        } else if (date1.getTime() - date2.getTime() == 0) {
            return 0;
        }
        return 1;
    }

    /**
     * 获得当前月的开始时间
     *
     * @param pattern 格式化标准
     * @return
     */
    public static String getCurrentMonthStartTime(String pattern) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.MONTH, 0); //获取当前月第一天
        c.set(Calendar.DAY_OF_MONTH, 1); //设置为1号,当前日期既为本月第一天
        c.set(Calendar.HOUR_OF_DAY, 0); //将小时至0
        c.set(Calendar.MINUTE, 0); //将分钟至0
        c.set(Calendar.SECOND, 0); //将秒至0
        c.set(Calendar.MILLISECOND, 0); //将毫秒至0
        return format(c.getTime(), pattern);
    }

    /**
     * 获得当前月份的结束时间
     *
     * @param pattern 格式化标准
     * @return
     */
    public static String getCurrentMonthEndTime(String pattern) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH)); //获取当前月最后一天
        c.set(Calendar.HOUR_OF_DAY, 23); //将小时至23
        c.set(Calendar.MINUTE, 59); //将分钟至59
        c.set(Calendar.SECOND, 59); //将秒至59
        c.set(Calendar.MILLISECOND, 999); //将毫秒至999
        return format(c.getTime(), pattern);
    }


}
