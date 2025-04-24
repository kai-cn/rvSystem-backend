package com.workplat.imall.service.evaluate.Impl;

import com.workplat.imall.dao.evaluate.EvaluateDeductionMetadataDao;
import com.workplat.imall.entity.evaluate.EvaluateDeductionMetadata;
import com.workplat.imall.service.evaluate.EvaluateDeductionMetadataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: EvaluateDeductionMetadataServiceImpl
 * @Description:
 * @Author: Yang Fan
 * @Date: 2021-09-18 17:18
 * @Version
 **/
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class EvaluateDeductionMetadataServiceImpl implements EvaluateDeductionMetadataService {

    @Autowired
    EvaluateDeductionMetadataDao metadataDao;
    @Override
    public void save(EvaluateDeductionMetadata deductionMetadata) {
        metadataDao.save(deductionMetadata);
    }

    @Override
    public void update(EvaluateDeductionMetadata deductionMetadata) {
        metadataDao.update(deductionMetadata);
    }

    @Override
    public void delete(String id) {
        EvaluateDeductionMetadata metadataDaoLoad = metadataDao.findLoad(id);
        metadataDao.remove(metadataDaoLoad);
    }

    @Override
    public List<EvaluateDeductionMetadata> queryForList(Map<String, Object> params){
        return metadataDao.queryForList(params);
    }

    @Override
    public EvaluateDeductionMetadata queryById(String id) {
        return metadataDao.findLoad(id);
    }
}
