package com.workplat.approval.imall.service;

import com.workplat.imall.entity.AgencyBase;

public interface AgencyBaseYsService {


    int updateIsLocalCompanyById(String id, Boolean isLocalCompany);

    int updateIsRecordedCompanyById(String id, Boolean isLocalCompany);

    AgencyBase findByCreditCode(String creditCode);

    AgencyBase findById(String id);

    void save(AgencyBase agencyBase);

    void update(AgencyBase agencyBase);
}
