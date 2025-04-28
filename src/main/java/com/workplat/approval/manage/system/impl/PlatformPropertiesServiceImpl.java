package com.workplat.approval.manage.system.impl;

import com.workplat.approval.entity.PlatformProperties;
import com.workplat.approval.manage.system.PlatformPropertiesDao;
import com.workplat.approval.manage.system.PlatformPropertiesService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2018/2/8  10:33
 */
@Service
@Transactional
public class PlatformPropertiesServiceImpl implements PlatformPropertiesService {

    @Resource
    private PlatformPropertiesDao platformPropertiesDao;

    @Override
    public void addProperties(PlatformProperties properties) {
        platformPropertiesDao.save(properties);
    }

    @Override
    public void removeProperties(String id) {
        PlatformProperties properties = platformPropertiesDao.findLoad(id);
        platformPropertiesDao.remove(properties);
    }

    @Override
    public List<PlatformProperties> listProperties(Map<String, Object> params) {
        return platformPropertiesDao.queryForList(params);
    }

    @Override
    public PlatformProperties findById(String id) {
        return platformPropertiesDao.findLoad(id);
    }

    @Override
    public void updateProperties(PlatformProperties properties) {
        platformPropertiesDao.update(properties);
    }


}
