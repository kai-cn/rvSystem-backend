package com.workplat.portal.login;

import com.workplat.approval.base.PropertiesLoader;
import com.workplat.approval.base.SessionModel;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.entity.UserLoginRecord;
import com.workplat.approval.exception.BusinessException;
import com.workplat.approval.plugins.UserLoginRecordService;
import com.workplat.common.Constants;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.security.AccessToken;
import com.workplat.security.IPlatAuthenticateService;
import com.workplat.utils.RMCUtils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Base64Utils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * PortalLoginController
 * @description 平台登陆认证
 * @author zhuxiao
 * @date 2019/2/26 9:29
 */
@Controller
@RequestMapping(value = "/login/")
public class PortalLoginController extends BaseWebController {

    protected static final String PROP_NAME = "web-conf.properties";
    protected static PropertiesLoader propertiesLoader = new PropertiesLoader(PROP_NAME);

    @Resource
    private UserLoginRecordService userLoginRecordService;
    @Autowired
    IPlatAuthenticateService authenticateService;

    @Value("${zwfw.area.code}")
    private String siteCode;

    /**
     * 兼容性提示标签
     *
     * @param model
     * @return
     */
    @RequestMapping(value = "/tips")
    public String tips(Model model, HttpServletRequest request) {
        return "/layout/portal_guide_tips";
    }

    /**
     * 平台登录
     *
     * @return
     */
    @RequestMapping(value = "/index")
    public String loginPage() {
        return "login/portal_login";
    }

    @RequestMapping(value = "/token/test")
    public String loginEntrance(HttpServletRequest request) {

        String username = "tangj";
        String password = "111111";

        GenericResult genericResult = logon(username, password, request);

        if (genericResult.isSuccess()) {
            logger.debug("111111");
        } else {
            throw new RuntimeException("登录异常");
        }

        return "redirect:/platform/layout/appcenter";
    }

    /**
     * 沙溪平台登录
     *
     * @return
     */
    @RequestMapping(value = "/index/sx")
    public String loginPageSx() {

        return "/login/portal_login_sx";
    }

    /**
     * 登录
     *
     * @param username
     * @param password
     * @return
     */
    @RequestMapping(value = "/logon", method = RequestMethod.POST, produces = "application/json;charset=utf-8")
    @ResponseBody
    public GenericResult logon(String username, String password, HttpServletRequest request) {

        int errorCount = userLoginRecordService.loadErrorTimes(username);
        //base64加密
        String userName = username;
        Base64.Encoder encoder = Base64.getEncoder();
        try{
            userName = encoder.encodeToString(userName.getBytes(StandardCharsets.UTF_8));
        }catch (Exception e){
            logger.error(e.getMessage());
        }

        //用户认证
        try {
            AccessToken accessToken = authenticateService.login(userName,password);
            if(StringUtils.isBlank(accessToken.getToken())){
                return FailureResult.create("登录失败 accessToken获取失败");
            }
            SessionModel sessionModel = authenticateService.getPrincipals(accessToken.getToken());

            if(sessionModel == null){
                return FailureResult.create("用户信息获取失败");
            }
            request.getSession().setAttribute(Constants.RISEUSER, sessionModel);
            request.getSession().setAttribute("ssoToken",accessToken.getToken());
            //重置登录错误次数
            String ip = request.getRemoteAddr();
            UserLoginRecord record = new UserLoginRecord(sessionModel, ip);
            userLoginRecordService.addUserLoginRecord(record);

        }catch (Exception e){
            UserLoginRecord record = new UserLoginRecord();
            record.setUserName(username);
            userLoginRecordService.addUserLoginRecord(record);
            errorCount++;
            return FailureResult.create("登录异常,错误原因:" + e.getMessage()+ "您已连续登录错误" + errorCount + "次");
        }

        return SuccessResult.create();

    }

    /**
     * 用户登出
     *
     * @return
     */
    @RequestMapping(value = "/logout")
    @ResponseBody
    public GenericResult logout(HttpServletRequest request) {

        //记录退出日志
        String ip = request.getRemoteAddr();
        HttpSession session = request.getSession();

        SessionModel sessionModel = (SessionModel) session.getAttribute(Constants.RISEUSER);
        UserLoginRecord record = new UserLoginRecord(sessionModel, ip);
        record.setBehaviorLog("2");
        userLoginRecordService.addUserLoginRecord(record);

        //清除用户信息
        request.getSession().removeAttribute(Constants.RISEUSER);
        request.getSession().invalidate();

        return SuccessResult.create();
    }

    @RequestMapping("/to/updatePwd")
    public String toUpdatePassword(Model model) {

        return "/login/update_pwd";
    }


    /**
     * 修改密码
     * @param oldPwd
     * @param newPwd
     * @return
     * @throws Exception
     */
    @RequestMapping(value = "/updatePwd", produces = "application/json;charset=utf-8")
    @ResponseBody
    public String updatePassword(String oldPwd, String newPwd) throws Exception {
        //匹配密码复杂度 英文+数字
        String regex_char = "^(?![a-zA-z]+$)(?!\\d+$)(?![!@#$%^&*]+$)[a-zA-Z\\d!@#$%^&*]+$";
        JSONObject json = new JSONObject();
        if (!newPwd.matches(regex_char)) {
            logger.info("注册失败，密码不符合要求，大写+小写+数字+字符（至少包含2种）");
            json.put("success", false);
            json.put("errMsg", "修改失败，密码不符合要求，大写+小写+数字+字符（至少包含2种）");
            return json.toString();
        }
        SessionModel riseUser = (SessionModel) getHttpServletRequest().getSession().getAttribute(Constants.RISEUSER);
        if (riseUser == null) {
            throw new BusinessException("用户未登录");
        }
        String result = RMCUtils.authenticateBase(Base64Utils.encodeToString(riseUser.getLoginname().getBytes("UTF-8")), Base64Utils.encodeToString(oldPwd.getBytes("UTF-8")));
        JSONObject oldPwdVerify = JSONObject.fromObject(result);
        if (!oldPwdVerify.getBoolean("success")){
            json.put("success", false);
            json.put("errMsg", "修改失败，原密码不正确");
            return json.toString();
        }
        String resultInvoke = RMCUtils.passwordForceUpdate(riseUser.getId(), newPwd);
        JSONObject ssoTokenJson = JSONObject.fromObject(resultInvoke);
        System.out.println("resultInvoke----" + resultInvoke);
        return ssoTokenJson.toString();
    }

    /**
     * 修改密码页面
     * @param model
     * @return
     */
    @RequestMapping(value = "/update/password/page")
    public String updatePassword(Model model){
        return "/login/password_force_update";
    }

    /**
     * 密码修改
     * @param password
     * @return
     */
    @RequestMapping(value = "/force/update/password")
    @ResponseBody
    public GenericResult forceUpdatePwd(String password,HttpServletRequest request){
        SessionModel sessionModel = (SessionModel) request.getSession().getAttribute(Constants.RISEUSER);
        authenticateService.updatePassword(sessionModel.getId(),password);
        return SuccessResult.create();
    }

    /**
     * 清除用户信息后跳转登录页
     * @param model
     * @param request
     * @return
     */
    @RequestMapping(value = "/force/index")
    public String forceLogin(Model model,HttpServletRequest request){
        //清除用户信息
        request.getSession().removeAttribute(Constants.RISEUSER);
        request.getSession().invalidate();
        return loginPage();
    }


}
