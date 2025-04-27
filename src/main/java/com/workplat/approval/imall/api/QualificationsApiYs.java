package com.workplat.approval.imall.api;

import com.workplat.approval.imall.service.AgencyQualificationServiceYs;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/qualifications/ys")
public class QualificationsApiYs {

    @Autowired
    private AgencyQualificationServiceYs agencyQualificationServiceYs;
    /**
     * 中介资质
     * 机构注册(窗口)
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/register/info",produces = "application/json; charset=utf-8")
    public GenericResult qualificationRegisterWin(){
        Map<String,Object> result = agencyQualificationServiceYs.showInitData();
        return SuccessResult.create().setData(result);
    }
}
