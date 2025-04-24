package com.workplat.imall.service;

import com.workplat.imall.entity.ItemRelation;

import java.util.List;

public interface ItemRelationService {

    /**
     * 保存关系
     */
    void save(ItemRelation itemRelation) throws Exception;

    /**
     * 删除关系
     */
    void delete(ItemRelation itemRelation) throws Exception;


    /**
     * 根据中介服务的id和行政权力的id查询关系
     * @param agencyItemId
     * @return
     */
    ItemRelation findRelation(String agencyItemId,String powerBusinessId);


    /**
     * 根据中介服务的id查询关系
     * @param agencyItemId
     * @return
     */
    List<ItemRelation> findByAgencyItemId(String agencyItemId);

    /**
     * 根据事项id查询关系
     * @param businessId
     * @return
     */
    List<ItemRelation> findByPowerBusinessId(String businessId);


}
