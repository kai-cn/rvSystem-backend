package com.workplat.imall.service.record.impl;


import com.workplat.imall.dao.record.ProvinceApiCallConditionDao;
import com.workplat.imall.entity.record.ProvinceApiCallCondition;
import com.workplat.imall.service.record.ProvinceApiCallConditionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = Exception.class)
public class ProvinceApiCallConditionServiceImpl implements ProvinceApiCallConditionService {

    @Autowired
    private ProvinceApiCallConditionDao provinceApiCallConditionDao;

    @Override
    public void save(ProvinceApiCallCondition provinceApiCallCondition){
        provinceApiCallConditionDao.save(provinceApiCallCondition);
    }

}
