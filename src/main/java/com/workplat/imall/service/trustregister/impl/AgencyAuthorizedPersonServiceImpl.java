package com.workplat.imall.service.trustregister.impl;

import com.workplat.imall.dao.trustregister.AgencyAuthorizedPersonDao;
import com.workplat.imall.entity.trustregister.AgencyAuthorizedPerson;
import com.workplat.imall.service.trustregister.AgencyAuthorizedPersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class AgencyAuthorizedPersonServiceImpl implements AgencyAuthorizedPersonService {

    @Autowired
    private AgencyAuthorizedPersonDao agencyAuthorizedPersonDao;

    @Override
    public void save(AgencyAuthorizedPerson agencyAuthorizedPerson) {
        agencyAuthorizedPersonDao.save(agencyAuthorizedPerson);
    }

    @Override
    public List<AgencyAuthorizedPerson> queryForList(Map<String, Object> param) {
        return agencyAuthorizedPersonDao.queryForList(param);
    }

    @Override
    public List<AgencyAuthorizedPerson> queryByAgencyId(String AgencyId) {
        Map<String, Object> param = new HashMap<>();
        param.put("deleted",false);
        param.put("agencyBaseId",AgencyId);
        return agencyAuthorizedPersonDao.queryForList(param);
    }

    @Override
    public void delete(AgencyAuthorizedPerson agencyAuthorizedPerson) {
        agencyAuthorizedPerson.setDeleted(true);
        agencyAuthorizedPersonDao.update(agencyAuthorizedPerson);
    }
}
