package com.workplat.imall.service.evaluate.Impl;

import com.workplat.imall.dao.evaluate.CommonEvaluateDetailDao;
import com.workplat.imall.service.evaluate.CommonEvaluateDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @ClassName: CommonEvaluateDetailServiceImpl
 * @Description:评分明细
 * @Author: Yang Fan
 * @Date: 2021-07-29 09:17
 * @Version
 **/
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class CommonEvaluateDetailServiceImpl implements CommonEvaluateDetailService {

    @Autowired
    CommonEvaluateDetailDao commonEvaluateDetailDao;


}
