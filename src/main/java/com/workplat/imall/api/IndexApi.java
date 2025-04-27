package com.workplat.imall.api;

import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用于展示首页上的统计信息
 */
@RestController
@RequestMapping(value = "/api/imall/index")
public class IndexApi {

    @Autowired
    private ProjectPublicService projectPublicService;

    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/projectOperation",produces = "application/json; charset=utf-8")
    public GenericResult projectOperation(@RequestBody Map<String,String> params){
        String keyWord = params.get("keyWord");
        Map<String,Integer> map = new HashMap<>();
        //发布数量
        Integer publishNum = projectPublicService.projectPublishNum(keyWord);
        //已选取数量
        Integer inProcessNum = projectPublicService.projectSelectedNum(keyWord);
        /*//已签约数量
        Integer signedNum = projectPublicService.signProjectNum(keyWord);
        //履约结束
        Integer finishNum = projectPublicService.finishProjectNum(keyWord);*/
        map.put("publishNum",publishNum);
        map.put("inProcessNum",inProcessNum);
        /*map.put("signedNum",signedNum);
        map.put("finishNum",finishNum);*/
        return SuccessResult.create().setData(map);
    }


}
