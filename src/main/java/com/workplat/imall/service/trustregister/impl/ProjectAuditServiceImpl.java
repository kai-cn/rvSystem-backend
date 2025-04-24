package com.workplat.imall.service.trustregister.impl;

import com.workplat.imall.dao.trustregister.ProjectAuditDao;
import com.workplat.imall.entity.trustregister.ProjectAudit;
import com.workplat.imall.service.trustregister.ProjectAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = Exception.class)
public class ProjectAuditServiceImpl  implements ProjectAuditService {

    @Autowired
    private ProjectAuditDao projectAuditDao;

    @Override
    public void update(ProjectAudit projectAudit) {
        projectAuditDao.update(projectAudit);
    }
}
