package com.workplat.project.service.impl;

import com.workplat.imall.entity.AgencyBase;
import com.workplat.project.dao.AgencyBaseDao;
import com.workplat.project.service.AgencyBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@Transactional
public class AgencyBaseServiceImpl implements AgencyBaseService {

    @Autowired
    AgencyBaseDao agencyBaseDao;

    @Override
    public int updateIsLocalCompanyById(String id, Boolean isLocalCompany) {
        return agencyBaseDao.updateIsLocalCompanyById(id,isLocalCompany);
    }

    @Override
    public AgencyBase findByCreditCode(String creditCode) {
        Map<String,Object> param = new HashMap<>();
        param.put("shxydm",creditCode);
        param.put("deleted",false);
        List<AgencyBase> agencyBaseList = agencyBaseDao.queryForList(param);
        if(agencyBaseList.size()>0){
            return agencyBaseList.get(0);
        }
        return null;
    }

    @Override
    public AgencyBase findById(String id) {
        return agencyBaseDao.findLoad(id);
    }

    @Override
    public void save(AgencyBase agencyBase) {
        agencyBaseDao.save(agencyBase);
    }

    @Override
    public void update(AgencyBase agencyBase) {
        agencyBaseDao.update(agencyBase);

    }

}
