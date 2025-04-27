package com.workplat.approval.imall.controller;

import com.workplat.approval.imall.entity.ImallQualityLevel;
import com.workplat.approval.imall.service.QualificationCategoryServiceYs;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping(value = "/qualification/category/ys")
public class QualificationCategoryControllerYs {

    @Autowired
    QualityLevelService qualityLevelService;

    @Autowired
    private QualificationCategoryServiceYs qualificationCategoryServiceYs;

    @Autowired
    private QualificationCategoryService qualificationCategoryService;

    /**
     * 保存资质类别
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/add/json")
    @ResponseBody
    public GenericResult qualificationAdd(Qualification qualification, HttpServletRequest request, Model model){
        qualificationCategoryServiceYs.save(qualification);
        return SuccessResult.create();
    }

    @RequestMapping(value = "/add/level/page")
    public String addLevelPage(HttpServletRequest request, Model model){
        String levelCode = request.getParameter("levelCode");
        Qualification byLevelCode = qualificationCategoryService.findByLevelCode(levelCode);
        model.addAttribute("qualificationId",byLevelCode.getId());
        return "imall/qualification/qualification_add_level";
    }

    @RequestMapping(value = "/add/level")
    @ResponseBody
    public GenericResult addLevel(HttpServletRequest request, Model model){
        String qualificationId = request.getParameter("qualificationId");
        String qualityLevelName = request.getParameter("qualityLevelName");
        String qualityLevelCode = request.getParameter("qualityLevelCode");
        Qualification qualification = qualificationCategoryService.findById(qualificationId);
        ImallQualityLevel imallQualityLevel = new ImallQualityLevel();
        imallQualityLevel.setQualification(qualification);
        imallQualityLevel.setQualityLevelCode(qualityLevelCode);
        imallQualityLevel.setQualityLevelName(qualityLevelName);
        qualityLevelService.save(imallQualityLevel);
        return SuccessResult.create();
    }

}
