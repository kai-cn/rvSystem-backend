package com.workplat.approval.imall.controller;

import com.workplat.approval.imall.service.ForbiddenRecordService;
import com.workplat.approval.imall.vo.ImallForbiddenRecordVO;
import com.workplat.common.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping(value = "/imall/forbidden/record")
public class ImallForbiddenRecordController {

    @Autowired
    ForbiddenRecordService forbiddenRecordService;

    @RequestMapping(value = "/index")
    public String indexys(Page page, HttpServletRequest request, Model model){
        page.setPer(20);
        Map<String,Object> params = new HashMap<>();
        params.put("is_deleted",false);
        params.put("notin(forbidden_duration)","4");
        params.put("sort(create_date)","desc");
        Page<ImallForbiddenRecordVO> forbiddenRecord = forbiddenRecordService.search(page, params);
        model.addAttribute("page",forbiddenRecord);
        return "imall/forbiddenrecord/forbidden_record_index";
    }

    @RequestMapping(value = "/forbid/index")
    public String indexForbid(Page page, HttpServletRequest request, Model model){
        page.setPer(20);
        Map<String,Object> params = new HashMap<>();
        params.put("is_deleted",false);
        params.put("forbidden_duration","4");
        params.put("sort(create_date)","desc");
        Page<ImallForbiddenRecordVO> forbiddenRecord = forbiddenRecordService.search(page, params);
        model.addAttribute("page",forbiddenRecord);
        return "/imall/forbiddenrecord/forbidden_record_forbid_index";
    }
}
