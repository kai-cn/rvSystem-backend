package com.workplat.imall.api;

import com.google.common.collect.Maps;
import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.entity.trustregister.ProjectAudit;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import com.workplat.imall.utils.MD5Util;
import com.workplat.imall.vo.register.PushRegisterVO;
import com.workplat.imall.vo.register.UnitBaseInfoVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author nijian
 * @Title: UnitBaseInfoController  委托注册机构controller
 * @ProjectName approval
 * @Description:
 * @date 2020/2/2513:50
 */
@Controller
@RequestMapping(value = "/api/unit/baseInfo")
public class UnitBaseInfoApi extends BaseWebController {

    @Autowired
    private AgencyRegisterService agencyRegisterService;

    @Autowired
    private LoginInfoService loginInfoService;

    @RequestMapping(value = "/save",method = RequestMethod.POST,produces = "application/json;charset=utf-8")
    @ResponseBody
    @CrossOrigin
    public GenericResult save(@RequestBody UnitBaseInfoVO unitBaseInfoVO){
        Map<String,Object> result = Maps.newHashMap();
        try {
            result = agencyRegisterService.saveUnitBaseInfoVO(unitBaseInfoVO);
        }catch(Exception e){
            return FailureResult.create("服务器内部出错，请联系管理员！");
        }
        if (!(Boolean) result.get("flag")){
            return FailureResult.create(result.get("message").toString());
        }
        return SuccessResult.create();
    }

    /**
     * 中介超市第一页字典值获取接口
     * @return
     */
    @RequestMapping("/dictionary/first")
    @ResponseBody
    @CrossOrigin
    public GenericResult firstDictionary(){
       Map<String,Object> result = agencyRegisterService.registerDictFirst();
        return SuccessResult.create().setData(result);
    }



    /**
     * 中介超市验证用户名是否唯一
     * @return true ---- 唯一   false  ---- 不唯一
     */
    @Anonymous
    @RequestMapping("/verify/userName")
    @ResponseBody
    @CrossOrigin
    public GenericResult verifyUserName(@RequestBody Map<String,Object> requestMap){
        if (requestMap.get("userName") != null){
            String userName = requestMap.get("userName").toString();
            LoginInfo loginInfo = loginInfoService.findByUsername(userName);
            Boolean flag = loginInfo== null;
            return SuccessResult.create().setData(flag);
        }
        return SuccessResult.create();
    }


    /**
     * 中介超市验证联系人手机号码是否唯一
     * @return true ---- 唯一   false  ---- 不唯一
     */
    @Anonymous
    @RequestMapping("/verify/mobilePhone")
    @ResponseBody
    @CrossOrigin
    public GenericResult verifyMobilePhone(@RequestBody Map<String,Object> requestMap){
        if (requestMap.get("mobilePhone") != null){
            String mobilePhone = requestMap.get("mobilePhone").toString();
            AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findByMobilePhone(mobilePhone);
            Boolean flag = agencyRegisterBase== null;
            return SuccessResult.create().setData(flag);
        }
        return SuccessResult.create();
    }



