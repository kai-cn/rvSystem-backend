package com.workplat.imall.service.impl;

import com.workplat.imall.service.UnitBaseInfoService;
import com.workplat.imall.vo.register.UnitBaseInfoVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author nijian
 * @Title: UnitBaseInfoServiceImpl
 * @ProjectName approval
 * @Description: TODO
 * @date 2020/2/2514:06
 */

@Service
@Transactional(rollbackFor = Exception.class)
public class UnitBaseInfoServiceImpl implements UnitBaseInfoService{

    @Override
    public void save(UnitBaseInfoVO unitBaseInfoVo) {

    }
}
