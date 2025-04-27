package com.workplat.approval.imall.api.provinceapi;

import com.alibaba.fastjson.JSONObject;
import com.workplat.approval.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class ProvinceLoginService {

    private static String BASE_URL = "http://10.161.145.152/zjcs-app";

    private static Map<String,Object> appLoginMap = new HashMap<String,Object>(){{
        put("app_key","pIHiMJfiDxsArTN");
        put("app_secret","SneFYgtQPShrUOF");
        put("account","jxsr_ysx_api");
        put("password","EZCjxGpHbXUrXuM");
    }};

    private static String ACCESS_TOKEN_KEY = "PROVINCE_ZJCS_ACCESS_TOKEN";
    private static Long TIME_OUT_SECONDS = 86100L;

    private final RedisUtil redisUtil;

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取access_token
     * */
    public String getAccessToken() throws IOException {
        String accessToken = (String) redisUtil.get(ACCESS_TOKEN_KEY);
        if(!StringUtils.isEmpty(accessToken)){
            return accessToken;
        }
        accessToken = loginProvince();
        redisTemplate.opsForValue().set(ACCESS_TOKEN_KEY,accessToken,TIME_OUT_SECONDS, TimeUnit.SECONDS);
        return accessToken;
    }

    /**
     * 省里接口获取access_token
     * */
    private static String loginProvince() throws IOException {
        String params = JSONObject.toJSONString(appLoginMap);
        String url = BASE_URL+"/security/login";
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpPost httpPost = new HttpPost(url);
        httpPost.addHeader("Content-Type", "application/json");
        httpPost.setEntity(new StringEntity(params));
        CloseableHttpResponse response = httpClient.execute(httpPost);
        HttpEntity entity = response.getEntity();
        JSONObject result = JSONObject.parseObject(EntityUtils.toString(entity, "UTF-8"));
        String accessToken = result.getString("access_token");
        return accessToken;
    }

}