    /**
     *推送委托方注册接口
     * @return
     */
    @RequestMapping("/push/register")
    @ResponseBody
    @CrossOrigin
    public GenericResult pushRegister(@RequestBody PushRegisterVO pushRegisterVO){
        //已经创建过账号的直接跳转
        Map<String,Object> map = new HashMap<>();
        try{
            map = agencyRegisterService.singleSignWithAccount(pushRegisterVO);
            if(map!=null){
                return SuccessResult.create().setData(map);
            }
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        //未创建过账号的
        try {
            map = agencyRegisterService.pushRegisterSave(pushRegisterVO);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        try {
            map=agencyRegisterService.singleSignOn(map);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create().setData(map);
    }

    /**
     *推送委托方注册用户登录后回传信息接口
     * @return
     */
    @RequestMapping("/push/register/login")
    @ResponseBody
    @CrossOrigin
    public GenericResult pushRegisterLogin(@RequestBody  Map<String,Object> requestMap){
        String userName = requestMap.get("userName").toString();
        LoginInfo loginInfo = loginInfoService.findByUsername(userName);
        String  agencyBaseId = loginInfo.getRelationId();
        AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(agencyBaseId);
        Map<String,Object> map = new HashMap<>();
        map.put("unitName",agencyRegisterBase.getUnitName());
        map.put("socialCreditCode",agencyRegisterBase.getSocialCreditCode());
        map.put("legalRepresentative",agencyRegisterBase.getLegalRepresentative());
        map.put("legalRepresentativeCardType",agencyRegisterBase.getLegalRepresentativeCardType());
        map.put("legalRepresentativeCardNo",agencyRegisterBase.getLegalRepresentativeCardNo());
        return SuccessResult.create().setData(map);
    }


    /**
     * 推送委托方注册 信息补全接口
     * @param unitBaseInfoVO
     * @return
     */
    @RequestMapping(value = "/push/complement/info",method = RequestMethod.POST,produces = "application/json;charset=utf-8")
    @ResponseBody
    @CrossOrigin
    public GenericResult complementInfo(@RequestBody UnitBaseInfoVO unitBaseInfoVO){
        String userName = unitBaseInfoVO.getUserName();
        LoginInfo loginInfo = loginInfoService.findByUsername(userName);
        if (loginInfo == null){
            return FailureResult.create("请确认账号输入正确！");
        }
        if (!("".equals(unitBaseInfoVO.getPassword())||unitBaseInfoVO.getPassword()==null)){
            String origPassWord = unitBaseInfoVO.getPassword();
            String password = MD5Util.MD5Encode(origPassWord);
            loginInfo.setPassword(password);
        }
        loginInfo.setLinkManPhone(unitBaseInfoVO.getMobilePhone());
        loginInfoService.update(loginInfo);
        String  agencyBaseId = loginInfo.getRelationId();
        AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(agencyBaseId);
        BeanUtils.copyProperties(unitBaseInfoVO,agencyRegisterBase);
        ProjectAudit projectAudit = agencyRegisterBase.getProjectAudit();
        projectAudit.setAdopt("1");
        projectAudit.setAuditTime(new Date());
        agencyRegisterService.update(agencyRegisterBase);
        return SuccessResult.create();
    }



    /**
     * 修改更新信息接口
     * @param unitBaseInfoVO
     * @return
     */
    @RequestMapping(value = "/update/info",method = RequestMethod.POST,produces = "application/json;charset=utf-8")
    @ResponseBody
    @CrossOrigin
    public GenericResult updateInfo(@RequestBody UnitBaseInfoVO unitBaseInfoVO){
        String userName = unitBaseInfoVO.getUserName();
        LoginInfo loginInfo = loginInfoService.findByUsername(userName);
        String origPassWord = unitBaseInfoVO.getPassword();
        if (!("".equals(origPassWord)||origPassWord==null)){
            String password = MD5Util.MD5Encode(origPassWord);
            //如果传回来的密码不一致则不修改密码
            if(!password.equals(loginInfo.getPassword())){
                loginInfo.setPassword(password);
                loginInfoService.update(loginInfo);
            }
        }
        if (unitBaseInfoVO.getMobilePhone() != null&&!"".equals(unitBaseInfoVO.getMobilePhone())){
            loginInfo.setLinkManPhone(unitBaseInfoVO.getMobilePhone());
            loginInfoService.update(loginInfo);
        }
        String  agencyBaseId = loginInfo.getRelationId();
        AgencyRegisterBase agencyRegisterBase = agencyRegisterService.findById(agencyBaseId);
        BeanUtils.copyProperties(unitBaseInfoVO,agencyRegisterBase);
        agencyRegisterService.update(agencyRegisterBase);
        return SuccessResult.create();
    }

}
