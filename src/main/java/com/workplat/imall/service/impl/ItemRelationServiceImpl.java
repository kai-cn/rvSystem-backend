package com.workplat.imall.service.impl;

import com.google.common.collect.Maps;
import com.workplat.imall.dao.ItemRelationDao;
import com.workplat.imall.entity.ItemRelation;
import com.workplat.imall.service.ItemRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class ItemRelationServiceImpl implements ItemRelationService {

    @Autowired
    private ItemRelationDao itemRelationDao;

    /**
     * 保存关系
     *
     * @param itemRelation
     */
    @Override
    public void save(ItemRelation itemRelation){
        itemRelationDao.save(itemRelation);
    }

    /**
     * 删除关系
     * @param itemRelation
     */
    @Override
    public void delete(ItemRelation itemRelation) {
        itemRelationDao.remove(itemRelation);
    }

    /**
     * 根据中介服务的id查询关系
     * @param agencyItemId
     * @param powerBusinessId
     * @return
     */
    @Override
    public ItemRelation findRelation(String agencyItemId,String powerBusinessId) {
        Map<String,Object> params = Maps.newHashMap();
        params.put("agencyItemId",agencyItemId);
        params.put("powerBusinessId",powerBusinessId);
        List<ItemRelation> itemRelations = itemRelationDao.queryForList(params);
        if(CollectionUtils.isEmpty(itemRelations)){
            return null;
        }
        return itemRelations.get(0);
    }

    /**
     * 根据中介服务的id查询关系
     * @param agencyItemId
     * @return
     */
    @Override
    public List<ItemRelation> findByAgencyItemId(String agencyItemId) {
        Map<String,Object> params = Maps.newHashMap();
        params.put("agencyItemId",agencyItemId);
        return itemRelationDao.queryForList(params);
    }

    @Override
    public List<ItemRelation> findByPowerBusinessId(String businessId) {
        Map<String,Object> params = Maps.newHashMap();
        params.put("powerBusinessId",businessId);
        return itemRelationDao.queryForList(params);
    }
}
