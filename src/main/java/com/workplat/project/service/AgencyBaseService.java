package com.workplat.project.service;

import com.workplat.imall.entity.AgencyBase;

public interface AgencyBaseService {

    int updateIsLocalCompanyById(String id, Boolean isLocalCompany);

    AgencyBase findByCreditCode(String creditCode);

    AgencyBase findById(String id);

    void save(AgencyBase agencyBase);

    void update(AgencyBase agencyBase);

}
