package com.workplat.imall.service.evaluate;

import com.workplat.common.Page;
import com.workplat.imall.entity.evaluate.EvaluateMetaData;

import java.util.List;
import java.util.Map;

public interface EvaluateMetaDataService {

    void save(EvaluateMetaData evaluateMetaData);

    void update(EvaluateMetaData evaluateMetaData);

    void delete(String id);

    EvaluateMetaData queryById(String id);
    /**
     * 条件查询列表
     * @param params
     * @return
     */
    List<EvaluateMetaData> queryForList(Map<String,Object> params);

    /**
     * 数量
     * @param params
     * @return
     */
    int countByEvaluateMetaData(Map<String, Object> params);


    List<EvaluateMetaData> pageByEvaluateMetaData(Page page, Map<String, Object> params);
}
