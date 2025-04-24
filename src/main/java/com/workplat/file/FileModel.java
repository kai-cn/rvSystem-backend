package com.workplat.file;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.workplat.common.StringHelper;
import org.springframework.util.StringUtils;

public class FileModel {

	private JSONArray jsonArray = new JSONArray();

	public FileModel(String fileString){
		fileString = StringHelper.null2String(fileString);
		if(!StringUtils.isEmpty(fileString)){
			String[] fileArray = fileString.split(",");
			for(String file:fileArray){
				String[] x = file.split("/");
				if(x.length>0){
					JSONObject jsonObject = new JSONObject();
					jsonObject.put("fileName", x[x.length-1]);
					jsonObject.put("fullName", file);
					jsonArray.add(jsonObject);
				}
			}
		}
	}

	public JSONArray toArray(){
		return jsonArray;
	}

}
