package com.workplat.imall.service;

import com.workplat.common.Page;
import com.workplat.imall.entity.ThemeCatalogItem;
import com.workplat.imall.vo.evalaute.CommonEvaluateDetailVo;

import java.util.List;
import java.util.Map;

public interface ThemeCatalogItemService {

    void save(ThemeCatalogItem themeCatalogItem);

    void update(ThemeCatalogItem themeCatalogItem);

    void delete(ThemeCatalogItem themeCatalogItem);

    /**
     * 根据主题目录的id查询关系
     * @param catalogId 主题目录id
     * @return
     */
    List<ThemeCatalogItem> findByCatalogId(String catalogId);

    /**
     * 根据主题目录的id和中介机构的id查询关系
     * @param agencyItemId
     * @return
     */
    ThemeCatalogItem findRelation(String themeId, String agencyId);

    /**
     * 条件查询列表
     * @param params
     * @return
     */
    List<ThemeCatalogItem> queryForList(Map<String,Object> params);

    /**
     * 数量
     * @param params
     * @return
     */
    int countByThemeCatalogItem(Map<String, Object> params);

    /**
     * 主题机构信息的明细
     * @param page
     * @param params
     * @return
     */
    List<ThemeCatalogItem> pageByThemeCatalogItem(Page page, Map<String, Object> params);

    /**
     * 主题下机构信息的综合分数
     * @param params
     * @param page
     * @return
     */
    List<CommonEvaluateDetailVo> pageByThemeEvaluateDetaillist(Map<String, Object> params, Page page);

    /**
     * 主题下机构信息的综合分数数量
     * @param params
     * @return
     */
    int countByThemeEvaluateDetaillist(Map<String, Object> params);
}
