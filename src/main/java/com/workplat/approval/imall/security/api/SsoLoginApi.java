package com.workplat.approval.imall.security.api;


import com.alibaba.fastjson.JSONObject;
import com.workplat.approval.imall.security.AesUtil;
import com.workplat.approval.imall.security.JxAuthenticateConstant;
import com.workplat.approval.imall.security.JxAuthenticateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.Base64Utils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping(value = "/api/jxkxsfrz/login")
@Slf4j
public class SsoLoginApi {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 网上申报单点登录
     *
     * @param ticket
     * @return
     */
    @RequestMapping(value = "/ssoCallBack")
    public void ssoCallBack(String ticket, String gotourl, HttpServletResponse response) throws IOException {
        gotourl = new String(Base64Utils.decodeFromString(gotourl));
        log.info("可信回调地址：{}", gotourl);
        //根据用户获取access_token
        JSONObject accessTokenInfo = JxAuthenticateUtils.getAccessToken(ticket);
        if(JxAuthenticateConstant.API_CODE_SUCCESS.equals(accessTokenInfo.getString("retcode"))){
            JSONObject json = accessTokenInfo.getJSONObject("data");
            String accessToken = json.getString("token");
            String usertype = json.getString("usertype");
            JSONObject userInfo = new JSONObject();
            if("1".equals(usertype))
            {
                userInfo = JxAuthenticateUtils.getUserInfo2(accessToken);
            }
            else if("2".equals(usertype)){
                userInfo = JxAuthenticateUtils.getUserInfo(accessToken);
            }
            //  测试用 正式要改成 getUserInfo
//            JSONObject userInfo = JxAuthenticateUtils.getUserInfo2(accessToken);
//            JSONObject userInfo = JxAuthenticateUtils.getUserInfo(accessToken);
            if(JxAuthenticateConstant.API_CODE_SUCCESS.equals(userInfo.get("retcode").toString())){
                log.info("可信用户信息：{}", userInfo.toJSONString());
                redisTemplate.opsForValue().set(JxAuthenticateUtils.getRedisAccessToken(accessToken),
                        userInfo.toJSONString(),30, TimeUnit.MINUTES);
                response.sendRedirect(gotourl + "?accessToken="
                        + AesUtil.encrypt(accessToken,JxAuthenticateConstant.app.APPWORD) + "&userType=" + usertype);
            }else{
                log.error("可信获取用户信息失败：{}", userInfo.toJSONString());
                response.sendRedirect(gotourl + "?retcode="
                        + userInfo.get("retcode").toString()+"&msg="
                        + new String(Base64Utils.encode(userInfo.getString("msg").getBytes(StandardCharsets.UTF_8))));
            }
        }
        else{
            log.error("可信获取access_token失败：{}", accessTokenInfo.toJSONString());
            response.sendRedirect(gotourl + "?retcode="
                    + accessTokenInfo.get("retcode").toString()+"&msg="
                    + new String(Base64Utils.encode(accessTokenInfo.getString("msg").getBytes(StandardCharsets.UTF_8))));
        }
    }
}
