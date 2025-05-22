package com.workplat.imall.controller;

import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.common.Page;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.vo.accountmanage.AccountVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 中介超市账号管理模块
 */
@Controller
@RequestMapping(value = "/imall/account/manage")
public class AccountManageController extends BaseWebController {

    @Autowired
    private LoginInfoService loginInfoService;

    /**
     * 展示页
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/index")
    public String index(Page page, HttpServletRequest request, Model model){
        page.setPer(10);
        Map<String,Object> params = new HashMap<>();
        String name = request.getParameter("name");
        if(!StringUtils.isEmpty(name)){
            params.put("name",name);
        }
        String relationType = request.getParameter("relationType");
        if(!StringUtils.isEmpty(relationType)){
            params.put("relationType",relationType);
        }
        String accountState = request.getParameter("accountState");
        if(!StringUtils.isEmpty(accountState)){
            params.put("accountState",accountState);
        }
        Page<AccountVO> resultList = loginInfoService.queryAllAccounts(page,params);
        model.addAttribute("resultList",resultList);
        return "imall/accountmanage/account_manage";
    }

    /**
     * 禁用账号
     * @param request
     * @return
     */
    @RequestMapping(value = "/forbidden")
    @ResponseBody
    public GenericResult accountForbidden(HttpServletRequest request){
        String accountId = request.getParameter("accountId");
        try {
            Boolean result = loginInfoService.verification(accountId);
            if(result){
                return FailureResult.create("存在正在进行的项目无法被禁用！");
            }
            loginInfoService.accountForbidden(accountId);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 恢复账号
     * @param request
     * @return
     */
    @RequestMapping(value = "/enable")
    @ResponseBody
    public GenericResult accountEnable(HttpServletRequest request){
        String accountId = request.getParameter("accountId");
        try {
            loginInfoService.accountEnable(accountId);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 删除账号
     * @param request
     * @return
     */
    @Log(title = "删除账号", businessType = BusinessType.DELETE)
    @RequestMapping(value = "/delete")
    @ResponseBody
    public GenericResult deleteAccount(HttpServletRequest request){
        String accountId = request.getParameter("accountId");
        try {
            Boolean result = loginInfoService.verification(accountId);
            if(result){
                return FailureResult.create("存在正在进行的项目无法被删除！");
            }
            loginInfoService.deleteAccount(accountId);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 重置
     * @param request
     * @return
     */
    @RequestMapping(value = "/reset")
    @ResponseBody
    public GenericResult resetAccount(HttpServletRequest request){
        String accountId = request.getParameter("accountId");
        try {
            loginInfoService.reset(accountId);
        }catch (Exception e){
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

}
