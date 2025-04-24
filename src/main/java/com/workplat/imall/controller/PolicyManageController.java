package com.workplat.imall.controller;

import com.workplat.common.Page;
import com.workplat.imall.entity.LawRelation;
import com.workplat.imall.entity.PolicyBasis;
import com.workplat.imall.service.LawRelationService;
import com.workplat.imall.service.PolicyBasisService;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/1/19 16:10
 * Description:
 */
@Controller
@RequestMapping(value = "/policy/manage")
public class PolicyManageController {

    @Resource
    PolicyBasisService policyBasisService;
    @Autowired
    private LawRelationService lawRelationService;

    @RequestMapping("/index")
    public String index(Model model, Page page, String deptName, String name, String wenhao, String clauseNo) {
        page.setPer(10);
        Map<String, Object> param = new HashMap<>();
        if (!StringUtils.isEmpty(deptName)) {
            param.put("like(deptName)", "%" + deptName + "%");
        }
        if (!StringUtils.isEmpty(name)) {
            param.put("like(name)", "%" + name + "%");
        }
        if (!StringUtils.isEmpty(wenhao)) {
            param.put("like(wenhao)", "%" + wenhao + "%");
        }
        if (!StringUtils.isEmpty(clauseNo)) {
            param.put("like(clauseNo)", "%" + clauseNo + "%");
        }
        param.put("sort(sort)", "asc");
        policyBasisService.queryForPage(page, param);

        model.addAttribute("page", page);
        return "/imall/policymanage/policy_manage_index";
    }

    @RequestMapping("/update")
    @ResponseBody
    public GenericResult updatePolicy(PolicyBasis policyBasis) {
        if (policyBasis == null) {
            return FailureResult.create("数据异常，更新失败。");
        } else {
            policyBasisService.updatePolicy(policyBasis);
            return SuccessResult.create().setAttr("message", "保存成功。");
        }
    }

    @RequestMapping("/add")
    @ResponseBody
    public GenericResult addPolicy(PolicyBasis policyBasis) {
        if (policyBasis == null) {
            return FailureResult.create("数据异常，保存失败。");
        } else {
            policyBasisService.savePolicy(policyBasis);
            return SuccessResult.create().setAttr("message", "保存成功。");
        }
    }

    @RequestMapping("/delete")
    @ResponseBody
    public GenericResult deletePolicy(String id) {
        PolicyBasis policyBasis = policyBasisService.loadPolicy(id);
        if (policyBasis == null) {
            return FailureResult.create("未找到该条记录。");
        } else {
            policyBasisService.deletePolicy(policyBasis);
            return SuccessResult.create().setAttr("message", "删除成功。");
        }
    }

    @RequestMapping("/modify/state")
    @ResponseBody
    public GenericResult modifyPolicyState(String id) {
        PolicyBasis policyBasis = policyBasisService.loadPolicy(id);
        if (policyBasis == null) {
            return FailureResult.create("未找到该条记录。");
        } else {
            policyBasisService.modifyPolicyState(policyBasis);
            return SuccessResult.create().setAttr("message", "修改状态成功。");
        }
    }

    @RequestMapping("/dialog/update")
    public String dialogUpdate(Model model, String id) {
        if (!StringUtils.isEmpty(id)) {
            PolicyBasis policyBasis = policyBasisService.loadPolicy(id);
            model.addAttribute("policy", policyBasis);
        }
        return "/imall/policymanage/modify_dialog";
    }

    @RequestMapping("/dialog/add")
    public String dialogAdd(Model model) {
        int currentSort = policyBasisService.getMaxSort();
        model.addAttribute("sort", currentSort);
        return "/imall/policymanage/add_dialog";
    }


    /**
     * 选择的依据的窗口
     * @param request
     * @return
     */
    @RequestMapping("/select/win")
    public String selectWin(HttpServletRequest request,Model model) {
        String policyId = request.getParameter("policyId");
        String intermediaryId = request.getParameter("intermediaryId");
        model.addAttribute("policyId", policyId);
        model.addAttribute("intermediaryId", intermediaryId);
        return "/imall/policymanage/select_win";
    }


    @RequestMapping("/all/list")
    public String queryAllList(HttpServletRequest request,Model model) {
        String searchName = request.getParameter("searchName");
        String intermediaryId = request.getParameter("intermediaryId");
        Map<String, Object> params = new HashMap<>();
        if(StringUtils.isNotBlank(searchName)){
            params.put("like(name)","%"+searchName+"%");
        }
        List<PolicyBasis> policyBasisList = policyBasisService.queryForValidList(params);
        List<LawRelation> lawRelations = lawRelationService.findByIntermediaryId(intermediaryId);
        List<Map<String,Object>> resultList = new ArrayList<>();
        for(PolicyBasis policyBasis:policyBasisList){
            String checkFlag = "unchecked";
            Map<String,Object> map = new HashMap<>();
            map.put("policyBasis",policyBasis);
            for(LawRelation lawRelation:lawRelations){
                if(lawRelation.getPolicyBasisId().equals(policyBasis.getId())){
                    checkFlag="checked";
                }
            }
            map.put("checkFlag",checkFlag);
            resultList.add(map);
        }
        model.addAttribute("resultList",resultList);
        model.addAttribute("intermediaryId",intermediaryId);
        return "/imall/policymanage/policy_list";
    }

}
