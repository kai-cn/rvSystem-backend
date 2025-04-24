package com.workplat.imall.api;

import com.workplat.approval.controller.BaseWebController;
import com.workplat.imall.service.AuthPersonnelService;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/auth/personnel")
public class AuthPersonnelApi extends BaseWebController {

    @Autowired
    private AuthPersonnelService authPersonnelService;

    /**
     * 授权人员信息
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/index",produces = "application/json; charset=utf-8")
    public GenericResult index(){
        Map<String,Object> result = authPersonnelService.initIndex();
        return SuccessResult.create().setData(result);
    }

//    @CrossOrigin
//    @PostMapping(value = "/register/json",produces = "application/json; charset=utf-8")
//    public GenericResult registerInfo(@Valid @RequestBody List<AuthPersonnelVO> authPersonnelVOs, BindingResult bindingResult){
//        if(bindingResult.hasErrors()){
//            return FailureResult.create(bindingResult.getFieldError().getDefaultMessage());
//        }
//        AuthorizedPersonnel authorizedPersonnel = authPersonnelService.personnelVerification(authPersonnelVOs);
//        if(authorizedPersonnel!=null){
//            return FailureResult.create("证件号为"+authorizedPersonnel.getCertificateNumber()+"的授权人员已经服务过中介机构");
//        }
//        authPersonnelVOs.forEach(e->{
//            authPersonnelService.save(e);
//        });
//        return SuccessResult.create();
//    }

}
