package com.workplat.imall.service.projectmanage;

import com.workplat.imall.entity.projectmanage.ProjectPublicAudit;

public interface ProjectPublicAuditService {

    void saveAudit(ProjectPublicAudit projectPublicAudit);

    /**
     * 根据id查询数据
     * @param id
     * @return
     */
    ProjectPublicAudit findById(String id);

    /**
     * 审核更新状态
     * @param projectPublicAudit
     */
    void audit(ProjectPublicAudit projectPublicAudit) throws Exception;

    /**
     * 更新项目审核信息
     */
    void update(ProjectPublicAudit projectPublicAudit);
}
