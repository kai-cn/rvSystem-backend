package com.workplat.project.utils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author 顾俊杰
 * @ClassName StringUtil
 * @Description
 * @Date 2019/11/12 17:33
 * @Version 1.0.0
 **/
public class StringUtil {

    public static boolean isEmpty(String str)
    {
        return null == str || str.isEmpty();
    }

    public static boolean isNotEmpty(String str)
    {
        return !isEmpty(str);
    }

    public static boolean hasLength(CharSequence str)
    {
        return str != null && str.length() > 0;
    }

    public static boolean hasText(CharSequence str)
    {
        if (!hasLength(str))
        {
            return false;
        }
        else
        {
            int strLen = str.length();

            for (int i = 0; i < strLen; ++i)
            {
                if (!Character.isWhitespace(str.charAt(i)))
                {
                    return true;
                }
            }

            return false;
        }
    }

    public static String trimNull(Object obj)
    {
        if (null == obj)
        {
            return "";
        }

        return obj.toString();
    }
    /**
     * 在源对象前添加对象直到满足长度
     * @param o	源对象
     * @param s 目标对象
     * @param length 长度
     * @return
     */
    public static String fillFront(Object o,char s,int length) {
        String os = trimNull(o);
        int osLength = os.length();
        if(osLength>=length) {
            return os;
        }else {
            for(int i=0;i<length-osLength;i++) {
                os = s + os;
            }
            return os;
        }
    }

    /**
     * 在源对象后添加对象直到满足长度
     * @param o	源对象
     * @param s 目标对象
     * @param length 长度
     * @return
     */
    public static String fillBehind(Object o,char s,int length) {
        String os = trimNull(o);
        int osLength = os.length();
        if(osLength>=length) {
            return os;
        }else {
            for(int i=0;i<length-osLength;i++) {
                os += s;
            }
            return os;
        }
    }

    /**
     * a除以b，保留2位小数
     * @param a
     * @param b
     * @return
     */
    public static String divide(String a,String b) {
        DecimalFormat decimalFormat=new DecimalFormat("0.00");
        double aa = 0;
        try {
            aa = Double.parseDouble(a);
        }catch (Exception e) {
        }
        double bb = 0;
        try {
            bb = Double.parseDouble(b);
        }catch (Exception e) {
        }
        return decimalFormat.format(aa/bb);
    }

    public static String divide(String a,String b,int scale) {
        String s = "";
        for(int i=0;i<scale;i++) {
            s+="0";
        }
        DecimalFormat decimalFormat=new DecimalFormat("0."+s);
        double aa = 0;
        try {
            aa = Double.parseDouble(a);
        }catch (Exception e) {
        }
        double bb = 0;
        try {
            bb = Double.parseDouble(b);
        }catch (Exception e) {
        }
        return decimalFormat.format(aa/bb);
    }
    /**
     * a减b，保留2位小数
     * @param a
     * @param b
     * @return
     */
    public static String minus(String a,String b) {
        DecimalFormat decimalFormat=new DecimalFormat("0.00");
        double aa = 0;
        try {
            aa = Double.parseDouble(a);
        }catch (Exception e) {
        }
        double bb = 0;
        try {
            bb = Double.parseDouble(b);
        }catch (Exception e) {
        }
        return decimalFormat.format(aa-bb);
    }
    /**
     * a加b，保留两位小数
     * @param a
     * @param b
     * @return
     */
    public static String plus(String a,String b) {
        DecimalFormat decimalFormat=new DecimalFormat("0.00");
        double aa = 0;
        try {
            aa = Double.parseDouble(a);
        }catch (Exception e) {
        }
        double bb = 0;
        try {
            bb = Double.parseDouble(b);
        }catch (Exception e) {
        }
        return decimalFormat.format(aa+bb);
    }

    public static String append(Object source,Object append){
        return append(source, append, ",");
    }
    public static String append(Object source,Object append,Object split){
        String sourceStr = trimNull(source);
        String appendStr = trimNull(append);
        String splitStr = trimNull(split);
        if("".equals(sourceStr)){
            sourceStr = appendStr;
        }else{
            sourceStr += splitStr+appendStr;
        }
        return sourceStr;
    }

    public static List<String> getStringsByPatterns(String sourceStr) {
        List<String> resultList = new ArrayList<>();
        if (sourceStr.contains(",")) {
            resultList = Arrays.asList(sourceStr.split("\\s*\\,\\s*"));
        } else if (sourceStr.contains("，")) {
            resultList = Arrays.asList(sourceStr.split("\\s*，\\s*"));
        } else if (sourceStr.contains("、")) {
            resultList = Arrays.asList(sourceStr.split("\\s*、\\s*"));
        } else if (sourceStr.contains("|")) {
            resultList = Arrays.asList(sourceStr.split("\\s*\\|\\s*"));
        } else if (sourceStr.contains(" ")) {
            resultList = Arrays.asList(sourceStr.split("\\s+"));
        } else {
            resultList.add(sourceStr);
        }
        return new ArrayList<>(resultList);
    }
    /**
     * 字符串集合转成sql in
     * @param list
     * @return
     */
    public static String toSqlIn(List<String> list) {
        String l = "";
        if(list!=null&&!list.isEmpty()) {
            for(String i:list) {
                if(StringUtil.isEmpty(l)) {
                    l += "'"+i+"'";
                }else {
                    l += ",'"+i+"'";
                }
            }
            return l;
        }
        return StringUtil.isEmpty(l)?"''":l;
    }
    /**
     * 切割字符串
     * @param str	原始字符串
     * @param len	切割长度
     * @param frontFlag	是否是切割前面
     * @return
     */
    public static String cutStr(String str,int len,boolean frontFlag) {
        str = StringUtil.trimNull(str);
        if(str.length()>len) {
            if(frontFlag) {
                return str.substring(len, str.length());
            }else {
                return str.substring(0,str.length()-len);
            }
        }else {
            return str;
        }
    }

}
