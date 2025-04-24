package com.workplat.imall.service.evaluate.Impl;

import com.workplat.common.Page;
import com.workplat.imall.dao.evaluate.EvaluateMetaDataDao;
import com.workplat.imall.entity.evaluate.EvaluateMetaData;
import com.workplat.imall.service.evaluate.EvaluateMetaDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: EvaluateMetaDataServiceImpl
 * @Description:
 * @Author: Yang Fan
 * @Date: 2021-07-15 09:59
 * @Version
 **/
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class EvaluateMetaDataServiceImpl implements EvaluateMetaDataService {

    @Autowired
    EvaluateMetaDataDao evaluateMetaDataDao;

    @Override
    public void save(EvaluateMetaData evaluateMetaData) {
        evaluateMetaDataDao.save(evaluateMetaData);
    }

    @Override
    public void update(EvaluateMetaData evaluateMetaData) {
        EvaluateMetaData entity = evaluateMetaDataDao.findLoad(evaluateMetaData.getId());
        entity.setQuotaName(evaluateMetaData.getQuotaName());
        entity.setDescribe(evaluateMetaData.getDescribe());
        entity.setEvaluateType(evaluateMetaData.getEvaluateType());
        entity.setScore(evaluateMetaData.getScore());
        entity.setSort(evaluateMetaData.getSort());
        evaluateMetaDataDao.update(entity);
    }

    @Override
    public void delete(String id) {
        EvaluateMetaData entity = evaluateMetaDataDao.findLoad(id);
        evaluateMetaDataDao.remove(entity);
    }

    @Override
    public EvaluateMetaData queryById(String id) {
        return evaluateMetaDataDao.findLoad(id);
    }

    @Override
    public List<EvaluateMetaData> queryForList(Map<String, Object> params) {
        return evaluateMetaDataDao.queryForList(params);
    }

    @Override
    public int countByEvaluateMetaData(Map<String, Object> params) {
        return evaluateMetaDataDao.queryForCount(params);
    }

    @Override
    public List<EvaluateMetaData> pageByEvaluateMetaData(Page page, Map<String, Object> params) {
        return evaluateMetaDataDao.queryForPage(page,params);
    }
}
