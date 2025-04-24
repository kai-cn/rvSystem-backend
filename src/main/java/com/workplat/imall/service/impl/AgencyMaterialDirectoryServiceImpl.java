package com.workplat.imall.service.impl;

import com.workplat.imall.dao.AgencyMaterialDirectoryDao;
import com.workplat.imall.entity.AgencyMaterialDirectory;
import com.workplat.imall.service.AgencyMaterialDirectoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class AgencyMaterialDirectoryServiceImpl implements AgencyMaterialDirectoryService {

    @Autowired
    private AgencyMaterialDirectoryDao agencyMaterialDirectoryDao;


    @Override
    public List<AgencyMaterialDirectory> findList(Map<String,Object> params) {
        params.put("deleted",false);
        return agencyMaterialDirectoryDao.queryForList(params);
    }

    @Override
    public AgencyMaterialDirectory findById(String id) {
        return agencyMaterialDirectoryDao.findLoad(id);
    }
}
