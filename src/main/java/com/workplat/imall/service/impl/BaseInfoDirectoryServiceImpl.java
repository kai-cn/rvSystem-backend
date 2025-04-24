package com.workplat.imall.service.impl;

import com.workplat.imall.dao.BaseInfoDirectoryDao;
import com.workplat.imall.entity.BaseInfoDirectory;
import com.workplat.imall.service.BaseInfoDirectoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class BaseInfoDirectoryServiceImpl implements BaseInfoDirectoryService {

    @Autowired
    private BaseInfoDirectoryDao baseInfoDirectoryDao;

    @Override
    public List<BaseInfoDirectory> findByBaseInfoId(String baseInfoId) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("baseInfoId",baseInfoId);
        params.put("agencyMaterialDirectory.deleted",false);
        return baseInfoDirectoryDao.queryForList(params);
    }

    @Override
    public void save(BaseInfoDirectory baseInfoDirectory) {
        baseInfoDirectoryDao.save(baseInfoDirectory);
    }

    @Override
    public BaseInfoDirectory findById(String id) {
        return baseInfoDirectoryDao.findLoad(id);
    }

}
