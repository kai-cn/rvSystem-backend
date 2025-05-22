package com.workplat.approval.imall.service;

import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;

import java.util.List;

public interface ProjectInviteServiceYs {

    void updateStatusByProjectId(String projectId,Integer status);

    /**
     * 更具选取方式保存邀请表信息
     * @param projectPublic
     * @throws Exception
     */
    void saveInviteBySelect(ProjectPublic projectPublic) throws Exception;

    ProjectInvite findWinBidRecordByProjectPublicId(String projectPublicId);

    void updateStatusByAgencyId(String projectId,Integer status);

    List<ProjectInvite> findRecordByProjectPublicId(String projectPublicId);
}
