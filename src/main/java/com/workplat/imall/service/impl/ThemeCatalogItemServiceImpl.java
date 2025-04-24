package com.workplat.imall.service.impl;

import com.google.common.collect.Maps;
import com.workplat.common.Page;
import com.workplat.imall.dao.ThemeCatalogItemDao;
import com.workplat.imall.entity.ThemeCatalogItem;
import com.workplat.imall.service.ThemeCatalogItemService;
import com.workplat.imall.vo.evalaute.CommonEvaluateDetailVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: ThemeCatalogItemServiceImpl
 * @Description:中介主题目录中介机构信息实现类
 * @Author: Yang Fan
 * @Date: 2021-07-13 15:08
 * @Version
 **/
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class ThemeCatalogItemServiceImpl implements ThemeCatalogItemService {

    @Autowired
    ThemeCatalogItemDao themeCatalogItemDao;

    @Override
    public void save(ThemeCatalogItem themeCatalogItem) {
        try{

            themeCatalogItemDao.save(themeCatalogItem);
        }catch (Exception e){
            log.error(e.getMessage());
        }
    }

    @Override
    public void update(ThemeCatalogItem themeCatalogItem) {
        ThemeCatalogItem entity = themeCatalogItemDao.findLoad(themeCatalogItem.getId());
        entity.setCatalog(themeCatalogItem.getCatalog());
        entity.setAgency(themeCatalogItem.getAgency());
        themeCatalogItemDao.update(entity);
    }

    @Override
    public void delete(ThemeCatalogItem themeCatalogItem) {
        themeCatalogItemDao.remove(themeCatalogItem);
    }

    @Override
    public List<ThemeCatalogItem> findByCatalogId(String catalogId) {
        Map<String,Object> params = Maps.newHashMap();
        params.put("catalog_id",catalogId);
        return themeCatalogItemDao.queryForList(params);
    }

    @Override
    public ThemeCatalogItem findRelation(String themeId, String agencyId) {
        Map<String,Object> params = Maps.newHashMap();
        params.put("catalog_id",themeId);
        params.put("agency_id",agencyId);
        List<ThemeCatalogItem> themeCatalogItems = themeCatalogItemDao.queryForList(params);
        if(CollectionUtils.isEmpty(themeCatalogItems)){
            return null;
        }
        return themeCatalogItems.get(0);
    }

    @Override
    public List<ThemeCatalogItem> queryForList(Map<String, Object> params) {
        return themeCatalogItemDao.queryForList(params);
    }

    @Override
    public int countByThemeCatalogItem(Map<String, Object> params) {
        return themeCatalogItemDao.listCount(params);
    }

    @Override
    public List<ThemeCatalogItem> pageByThemeCatalogItem(Page page, Map<String, Object> params) {
        return themeCatalogItemDao.list(params,page);
    }

    @Override
    public List<CommonEvaluateDetailVo> pageByThemeEvaluateDetaillist(Map<String, Object> params, Page page) {
        return themeCatalogItemDao.themeEvaluateDetaillist(params,page);
    }

    @Override
    public int countByThemeEvaluateDetaillist(Map<String, Object> params) {
        return themeCatalogItemDao.themeEvaluateDetaillistCount(params);
    }


}
