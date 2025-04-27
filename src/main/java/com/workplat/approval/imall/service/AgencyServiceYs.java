package com.workplat.approval.imall.service;

import com.workplat.imall.entity.AgencyBase;

import java.util.List;
import java.util.Map;

public interface AgencyServiceYs {

    /**
     * 展示可供选择的中介机构集合
     * @param params
     * @return
     */
    List<AgencyBase> selectAgencyList(Map<String,Object> params);
}
