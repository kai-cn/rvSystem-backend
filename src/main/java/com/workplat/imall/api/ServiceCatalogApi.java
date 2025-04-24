package com.workplat.imall.api;

import com.workplat.approval.controller.BaseWebController;
import com.workplat.imall.service.ServiceCatalogService;
import com.workplat.imall.vo.QualificationVO;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(value = "/api/serviceCatalog")
public class ServiceCatalogApi extends BaseWebController {

    @Autowired
    private ServiceCatalogService serviceCatalogService;

    /**
     * 中介服务分类
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/show/catalog",produces = "application/json; charset=utf-8")
    public GenericResult showCatalog(){
        List<QualificationVO> resultList = serviceCatalogService.showAllCatalog();
        return SuccessResult.create().setData(resultList);
    }
}
