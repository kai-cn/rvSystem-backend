package com.workplat.approval.imall.controller;

import com.workplat.approval.imall.entity.ImallQualityLevel;
import com.workplat.approval.imall.service.QualificationCategoryServiceYs;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.common.Page;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping(value = "/imall/quality/level")
public class ImallQualityLevelController {

    @Autowired
    QualityLevelService qualityLevelService;
    @Autowired
    QualificationCategoryServiceYs qualificationCategoryServiceYs;
    @Autowired
    QualificationCategoryService qualificationCategoryService;

    @RequestMapping(value = "/index")
    public String index(Page page, HttpServletRequest request, Model model){
        page.setPer(20);
        Map<String,Object> params = new HashMap<>();
        String qualityName = request.getParameter("qualityName");
        if(StringUtils.isNotBlank(qualityName)){
            params.put("like(qualification.qualityName)","%"+qualityName+"%");
        }
        Page<ImallQualityLevel> resultList = qualityLevelService.queryAll(page,params);
        model.addAttribute("page",resultList);
        return "imall/qualification/qualification_level_index";
    }

    @RequestMapping(value = "/update/page")
    public String updatePage(Page page, HttpServletRequest request, Model model){
        String id = request.getParameter("id");
        ImallQualityLevel imallQualityLevel = qualityLevelService.findById(id);
        model.addAttribute("imallQualityLevel",imallQualityLevel);
        return "imall/qualification/qualification_level_update";
    }

    @RequestMapping("/delete")
    @ResponseBody
    public GenericResult deleteQualityLevel(String id) {
        ImallQualityLevel imallQualityLevel = qualityLevelService.findById(id);
        if (imallQualityLevel == null) {
            return FailureResult.create("未找到该条记录。");
        } else {
            qualityLevelService.deleteQualityLevel(imallQualityLevel);
            return SuccessResult.create().setAttr("message", "删除成功。");
        }
    }
    @RequestMapping(value = "/update/level")
    @ResponseBody
    public GenericResult addLevel(HttpServletRequest request, Model model){
        String id = request.getParameter("id");
        String qualityLevelName = request.getParameter("qualityLevelName");
        String qualityLevelCode = request.getParameter("qualityLevelCode");
        ImallQualityLevel imallQualityLevel = qualityLevelService.findById(id);
        imallQualityLevel.setQualityLevelCode(qualityLevelCode);
        imallQualityLevel.setQualityLevelName(qualityLevelName);
        qualityLevelService.update(imallQualityLevel);
        return SuccessResult.create();
    }

    @RequestMapping("/sync")
    @ResponseBody
    public GenericResult sync() {
        List<Qualification> child = qualificationCategoryServiceYs.findChild();
        for (Qualification qualification : child) {
            String pLevelCode = qualification.getLevelCode().substring(0, 4);
            System.out.println(pLevelCode);
            Qualification pQualification = qualificationCategoryService.findByLevelCode(pLevelCode);
            List<ImallQualityLevel> imallQualityLevels = qualityLevelService.findByQualificationId(pQualification.getId());
            if(imallQualityLevels!=null && imallQualityLevels.size()>0){
                for (ImallQualityLevel imallQualityLevel : imallQualityLevels) {
                    String qualityLevelCode = imallQualityLevel.getQualityLevelCode();
                    String qualityLevelName = imallQualityLevel.getQualityLevelName();
                    ImallQualityLevel newImallQualityLevel = new ImallQualityLevel();
                    newImallQualityLevel.setQualification(qualification);
                    newImallQualityLevel.setQualityLevelName(qualityLevelName);
                    newImallQualityLevel.setQualityLevelCode(qualityLevelCode);
                    qualityLevelService.save(newImallQualityLevel);
                }
            }
        }
        return SuccessResult.create().setAttr("message", "删除成功。");

    }
}
