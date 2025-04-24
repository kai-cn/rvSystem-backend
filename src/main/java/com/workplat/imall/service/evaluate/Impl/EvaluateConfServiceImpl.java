package com.workplat.imall.service.evaluate.Impl;

import com.google.common.collect.Maps;
import com.workplat.common.Page;
import com.workplat.imall.dao.evaluate.EvaluateConfDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.evaluate.EvaluateConf;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.evaluate.EvaluateConfService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @ClassName: EvaluateConfServiceImpl
 * @Description:评论人员配置
 * @Author: Yang Fan
 * @Date: 2021-08-12 13:22
 * @Version
 **/
@Service
@Transactional
public class EvaluateConfServiceImpl implements EvaluateConfService {

    @Autowired
    EvaluateConfDao evaluateConfDao;
    @Autowired
    private AgencyService agencyService;

    @Override
    public void save(EvaluateConf evaluateConf) {
        evaluateConfDao.save(evaluateConf);
    }

    @Override
    public void update(EvaluateConf evaluateConf) {
        evaluateConfDao.update(evaluateConf);
    }

    @Override
    public void delete(String id) {
        EvaluateConf entity = evaluateConfDao.findLoad(id);
        evaluateConfDao.remove(entity);
    }

    @Override
    public Page<EvaluateConf> pageResult(Page page, Map<String, Object> params) {
        int total = evaluateConfDao.queryForCount(params);
        List<EvaluateConf> list = evaluateConfDao.queryForPage(page, params);
        return new Page(page.getCurPage(), page.getPer(), total, list);
    }

    @Override
    public EvaluateConf findById(String confId) {
        return evaluateConfDao.findLoad(confId);
    }

    @Override
    public List<EvaluateConf> queryForList(Map<String, Object> params) {
        return evaluateConfDao.queryForList(params);
    }

    @Override
    public List<AgencyBase> agencyBaseList(Map<String, Object> params) {

        if(!CollectionUtils.isEmpty(params)){

            List<EvaluateConf> evaluateConfs = evaluateConfDao.queryForList(params);
            Map<String, Object> param = Maps.newHashMap();
            if (StringUtils.isNotBlank(evaluateConfs.get(0).getAgencyArea())) {
                List<String> id = Arrays.asList(evaluateConfs.get(0).getAgencyArea().split(",")).stream().map(s -> (s.trim())).collect(Collectors.toList());
                param.put("IN(id)", id);
                return agencyService.queryForList(param);
            }
        }
        return null;
    }


}
