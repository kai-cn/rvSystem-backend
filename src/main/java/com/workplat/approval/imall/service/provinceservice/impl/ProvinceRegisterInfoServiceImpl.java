package com.workplat.approval.imall.service.provinceservice.impl;

import com.alibaba.fastjson.JSONObject;
import com.workplat.approval.imall.api.provinceapi.ProvinceLoginService;
import com.workplat.approval.imall.constant.ImallGlobal;
import com.workplat.approval.imall.entity.provinceentity.PurDeptArchives;
import com.workplat.approval.imall.service.provinceservice.ProvinceRegisterInfoService;
import com.workplat.approval.utils.RedisUtil;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import lombok.SneakyThrows;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class ProvinceRegisterInfoServiceImpl implements ProvinceRegisterInfoService {

    @Autowired
    private ProvinceLoginService provinceLoginService;

    @Autowired
    private RedisUtil redisUtil;

    private static String divisionCodeUrl = "http://www.mca.gov.cn/article/sj/xzqh/2020/20201201.html";

    /***
     *
     * @param agencyRegisterBase
     * @return
     */
    @SneakyThrows
    @Override
    public GenericResult createPurDeptArchives(AgencyRegisterBase agencyRegisterBase){

        String accessToken = "";
        try {
            accessToken  = provinceLoginService.getAccessToken();
        } catch (IOException e) {
            e.printStackTrace();
            return FailureResult.create("获取accessToken失败"+e.getMessage());
        }
        StringBuilder sb = new StringBuilder();
        sb.append(ImallGlobal.API_ADDRESS);
        sb.append(ImallGlobal.CREATE_PUR_DEPT_ARCHIVES);

        PurDeptArchives purDeptArchives = new PurDeptArchives();
        String organizationType = agencyRegisterBase.getOrganizationType();
        if("1".equals(organizationType) || "2".equals(organizationType) || "99".equals(organizationType)){
            purDeptArchives.setOrganizationType("1");
        }
        if("3".equals(organizationType) || "4".equals(organizationType)|| "5".equals(organizationType) || "6".equals(organizationType)){
            purDeptArchives.setOrganizationType("3");
        }
        purDeptArchives.setName(agencyRegisterBase.getUnitName());
        purDeptArchives.setCreditCode(agencyRegisterBase.getSocialCreditCode());
        Object imallRegisterDivisionCodeHtml = redisUtil.get("imall_division_code_html");
        if(imallRegisterDivisionCodeHtml==null){
//            String html = YsHttpUtils.doGet(divisionCodeUrl);
            //解析

        }
        purDeptArchives.setAttributionDivisionCode("361123");
        purDeptArchives.setEnterTime(new Date());
        purDeptArchives.setRegisteredDivisioncode("361123");
        purDeptArchives.setOfficeDivisionCode("361123");
        Map<String,Object> map = new HashMap<>();
        map.put("purDeptArchives",purDeptArchives);
        Map<String,Object> dataMap = new HashMap<>();
        dataMap.put("data",map);
        String s1 = JSONObject.toJSONString(dataMap);
//        System.out.println(s1);
        String url = ImallGlobal.API_ADDRESS+ImallGlobal.CREATE_PUR_DEPT_ARCHIVES+"?access_token="+accessToken;
//        String s = YsHttpUtils.doPost(url, s1);


        HttpPost httpPost = new HttpPost(url);
        CloseableHttpClient httpClient = HttpClients.createDefault();
        httpPost.addHeader("Content-Type", "application/json");
        httpPost.setEntity(new StringEntity(s1));
        CloseableHttpResponse response = httpClient.execute(httpPost);
        HttpEntity entity = response.getEntity();
        JSONObject result = JSONObject.parseObject(EntityUtils.toString(entity, "UTF-8"));
        return SuccessResult.create();
    }
}
