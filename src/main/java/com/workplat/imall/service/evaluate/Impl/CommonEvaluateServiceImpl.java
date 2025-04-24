package com.workplat.imall.service.evaluate.Impl;

import com.workplat.common.Page;
import com.workplat.imall.dao.AgencyDao;
import com.workplat.imall.dao.evaluate.CommonEvaluateDao;
import com.workplat.imall.dao.evaluate.CommonEvaluateDetailDao;
import com.workplat.imall.dao.evaluate.EvaluateMetaDataDao;
import com.workplat.imall.dao.projectmanage.ProjectPublicDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.evaluate.CommonEvaluate;
import com.workplat.imall.entity.evaluate.CommonEvaluateDetail;
import com.workplat.imall.entity.evaluate.EvaluateMetaData;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.service.evaluate.CommonEvaluateService;
import com.workplat.imall.vo.evalaute.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: CommonEvaluateServiceImpl
 * @Description:评分实例基本信息
 * @Author: Yang Fan
 * @Date: 2021-07-20 10:59
 * @Version
 **/
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class CommonEvaluateServiceImpl implements CommonEvaluateService {

    @Autowired
    CommonEvaluateDao commonEvaluateDao;
    @Autowired
    CommonEvaluateDetailDao commonEvaluateDetailDao;
    @Autowired
    EvaluateMetaDataDao evaluateMetaDataDao;
    @Autowired
    ProjectPublicDao projectPublicDao;
    @Autowired
    AgencyDao agencyDao;


    @Override
    public void save(CommonEvaluateVo commonEvaluateVo) {

        CommonEvaluate commonEvaluate = new CommonEvaluate();
        commonEvaluate.setEvaluator(commonEvaluateVo.getEvaluator());
        commonEvaluate.setEvaluatorMobile(commonEvaluateVo.getEvaluatorMobile());
        commonEvaluate.setAccount(commonEvaluateVo.getAccount());
        commonEvaluate.setProjectName(commonEvaluateVo.getProjectName());
        commonEvaluate.setUnit(commonEvaluateVo.getUnit());
        ProjectPublic projectPublic = projectPublicDao.findLoad(commonEvaluateVo.getProjectId());
        commonEvaluate.setProject(projectPublic);
        AgencyBase agencyBase = agencyDao.findLoad(commonEvaluateVo.getAgencyBaseId());
        commonEvaluate.setAgencyBase(agencyBase);
        commonEvaluate.setEvaluateComment(commonEvaluateVo.getEvaluateComment());
        commonEvaluate.setCreateBy(commonEvaluateVo.getEvaluator());
        commonEvaluate.setEvaluateType(commonEvaluateVo.getEvaluateType());
        commonEvaluateDao.save(commonEvaluate);
        //循环保存
        commonEvaluateVo.getEvaluateMetaDataListVoList().forEach(e -> {
            CommonEvaluateDetail commonEvaluateDetail = new CommonEvaluateDetail();
            EvaluateMetaData metaData = evaluateMetaDataDao.findLoad(e.getId());
            commonEvaluateDetail.setCommonEvaluate(commonEvaluate);
            commonEvaluateDetail.setMetaData(metaData);
            commonEvaluateDetail.setCreateBy(commonEvaluateVo.getEvaluator());
            int actualScore = new Double(e.getActualScore().toString()).intValue();
            commonEvaluateDetail.setScore(actualScore);
            commonEvaluateDetailDao.save(commonEvaluateDetail);
        });
    }


    @Override
    public CommonEvaluate queryById(String id) {
        return commonEvaluateDao.findLoad(id);
    }


    @Override
    public List<CommonEvaluate> queryForList(Map<String, Object> params) {
        return commonEvaluateDao.queryForList(params);
    }

    @Override
    public List<CommentScore> findAllScore() {
        return commonEvaluateDetailDao.findAllScore();
    }

    @Override
    public int findByEvaluateScore(String id) {
        return commonEvaluateDetailDao.findByEvaluateScore(id);
    }

    @Override
    public List<EvaluateMetaDataListVo> findByAgencyScore(Map<String, Object> params) {
        return commonEvaluateDetailDao.findByAgencyScore(params);
    }

    @Override
    public int countByCommonEvaluate(Map<String, Object> params) {
        return commonEvaluateDao.evaluateListCount(params);
    }

    @Override
    public List<CommonEvaluate> pageByCommonEvaluateItem(Page page, Map<String, Object> params) {
        return commonEvaluateDao.evaluateList(params,page);
    }

    @Override
    public int queryForCount(Map<String, Object> params) {
        return commonEvaluateDao.queryForCount(params);
    }

    @Override
    public List<CommonEvaluateDataVo> findByAgencyAllScore(Page page, Map<String, Object> params) {
        return commonEvaluateDetailDao.findByAgencyAllScore(page,params);
    }

    @Override
    public int countByAgencyAllScore(Map<String, Object> params) {
        return commonEvaluateDetailDao.countByAgencyAllScore(params);
    }

    @Override
    public List<CommonEvaluateScoreVo> findByAgencyAllScoreDetail(Map<String, Object> params) {
        return commonEvaluateDetailDao.findByAgencyAllScoreDetail(params);
    }


}
