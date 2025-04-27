package com.workplat.approval.imall.api;

import com.workplat.approval.imall.service.ForbiddenRecordService;
import com.workplat.common.Page;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/imall/account/ys")
public class ImallAccountApiYs {

    @Autowired
    private ForbiddenRecordService forbiddenRecordService;

    /**
     * 一般失信记录查询
     * @param page
     * @return
     */
    @CrossOrigin
    @PostMapping("/dishonest/normal")
    public GenericResult getNormalDishonestList(@RequestBody Page page){
        page = forbiddenRecordService.findAccountsByDishonestyLevel(page, "1");
        return SuccessResult.create().setData(page);
    }

    /**
     * 严重失信记录查询
     * @param page
     * @return
     */
    @CrossOrigin
    @PostMapping("/dishonest/severe")
    public GenericResult getSevereDishonestList(@RequestBody Page page){
        page = forbiddenRecordService.findAccountsByDishonestyLevel(page, "3");
        return SuccessResult.create().setData(page);
    }

    /**
     * 禁用记录查询
     * @param page
     * @return
     */
    @CrossOrigin
    @PostMapping("/dishonest/banned")
    public GenericResult getBannedDishonestList(@RequestBody Page page){
        page = forbiddenRecordService.findAccountsByDishonestyLevel(page, "4");
        return SuccessResult.create().setData(page);
    }
}
