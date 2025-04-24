package com.workplat.imall.service.impl;

import com.workplat.imall.dao.AgencyReviewInfoDao;
import com.workplat.imall.entity.AgencyReviewInfo;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.service.AgencyReviewInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class AgencyReviewInfoServiceImpl implements AgencyReviewInfoService {

    @Autowired
    private AgencyReviewInfoDao agencyReviewInfoDao;


    /**
     * 审核通过
     */
    public static final String AUDIT_PASS = "1";

    /**
     * 审核不通过
     */
    public static final String AUDIT_FAILED = "2";


    @Override
    public void save(AgencyReviewInfo agencyReviewInfo) {
        agencyReviewInfoDao.save(agencyReviewInfo);
    }

    @Override
    public void update(AgencyReviewInfo agencyReviewInfo) {
        agencyReviewInfoDao.update(agencyReviewInfo);
    }

    @Override
    public AgencyReviewInfo findById(String id) {
        return agencyReviewInfoDao.findLoad(id);
    }

    @Override
    public void approval(AgencyReviewInfo agencyReviewInfo) {
        agencyReviewInfo.setAdopt(AuditEnum.AUDIT_PASS.getState());
        agencyReviewInfo.setAuditTime(new Date());
        agencyReviewInfoDao.update(agencyReviewInfo);
    }

    @Override
    public void failed(AgencyReviewInfo agencyReviewInfo) {
        agencyReviewInfo.setAdopt(AuditEnum.AUDIT_FAIL.getState());
        agencyReviewInfo.setAuditTime(new Date());
        agencyReviewInfoDao.update(agencyReviewInfo);
    }

    @Override
    public List<AgencyReviewInfo> findByPersonName(String personName){
        Map<String,Object> map = new HashMap<>();
        map.put("person_name",personName);
        return agencyReviewInfoDao.queryForList(map);
    }

}
