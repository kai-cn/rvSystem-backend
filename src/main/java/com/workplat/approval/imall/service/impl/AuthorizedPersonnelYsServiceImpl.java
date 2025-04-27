package com.workplat.approval.imall.service.impl;

import com.workplat.approval.imall.dao.AuthorizedPersonnelYsDao;
import com.workplat.approval.imall.service.AuthorizedPersonnelYsService;
import com.workplat.imall.entity.AuthorizedPersonnel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthorizedPersonnelYsServiceImpl implements AuthorizedPersonnelYsService{

    @Autowired
    AuthorizedPersonnelYsDao authorizedPersonnelYsDao;

    @Override
    public void save(AuthorizedPersonnel authorizedPersonnel) {
        authorizedPersonnelYsDao.save(authorizedPersonnel);
    }

}
