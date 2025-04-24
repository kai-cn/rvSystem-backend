package com.workplat.imall.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.security.web.service.SsoUserService;
import com.workplat.cache.CacheProperties;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.service.login.UserVerificationService;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import com.workplat.imall.utils.JwtToken;
import com.workplat.imall.utils.MD5Util;
import com.workplat.imall.utils.convert.login.LoginConvert;
import com.workplat.imall.vo.login.AioLoginInfoVO;
import com.workplat.imall.vo.login.AioLoginResultVO;
import com.workplat.imall.vo.login.EntrustUserInfoVO;
import com.workplat.imall.vo.login.LoginInfoVO;
import com.workplat.project.utils.Base64Converter;
import com.workplat.project.utils.CacheCode;
import com.workplat.project.utils.StringUtil;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.utils.CaptchaUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.*;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

@Api(tags = "中介超市账号管理API")
@RestController
@RequestMapping(value = "/api/imall/login")
public class ImallLoginApi extends BaseWebController {



    @Autowired
    private AgencyRegisterService agencyRegisterService;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    private UserVerificationService userVerificationService;
    @Autowired
    private LoginInfoService loginInfoService;
    @Autowired
    SsoUserService ssoUserService;
    @Autowired
    RedisTemplate redisTemplate;

    public static final String IMALL_AGENCYID_KEY = "IMALL_AGENCYID_KEY";
    public static final String SUCCESS_CODE = "0";
    public static final String PASSWORD_NOT_MATCH = "1";
    public static final String EXPECT_CODE = "2";
    public static final String VERIFICATION = "IMALL_VAILD";

    @ApiOperation(value = "中介超市登录方法")
    @CrossOrigin
    @PostMapping(value = "/logon", produces = "application/json; charset=utf-8")
    public GenericResult logon(@RequestBody LoginInfoVO loginInfoVO, HttpServletRequest request,HttpServletResponse response) {
        String username = loginInfoVO.getUsername();
        String password = loginInfoVO.getPassword();
        Map<String,Object> result = new HashMap<>();
        //验证码校验
        String timeStampDecode = Base64Converter.decode(loginInfoVO.getTimeStamp());
        String rightCode = CacheCode.codeMap.get(timeStampDecode);
        String checkResult = checkCode(rightCode, loginInfoVO.getVerificationCode());
        //清空验证码
        CacheCode.codeMap.remove(loginInfoVO.getTimeStamp());
        if(checkResult!=null){
            result.put("status",EXPECT_CODE);
            result.put("errMsg",checkResult);
            return SuccessResult.create().setData(result);
        }
        //封装成token
        String encodePassword = MD5Util.MD5Encode(password);
        try{
            LoginInfo loginInfo = userVerificationService.validateLogon(username, encodePassword);
            //匹配密码复杂度 英文+数字
            String regex_char = "^(?![a-zA-z]+$)(?!\\d+$)(?![!@#$%^&*]+$)[a-zA-Z\\d!@#$%^&*]+$";
            if (!password.matches(regex_char)) {
                result.put("status",PASSWORD_NOT_MATCH);
                result.put("errMsg","登录失败，密码不符合要求，大写+小写+数字+字符（至少包含2种）");
                return SuccessResult.create().setData(result);
            }
            //类型区分是机构端还是委托端
            result.put("type",loginInfo.getRelationType());
            //登录账号用户名
            result.put("username",loginInfo.getUsername());
            //登录联系人电话
            result.put("linkManPhone",loginInfo.getLinkManPhone());
            //用于委托端来区别注销信息是否完整的审核状态
            AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(loginInfo.getRelationId());
            if(!StringUtils.isEmpty(agencyRegisterBase)){
                //保存token
                result.put("token", JwtToken.makeToken(agencyRegisterBase.getId(),loginInfo.getRelationType()));
                EntrustUserInfoVO entrustUserInfoVO = LoginConvert.convertEntrustUserInfoVO(agencyRegisterBase);
                result.put("userInfo",entrustUserInfoVO);
                result.put("agencyId",agencyRegisterBase.getId());
                result.put("status",SUCCESS_CODE);
            }
            //获取机构端的基本信息
            AgencyBase agencyBase = agencyService.findById(loginInfo.getRelationId());
            if(!StringUtils.isEmpty(agencyBase)){
                //保存token
                result.put("token", JwtToken.makeToken(agencyBase.getId(),loginInfo.getRelationType()));
                EntrustUserInfoVO entrustUserInfoVO = LoginConvert.convertAgencyUserInfoVO(agencyBase);
                //机构用户名
                result.put("userInfo",entrustUserInfoVO);
                //是否补全标识
                result.put("completion",agencyBase.getCompletion());
                //机构用户id
                result.put("agencyId",agencyBase.getId());
                result.put("status",SUCCESS_CODE);
            }
        }catch (Exception e){
            result.put("status",EXPECT_CODE);
            result.put("errMsg",e.getMessage());
            return SuccessResult.create().setData(result);
        }
        return SuccessResult.create().setData(result);
    }

