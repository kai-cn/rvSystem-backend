package com.workplat.approval.imall.api.provinceapi;

import com.workplat.approval.imall.service.provinceservice.ProvinceRegisterInfoService;
import com.workplat.imall.entity.trustregister.AgencyRegisterBase;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import com.workplat.restapi.model.GenericResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 对接省中介超市 项目业主接口
 */
@RestController
@RequestMapping(value = "/api/province/registerInfo")
public class ProvinceAgencyRegisterInfoApi {


    @Autowired
    private ProvinceRegisterInfoService provinceRegisterInfoService;
    @Autowired
    private AgencyRegisterService agencyRegisterService;

    /***
     * 新增一个项目业主
     */
    @PostMapping(value = "/test",produces = "application/json; charset=utf-8")
    public GenericResult findAgencyBaseInfo(){

        AgencyRegisterBase registerBase = agencyRegisterService.findById("7f000001000000006c315f38000016aa");
        provinceRegisterInfoService.createPurDeptArchives(registerBase);
        return null;
    }
}
