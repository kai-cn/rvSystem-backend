package com.workplat.approval.imall.service.impl;

import com.workplat.approval.imall.dao.AgencyBaseYsDao;
import com.workplat.approval.imall.service.AgencyBaseYsService;
import com.workplat.approval.imall.service.AuthorizedPersonnelYsService;
import com.workplat.approval.imall.service.LoginInfoServiceYs;
import com.workplat.approval.imall.service.QualificationCategoryServiceYs;
import com.workplat.imall.entity.AgencyBase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AgencyBaseYsServiceImpl implements AgencyBaseYsService {

    @Autowired
    AgencyBaseYsDao agencyBaseYsDao;
    @Autowired
    AuthorizedPersonnelYsService authorizedPersonnelYsService;
    @Autowired
    LoginInfoServiceYs loginInfoServiceYs;

    @Autowired
    private QualificationCategoryServiceYs qualificationCategoryServiceYs;

    @Override
    public int updateIsLocalCompanyById(String id, Boolean isLocalCompany) {
        return agencyBaseYsDao.updateIsLocalCompanyById(id,isLocalCompany);
    }

    @Override
    public int updateIsRecordedCompanyById(String id, Boolean isLocalCompany) {
        return agencyBaseYsDao.updateIsRecordedCompanyById(id,isLocalCompany);
    }

    @Override
    public AgencyBase findByCreditCode(String creditCode) {
        Map<String,Object> param = new HashMap<>();
        param.put("shxydm",creditCode);
        param.put("deleted",false);
        List<AgencyBase> agencyBaseList = agencyBaseYsDao.queryForList(param);
        if(agencyBaseList.size()>0){
            return agencyBaseList.get(0);
        }
        return null;
    }

    @Override
    public AgencyBase findById(String id) {
        return agencyBaseYsDao.findLoad(id);
    }

    @Override
    public void save(AgencyBase agencyBase) {
        agencyBaseYsDao.save(agencyBase);
    }

    @Override
    public void update(AgencyBase agencyBase) {
        agencyBaseYsDao.update(agencyBase);

    }
}
