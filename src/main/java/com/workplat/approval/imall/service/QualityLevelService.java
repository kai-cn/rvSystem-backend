package com.workplat.approval.imall.service;

import com.workplat.approval.imall.entity.ImallQualityLevel;
import com.workplat.common.Page;
import com.workplat.imall.entity.Qualification;

import java.util.List;
import java.util.Map;

public interface QualityLevelService {
    void save(ImallQualityLevel imallQualityLevel);

    Page<ImallQualityLevel> queryAll(Page page, Map<String, Object> params);

    ImallQualityLevel findById(String id);

    void deleteQualityLevel(ImallQualityLevel imallQualityLevel);

    void update(ImallQualityLevel imallQualityLevel);

    List<ImallQualityLevel> findByQualificationId(String id);

    Map<String,String> findQualificationLevel(Qualification qualification);

    Map<String, String> findQualityName(Map<String, String> map);
}
