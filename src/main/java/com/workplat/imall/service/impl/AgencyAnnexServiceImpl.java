package com.workplat.imall.service.impl;

import com.workplat.imall.dao.AgencyAnnexDao;
import com.workplat.imall.entity.AgencyAnnex;
import com.workplat.imall.service.AgencyAnnexService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class AgencyAnnexServiceImpl implements AgencyAnnexService {
    @Autowired
    private AgencyAnnexDao agencyAnnexDao;

    @Override
    public void save(AgencyAnnex agencyAnnex) {
        agencyAnnexDao.save(agencyAnnex);
    }

    @Override
    public List<AgencyAnnex> findList() {
        Map<String,Object> params= new HashMap<>(16);
        params.put("deleted",false);
        return agencyAnnexDao.queryForList(params);
    }

    @Override
    public void deleteAnnex(AgencyAnnex agencyAnnex) throws Exception {
        agencyAnnexDao.remove(agencyAnnex);
    }

}
