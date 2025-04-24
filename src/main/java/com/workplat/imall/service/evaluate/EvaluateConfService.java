package com.workplat.imall.service.evaluate;

import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.evaluate.EvaluateConf;

import java.util.List;
import java.util.Map;

public interface EvaluateConfService {

    /**
     * 添加
     * @param evaluateConf
     */
    void save(EvaluateConf evaluateConf);

    /**
     * 更新
     * @param evaluateConf
     */
    void update(EvaluateConf evaluateConf);

    /**
     * 删除
     * @param id
     */
    void delete(String id);

    /**
     * 分页查询
     * @param page
     * @param params 参数
     * @return
     */
    Page<EvaluateConf> pageResult(Page page, Map<String, Object> params);


    EvaluateConf findById(String confId);

    List<EvaluateConf> queryForList(Map<String, Object> params);

    List<AgencyBase> agencyBaseList(Map<String, Object> params);
}
