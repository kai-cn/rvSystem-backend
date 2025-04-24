package com.workplat.imall.utils;

import com.workplat.imall.entity.Qualification;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public class JsonUtil {
    /**
     * 封装资质类别
     * @param qualifications
     * @return
     */
    public static JSONArray qualificationToJson( List<Qualification> qualifications,HttpServletRequest request){
        JSONArray array = new JSONArray();
        JSONObject json = new JSONObject();
        for (Qualification qualification: qualifications) {
            if(qualification.getLevelOne()){
                json.put("pId",null);
                json.put("id",qualification.getLevelCode());
                json.put("name",qualification.getQualityName());
                json.put("icon", request.getContextPath() + "/resources/global/images/organization.png");
            }else{
                //获取层级数
                Integer level = qualification.getLevel();
                String levelCode = qualification.getLevelCode();
                //截取作为和上级的levelCode比较的依据
                //如果是第二层就截取前4位如果是第三层就截取前8位以此类推
                String pId = levelCode.substring(0,level*4);
                json.put("pId",pId);
                json.put("id",qualification.getLevelCode());
                json.put("name",qualification.getQualityName());
                json.put("icon", request.getContextPath() + "/resources/global/images/organization.png");
            }
            array.add(json);

        }
        return array;
    }


    /**
     * 封装资质类别
     * @param qualifications
     * @return
     */
    public static JSONArray serviceTypeJson( List<Qualification> qualifications,HttpServletRequest request){
        JSONArray array = new JSONArray();
        JSONObject json = new JSONObject();
        qualifications.forEach(e->{
            if(e.getLevelOne()){
                json.put("pId",null);
                json.put("id",e.getId());
                json.put("name",e.getQualityName());
                json.put("icon", request.getContextPath() + "/resources/global/images/organization.png");
            }
            array.add(json);
        });
        return array;
    }



}
