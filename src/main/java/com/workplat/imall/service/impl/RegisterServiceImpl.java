package com.workplat.imall.service.impl;

import com.google.common.collect.Maps;
import com.ruoyi.framework.security.service.SysRegisterService;
import com.ruoyi.project.system.service.ISysDeptService;
import com.workplat.approval.exception.BusinessException;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.imallenum.LoginEnum;
import com.workplat.imall.service.*;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.RegisterVO;
import com.workplat.imall.vo.login.LoginInfoVO;
import com.workplat.utils.BeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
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
    private TechnicianPersonnelService technicianPersonnelService;

    @Autowired
    private LoginInfoService loginInfoService;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    private SysRegisterService sysRegisterService;


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void register(RegisterVO registerVO) throws Exception {
        try{
            AgencyBaseVO agencyBaseVO = registerVO.getAgencyBaseVO();
            if(shxydmIsExist(agencyBaseVO.getShxydm())) {
                throw new BusinessException("社会信用代码已存在！");
            }
            AgencyBase agencyBase = agencyService.save(agencyBaseVO);
            //新增到dept表
            Long deptId = deptService.insertDeptFromAgency(agencyBase);
            registerVO.getAgencyQualificationVOS().forEach(e->{
                e.setAgencyId(agencyBase.getId());
                agencyQualificationService.save(e);
            });
            registerVO.getAuthPersonnelVOS().forEach(a->{
                a.setAgencyId(agencyBase.getId());
                authPersonnelService.save(a);
            });
            registerVO.getTechPersonnelVOS().forEach(a->{
                a.setAgencyId(agencyBase.getId());
                technicianPersonnelService.save(a);
            });
            //保存登录用户信息
            LoginInfoVO loginInfoVO = registerVO.getLoginInfoVO();
            loginInfoVO.setRelationId(agencyBase.getId());
            loginInfoVO.setRelationType(LoginEnum.AGENCY_LOGIN.getCode());
            loginInfoService.save(loginInfoVO);
            //保存到user表
            sysRegisterService.registerAgencyUser(loginInfoVO, deptId, agencyBase.getLinkManEmail());
        }catch (Exception e){
            e.printStackTrace();
            log.error(Arrays.toString(e.getStackTrace()));
            throw new Exception("注册失败！原因：" + e.getMessage());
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


    @Transactional
    public boolean syncToRuoYi() {
        List<AgencyBase> list = agencyService.queryForList(new HashMap<>());
//        List<AgencyBase> list = agencyService.findAllList();
        list = list.stream().filter(item -> item.getRegisterAddr().startsWith("玉山县")).collect(Collectors.toList());
        for (AgencyBase agencyBase : list) {
            AgencyBaseVO agencyBaseVO = new AgencyBaseVO();
            BeanUtils.copyProperties(agencyBase, agencyBaseVO);
            //新增到dept表
            Long deptId = deptService.insertDeptFromAgency(agencyBase);
            LoginInfo loginInfo = loginInfoService.findByRelationId(agencyBase.getId());
            if(loginInfo != null){
                LoginInfoVO loginInfoVO = new LoginInfoVO();
                BeanUtils.copyProperties(loginInfo, loginInfoVO);
                loginInfoVO.setPassword("111111");//初始密码
                //保存到user表
                sysRegisterService.registerAgencyUser(loginInfoVO, deptId, agencyBase.getLinkManEmail());
            } else {
                log.error(agencyBase.toString());
            }
        }
        return true;
    }

    @Override
    public boolean syncToRuoYi2() {
        List<String> list = Arrays.asList("7f000001000000005a7f192a000030bf",
                "7f000001000000005405e09900001479",
                "7f0000010000000058ad9103000027e3",
                "7f000001ffffffff98ee372a000011c5",
                "7f000001000000005704e75300001ad5");
//        List<AgencyBase> list = deptService.selectAgencyList();
//        List<AgencyBase> list = agencyService.queryForList();
//        list = list.stream().filter(item -> item.getRegisterAddr().startsWith("玉山县")).collect(Collectors.toList());
        for (String id : list) {
            AgencyBase agencyBase = agencyService.findById(id);
            AgencyBaseVO agencyBaseVO = new AgencyBaseVO();
            BeanUtils.copyProperties(agencyBase, agencyBaseVO);
            //新增到dept表
            Long deptId = deptService.insertDeptFromAgency(agencyBase);
            LoginInfo loginInfo = loginInfoService.findByRelationId(agencyBase.getId());
            if(loginInfo != null){
                LoginInfoVO loginInfoVO = new LoginInfoVO();
                BeanUtils.copyProperties(loginInfo, loginInfoVO);
                loginInfoVO.setPassword("111111");//初始密码
                //保存到user表
                sysRegisterService.registerAgencyUser(loginInfoVO, deptId, agencyBase.getLinkManEmail());
            } else {
                log.error(agencyBase.toString());
            }
        }
        return true;
    }
}
