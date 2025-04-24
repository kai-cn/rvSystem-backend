package com.workplat.imall.service.evaluate;

import com.workplat.imall.entity.evaluate.EvaluateDeductionMetadata;

import java.util.List;
import java.util.Map;

public interface EvaluateDeductionMetadataService {

    void save(EvaluateDeductionMetadata deductionMetadata);

    void update(EvaluateDeductionMetadata deductionMetadata);

    void delete(String id);

    List<EvaluateDeductionMetadata> queryForList(Map<String, Object> params);

    EvaluateDeductionMetadata queryById(String id);
}
