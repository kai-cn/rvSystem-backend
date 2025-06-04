package com.workplat.imall.api;

import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.ruoyi.framework.security.service.SysRegisterService;
import com.ruoyi.project.system.service.ISysDeptService;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.RegisterService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.RegisterVO;
import com.workplat.imall.vo.login.LoginInfoVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.utils.BeanUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.transaction.Transactional;
import javax.validation.Valid;
import java.util.List;

@Api(tags = "中介超市注册API")
@RestController
@RequestMapping(value = "/api/institution/entry")
public class RegisterApi {

    @Autowired
    private RegisterService registerService;

    @Autowired
    private LoginInfoService loginInfoService;

//    @Log(isSaveRequestData = false, title = "中介机构注册", businessType = BusinessType.INSERT)
    @Anonymous
    @ApiOperation(value = "机构端注册接口")
    @CrossOrigin
    @PostMapping(value = "/register",produces = "application/json; charset=utf-8")
    public GenericResult registerInfo(@Valid @RequestBody RegisterVO registerVO, BindingResult bindingResult){
        if(bindingResult.hasErrors()){
            return FailureResult.create(bindingResult.getFieldError().getDefaultMessage());
        }
        LoginInfo loginInfo = loginInfoService.findByUsername(registerVO.getLoginInfoVO().getUsername());
        if(loginInfo != null) {
            return FailureResult.create("当前用户名已存在，请不要重复注册！");
        }
        try {
            registerVO.getAgencyBaseVO().setLinkManPhone(registerVO.getLoginInfoVO().getLinkManPhone());
            registerService.register(registerVO);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    @Anonymous
    @ApiOperation(value = "用户名校验")
    @CrossOrigin
    @PostMapping(value = "/check/info",produces = "application/json; charset=utf-8")
    public GenericResult checkLoginInfo(@RequestBody LoginInfoVO loginInfoVO){
        try{
            loginInfoService.checkLoginInfo(loginInfoVO);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }


    @Anonymous
    @ApiOperation(value = "校验是否存在社会信用代码")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "shxydm", value = "社会信用代码", required = true, dataType = "String"),
    })
    @CrossOrigin
    @GetMapping(value = "/shxydmIsExist")
    public GenericResult shxydmIsExist(String shxydm){
        if(StringUtils.isBlank(shxydm)){
            return FailureResult.create("社会信用代码不能为空！");
        }
        Boolean result = registerService.shxydmIsExist(shxydm);
        if(result){
            return FailureResult.create("社会信用代码已存在！");
        }
        return SuccessResult.create();
    }

    @ApiOperation(value = "同步机构和用户到若依表")
    @CrossOrigin
    @PostMapping(value = "/syncToRuoYi",produces = "application/json; charset=utf-8")
    public GenericResult syncToRuoYi(){
        try{
            registerService.syncToRuoYi();
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

//    @Anonymous
    @ApiOperation(value = "同步机构和用户到若依表")
    @CrossOrigin
    @PostMapping(value = "/syncToRuoYi2",produces = "application/json; charset=utf-8")
    public GenericResult syncToRuoYi2(){
        try{
            registerService.syncToRuoYi2();
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

}
