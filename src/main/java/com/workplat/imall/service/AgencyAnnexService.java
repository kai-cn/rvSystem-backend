package com.workplat.imall.service;

import com.workplat.imall.entity.AgencyAnnex;

import java.util.List;

public interface AgencyAnnexService {

    void save(AgencyAnnex agencyAnnex);

    List<AgencyAnnex> findList();

    void deleteAnnex(AgencyAnnex agencyAnnex) throws Exception;

}
