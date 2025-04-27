package com.workplat.approval.imall.controller;

import com.workplat.approval.imall.service.provinceservice.ProvinceAgencyInfoService;
import com.workplat.project.utils.StringUtil;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value = "/province/agency/sync")
public class ProvinceAgencySyncController {

    @Autowired
    private ProvinceAgencyInfoService provinceAgencyInfoService;

    @RequestMapping(value = "/index")
    public String index(){
        return "imall/audit/agency_sync_index";
    }

    @RequestMapping(value = "/operation")
    @ResponseBody
    public GenericResult operation(String tyshxydm){
        if(StringUtil.isEmpty(tyshxydm)){
            return FailureResult.create("请输入统一社会信用代码");
        }
        return provinceAgencyInfoService.agentChangeLog(tyshxydm);
    }
}
