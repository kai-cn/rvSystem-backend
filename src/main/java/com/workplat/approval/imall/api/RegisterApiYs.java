package com.workplat.approval.imall.api;

import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.workplat.approval.imall.service.LoginInfoServiceYs;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/institution/entry/ys")
public class RegisterApiYs {

    @Autowired
    private LoginInfoServiceYs loginInfoServiceYs;

    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/check/baseInfo",produces = "application/json; charset=utf-8")
    public GenericResult checkBaseInfo(@RequestBody AgencyBaseVO agencyBaseVO){
        try{
            loginInfoServiceYs.checkBaseInfo(agencyBaseVO);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }
}
