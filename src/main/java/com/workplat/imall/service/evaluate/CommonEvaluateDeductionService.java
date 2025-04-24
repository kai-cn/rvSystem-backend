package com.workplat.imall.service.evaluate;

import com.workplat.imall.entity.evaluate.CommonEvaluateDeduction;

import java.util.List;
import java.util.Map;

public interface CommonEvaluateDeductionService {

    void save(CommonEvaluateDeduction deduction);

    void update(CommonEvaluateDeduction deduction);

    void delete(String id);

    List<CommonEvaluateDeduction> queryForList(Map<String, Object> params);
}
