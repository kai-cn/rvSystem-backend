package com.workplat.approval.imall.service.provinceservice;

import com.workplat.approval.imall.dao.JxLoginRecordDao;
import com.workplat.approval.imall.entity.JxLoginRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
public class JxLoginRecordService {

    @Autowired
    private JxLoginRecordDao jxLoginRecordDao;

    public void save(JxLoginRecord loginRecord){
        jxLoginRecordDao.save(loginRecord);
    }
}
