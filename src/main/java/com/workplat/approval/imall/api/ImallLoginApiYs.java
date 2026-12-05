package com.workplat.approval.imall.api;

import com.alibaba.fastjson.JSONObject;
import com.workplat.approval.business.estate.utils.MacAddressUtilController;
import com.workplat.approval.imall.constant.ImallConstant;
import com.workplat.approval.imall.entity.JxLoginRecord;
import com.workplat.approval.imall.security.AesUtil;
import com.workplat.approval.imall.security.AesUtil2;
import com.workplat.approval.imall.security.JxAuthenticateConstant;
import com.workplat.approval.imall.security.JxAuthenticateUtils;
import com.workplat.approval.imall.service.AgencyBaseYsService;
import com.workplat.approval.imall.service.ForbiddenRecordService;
import com.workplat.approval.imall.service.provinceservice.JxLoginRecordService;
import com.workplat.approval.imall.vo.UpdatePasswordVO;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.entity.login.LoginRecord;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.RegisterService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.service.login.LoginRecordService;
import com.workplat.imall.service.login.UserVerificationService;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.utils.JwtToken;
import com.workplat.imall.utils.MD5Util;
import com.workplat.imall.utils.convert.login.LoginConvert;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.AgencyQualificationVO;
import com.workplat.imall.vo.AuthPersonnelVO;
import com.workplat.imall.vo.RegisterVO;
import com.workplat.imall.vo.login.EntrustUserInfoVO;
import com.workplat.imall.vo.login.LoginInfoVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

@RestController
@RequestMapping(value = "/api/imall/login/ys")
@Slf4j
public class ImallLoginApiYs {

    @Autowired
    private AgencyRegisterService agencyRegisterService;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    private UserVerificationService userVerificationService;
    @Autowired
    private LoginRecordService loginRecordService;
    @Autowired
    private JxLoginRecordService jxLoginRecordService;
    @Autowired
    private ForbiddenRecordService forbiddenRecordService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private AgencyBaseYsService agencyBaseYsService;
    @Autowired
    private LoginInfoService loginInfoService;

    @Resource
    private RegisterService registerService;

