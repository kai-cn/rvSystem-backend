package com.workplat.approval.imall.service.provinceservice.impl;

import com.workplat.approval.imall.dao.PullAgencyErrRecordDao;
import com.workplat.approval.imall.entity.provinceentity.PullAgencyErrRecord;
import com.workplat.approval.imall.service.provinceservice.PullAgencyErrRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PullAgencyErrRecordServiceImpl implements PullAgencyErrRecordService {

    @Autowired
    private PullAgencyErrRecordDao pullAgencyErrRecordDao;

    @Override
    public void save(PullAgencyErrRecord pullAgencyErrRecord) {
        pullAgencyErrRecordDao.save(pullAgencyErrRecord);
    }
}
