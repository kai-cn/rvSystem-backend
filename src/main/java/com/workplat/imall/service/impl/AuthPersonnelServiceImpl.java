package com.workplat.imall.service.impl;

import com.google.common.collect.Maps;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.imall.dao.AuthPersonnelDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyMaterialDirectory;
import com.workplat.imall.entity.AuthorizedPersonnel;
import com.workplat.imall.service.AgencyMaterialDirectoryService;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.AuthPersonnelService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.vo.AuthPersonnelVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class AuthPersonnelServiceImpl implements AuthPersonnelService{

    public static final String AUTH_PERSONNEL_REGISTRATION = "3";

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private AuthPersonnelDao authPersonnelDao;

    @Autowired
    private AgencyMaterialDirectoryService agencyMaterialDirectoryService;

    /**
     * 初始化页面时需要加载的数据
     *
     * @return
     */
    @Override
    public Map<String, Object> initIndex() {
        Map<String,Object> result = Maps.newLinkedHashMap();
        //证件类型
        Map<String,String> certificateMap  = CacheDict.dictMap.get(DictionaryConstants.CACHE_IDENTITY_TYPE_ID);
        Map<String,Object> params= new HashMap<>(16);
        params.put("pageType",AUTH_PERSONNEL_REGISTRATION);
        List<AgencyMaterialDirectory> agencyMaterialDirectoryList = agencyMaterialDirectoryService.findList(params);
        result.put("certificateMap",certificateMap);
        result.put("agencyMaterialDirectoryList",agencyMaterialDirectoryList);
        return result;
    }

    /**
     * 保存填写的信息
     *
     * @param authPersonnelVO
     */
    @Override
    public void save(AuthPersonnelVO authPersonnelVO) {
        AuthorizedPersonnel authorizedPersonnel = Convert.convertAuthPersonnelDao(authPersonnelVO);
        AgencyBase agencyBase = agencyService.findById(authPersonnelVO.getAgencyId());
        authorizedPersonnel.setAgencyBase(agencyBase);
        authPersonnelDao.save(authorizedPersonnel);
    }

    /**
     * 更新授权人信息
     *
     * @param authPersonnelVO
     */
    @Override
    public void update(AuthPersonnelVO authPersonnelVO) throws Exception {
        try{
            AuthorizedPersonnel authorizedPersonnel = authPersonnelDao.findLoad(authPersonnelVO.getId());
            BeanUtils.copyProperties(authPersonnelVO,authorizedPersonnel);
            authPersonnelDao.update(authorizedPersonnel);
        }catch (Exception e){
            throw new Exception("更新授权人信息失败！");
        }

    }

    /**
     * 逻辑删除授权人信息
     *
     * @param authPersonnelVO
     */
    @Override
    public void delete(AuthPersonnelVO authPersonnelVO) throws Exception {
        AuthorizedPersonnel authorizedPersonnel = authPersonnelDao.findLoad(authPersonnelVO.getId());
        authorizedPersonnel.setDeleted(true);
        try{
            authPersonnelDao.update(authorizedPersonnel);
        }catch (Exception e){
            throw new Exception("删除授权人信息失败！");
        }
    }

    @Override
    public void delete(AuthorizedPersonnel authorizedPersonnel) {
        authorizedPersonnel.setDeleted(true);
        try{
            authPersonnelDao.update(authorizedPersonnel);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

}
