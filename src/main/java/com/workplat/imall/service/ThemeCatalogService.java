package com.workplat.imall.service;

import com.workplat.common.Page;
import com.workplat.imall.entity.ThemeCatalog;

import java.util.List;
import java.util.Map;

public interface ThemeCatalogService {

    List<ThemeCatalog> pagByAgencyItem(Page page, Map<String, Object> params);

    List<ThemeCatalog> queryAgencyItems(Map<String, Object> params);

    int countByAgencyItem(Map<String, Object> params);

    void save(ThemeCatalog themeCatalog);

    ThemeCatalog queryById(String id);

    void update(ThemeCatalog themeCatalog);

    void delete(String themeId);

    void bindingAgency(String themeId, String agencyId);

    void unbindingAgency(String themeId, String agencyId);

    List<ThemeCatalog> queryForList(Map<String, Object> params);
}
