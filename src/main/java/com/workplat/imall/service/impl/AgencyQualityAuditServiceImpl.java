package com.workplat.imall.service.impl;

import com.workplat.imall.dao.AgencyQualityAuditDao;
import com.workplat.imall.entity.AgencyQualityAudit;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.service.AgencyQualityAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@Transactional(rollbackFor = Exception.class)
public class AgencyQualityAuditServiceImpl implements AgencyQualityAuditService {

    @Autowired
    private AgencyQualityAuditDao agencyQualityAuditDao;

    /**
     * 审核通过
     */
    public static final String AUDIT_PASS = "1";

    /**
     * 审核不通过
     */
    public static final String AUDIT_FAILED = "2";


    @Override
    public void approval(AgencyQualityAudit agencyQualityAudit) {
        agencyQualityAudit.setAdopt(AUDIT_PASS);
        agencyQualityAudit.setAuditTime(new Date());
        agencyQualityAuditDao.update(agencyQualityAudit);
    }

    @Override
    public void failed(AgencyQualityAudit agencyQualityAudit) {
        agencyQualityAudit.setAdopt(AUDIT_FAILED);
        agencyQualityAudit.setAuditTime(new Date());
        agencyQualityAuditDao.update(agencyQualityAudit);
    }

    @Override
    public void expired(AgencyQualityAudit agencyQualityAudit) {
        agencyQualityAudit.setAdopt(AuditEnum.EXPIRED.getState());
        agencyQualityAudit.setAuditTime(new Date());
        agencyQualityAuditDao.update(agencyQualityAudit);
    }

    @Override
    public void deactivated(AgencyQualityAudit agencyQualityAudit) {
        agencyQualityAudit.setAdopt(AuditEnum.DEACTIVATED.getState());
        agencyQualityAudit.setAuditTime(new Date());
        agencyQualityAuditDao.update(agencyQualityAudit);
    }

    @Override
    public AgencyQualityAudit findById(String id) {
        return agencyQualityAuditDao.findLoad(id);
    }

    @Override
    public void review(AgencyQualityAudit agencyQualityAudit, int flag) {
        if(flag == 1){
            agencyQualityAudit.setAdopt(AuditEnum.AUDIT_PASS.getState());
        }else{
            agencyQualityAudit.setAdopt(AuditEnum.REVIEWFAIL.getState());
            agencyQualityAudit.setReason("年度复审不通过");
        }
        agencyQualityAudit.setAuditTime(new Date());
        agencyQualityAuditDao.update(agencyQualityAudit);
    }
}
