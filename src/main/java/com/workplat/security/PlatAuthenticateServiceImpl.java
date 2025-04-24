package com.workplat.security;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.workplat.approval.base.SessionModel;
import com.workplat.cache.CacheOrg;
import com.workplat.common.Constants;
import com.workplat.utils.RMCUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * @Desc 用户认证对接太仓RMC
 * @ClassName PlatAuthenticateServiceImpl
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/7/4 19:06
 * @Version 1.0
 */
@Service
public class PlatAuthenticateServiceImpl implements IPlatAuthenticateService {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public AccessToken login(String loginName, String password) throws RuntimeException {

        String token = "";
        long exprise;

        String result = RMCUtils.authenticateBase(loginName, password);
        JSONObject json = JSON.parseObject(result);
        if (json.getBoolean(Constants.COMMONS_SIGN_SUCCESS)) {
            token = json.getString("token");
        } else {
            throw new RuntimeException(json.getString("token"));
        }

        return AccessToken.builder().token(token).build();
    }

    @Override
    public AccessToken loginByUserId(String userId) throws RuntimeException {
        String token = "";
        String result = null;
        try {
            result = RMCUtils.ssoLogin(userId);
            JSONObject jsonObject = JSON.parseObject(result);
            if (jsonObject.getBoolean(Constants.COMMONS_SIGN_SUCCESS)) {
                token = jsonObject.getString("token");
            } else {
                throw new RuntimeException(jsonObject.getString("token"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return AccessToken.builder().token(token).build();
    }

    @Override
    public SessionModel getPrincipals(String accessToken) throws RuntimeException {
        SessionModel sessionModel = null;
        String result = RMCUtils.ssoInfo(accessToken);
        JSONObject ssoToken = JSON.parseObject(result);
        if (ssoToken.getBoolean(Constants.COMMONS_SIGN_SUCCESS)) {
            JSONObject ssoInfo = ssoToken.getJSONObject("ssoInfo");
            sessionModel = convert(ssoInfo);
            CacheOrg.orgMap.put(sessionModel.getId(), sessionModel);
        } else {
            throw new RuntimeException(ssoToken.getString("errorMsg"));
        }
        return sessionModel;
    }

    @Override
    public SessionModel getPrincipalsBySsoId(String ssoid) throws RuntimeException {
        SessionModel sessionModel = null;
        String result = RMCUtils.userInfo(ssoid);
        JSONObject json = JSON.parseObject(result);
        if (json.getBoolean(Constants.COMMONS_SIGN_SUCCESS)) {
            JSONObject dataJson = json.getJSONObject("data");
            sessionModel = convert(dataJson);
            CacheOrg.orgMap.put(sessionModel.getId(), sessionModel);
        } else {
            throw new RuntimeException(json.getString("message"));
        }
        return sessionModel;
    }

    @Override
    public void logout(String accessToken) throws RuntimeException {

    }

    @Override
    public void updatePassword(String ssoid, String password) {
        String result = RMCUtils.passwordForceUpdate(ssoid, password);
        JSONObject json = JSON.parseObject(result);
        if (!json.getBoolean(Constants.COMMONS_SIGN_SUCCESS)) {
            throw new RuntimeException(json.getString("errorMsg"));
        }
    }

    /**
     * session转换
     *
     * @param json
     * @return
     */
    private SessionModel convert(JSONObject json) {
        SessionModel model = new SessionModel();
        model.setName(json.getString("name") == null ? "" : json.getString("name"));
        model.setLoginname(json.getString("loginname") == null ? "" : json.getString("loginname"));
        model.setCreateTime(System.currentTimeMillis());
        model.setId(json.getString("id") == null ? "" : json.getString("id"));
        model.setBureauName(json.getString("bureauName") == null ? "" : json.getString("bureauName"));
        model.setBureauId(json.getString("bureauId") == null ? "" : json.getString("bureauId"));
        model.setDeptName(json.getString("deptName") == null ? "" : json.getString("deptName"));
        model.setDeptId(json.getString("deptId") == null ? "" : json.getString("deptId"));
        if (json.containsKey("bureauCode")) {
            model.setBureauCode(json.getString("bureauCode") == null ? "" : json.getString("bureauCode"));
            if (StringUtils.isNotBlank(json.getString("bureauCode"))) {
                logger.debug("{}", json.getString("bureauCode"));
                model.setBureauArea(CacheOrg.bureauArea.get(json.getString("bureauCode")));
            }
        }
        // 优先获取mobile，再获取telphone
        model.setMobile(json.getString("mobile") == null ? (json.getString("telphone") == null ? "" : json.getString("telphone")) : json.getString("mobile"));
        model.setTitle(json.getString("duty") == null ? "" : json.getString("duty"));
        //add by zhanghui - 2018 07-20 添加人员考勤设备ID
        model.setAttendanceId(json.get("attendanceId") == null ? "" : json.getString("attendanceId"));
        //添加人员头像
        model.setLogo(json.getString("icon") == null ? "/resources/global/images/icon-portal-user.png" : json.getString("icon"));
        if (StringUtils.isBlank(json.getString("icon"))) {
            model.setLogo("/resources/global/images/icon-portal-user.png");
        } else {
            model.setLogo(json.getString("icon"));
        }
        model.setDeptPhone(!json.containsKey("officephone") ? "" : json.getString("officephone"));
        model.setDescription(!json.containsKey("description") ? "" : json.getString("description"));
        model.setIdNumber(json.get("idnum") == null ? "" : json.getString("idnum"));
        //获得行政审批局部门的id，用于登录时判断用户是否是否属于当前系统下面(这边获得的id是整个树节点获得的逗号分割的字符串)
        model.setApprovalAreaId(json.getString("hierarchy") == null ? "" : json.getString("hierarchy"));
        model.setDn(json.getString("dn") == null?"":json.getString("dn"));
        return model;
    }

    @Override
    public SessionModel getUserInfoByAttendanceId(String attendanceId, String bureauCode) throws Exception {
        SessionModel sessionModel = null;
        String result = RMCUtils.userInfoWithAttendanceId(attendanceId, bureauCode);
        JSONObject json = JSON.parseObject(result);
        if (json.size() > 0 && json.getBoolean(Constants.COMMONS_SIGN_SUCCESS)) {
            JSONObject dataJson = json.getJSONArray("data").getJSONObject(0);
            sessionModel = convert(dataJson);
        } else if (json.size() == 0) {
            throw new Exception("未查到数据！");
        } else {
            throw new RuntimeException(json.getString("message"));
        }
        return sessionModel;
    }

    @Override
    public SessionModel getUserInfoByLoginName(String loginName) throws Exception {
        SessionModel sessionModel = null;
        String result = RMCUtils.userInfoWithLoginName(loginName);
        if (JSONArray.parseArray(result).size() == 0) {
            throw new Exception("未查到数据！");
        }
        JSONObject json = JSONArray.parseArray(result).getJSONObject(0);
        if (json.size() > 0) {
            sessionModel = convert(json);
        } else if (json.size() == 0) {
            throw new Exception("未查到数据！");
        } else {
            throw new RuntimeException(json.getString("message"));
        }
        return sessionModel;
    }

    @Override
    public SessionModel getUserInfoByMobileNumber(String mobileNumber) throws Exception {
        SessionModel sessionModel = null;
        String result = RMCUtils.userInfoByMobile(mobileNumber);
        JSONObject jsonObject = JSON.parseObject(result);
        if (jsonObject.size() == 0) {
            throw new Exception("未查到数据！");
        } else if (jsonObject.containsKey("error")) {
            throw new RuntimeException(jsonObject.getString("message"));
        }
        sessionModel = convert(jsonObject);
        return sessionModel;
    }

    @Override
    public void unlockUser(String userId){
        String result = RMCUtils.unlockUser(userId);
        JSONObject json = JSON.parseObject(result);
        if (!json.getBoolean(Constants.COMMONS_SIGN_SUCCESS)) {
            throw new RuntimeException(json.getString("errorMsg"));
        }
    }
}
