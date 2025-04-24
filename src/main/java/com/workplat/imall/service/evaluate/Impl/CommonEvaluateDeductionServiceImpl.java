package com.workplat.imall.service.evaluate.Impl;

import com.workplat.imall.dao.evaluate.CommonEvaluateDeductionDao;
import com.workplat.imall.entity.evaluate.CommonEvaluateDeduction;
import com.workplat.imall.service.evaluate.CommonEvaluateDeductionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: CommonEvaluateDeductionServiceImpl
 * @Description:
 * @Author: Yang Fan
 * @Date: 2021-09-18 17:25
 * @Version
 **/
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class CommonEvaluateDeductionServiceImpl implements CommonEvaluateDeductionService {

    @Autowired
    CommonEvaluateDeductionDao deductionDao;

    @Override
    public void save(CommonEvaluateDeduction deduction) {
        deductionDao.save(deduction);
    }

    @Override
    public void update(CommonEvaluateDeduction deduction) {
        deductionDao.update(deduction);
    }

    @Override
    public void delete(String id) {
        CommonEvaluateDeduction deduction = deductionDao.findLoad(id);
        deductionDao.remove(deduction);
    }

    @Override
    public List<CommonEvaluateDeduction> queryForList(Map<String, Object> params) {
        return deductionDao.queryForList(params);
    }
}
