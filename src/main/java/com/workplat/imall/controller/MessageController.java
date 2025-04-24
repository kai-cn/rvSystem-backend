package com.workplat.imall.controller;

import com.workplat.approval.controller.BaseWebController;
import com.workplat.common.Page;
import com.workplat.imall.entity.message.Complaint;
import com.workplat.imall.service.message.ComplaintService;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 消息管理
 */
@Controller
@RequestMapping(value = "/imall/message/manage")
public class MessageController extends BaseWebController {

    @Resource
    private ComplaintService complaintService;

    @RequestMapping(value = "/index")
    public String index(Page page, HttpServletRequest request, Model model){
        String agencyName = request.getParameter("agencyName");
        String projectName = request.getParameter("projectName");
        String entrustName = request.getParameter("entrustName");
        Map<String,Object> params = new HashMap<>();
        if(StringUtils.isNotBlank(agencyName)){
            params.put("like(agencyName)","%"+agencyName+"%");
        }
        if(StringUtils.isNotBlank(projectName)){
            params.put("like(projectName)","%"+projectName+"%");
        }
        if(StringUtils.isNotBlank(entrustName)){
            params.put("like(entrustName)","%"+entrustName+"%");
        }
        Page<Complaint> complaintPage = complaintService.complaintPage(page,params);
        model.addAttribute("resultList",complaintPage);
        return "imall/message/complaint_index";
    }

    @RequestMapping(value = "/delete")
    @ResponseBody
    public GenericResult delete(HttpServletRequest request){
        complaintService.deleteComplaint(request.getParameter("id"));
        return SuccessResult.create();
    }
}
