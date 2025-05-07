package com.workplat.approval.imall.api;

import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.imall.entity.Qualification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping(value = "/api/qualitylevel/ys")
public class QualityLevelApiYs {

    @Autowired
    private QualityLevelService qualityLevelService;

    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/qualitylevel",produces = "application/json; charset=utf-8")
    public Map<String,String> qualitylevel(@RequestBody Qualification qualification){
        Map<String,String> result = qualityLevelService.findQualificationLevel(qualification);
        return result;
    }

    @CrossOrigin
    @PostMapping(value = "/qualityName",produces = "application/json; charset=utf-8")
    public Map<String,String> qualityName(@RequestBody Map<String,String> map){
        Map<String,String> result = qualityLevelService.findQualityName(map);
        return result;
    }
}
