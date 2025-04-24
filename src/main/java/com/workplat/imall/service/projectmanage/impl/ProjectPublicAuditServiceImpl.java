package com.workplat.imall.service.projectmanage.impl;

import com.workplat.imall.dao.projectmanage.ProjectPublicAuditDao;
import com.workplat.imall.entity.projectmanage.ProjectPublicAudit;
import com.workplat.imall.service.projectmanage.ProjectPublicAuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@Transactional(rollbackFor = Exception.class)
public class ProjectPublicAuditServiceImpl implements ProjectPublicAuditService {

    @Autowired
    private ProjectPublicAuditDao projectPublicAuditDao;

    @Override
    public void saveAudit(ProjectPublicAudit projectPublicAudit) {
        projectPublicAuditDao.save(projectPublicAudit);
    }

    /**
     * 根据id查询数据
     *
     * @param id
     * @return
     */
    @Override
    public ProjectPublicAudit findById(String id) {
        return projectPublicAuditDao.findLoad(id);
    }

    /**
     * 更新状态
     *
     * @param projectPublicAudit
     */
    @Override
    public void audit(ProjectPublicAudit projectPublicAudit) throws Exception {
        try{
            projectPublicAudit.setAuditTime(new Date());
            projectPublicAuditDao.update(projectPublicAudit);
        }catch (Exception e){
            throw new Exception("审核失败");
        }
    }

    /**
     * 更新项目审核信息
     *
     * @param projectPublicAudit
     */
    @Override
    public void update(ProjectPublicAudit projectPublicAudit) {
        projectPublicAuditDao.update(projectPublicAudit);
    }

}
