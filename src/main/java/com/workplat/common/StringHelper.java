package com.workplat.common;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
public class StringHelper {

	public static int objectToInt(Object o){
		int i = 0;
		String s = null2String(o);
		try{
			i = Integer.parseInt(s);
		}catch(Exception e){
			i = 0;
		}
		return i;
	}

	public static String null2String(Object obj){
		if(obj==null){
			return "";
		}
		String str = "";
		try{
			str = ""+obj;
		}catch(Exception e){
			return "";
		}
		return str;
	}

	public static String fillStr(Object o,Object s,boolean back,int len){
		String str = null2String(o);
		if(str.length()<len){
			String f = "";
			for(int i=0;i<len-str.length();i++){
				f += s;
			}
			if(back){
				str = str+f;
			}else{
				str = f+str;
			}
		}
		return str;
	}

	public static boolean isAdult(String cardNo){
		boolean b = false;
		cardNo = null2String(cardNo);
		//320522198904019282
		try{
			if(cardNo.length()==18){
		        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		        Date update = sdf.parse(cardNo.substring(6, 14));
		        Calendar calendar = Calendar.getInstance();
		        calendar.setTime(update);
		        calendar.add(Calendar.YEAR, 18);
		        Calendar today = Calendar.getInstance();
		        b = today.after(calendar);
			}
		}catch(Exception e){
			log.info(e.toString());
		}
		return b;
	}

	public static String append(Object source,Object append){
		return append(source, append, ",");
	}
	public static String append(Object source,Object append,Object split){
		String sourceStr = null2String(source);
		String appendStr = null2String(append);
		String splitStr = null2String(split);
		if("".equals(sourceStr)){
			sourceStr = appendStr;
		}else{
			sourceStr += splitStr+appendStr;
		}
		return sourceStr;
	}

	public static String getRandNum(int charCount) {
        String charValue = "";
        for (int i = 0; i < charCount; i++) {
            char c = (char) (randomInt(0, 10) + '0');
            charValue += String.valueOf(c);
        }
        return charValue;
    }
	public static int randomInt(int from, int to) {
        Random r = new Random();
        return from + r.nextInt(to - from);
    }

	public static List<String> arrayToList(String[] array){
		List<String> list = new ArrayList<>();
		if(array!=null&&array.length>0) {
			for(String str:array) {
				if(!StringUtils.isEmpty(str)) {
					list.add(str);
				}
			}
		}
		return list;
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
	 * a加b，保留2位小数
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
}
