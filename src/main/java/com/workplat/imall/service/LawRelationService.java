package com.workplat.imall.service;

import com.workplat.imall.entity.LawRelation;

import java.util.List;

public interface LawRelationService {

    void save (String policyBasisId,String intermediaryId) throws Exception;

    void remove(String policyBasisId,String intermediaryId)throws Exception;

    LawRelation findLawRelation(String policyBasisId, String intermediaryId);

    List<LawRelation> findByIntermediaryId(String intermediaryId);
}
