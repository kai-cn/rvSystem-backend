package com.workplat.approval.imall.api.provinceapi;


import com.workplat.approval.imall.service.provinceservice.ProvinceAgencyInfoService;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 对接省中介超市 中介机构接口
 */
@RestController
@RequestMapping(value = "/api/province/baseInfo")
public class ProvinceAgencyBaseInfoApi {

    @Autowired
    private ProvinceAgencyInfoService provinceAgencyInfoService;

    /***
     * 新增一个项目业主
     */
    @PostMapping(value = "/test",produces = "application/json; charset=utf-8")
    public GenericResult findAgencyBaseInfo(){
//        provinceAgencyInfoService.agentArchivesChangeLogList();
        return SuccessResult.create();
    }

    @PostMapping(value = "/test2",produces = "application/json; charset=utf-8")
    public GenericResult findAgencyBaseInfo2(){
//        provinceAgencyInfoService.agentArchivesList("91360900705720913C","ADD");
        return SuccessResult.create();
    }
}
