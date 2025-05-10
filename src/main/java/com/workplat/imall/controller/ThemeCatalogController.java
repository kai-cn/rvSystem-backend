package com.workplat.imall.controller;

import com.google.common.collect.Maps;
import com.ruoyi.common.utils.SecurityUtils;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.ThemeCatalog;
import com.workplat.imall.entity.ThemeCatalogItem;
import com.workplat.imall.imallenum.AgencyEnum;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.ThemeCatalogItemService;
import com.workplat.imall.service.ThemeCatalogService;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: IntermediaryThemeController
 * @Description:中介机构主题目录
 * @Author: Yang Fan
 * @Date: 2021-07-12 16:05
 * @Version v1.0.0
 **/
@Controller
@RequestMapping(value = "/intermediary/theme")
public class ThemeCatalogController extends BaseWebController {

    @Autowired
    private ThemeCatalogService intermediaryThemeService;
    @Autowired
    private ThemeCatalogItemService themeCatalogItemService;
    @Autowired
    private AgencyService agencyService;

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
        String catalogName = request.getParameter("catalogName");
        if (StringUtils.isNotBlank(catalogName)) {
            params.put("like(catalogName)", "%" + catalogName + "%");
        }
        page.page(intermediaryThemeService.countByAgencyItem(params));
        List<ThemeCatalog> themeCatalogs = intermediaryThemeService.pagByAgencyItem(page, params);
        page.setResultList(themeCatalogs);
        model.addAttribute("page", page);
        return "agency/theme_catalog_list";
    }

    /**
     * 添加主题目录
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/to/add")
    public String itemToAdd(HttpServletRequest request, Model model) {
        return "agency/theme_catalog_add";
    }

    /**
     * 保存主题目录
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/add/json")
    @ResponseBody
    public GenericResult itemAdd(ThemeCatalog themeCatalog, HttpServletRequest request, Model model) {
        themeCatalog.setCreateBy(SecurityUtils.getLoginUser().getUser().getNickName());
        intermediaryThemeService.save(themeCatalog);
        return SuccessResult.create();
    }

    /**
     * 编辑主题目录
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/to/edit")
    public String itemToEdit(HttpServletRequest request, Model model) {
        String themeId = request.getParameter("themeId");
        ThemeCatalog themeCatalog = intermediaryThemeService.queryById(themeId);
        model.addAttribute("themeCatalog", themeCatalog);
        return "agency/theme_catalog_edit";
    }

    /**
     * 更新主题目录
     *
     * @param agencyItem
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/edit/json")
    @ResponseBody
    public GenericResult itemEdit(ThemeCatalog themeCatalog, HttpServletRequest request, Model model) {
        intermediaryThemeService.update(themeCatalog);
        return SuccessResult.create();
    }

    /**
     * 删除主题目录
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/delete")
    @ResponseBody
    public GenericResult itemDelete(HttpServletRequest request, Model model) {
        String themeId = request.getParameter("themeId");
        intermediaryThemeService.delete(themeId);
        return SuccessResult.create();
    }


    /**
     * 绑定机构信息
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/binding")
    public String bindingItem(HttpServletRequest request, Model model) {
        String themeId = request.getParameter("themeId");
        ThemeCatalog conf = intermediaryThemeService.queryById(themeId);
        model.addAttribute("conf", conf);
        model.addAttribute("confId", themeId);
        List<ThemeCatalogItem> themeCatalogItems = themeCatalogItemService.findByCatalogId(themeId);
        List<AgencyBase> resultList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(themeCatalogItems)) {
            themeCatalogItems.forEach(e -> {
                String id = e.getAgency().getId();
                AgencyBase agencyBase = agencyService.findById(e.getAgency().getId());
                resultList.add(agencyBase);
            });
        }
        model.addAttribute("resultList", resultList);
        model.addAttribute("themeId", themeId);
        return "agency/theme_business_bind_list";
    }


    /**
     * 获取机构列表
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/item/list/{themeId}")
    public Object itemList(@PathVariable String themeId, HttpServletRequest request, Model model) {
        String searchTitle = request.getParameter("searchTitle");
        Map<String, Object> params = Maps.newHashMap();
        if (StringUtils.isNotBlank(searchTitle)) {
            params.put("like(name)", "%" + searchTitle + "%");
        }
        params.put("deleted", false);
        params.put("state", AgencyEnum.ENABLE.getState());
        //所有中介机构
        List<AgencyBase> agencyBaseList = agencyService.queryForList(params);
        //主题绑定的机构
        List<ThemeCatalogItem> themeCatalogItems = themeCatalogItemService.findByCatalogId(themeId);
        List<Map<String, Object>> businesses = new ArrayList<>();
        for (AgencyBase agencyBase : agencyBaseList) {
            Map<String, Object> map = new HashMap<>();
            map.put("agencyBase", agencyBase);
            Boolean exist = false;
            for (ThemeCatalogItem themeCatalogItem : themeCatalogItems) {
                if (themeCatalogItem.getAgency().getId().equals(agencyBase.getId())) {
                    exist = true;
                }
            }
            if (exist) {
                map.put("flag", "checked");
            } else {
                map.put("flag", "unchecked");
            }
            businesses.add(map);
        }
        model.addAttribute("businesses", businesses);
        model.addAttribute("themeId", themeId);
        model.addAttribute("searchTitle", searchTitle);
        return "agency/item_list";
    }

    /**
     * 机构添加绑定
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/agency/bind")
    @ResponseBody
    public GenericResult itemBind(HttpServletRequest request, Model model) {
        String themeId = request.getParameter("themeId");
        String agencyId = request.getParameter("agencyId");
        try {
            intermediaryThemeService.bindingAgency(themeId, agencyId);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 机构解除绑定
     *
     * @param request
     * @param model
     * @return
     */
    @RequestMapping(value = "/agency/unbind")
    @ResponseBody
    public GenericResult itemUnbind(HttpServletRequest request, Model model) {
        String themeId = request.getParameter("themeId");
        String agencyId = request.getParameter("agencyId");
        try {
            intermediaryThemeService.unbindingAgency(themeId, agencyId);
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }
}
