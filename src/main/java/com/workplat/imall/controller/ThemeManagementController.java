package com.workplat.imall.controller;

import com.workplat.approval.controller.BaseWebController;
import com.workplat.base.Logger;
import com.workplat.common.Page;
import com.workplat.imall.entity.ThemeCatalog;
import com.workplat.imall.entity.ThemeCatalogItem;
import com.workplat.imall.service.ThemeCatalogItemService;
import com.workplat.imall.service.ThemeCatalogService;
import com.workplat.imall.service.evaluate.CommonEvaluateService;
import com.workplat.imall.vo.evalaute.CommentScore;
import com.workplat.imall.vo.evalaute.CommonEvaluateDetailVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: ThemeCatalogController
 * @Description:中介机构主题管理
 * @Author: Yang Fan
 * @Date: 2021-07-22 17:00
 * @Version
 **/
@Logger("中介机构主题管理")
@Controller
@RequestMapping("/intermediary/themeManagement")
public class ThemeManagementController extends BaseWebController {

    @Autowired
    private ThemeCatalogService themeCatalogService;
    @Autowired
    private ThemeCatalogItemService themeCatalogItemService;
    @Autowired
    private CommonEvaluateService commonEvaluateService;

    /**
     * 首页
     *
     * @param model
     * @return
     */
    @Logger("首页")
    @RequestMapping(value = "/index")
    public String index(Model model) {
        Map<String, Object> params = new HashMap<>(16);
        params.put("IS_deleted", false);
        List<ThemeCatalog> confs = themeCatalogService.queryForList(params);
        model.addAttribute("confs", confs);
        return "/agency/reveal/reveal_manage_index";
    }

    @Logger("项目列表")
    @RequestMapping(value = "/list")
    public String themeManagementList(Page page, HttpServletRequest request, Model model) {
        page.setPer(15);

        String catalogId = request.getParameter("catalogId");
        String name = request.getParameter("name");
        model.addAttribute("catalogId", catalogId);
        //绑定机构信息
        Map<String, Object> params = new HashMap<>(16);
        params.put("IS_deleted", false);
        params.put("catalog_id", catalogId);
        //如果有筛选
        if (name != null && !"".equals(name)) {
            params.put("name", name);
        }
        List<ThemeCatalogItem> themeCatalogItems = themeCatalogItemService.pageByThemeCatalogItem(page, params);
        //获取所有机构评分情况
        final List<CommentScore> scoreList = commonEvaluateService.findAllScore();

        //默认展示数据设置
        List<CommonEvaluateDetailVo> commonEvaluateDetailVos = new ArrayList<>();
        themeCatalogItems.forEach(obj -> {
            CommonEvaluateDetailVo vo = new CommonEvaluateDetailVo();
            vo.setAgencyBaseId(obj.getAgency().getId());
            vo.setFaren(obj.getAgency().getFaren());
            vo.setName(obj.getAgency().getName());
            vo.setShxydm(obj.getAgency().getShxydm());
            vo.setOwnerRating(0.0);
            vo.setIndustryRating(0.0);
            vo.setWorkReformRating(0.0);
            vo.setOwnerRatingCount(0);
            vo.setIndustryRatingCount(0);
            vo.setWorkReformRatingCount(0);
            commonEvaluateDetailVos.add(vo);
        });

        //分数
        scoreList.forEach(obj -> {
            commonEvaluateDetailVos.forEach(o -> {
                if (obj.getAgencyBaseId().equals(o.getAgencyBaseId())) {
                    if ("业主评价".equals(obj.getEvaluateType())) {
                        o.setOwnerRating(obj.getScore());
                        o.setOwnerRatingCount(obj.getCount());
                    }
                    if ("行业主管".equals(obj.getEvaluateType())) {
                        o.setIndustryRating(obj.getScore());
                        o.setIndustryRatingCount(obj.getCount());
                    }
                    if ("工改办".equals(obj.getEvaluateType())) {
                        o.setWorkReformRating(obj.getScore());
                        o.setWorkReformRatingCount(obj.getCount());
                    }
                }
            });
        });
        page.page(themeCatalogItemService.countByThemeCatalogItem(params));
        page.setResultList(commonEvaluateDetailVos);
        model.addAttribute("page", page);
        return "/agency/reveal/reveal_list";
    }
}
