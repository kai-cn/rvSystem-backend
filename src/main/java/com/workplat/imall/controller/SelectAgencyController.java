package com.workplat.imall.controller;

import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.utils.TimeUtil;
import com.workplat.imall.vo.projectmanage.ProjectInviteVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
 * 后台抽取（分随机抽取和，竞价选取）
 */
@Controller
@Slf4j
@RequestMapping("/imall/select")
public class SelectAgencyController {

    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private ProjectInviteService projectInviteService;

    /**
     * 显示所有随机抽取项目返回方法
     * @return
     */
//    @RequestMapping(value = "/random/index")
//    public String randomSelectAgencyIndex(Page page, HttpServletRequest request, Model model){
//        page.setPer(15);
//        Map<String,String> params = new HashMap<>(16);
//        String projectName = request.getParameter("projectName");
//        String purchaseNumber = request.getParameter("purchaseNumber");
//        if(StringUtils.isNotBlank(projectName)){
//            params.put("projectName",projectName);
//        }
//        if(StringUtils.isNotBlank(purchaseNumber)){
//            params.put("purchaseNumber",purchaseNumber);
//        }
//        List<ProjectPublicVO> projectPublics = projectPublicService.findRandomSelectProject(page,params);
//        Integer num = projectPublicService.countRandomSelectProject(params);
//        page.page(num);
//        page.setResultList(projectPublics);
//        model.addAttribute("page",page);
//        return "imall/selectAgency/random_select";
//    }


    /**
     * 选取弹窗
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/random/form")
    public String selectForm(HttpServletRequest request, Model model){
        //项目的id
        String projectId = request.getParameter("id");
        //显示滚动的机构
        List<ProjectInviteVO> projectInviteVOS = projectInviteService.queryForProjectInviteSql(projectId);
        model.addAttribute("projectId",projectId);
        model.addAttribute("results",projectInviteVOS);
        return "imall/selectAgency/random_select_form";
    }


    /**
     * 随机抽选机构抽取方法
     * @param request
     * @return
     */
    @RequestMapping(value = "/random")
    @ResponseBody
    public GenericResult randomSelectAgency(HttpServletRequest request){
        //项目的id
        String projectId = request.getParameter("projectId");
        String inviteId = request.getParameter("id");
        //对被选中的机构进行选取
        //判断是否报名截止时间
        ProjectPublic projectPublic = projectPublicService.findById(projectId);
        Date now = new Date();
        Date deadline = TimeUtil.timeCalculationDate(projectPublic);
        if(now.before(deadline)){
            return FailureResult.create("该项目还在报名中无法报名！");
        }
        try{
            //更新这项目状态为进行中
            projectPublicService.selectAgency(projectPublic,inviteId);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

}
