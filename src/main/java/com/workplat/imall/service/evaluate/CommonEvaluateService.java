package com.workplat.imall.service.evaluate;

import com.workplat.common.Page;
import com.workplat.imall.entity.evaluate.CommonEvaluate;
import com.workplat.imall.vo.evalaute.*;

import java.util.List;
import java.util.Map;

public interface CommonEvaluateService {

    void save(CommonEvaluateVo commonEvaluateVo);


    CommonEvaluate queryById(String id);



    /**
     * 条件查询列表
     * @param params
     * @return
     */
    List<CommonEvaluate> queryForList(Map<String,Object> params);

    /**
     * 获取所有机构评分
     */
    List<CommentScore> findAllScore();

    /**
     * 根据评论实例获取评分
     * @param id
     */
    int findByEvaluateScore(String id);

    /**
     * 根据机构id与评论人手机查询评价明细
     */
    List<EvaluateMetaDataListVo> findByAgencyScore(Map<String, Object> params);
    /**
     * 数量
     * @param params
     * @return
     */
    int countByCommonEvaluate(Map<String, Object> params);

    List<CommonEvaluate> pageByCommonEvaluateItem(Page page, Map<String, Object> params);

    public int queryForCount(Map<String,Object> params);

    /**
     * 机构所有评价
     * @param page
     * @param params
     * @return
     */
    List<CommonEvaluateDataVo> findByAgencyAllScore(Page page, Map<String,Object> params);

    /**
     * 机构所有评价数量
     * @param params
     * @return
     */
    int countByAgencyAllScore(Map<String, Object> params);

    /**
     * 机构所有评价明细
     * @param params
     * @return
     */
    List<CommonEvaluateScoreVo> findByAgencyAllScoreDetail(Map<String, Object> params);
}
