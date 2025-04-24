package com.workplat.imall.service;

import com.workplat.imall.entity.AgencyReviewInfo;

import java.util.List;

public interface AgencyReviewInfoService {

    void save(AgencyReviewInfo agencyReviewInfo);

    void update(AgencyReviewInfo agencyReviewInfo);

    AgencyReviewInfo findById(String id);

    void approval(AgencyReviewInfo agencyReviewInfo);

    void failed(AgencyReviewInfo agencyReviewInfo);

    List<AgencyReviewInfo> findByPersonName(String personName);

}
