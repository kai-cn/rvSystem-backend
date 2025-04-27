package com.workplat.approval.imall.service;

import com.workplat.imall.entity.AgencyQualification;

import java.util.List;
import java.util.Map;

public interface AgencyQualificationServiceYs {

    /**
     * 初始化页面时所需要展示的数据
     */
    Map<String,Object> showInitData();

    void save(AgencyQualification agencyQualification);

    void update(AgencyQualification agencyQualification);

    List<AgencyQualification> findByAgencyId(String agencyId);
}
