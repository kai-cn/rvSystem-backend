package com.workplat.imall.controller;

import com.google.common.collect.Maps;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.base.Logger;
import com.workplat.common.MD5Util;
import com.workplat.common.Page;
import com.workplat.imall.entity.ThemeCatalogItem;
import com.workplat.imall.entity.evaluate.EvaluateConf;
import com.workplat.imall.service.ThemeCatalogItemService;
import com.workplat.imall.service.ThemeCatalogService;
import com.workplat.imall.service.evaluate.EvaluateConfService;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName: EvaluateConfController
 * @Description:评论人配置
 * @Author: Yang Fan
 * @Date: 2021-08-12 10:56
 * @Version v1.0.0
 **/
@Logger("评论人配置")
@Controller
@RequestMapping("/evaluate/conf")
public class EvaluateConfController extends BaseWebController {

    @Autowired
    private ThemeCatalogService intermediaryThemeService;
    @Autowired
    private ThemeCatalogItemService themeCatalogItemService;
    @Autowired
    EvaluateConfService evaluateConfService;

    /**
     * 主页
     *
     * @param page
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/index")
    public String manage(Page page, HttpServletRequest request, Model model) {
        page.setPer(10);

        Map<String, Object> params = new HashMap<>(16);
        params.put("IS_deleted", false);
        String projectName = request.getParameter("projectName");
        if (StringUtils.isNotBlank(projectName)) {
            params.put("like(projectName)", "%" + projectName + "%");
        }
        String evaluator = request.getParameter("evaluator");
        if (StringUtils.isNotBlank(evaluator)) {
            params.put("like(evaluator)", "%" + evaluator + "%");
        }
        Page<EvaluateConf> evaluateConfPage = evaluateConfService.pageResult(page, params);
        //选中的数量
        Map<String, String> map = new HashMap<>();
        evaluateConfPage.getResultList().forEach(o -> {
            if (StringUtils.isNotBlank(o.getAgencyArea())) {
                int length = o.getAgencyArea().split(",").length;
                map.put(o.getId(), String.valueOf(length));
            } else {
                map.put(o.getId(), "0");
            }
        });
        model.addAttribute("themeId", "bfa81c06ffffffff9e54dee400000003");
        model.addAttribute("map", map);
        model.addAttribute("page", evaluateConfPage);
        return "agency/evaluate_conf";
    }

    /**
     * 添加窗口打开
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/addpage")
    public String itemToAdd(HttpServletRequest request, Model model) {
        String confId = request.getParameter("confId");
        //主题绑定的机构
        String themeId = "bfa81c06ffffffff9e54dee400000003";
        List<ThemeCatalogItem> themeCatalogItems = themeCatalogItemService.findByCatalogId(themeId);
        Map<String, String> agencyArea = Maps.newLinkedHashMap();
        if (!CollectionUtils.isEmpty(themeCatalogItems)) {
            themeCatalogItems.forEach(obj -> agencyArea.put(obj.getAgency().getId(), obj.getAgency().getName()));
        }

        model.addAttribute("area", agencyArea);
        if (confId != null) {
            EvaluateConf evaluateConf = evaluateConfService.findById(confId);
            //所选择的区域
            if (evaluateConf.getAgencyArea() != null) {
                List<String> area = Arrays.asList(evaluateConf.getAgencyArea().split(",")).stream().map(s -> (s.trim())).collect(Collectors.toList());
                Map<String, String> areaMap = new HashMap<>();
                area.forEach(obj -> areaMap.put(obj, agencyArea.get(obj)));
                model.addAttribute("areaMap", areaMap);
            }
            model.addAttribute("evaluateConf", evaluateConf);
        } else {
            model.addAttribute("evaluateConf", new EvaluateConf());
        }
        return "agency/evaluate_conf_add";
    }

    /**
     * 添加/修改
     *
     * @param evaluateConf
     * @return
     */
    @RequestMapping(value = "/add/conf")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addConf(@ModelAttribute("_evaluateConf") EvaluateConf evaluateConf) {

        //没有及代表新增
        if (StringUtils.isEmpty(evaluateConf.getId())) {
            evaluateConf.setPassword(MD5Util.string2MD5("111111"));
        } else {
            EvaluateConf conf = evaluateConfService.findById(evaluateConf.getId());
            evaluateConf.setPassword(conf.getPassword());
        }
        evaluateConfService.update(evaluateConf);
        return ResponseEntity.ok().build();
    }

    /**
     * 删除主题目录
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/delete")
    @ResponseBody
    public GenericResult itemDelete(HttpServletRequest request, Model model) {
        String confId = request.getParameter("confId");
        evaluateConfService.delete(confId);
        return SuccessResult.create();
    }

    /**
     * 修改密码
     *
     * @param request
     * @return
     */
    @RequestMapping(value = "/editpwd")
    @ResponseBody
    public GenericResult editPwd(HttpServletRequest request, Model model) {
        String confId = request.getParameter("confId");
        String pwd = request.getParameter("txtReason");
        EvaluateConf evaluateConf = evaluateConfService.findById(confId);
        evaluateConf.setPassword(MD5Util.string2MD5(pwd));
        evaluateConfService.update(evaluateConf);
        return SuccessResult.create();
    }
}
