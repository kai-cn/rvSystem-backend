package com.workplat.approval.file.service.impl;

import com.workplat.approval.commons.GUID;
import com.workplat.common.CommonEnum.XmlDataTypeEnum;
import com.workplat.common.DateUtils;
import com.workplat.common.xml.XmlData;
import com.workplat.common.xml.XmlDataUtils;
import org.apache.commons.lang.ArrayUtils;
import org.springframework.web.context.ContextLoader;

import java.io.File;

public class FileUtils {

	private static final String chars = "abcdefghijklmnopqrstuvwxyz";
	/**
	 * 随机获取存储文件路径
	 * 2017/03/01/A-Z/
	 * @return
	 */
	public static String getRandomFilePath(){
		FileProperties properties = (FileProperties) ContextLoader.getCurrentWebApplicationContext().getBean("fileProperties");
		String currentDate = DateUtils.getCurrentDate();
		String y = currentDate.split("-")[0];//2017
		String m = currentDate.split("-")[1];//01
		String d = currentDate.split("-")[2];//01
		String w = String.valueOf(chars.charAt((int)(Math.random() * 26))).toUpperCase();//A
		String filePath = properties.getRootPath()+File.separator+y+File.separator+m+File.separator+d+File.separator+w+File.separator;
		File file = new File(filePath);
		if(!file.exists()){
			file.mkdirs();
		}
		return filePath;
	}
	/**
	 * 转换文件大小单位
	 * @param size
	 * @return
	 */
	public static String getFileSize(long size){
		long kb = 1024;
        long mb = kb * 1024;
        long gb = mb * 1024;

        if (size >= gb) {
            return String.format("%.1f GB", (float) size / gb);
        } else if (size >= mb) {
            float f = (float) size / mb;
            return String.format(f > 100 ? "%.0f MB" : "%.1f MB", f);
        } else if (size >= kb) {
            float f = (float) size / kb;
            return String.format(f > 100 ? "%.0f KB" : "%.1f KB", f);
        } else
            return String.format("%d B", size);
	}
	/**
	 * spring的filetype转换
	 * @param springFileType
	 * @return
	 */
	public static String getFileTypeBySpring(String springFileType){
		String result = "unknown";
		XmlData xmlData = XmlDataUtils.getXmlDataByValueOfDataName(springFileType, XmlDataTypeEnum.SPRINGFILETYPE.getValue());
		if(xmlData!=null){
			result = xmlData.getAttrA();
		}
		return result;
	}

	public static String getRandomFileName(String fileName){
		String newFileName = "";
		String fileCode = new GUID().toString();
		int i = fileName.lastIndexOf(".");
		if(i>-1){
			newFileName = fileCode+"."+fileName.substring(i+1);
		}else{
			newFileName = fileCode;
		}
		return newFileName;
	}
	/**
	 * 是否是图片
	 * @param imallFileType
	 * @return
	 */
	public static boolean isPicture(String imallFileType){
		String[] pictures = new String[]{"jpg","bmp","png","gif"};
		return ArrayUtils.contains(pictures, imallFileType);
	}

}
