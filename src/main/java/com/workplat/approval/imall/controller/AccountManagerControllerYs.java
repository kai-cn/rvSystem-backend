package com.workplat.approval.imall.controller;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.imall.service.AgencyBaseYsService;
import com.workplat.approval.imall.service.ForbiddenRecordService;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.Page;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.vo.accountmanage.AccountVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;


@Controller
@RequestMapping(value = "/imall/account/manage")
public class AccountManagerControllerYs extends BaseWebController {
    @Autowired
    private LoginInfoService loginInfoService;
    @Autowired
    private AgencyBaseYsService agencyBaseService;
    @Autowired
    private ForbiddenRecordService forbiddenRecordService;

    /**
     * 展示页
     * @param page
     * @param request
     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/indexys")
    public GenericResult indexys(Page page, HttpServletRequest request, Model model){
        String curPage = request.getParameter("curPage");
        if (StringUtils.isNotBlank(curPage)) {
            page.setCurPage(Integer.valueOf(curPage));
        }
        String perPage = request.getParameter("perPage");
        if (StringUtils.isNotBlank(perPage)) {
            page.setPer(Integer.valueOf(perPage));
        } else {
            page.setPer(10);
        }
        Map<String,Object> params = new HashMap<>();
        String name = request.getParameter("agencyName");
        if(!StringUtils.isEmpty(name)){
            params.put("name",name);
        }
        String isLocalCompany = request.getParameter("isLocalCompany");
        if(!StringUtils.isEmpty(isLocalCompany)){
            params.put("isLocalCompany",isLocalCompany);
        }
        String isRecordedCompany = request.getParameter("isRecordedCompany");
        if(!StringUtils.isEmpty(isRecordedCompany)){
            params.put("isRecordedCompany",isRecordedCompany);
        }
        String relationType = request.getParameter("relationType");
        if(!StringUtils.isEmpty(relationType)){
            params.put("relationType",relationType);
        }
        String accountState = request.getParameter("accountState");
        if(!StringUtils.isEmpty(accountState)){
            params.put("accountState",accountState);
        }
        Page<AccountVO> resultList = loginInfoService.queryAllAccountsYs(page,params);
        return SuccessResult.create().setData(resultList);
//        model.addAttribute("resultList",resultList);
//        return "imall/accountmanage/account_manage_ys";
    }

    @RequestMapping(value = "/updateIsLocalCompanyById/{id}/{isLocalCompany}")
    @ResponseBody
    public GenericResult updateIsLocalCompanyById(@PathVariable String id, @PathVariable Boolean isLocalCompany){
        agencyBaseService.updateIsLocalCompanyById(id, isLocalCompany);
        return SuccessResult.create();
    }

    @RequestMapping(value = "/updateIsRecordedCompanyById/{id}/{isRecordedCompany}")
    @ResponseBody
    public GenericResult updateIsRecordedCompanyById(@PathVariable String id, @PathVariable Boolean isRecordedCompany){
        agencyBaseService.updateIsRecordedCompanyById(id, isRecordedCompany);
        return SuccessResult.create();
    }

    @ResponseBody
    @RequestMapping(value = "/dialog/forbidden")
    public GenericResult dialogForbidden(HttpServletRequest request, Model model){
        Map<String, Object> resultMap = new LinkedHashMap<>();
        String id = request.getParameter("id");
        Map<String,String> forbiddenDuration = CacheDict.dictMap.get("IMALL_FORBIDDEN_DURATION");
        resultMap.put("id",id);
        resultMap.put("forbiddenDuration", forbiddenDuration);
        return SuccessResult.create().setData(resultMap);
//        model.addAttribute("id",id);
//        model.addAttribute("forbiddenDuration",forbiddenDuration);
//        return "imall/accountmanage/dialog_forbidden";
    }

    @ResponseBody
    @RequestMapping(value = "/dialog/forbid")
    public GenericResult dialogForbid(HttpServletRequest request, Model model){
        Map<String, Object> resultMap = new LinkedHashMap<>();
        String id = request.getParameter("id");
        Map<String,String> forbiddenDuration = CacheDict.dictMap.get("IMALL_FORBIDDEN_DURATION");
        resultMap.put("id",id);
        resultMap.put("forbiddenDuration",forbiddenDuration);
        return SuccessResult.create().setData(resultMap);
        /*model.addAttribute("id",id);
        model.addAttribute("forbiddenDuration",forbiddenDuration);
        return "imall/accountmanage/dialog_forbid";*/
    }

    @RequestMapping(value = "/dialog/dishonestyLevel")
    public String dialogDishonestyLevel(HttpServletRequest request, Model model){
        String id = request.getParameter("id");
        Map<String,String> dishonestyLevel = CacheDict.dictMap.get("IMALL_DISHONESTY_LEVEL");
        model.addAttribute("id",id);
        model.addAttribute("dishonestyLevel",dishonestyLevel);
        return "imall/accountmanage/dialog_dishonesty_level";
    }

    /**
     * 保存失信等级
     * @param request
     * @return
     */
    @RequestMapping(value = "/save/dishonestyLevel")
    @ResponseBody
    public GenericResult saveDishonestyLevel(HttpServletRequest request){
        String accountId = request.getParameter("id");
        String dishonestyLevel = request.getParameter("dishonestyLevel");
        try {
            LoginInfo loginInfo = loginInfoService.findById(accountId);
//            loginInfo.setDishonestyLevel(dishonestyLevel);
            loginInfoService.update(loginInfo);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 失信处罚
     * @param request
     * @return
     */
    @Log(title = "失信处罚", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/forbidden/ys")
    @ResponseBody
    public GenericResult accountForbidden(HttpServletRequest request){
        String accountId = request.getParameter("id");
        String forbiddenDuration = request.getParameter("forbiddenDuration");
        String forbiddenReason = request.getParameter("forbiddenReason");
        String userName = SecurityUtils.getLoginUser().getUser().getNickName();
        try {
            loginInfoService.doForbidden(accountId, forbiddenDuration, forbiddenReason, userName);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }


    /**
     * 禁用账号
     * @param request
     * @return
     */
    @Log(title = "禁用账号", businessType = BusinessType.UPDATE)
    @RequestMapping(value = "/disable")
    @ResponseBody
    public GenericResult accountDisable(HttpServletRequest request){
        String accountId = request.getParameter("id");
        String forbiddenReason = request.getParameter("forbiddenReason");
        String userName = SecurityUtils.getLoginUser().getUser().getNickName();
        try {
            loginInfoService.doForbidden(accountId, "4", forbiddenReason, userName);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 启用账号
     * @param request
     * @return
     */
    @Log(title = "启用账号", businessType = BusinessType.UPDATE)
    @Transactional(rollbackFor = Exception.class)
    @RequestMapping(value = "/enable/ys")
    @ResponseBody
    public GenericResult accountEnable(HttpServletRequest request){
        String accountId = request.getParameter("accountId");
        try {
            loginInfoService.accountEnable(accountId);
            forbiddenRecordService.deleteByAccountId(accountId);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }
}
