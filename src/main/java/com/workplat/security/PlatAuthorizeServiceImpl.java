package com.workplat.security;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.workplat.common.Constants;
import com.workplat.utils.RMCUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Desc 资源权限认证
 * @ClassName PlatAuthorizeServiceImpl
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/7/9 14:50
 * @Version 1.0
 */
@Service
public class PlatAuthorizeServiceImpl implements IPlatAuthorizeService {

    protected Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${site.url}")
    private String SITE_URL;

    @Override
    public List<PlatResourcePermission> getAuthorizedPermission(String ssoid, String resourceId) {
        List<PlatResourcePermission> permissions = new ArrayList<>();
        String result = RMCUtils.getResourcePermit(ssoid, resourceId);
        JSONObject json = JSON.parseObject(result);
        if(json.getBoolean(Constants.COMMONS_SIGN_SUCCESS)){
            JSONArray permitJson = json.getJSONArray("permits");
            permissions = convert(permitJson);
        }else{
            throw new RuntimeException("调用RMC发生异常"+json.getString("error"));
        }
        return permissions;
    }

    @Override
    public List<PlatResourcePermission> getApplicationPermission(String ssoid) {
        List<PlatResourcePermission> permissions = new ArrayList<>();
        String result = RMCUtils.applicationPermit(ssoid);
        JSONObject json = JSON.parseObject(result);
        if(json.getBoolean(Constants.COMMONS_SIGN_SUCCESS)){
            JSONArray permitJson = json.getJSONArray("permits");
            permissions = convert(permitJson);
        }else{
            throw new RuntimeException("调用RMC发生异常"+json.getString("error"));
        }

        return permissions;
    }

    @Override
    public boolean hasRole(String ssoid, String groupId) {
        boolean role = false;
        String result = RMCUtils.hasGroupMember(ssoid, groupId);
        JSONObject json = JSON.parseObject(result);
        if(json.getBoolean(Constants.COMMONS_SIGN_SUCCESS)){
            role = json.getBoolean("result");
        }else{
            throw new RuntimeException();
        }
        return role;
    }

    @Override
    public boolean hasPermission(String ssoid, String groupCode) {
        return RMCUtils.hasGroupPermission(ssoid, groupCode);
    }


    /**
     * 资源栏目转换
     * @param permits
     * @return
     */
    protected List<PlatResourcePermission> convert(JSONArray permits){

        List<PlatResourcePermission> permissions = new ArrayList<>();
        for(int i =0 ; i < permits.size();i++){
            JSONObject json = permits.getJSONObject(i);
            permissions.add(PlatResourcePermission.builder()
                    .name(json.getString("name"))
                    .level(json.getIntValue("level"))
                    .modular(json.getString("ecode"))
                    .url(json.getString("href").replace("_siteurl",SITE_URL).replace("${bdc_url}",SITE_URL))
                    .sort(json.getString("sort"))
                    .pId(json.getString("pId"))
                    .id(json.getString("id"))
                    .ecode(json.getString("ecode"))
                    .icon(json.getString("icon"))
                    .target(json.getString("target"))
                    .build());
        }
        return permissions;
    }
}
