package com.workplat.approval.imall.service.impl;

import com.workplat.approval.imall.dao.AgencyDaoYs;
import com.workplat.approval.imall.service.AgencyServiceYs;
import com.workplat.imall.entity.AgencyBase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AgencyServiceYsImpl implements AgencyServiceYs {

    @Autowired
    AgencyDaoYs agencyDaoYs;

    @Override
    public List<AgencyBase> selectAgencyList(Map<String, Object> params) {
        return agencyDaoYs.showSelectAgencySql(params);
    }
}
