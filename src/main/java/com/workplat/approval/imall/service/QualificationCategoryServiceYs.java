package com.workplat.approval.imall.service;

import com.workplat.imall.entity.Qualification;

import java.util.List;

public interface QualificationCategoryServiceYs {

    void save(Qualification qualification);

    List<Qualification> findChild();

    Qualification findByQualityCode(String qualityCode);

    Qualification findRootByQualityCode(String qualityCode);

}