    /**
     * 检查验证码
     * @param rightCode
     * @param code
     * @return
     */
    public String checkCode(String rightCode, String code) {
        if (StringUtil.isEmpty(rightCode)) {
            //没有生成验证码信息
            return "没有生成验证码信息";
        }
        if (StringUtil.isEmpty(code)) {
            //未填写验证码信息
            return "没有填写验证码信息";
        }
        if (rightCode.equalsIgnoreCase(code)) {
            // 验证码通过
        } else {
            //验证码错误
            return "验证码错误";
        }
        return null;
    }

    /**
     * 一网通办单点登录
     */
    @CrossOrigin
    @PostMapping(value = "/aioLogin", produces = "application/json; charset=utf-8")
    public GenericResult aioLogin(HttpServletRequest request) {
        AioLoginResultVO userResult = aioUserInfo(request);
        if(userResult.getStatus()!=HttpStatus.OK.value()){
            return FailureResult.create(userResult.getReason());
        }
        String userId = userResult.getData().toString();
        if(org.apache.commons.lang3.StringUtils.isBlank(userId)){
            return FailureResult.create("用户不存在！");
        }
        AioLoginResultVO loginResult = aioFindCompanyInfoByUserId(userId);
        if(loginResult.getStatus()!=HttpStatus.OK.value()){
            return FailureResult.create(loginResult.getReason());
        }
        Object obj = loginResult.getData();
        if(obj == null){
            return FailureResult.create("授权企业不存在！");
        }
        AioLoginInfoVO aioLoginInfoVO = (AioLoginInfoVO)loginResult.getData();
        AioLoginResultVO aioLogin = loginInfoService.aioLogin(aioLoginInfoVO);
        Object data = aioLogin.getData();
        if(data == null){
            return FailureResult.create("单点登录失败！");
        }
        return SuccessResult.create().setData(aioLogin);
    }

    private AioLoginResultVO aioUserInfo(HttpServletRequest request){
        AioLoginResultVO aioLoginResultVO = new AioLoginResultVO();
        String bearerToken = request.getHeader("Authorization");
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Authorization", bearerToken);
        requestHeaders.add("Content-Type", "application/json");
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(null, requestHeaders);
        ResponseEntity<String> response = restTemplate.exchange(CacheProperties.propertiesMap.get("ALLINONE.WEB.SITE.IP") + "/api/ucenter/user/get", HttpMethod.GET, requestEntity, String.class);
//        ResponseEntity<String> response = restTemplate.exchange( "http://localhost:8082/api/ucenter/user/get", HttpMethod.GET, requestEntity, String.class);
        if(response.getStatusCode() != HttpStatus.OK){
            aioLoginResultVO.setStatus(response.getStatusCodeValue());
            aioLoginResultVO.setReason("查询用户信息失败");
            return aioLoginResultVO;
        }
        String result = response.getBody();
        if(result == null){
            aioLoginResultVO.setStatus(500);
            aioLoginResultVO.setReason("个人信息不存在！");
            return aioLoginResultVO;
        }
        JSONObject obj = JSON.parseObject(result);
        String userId = obj.get("id").toString();
        aioLoginResultVO.setData(userId);
        return aioLoginResultVO;
    }

