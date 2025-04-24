package com.workplat.imall.service.impl;

import com.workplat.common.Page;
import com.workplat.imall.dao.AgencyDao;
import com.workplat.imall.dao.ThemeCatalogDao;
import com.workplat.imall.dao.ThemeCatalogItemDao;
import com.workplat.imall.entity.ThemeCatalog;
import com.workplat.imall.entity.ThemeCatalogItem;
import com.workplat.imall.service.ThemeCatalogItemService;
import com.workplat.imall.service.ThemeCatalogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: IntermediaryThemeServiceImpl
 * @Description:中介结构主题目录
 * @Author: Yang Fan
 * @Date: 2021-07-12 17:20
 * @Version V1.0.0
 **/
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class ThemeCatalogServiceImpl implements ThemeCatalogService {
    @Autowired
    ThemeCatalogDao themeCatalogDao;
    @Autowired
    ThemeCatalogItemDao themeCatalogItemDao;
    @Autowired
    AgencyDao agencyDao;
    @Autowired
    ThemeCatalogItemService themeCatalogItemService;

    @Override
    public List<ThemeCatalog> pagByAgencyItem(Page page, Map<String, Object> params) {
        return themeCatalogDao.queryForPage(page,params);

    }

    @Override
    public List<ThemeCatalog> queryAgencyItems(Map<String, Object> params) {
        return themeCatalogDao.queryForList(params);
    }

    @Override
    public int countByAgencyItem(Map<String, Object> params) {
        return themeCatalogDao.queryForCount(params);
    }

    @Override
    public void save(ThemeCatalog themeCatalog) {
        try{

            themeCatalogDao.save(themeCatalog);
        }catch (Exception e){
            log.error(e.getMessage());
        }
    }

    @Override
    public ThemeCatalog queryById(String id) {
        return themeCatalogDao.findLoad(id);
    }

    @Override
    public void update(ThemeCatalog themeCatalog) {
        ThemeCatalog entity = themeCatalogDao.findLoad(themeCatalog.getId());
        entity.setCatalogName(themeCatalog.getCatalogName());
        entity.setDescribe(themeCatalog.getDescribe());
        themeCatalogDao.update(entity);
    }

    @Override
    public void delete(String themeId) {
        ThemeCatalog entity = themeCatalogDao.findLoad(themeId);
        entity.setDelete(true);
        themeCatalogDao.update(entity);
    }

    @Override
    public void bindingAgency(String themeId, String agencyId) {
        try{
            ThemeCatalogItem themeCatalogItem = new ThemeCatalogItem();
            themeCatalogItem.setCatalog(themeCatalogDao.findLoad(themeId));
            themeCatalogItem.setAgency(agencyDao.findLoad(agencyId));
            themeCatalogItemDao.save(themeCatalogItem);
        }catch (Exception e){
        }
    }

    @Override
    public void unbindingAgency(String themeId, String agencyId) {

        ThemeCatalogItem themeCatalogItem = themeCatalogItemService.findRelation(themeId,agencyId);
        try{
            themeCatalogItemService.delete(themeCatalogItem);
        }catch (Exception e){

        }
    }

    @Override
    public List<ThemeCatalog> queryForList(Map<String, Object> params) {
        return themeCatalogDao.queryForList(params);
    }
}