    @CrossOrigin
    @PostMapping(value = "/updatePassword", produces = "application/json; charset=utf-8")
    public GenericResult updatePassword(@RequestBody UpdatePasswordVO updatePasswordVO) throws Exception {
        String username = updatePasswordVO.getUsername();
        String encryptedPasswordOld = updatePasswordVO.getPasswordOld();
        String decryptedPasswordOld = AesUtil2.decrypt(encryptedPasswordOld, ImallConstant.AES_KEY);
        String passwordOld = MD5Util.MD5Encode(decryptedPasswordOld);
        LoginInfo loginInfo = userVerificationService.validateLogon(username, passwordOld);

        String encryptedPasswordNew = updatePasswordVO.getPasswordOld();
        String decryptedPasswordNew = AesUtil.decrypt(encryptedPasswordNew, ImallConstant.AES_KEY);
        String passwordNew = MD5Util.MD5Encode(decryptedPasswordNew);
        loginInfo.setPassword(passwordNew);
        loginInfo.setLastUpdatePwdDate(new Date());
        loginInfoService.update(loginInfo);
        return SuccessResult.create();
    }

    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/logon2", produces = "application/json; charset=utf-8")
    public GenericResult logon2(String token, HttpServletRequest request) {
        //判断是否存在token,是则取用户信息,否则返回登陆失败
        Map<String,Object> result = new HashMap<>(7);
        String accessToken = AesUtil.decrypt(token,JxAuthenticateConstant.app.APPWORD);
        if(redisTemplate.hasKey(JxAuthenticateUtils.getRedisAccessToken(accessToken)))
        {
            String userJsonStr = (String) redisTemplate.opsForValue().get(
                    JxAuthenticateUtils.getRedisAccessToken(accessToken));
            JSONObject userInfoData = JxAuthenticateUtils.string2Obj(userJsonStr, JSONObject.class);
            String userInfoStr = userInfoData.getString("data");
            JSONObject userInfo =
                    JxAuthenticateUtils.string2Obj(AesUtil.decrypt(userInfoStr, JxAuthenticateConstant.app.APPWORD),
                            JSONObject.class);
            EntrustUserInfoVO entrustUserInfoVO = new EntrustUserInfoVO();
            AgencyBase agencyBase = new AgencyBase();
            //企业统一信用代码
            String cornumber = userInfo.getString("cornumber");
            Object usType = JxAuthenticateConstant.TYPE_JIGOU;
            if(null == cornumber || "".equals(cornumber))
            {
                cornumber = userInfo.getString("loginname");
                usType = "2";
            }else {
                agencyBase = agencyBaseYsService.findByCreditCode(cornumber);
                if(null != agencyBase) {
                    entrustUserInfoVO = LoginConvert.convertAgencyUserInfoVO(agencyBase);
                }
                else {
                    String mobile = userInfo.getString("mobile");
                    String corusername = userInfo.getString("corusername");
                    String corusercardid = userInfo.getString("corusercardid");
                    String corname = userInfo.getString("corname");
                    String loginname = userInfo.getString("loginname");

                    int length = loginInfoService.getUsernameLength(loginname);
                    log.info("可信用户名重复长度：{}", length);
                    if(length > 0)
                    {
                        log.info("用户名重复，随机生成用户名");
                        loginname = loginname + new Random().nextInt(5);
                    }

                    //处理未注册本平台用户
                    RegisterVO rvo = new RegisterVO();
                    List<AgencyQualificationVO> aqList = new ArrayList<>();
                    List<AuthPersonnelVO> apList = new ArrayList<>();
                    rvo.setAgencyQualificationVOS(aqList);
                    rvo.setAuthPersonnelVOS(apList);

                    AgencyBaseVO avo = new AgencyBaseVO();
                    avo.setName(corname);
                    avo.setShxydm(cornumber);
                    avo.setFaren(corusername);
                    avo.setIdCardType("1");
                    avo.setIdCardNo(corusercardid);
                    avo.setLinkManEmail(corusername);
                    avo.setLinkManPhone(mobile);
                    avo.setUnitType("1");
                    rvo.setAgencyBaseVO(avo);

                    LoginInfoVO lvo = new LoginInfoVO();
                    lvo.setUsername(loginname);
                    lvo.setPassword(loginname + mobile);
                    lvo.setLinkManPhone(mobile);
                    rvo.setLoginInfoVO(lvo);

                    agencyBase = Convert.convertAgencyBaseDao(avo);

                    log.info("未注册用户信息: {}", JSONObject.toJSONString(agencyBase));
                    log.info("未注册用户，开始注册: {}", JSONObject.toJSONString(rvo));
                    try {
                        agencyBase = registerService.registerRt(rvo);
                    } catch (Exception e) {
                        log.error("注册失败", e);
                    }
                }

                //记录登录名、登录ip
                JxLoginRecord loginRecord = new JxLoginRecord();
                loginRecord.setCreateDate(new Date());
                loginRecord.setJxUniteLoginInfo(userInfo.toJSONString());
                String ipAddress = MacAddressUtilController.getIpAddress(request);
                loginRecord.setIpAddr(ipAddress);
                jxLoginRecordService.save(loginRecord);
            }

            //机构用户id
            result.put("agencyId", agencyBase.getId());
            //机构用户名
            result.put("userInfo", entrustUserInfoVO);
            //是否补全标识
            result.put("completion", agencyBase.getCompletion());

            //类型区分是机构端还是委托端
            result.put("type", usType);
            //登录账号用户名
            result.put("username", cornumber);
            //登录联系人电话
            result.put("linkManPhone", userInfo.get("mobile"));

            result.put("token", token);

            return SuccessResult.create().setData(result);
        }
        return FailureResult.create("登陆失败！");
    }

    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/logon", produces = "application/json; charset=utf-8")
    public GenericResult logon(@RequestBody LoginInfoVO loginInfoVO, HttpServletRequest request) {
        //封装成token
        String username = loginInfoVO.getUsername();
        String encryptedPassword = loginInfoVO.getPassword();
        String decryptedPassword = AesUtil2.decrypt(encryptedPassword,ImallConstant.AES_KEY);
        String password = MD5Util.MD5Encode(decryptedPassword);
        Map<String,Object> result = new HashMap<>();
        try{
            //先判断账号有没有禁用记录,是否已经到禁用日期
            forbiddenRecordService.validateForbiddenRecordByUserName(username);
            LoginInfo loginInfo = userVerificationService.validateLogon(username, password);
            // todo 玉山等保需要用户定时修改密码
            //  因为是中风险 所以只写了逻辑
            //  后面需要修改的时候 把下面的注释放开 然后前端加一个修改密码的页面 调用上面的updatePassword就可以
//            Date lastUpdatePwdDate = loginInfo.getLastUpdatePwdDate();
//            if(lastUpdatePwdDate==null || ((new Date().getTime() - lastUpdatePwdDate.getTime()) / (1000*3600*24))>90){
//                return FailureResult.create("检测到您长时间未修改密码，请修改密码后重新登录","",19002);
//            }
            //类型区分是机构端还是委托端
            result.put("type",loginInfo.getRelationType());
            //登录账号用户名
            result.put("username",loginInfo.getUsername());
            //登录联系人电话
            result.put("linkManPhone",loginInfo.getLinkManPhone());
            //保存token
            result.put("token", JwtToken.makeToken(loginInfo.getId(),loginInfo.getRelationType()));
            //用于委托端来区别注销信息是否完整的审核状态
            AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(loginInfo.getRelationId());
            if(!StringUtils.isEmpty(agencyRegisterBase)){
                EntrustUserInfoVO entrustUserInfoVO = LoginConvert.convertEntrustUserInfoVO(agencyRegisterBase);
                result.put("userInfo",entrustUserInfoVO);
                result.put("agencyId",agencyRegisterBase.getId());
            }
            //获取机构端的基本信息
            AgencyBase agencyBase = agencyService.findById(loginInfo.getRelationId());
            if(!StringUtils.isEmpty(agencyBase)){
                EntrustUserInfoVO entrustUserInfoVO = LoginConvert.convertAgencyUserInfoVO(agencyBase);
                //机构用户id
                result.put("agencyId",agencyBase.getId());
                //机构用户名
                result.put("userInfo",entrustUserInfoVO);
                //是否补全标识
                result.put("completion",agencyBase.getCompletion());
            }

            //记录登录名、登录ip
            LoginRecord loginRecord = new LoginRecord();
            loginRecord.setCreateDate(new Date());
            loginRecord.setLoginInfo(loginInfo);
            String ipAddress = MacAddressUtilController.getIpAddress(request);
            loginRecord.setIpAddr(ipAddress);
            loginRecordService.save(loginRecord);

        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create().setData(result);
    }
}