    private AioLoginResultVO aioFindCompanyInfoByUserId(String userId){
        AioLoginResultVO aioLoginResultVO = new AioLoginResultVO();
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.add("Content-Type", "application/json");
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(null, requestHeaders);
        ResponseEntity<String> response = restTemplate.exchange( CacheProperties.propertiesMap.get("ALLINONE.WEB.SITE.IP") +"/api/ecenter/authManage/findCompanyInfoByUserId?userId="+userId, HttpMethod.POST, requestEntity, String.class);
        if(response.getStatusCode() != HttpStatus.OK){
            aioLoginResultVO.setStatus(response.getStatusCodeValue());
            aioLoginResultVO.setReason("获取授权企业失败！");
            return aioLoginResultVO;
        }
        String result = response.getBody();
        if(result == null){
            aioLoginResultVO.setStatus(500);
            aioLoginResultVO.setReason("授权企业不存在！");
            return aioLoginResultVO;
        }
        JSONObject obj = JSON.parseObject(result);
        AioLoginInfoVO aioLoginInfoVO = JSON.toJavaObject(obj,AioLoginInfoVO.class);
        aioLoginResultVO.setData(aioLoginInfoVO);
        return aioLoginResultVO;
    }


    /**
     * 完善账号信息
     */
    @CrossOrigin
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户id", required = true,  dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "username", value = "用户名称", required = true,  dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "password", value = "用户密码", required = true,  dataType = "string", paramType = "query")
    })
    @PostMapping(value = "/completeAccount", produces = "application/json; charset=utf-8")
    public GenericResult  completeAccount(String userId,String username,String password){
        loginInfoService.completeAccount(userId,username,password);
        return SuccessResult.create();
    }

    /**
     * 获取用户登录的信息
     */
    @CrossOrigin
    @GetMapping(value = "/getLogonInfo")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "uuid", value = "获取登录信息的uuid", required = true,  dataType = "string", paramType = "query")
    })
    public GenericResult  getLogonInfo(String uuid){
        String resultStr = (String) redisTemplate.opsForValue().get(uuid);
        if(org.apache.commons.lang.StringUtils.isBlank(resultStr)){
            return FailureResult.create("未获取到登录信息，或登录时间已过期，请重新登录");
        }
        return SuccessResult.create().setData(resultStr);
    }

    /**
     * 修改密码
     */
    @ApiOperation(value = "修改密码")
    @CrossOrigin
    @PostMapping(value = "/modifyPassWord", produces = "application/json; charset=utf-8")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "username", value = "用户名", required = true,  dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "password", value = "旧密码", required = true,  dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "newPassword", value = "新密码", required = true,  dataType = "string", paramType = "query")
    })
    public GenericResult modifyPassWord(String username,String password,String newPassword) {
        try {
            String encodePassword = MD5Util.MD5Encode(password);
            String encodeNewPassword = MD5Util.MD5Encode(newPassword);
            LoginInfo loginInfo = userVerificationService.validateLogon(username, encodePassword);
            String regex_char = "^(?![a-zA-z]+$)(?!\\d+$)(?![!@#$%^&*]+$)[a-zA-Z\\d!@#$%^&*]+$";
            if (!newPassword.matches(regex_char)) {
                return FailureResult.create("新密码不符合要求，大写+小写+数字+字符（至少包含2种）");
            }
            loginInfo.setPassword(encodeNewPassword);
            loginInfoService.update(loginInfo);
            return SuccessResult.create();
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }

    }


    @ApiOperation(value = "获取验证码")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "timeStamp", value = "时间戳", required = true, dataType = "String", paramType = "query"),
    })
    @CrossOrigin
    @GetMapping(value = "/user/check")
    public void checkImage(HttpServletRequest request, HttpServletResponse response,@RequestParam String timeStamp) throws Exception {
        // 通知浏览器不要缓存
        response.setHeader("Expires", "-1");
        response.setHeader("Cache-Control", "no-cache");
        response.setHeader("Pragma", "-1");
        CaptchaUtil util = CaptchaUtil.Instance();
        String code = util.getString();
        // 将验证码输入到session中，用来验证
        timeStamp = Base64Converter.decode(timeStamp);
        CacheCode.codeMap.put(timeStamp, code);
        request.getSession().setAttribute("code", code);
        // 输出打web页面
        response.setContentType("text/plain;charset=gb2312");
        ImageIO.write(util.getImage(), "jpg", response.getOutputStream());
    }

}
