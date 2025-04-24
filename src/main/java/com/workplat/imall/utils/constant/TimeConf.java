package com.workplat.imall.utils.constant;

import java.text.SimpleDateFormat;

public class TimeConf {

    /**
     * 至今格式（以天为单位）
     * YTD : year to date
     * MTD : month to date
     * DTD : day to date
     */
    public static final String TO = "";
    /**
     * and前一个大单位，and后小单位
     * YAD : year and day
     * MAD : month and day
     * YAM : year and month
     */
    public static final String AND = "";
    /**
     * _	underscore	下划线
     * /	slash	斜线
     * -	hyphen	连字符
     * :	colon 	冒号
     */
    public static final String SYMBOL = "";

    /**
     * 空格字符
     */
    public static final String BLANK = " ";

    /**
     * 下划线字符
     */
    public static final String UNDERSCORE = "_";

    public static final String DAY = "dd";
    public static final String MONTH = "MM";
    public static final String YEAR = "yyyy";
    public static final String YTD_HYPHEN = "yyyy-MM-dd";
    public static final String MTD_HYPHEN = "MM-dd";
    public static final String YAD_HYPHEN = "yyyy-dd";
    public static final String YAM_HYPHEN = "yyyy-MM";
    public static final String YTD_SLASH = "yyyy/MM/dd";
    public static final String YTD_UNDERSCORE = "yyyy_MM_dd";
    public static final String YTD_COLON = "yyyy:MM:dd";
    public static final String HTS_TWELVE_HOUR_CLOCK_COLON = "hh:mm:ss";
    public static final String HTS_TWENTY_FOUR_HOUR_CLOCK_COLON = "HH:mm:ss";
    public static final String HTS_TWENTY_FOUR_HOUR_CLOCK_UNDERSCORE = "HH_mm_ss";

    public static final SimpleDateFormat YTD_HYPHEN_FORMAT = new SimpleDateFormat(YTD_HYPHEN);
    public static final SimpleDateFormat YAM_HYPHEN_FORMAT = new SimpleDateFormat(YAM_HYPHEN);
    public static final SimpleDateFormat DAY_FORMAT = new SimpleDateFormat(DAY);
    public static final SimpleDateFormat MONTH_FORMAT = new SimpleDateFormat(MONTH);
    public static final SimpleDateFormat YEAR_FORMAT = new SimpleDateFormat(YEAR);
    public static final SimpleDateFormat YTS_GENERAL_TWELVE_FORMAT = new SimpleDateFormat(YTD_HYPHEN.concat(BLANK).concat(HTS_TWELVE_HOUR_CLOCK_COLON));
    public static final SimpleDateFormat YTS_GENERAL_TWENTY_FOUR_FORMAT = new SimpleDateFormat(YTD_HYPHEN.concat(BLANK).concat(HTS_TWENTY_FOUR_HOUR_CLOCK_COLON));


}
