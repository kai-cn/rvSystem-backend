package com.workplat.approval.imall.service.impl;

import com.workplat.approval.imall.service.AgencyQualityAuditServiceYs;
import com.workplat.imall.dao.AgencyQualityAuditDao;
import com.workplat.imall.entity.AgencyQualityAudit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AgencyQualityAuditServiceYsImpl implements AgencyQualityAuditServiceYs {

    @Autowired
    private AgencyQualityAuditDao agencyQualityAuditDao;

    @Override
    public void save(AgencyQualityAudit agencyQualityAudit) {
        agencyQualityAuditDao.save(agencyQualityAudit);
    }
}
