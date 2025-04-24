package com.workplat.imall.service.impl;

import com.google.common.collect.Maps;
import com.workplat.imall.dao.LawRelationDao;
import com.workplat.imall.entity.LawRelation;
import com.workplat.imall.service.LawRelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class LawRelationServiceImpl implements LawRelationService {

    @Autowired
    private LawRelationDao lawRelationDao;


    @Override
    public void save(String policyBasisId, String intermediaryId) throws Exception {
        LawRelation lawRelation = new LawRelation();
        lawRelation.setAgencyItemId(intermediaryId);
        lawRelation.setPolicyBasisId(policyBasisId);
        try{
            lawRelationDao.save(lawRelation);
        }catch (Exception e){
            throw new Exception("绑定失败！");
        }
    }

    @Override
    public void remove(String policyBasisId, String intermediaryId) throws Exception {
        try{
            LawRelation lawRelation = findLawRelation(policyBasisId,intermediaryId);
            lawRelationDao.remove(lawRelation);
        }catch (Exception e){
            throw new Exception("解除绑定失败！");
        }
    }

    @Override
    public LawRelation findLawRelation(String policyBasisId, String intermediaryId) {
        Map<String,Object> map = Maps.newHashMap();
        map.put("policyBasisId",policyBasisId);
        map.put("agencyItemId",intermediaryId);
        List<LawRelation> lawRelations = lawRelationDao.queryForList(map);
        if(CollectionUtils.isEmpty(lawRelations)){
            return null;
        }
        return lawRelations.get(0);
    }

    @Override
    public List<LawRelation> findByIntermediaryId(String intermediaryId) {
        Map<String,Object> map = Maps.newHashMap();
        map.put("agencyItemId",intermediaryId);
        return lawRelationDao.queryForList(map);
    }
}
