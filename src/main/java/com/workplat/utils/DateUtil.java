package com.workplat.utils;

import org.springframework.util.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * Author : Liao Chengya  <br>
 * Date : 2018/1/26 13:51 <br>
 * Copyright : <br>
 * Description :
 **/
public class DateUtil
{

    public interface DatePattern
    {
        /** 默认时间格式，yyyy-MM-dd HH:mm:ss */
        String DEFAULT_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";

        /** Date : yyyy-MM-dd */
        String DATE_PATTERN = "yyyy-MM-dd";

        /** Time : HH:mm:ss */
        String TIME_PATTERN = "HH:mm:ss";

        /** Date : yyyy-MM-dd */
        String DATE_PATTERN_1 = "yyyy-M-d";
    }

    /**
     * @param date  {@link LocalDateTime}
     * @param pattern nullable:空值取默认格式 yyyy-MM-dd HH:mm:ss
     * @return 转换异常未捕获
     */
    public static String dateTime2Str(LocalDateTime date, String pattern)
    {
        pattern = getDeafultPatternWhenNull(pattern);
        try {
        	return date.format(DateTimeFormatter.ofPattern(pattern));
        }catch (Exception e) {
			return "";
		}
    }
    
    public static String dateTime2Str(LocalDateTime date)
    {
        return dateTime2Str(date, DatePattern.DEFAULT_DATE_PATTERN);
    }
    
    public static String date2Str(Date date, String pattern)
    {
        pattern = getDeafultPatternWhenNull(pattern);
        try {
        	SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
        	return dateFormat.format(date);
        }catch (Exception e) {
			return "";
		}
    }

    public static String date2Str(LocalDate date, String pattern)
    {
        pattern = getDeafultPatternWhenNull(pattern);
        try {
            return date.format(DateTimeFormatter.ofPattern(pattern));
        }catch (Exception e) {
            return "";
        }
    }

    /**
     * @param dateStr
     * @param pattern nullable:空值取默认格式 yyyy-MM-dd HH:mm:ss
     */
    public static LocalDateTime str2DateTime(String dateStr, String pattern)
    {
        pattern = getDeafultPatternWhenNull(pattern);
        try {
            LocalDateTime date = null;
            if (pattern.equals(DatePattern.DATE_PATTERN)) {
                date = LocalDateTime.from(LocalDate.parse(dateStr, DateTimeFormatter.ofPattern(pattern)).atStartOfDay());
            } else {
                date = LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern(pattern));
            }
            return date;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * @param dateStr
     * @param pattern nullable:空值取默认格式 yyyy-MM-dd HH:mm:ss
     */
    public static LocalDate str2LocalDate(String dateStr, String pattern)
    {
        LocalDate data = null;
                try{
                    data = LocalDate.parse(dateStr,DateTimeFormatter.ofPattern(pattern));
                }catch (Exception e){

                }
        return data;
    }

    public static Date str2Date(String dateStr, String pattern)
    {
        pattern = getDeafultPatternWhenNull(pattern);
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
            Date date = dateFormat.parse(dateStr);
            return date;
        }catch (Exception e) {
            return null;
        }
    }

    /**
     * @param dateStr
     * @param orginalPattern nullable:空值取默认格式 yyyy-MM-dd HH:mm:ss
     * @param newPattern nullable:空值取默认格式 yyyy-MM-dd HH:mm:ss
     * @return 转换异常未捕获
     */
    public static String getFormatDateStr(String dateStr, String orginalPattern, String newPattern)
    {
        LocalDateTime date = str2DateTime(dateStr, orginalPattern);
        return dateTime2Str(date, newPattern);
    }

    /**
     * java.time.<b>LocalDateTime</b> convert to java.util.<b>Date</b>
     * @param localDateTime not null
     * @return
     */
    public static Date fromLocalDateTime(LocalDateTime localDateTime)
    {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static String getDeafultPatternWhenNull(String pattern)
    {
        if (StringUtils.isEmpty(pattern))
        {
            pattern = DatePattern.DEFAULT_DATE_PATTERN;
        }
        return pattern;
    }

    public static void main(String args[])
    {
        //System.out.println(fromLocalDateTime(LocalDateTime.now()));
    	String signDate = "2018-6-26 10:59:44";
    	try {
    		System.out.println(DateUtil.str2DateTime(signDate, "yyyy-MM-dd HH:mm:ss"));
			System.out.println(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(signDate));
			System.out.println(LocalDateTime.parse(signDate));
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
    
    /**
	 * 工具：是否满足年限（日期格式yyyy-MM-dd）
	 * 
	 * @author 于亚鑫
	 * @param fromDate 起始日期
	 * @param toDate 终止日期
	 * @param count 年限值
	 * @return
	 */
	public static boolean suitableYears(String fromDate, String toDate, int count) {
		boolean flag = false;
		String[] fromArr = fromDate.split("-");
		String fromYear = fromArr[0];
		String fromMonth = fromArr[1];
		String fromDay = fromArr[2];
		String[] toArr = toDate.split("-");
		String toYear = toArr[0];
		String toMonth = toArr[1];
		String toDay = toArr[2];
		if((Integer.parseInt(toYear) - Integer.parseInt(fromYear)) > count) {  //临界：(count==5,fromDate=="2013-12-31",toDate=="2019-01-01")，必满足
			flag = true;		
		}else if((Integer.parseInt(toYear) - Integer.parseInt(fromYear)) == count) {  //临界：(count==5,fromDate=="2014-01-01",toDate=="2019-01-01")，可能满足
			//年份满足，比较月份
			if(fromMonth.equals(toMonth)) {
				//同月，比较天
				if(fromDay.equals(toDay)) {
					//同天
					flag = true;
				}else {
					//不同天
					String f = fromDay.substring(0, 1);
					String t = toDay.substring(0, 1);
					if("0".equals(f) && !"0".equals(t)) {
						flag = true;
					}else if("0".equals(f) && "0".equals(t)) {
						if((Integer.parseInt(toDay.substring(1, 2)) - Integer.parseInt(fromDay.substring(1, 2))) > 0) {
							flag = true;
						}
					}else if(!"0".equals(f) && !"0".equals(t)) {
						if((Integer.parseInt(toDay) - Integer.parseInt(fromDay)) > 0) {
							flag = true;
						}
					}
				}
			}else {
				//不同月，比较月份
				String fm = fromMonth.substring(0, 1);
				String tm = toMonth.substring(0, 1);
				if("0".equals(fm) && !"0".equals(tm)) {
					flag = true;
				}else if("0".equals(fm) && "0".equals(tm)) {
					if((Integer.parseInt(toMonth.substring(1, 2)) - Integer.parseInt(fromMonth.substring(1, 2))) > 0) {
						flag = true;
					}
				}else if(!"0".equals(fm) && !"0".equals(tm)) {
					if((Integer.parseInt(toMonth) - Integer.parseInt(fromMonth)) > 0) {
						flag = true;
					}
				}
			}
		}//(Integer.parseInt(toYear) - Integer.parseInt(fromYear)) < count 临界：(count==5,fromDate=="2014-01-01",toDate=="2018-12-31")，必不满足
		
		return flag;
	}

}
