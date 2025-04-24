package com.workplat.imall.controller;

import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.entity.Bureau;
import com.workplat.approval.manage.system.BureauService;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.utils.JsonUtil;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.alibaba.fastjson2.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * QualificationCategoryController
 * @description 中介超市维护
 * @author lvning
 * @date 2020/1/17
 */
@Controller
@RequestMapping(value = "/qualification/category")
public class QualificationCategoryController extends BaseWebController {
    @Autowired
    private QualificationCategoryService qualificationCategoryService;
    @Autowired
    private BureauService bureauService;
    /**
     * 资质类别的首页
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/index")
    public String index(HttpServletRequest request, Model model){
        List<Qualification> qualifications = qualificationCategoryService.findAllList();
        JSONArray array = JsonUtil.qualificationToJson(qualifications,request);
        model.addAttribute("array",array);
        return "/imall/qualificationcategory/qualification_category_index";
    }

    /**
     * 主题树形菜单展现
     * @param request
     * @return
     */
    @RequestMapping(value = "/serviceType/json", produces = "application/json;charset=utf-8")
    @ResponseBody
    public JSONArray serviceTypeJson(HttpServletRequest request) {
        List<Qualification> qualifications = qualificationCategoryService.findAllRootQualifications();
        return JsonUtil.serviceTypeJson(qualifications, request);
    }

    /**
     * 资质类别信息详细展示页
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/show/info")
    public String catalogInfo(HttpServletRequest request, Model model){
        String levelCode = request.getParameter("levelCode");
        Qualification qualification = qualificationCategoryService.findByLevelCode(levelCode);
        model.addAttribute("qualification",qualification);
        return "/imall/qualificationcategory/qualification_category_info";
    }

    /**
     * 添加资质类别的窗口
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/add/info")
    public String addWin(HttpServletRequest request, Model model){
        String levelCode = request.getParameter("levelCode");
        List<Bureau> bureauList = getBureauList();
        String sort = qualificationCategoryService.autoIncreateStore();
        model.addAttribute("sort",sort);
        model.addAttribute("bureauList",bureauList);
        model.addAttribute("levelCode",levelCode);
        return "/imall/qualificationcategory/qualification_category_add";
    }

    /**
     * 保存资质类别
     * @param qualification
     * @return
     */
    @RequestMapping(value = "/add/json")
    @ResponseBody
    public GenericResult qualificationAdd(Qualification qualification){
        qualificationCategoryService.save(qualification);
        return SuccessResult.create();
    }

    /**
     * 编辑资质类别的窗口
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/edit/info")
    public String editWin(HttpServletRequest request, Model model){
        String levelCode = request.getParameter("levelCode");
        List<Bureau> bureauList = getBureauList();
        Qualification qualification= qualificationCategoryService.findByLevelCode(levelCode);
        model.addAttribute("bureauList",bureauList);
        model.addAttribute("levelCode",levelCode);
        model.addAttribute("qualification",qualification);
        return "/imall/qualificationcategory/qualification_category_edit";
    }

    /**
     * 更新资质类别的窗口
     * @param qualification
     * @return
     */
    @RequestMapping(value = "/edit/json")
    @ResponseBody
    public GenericResult qualificationEdit(Qualification qualification){
        qualificationCategoryService.edit(qualification);
        return SuccessResult.create();
    }

    /**
     * 删除资质类别信息
     * @param levelCode
     * @return
     */
    @RequestMapping(value = "/delete/info")
    @ResponseBody
    public GenericResult deleteQualification(String levelCode){
        qualificationCategoryService.delete(levelCode);
        return SuccessResult.create();
    }

    /**
     * 获取部门的方法
     * @return
     */
    private List<Bureau> getBureauList(){
        return bureauService.listEnterBureausAll(getSessionModel().getBureauArea());
    }

}
