package com.workplat.imall.service.impl;

import com.google.common.collect.Maps;
import com.workplat.approval.exception.BusinessException;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.imallenum.LoginEnum;
import com.workplat.imall.service.AgencyQualificationService;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.AuthPersonnelService;
import com.workplat.imall.service.RegisterService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.RegisterVO;
import com.workplat.imall.vo.login.LoginInfoVO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class RegisterServiceImpl implements RegisterService{

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private AgencyQualificationService agencyQualificationService;

    @Autowired
    private AuthPersonnelService authPersonnelService;

    @Autowired
    private LoginInfoService loginInfoService;


    @Override
    public void register(RegisterVO registerVO) throws Exception {
        try{
            AgencyBaseVO agencyBaseVO = registerVO.getAgencyBaseVO();
            if(shxydmIsExist(agencyBaseVO.getShxydm())) {
                throw new BusinessException("社会信用代码已存在！");
            }
            AgencyBase agencyBase = agencyService.save(agencyBaseVO);
            registerVO.getAgencyQualificationVOS().forEach(e->{
                e.setAgencyId(agencyBase.getId());
                agencyQualificationService.save(e);
            });
            registerVO.getAuthPersonnelVOS().forEach(a->{
                a.setAgencyId(agencyBase.getId());
                authPersonnelService.save(a);
            });
            //保存登录用户信息
            LoginInfoVO loginInfoVO = registerVO.getLoginInfoVO();
            loginInfoVO.setRelationId(agencyBase.getId());
            loginInfoVO.setRelationType(LoginEnum.AGENCY_LOGIN.getCode());
            loginInfoService.save(loginInfoVO);
        }catch (Exception e){
            throw new Exception("注册失败！");
        }

    }

    @Override
    public AgencyBase registerRt(RegisterVO registerVO) throws Exception {
        AgencyBase agencyBase = null;
        try{
            AgencyBaseVO agencyBaseVO = registerVO.getAgencyBaseVO();
            if(shxydmIsExist(agencyBaseVO.getShxydm())) {
                throw new BusinessException("社会信用代码已存在！");
            }
            agencyBase = agencyService.save(agencyBaseVO);
            AgencyBase finalAgencyBase = agencyBase;
            registerVO.getAgencyQualificationVOS().forEach(e->{
                e.setAgencyId(finalAgencyBase.getId());
                agencyQualificationService.save(e);
            });
            registerVO.getAuthPersonnelVOS().forEach(a->{
                a.setAgencyId(finalAgencyBase.getId());
                authPersonnelService.save(a);
            });
            //保存登录用户信息
            LoginInfoVO loginInfoVO = registerVO.getLoginInfoVO();
            loginInfoVO.setRelationId(agencyBase.getId());
            loginInfoVO.setRelationType(LoginEnum.AGENCY_LOGIN.getCode());
            loginInfoService.save(loginInfoVO);
        }catch (Exception e){
            throw new Exception("注册失败！");
        }
        return agencyBase;
    }

    /**
     * 判断社会信用代码是否已经存在
     * @param
     * @return
     */
    @Override
    public Boolean shxydmIsExist(String shxydm) {
        Map<String,Object> params = Maps.newHashMap();
        params.put("deleted",false);
        params.put("shxydm",shxydm);
        List<AgencyBase> agencyBases = agencyService.queryForList(params);
        if(CollectionUtils.isNotEmpty(agencyBases)){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }


}
