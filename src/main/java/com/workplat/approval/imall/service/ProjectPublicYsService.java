package com.workplat.approval.imall.service;

import com.workplat.approval.imall.vo.ProjectPublicVOYs;
import com.workplat.common.Page;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.vo.BusinessNoticeDetailVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicPageVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

public interface ProjectPublicYsService {

    /**
     * 更新发布信息
     * @param projectPublicVO
     * @throws Exception
     */
    void update(ProjectPublicVO projectPublicVO) throws Exception;

    /**
     * 根据id查询详情
     * @param id
     * @return
     */
    ProjectPublic findById(String id);

    void modifyInfo(ProjectPublicVO projectPublicVO) throws Exception;

    /***
     * 终止项目
     * @param projectPublic
     */
    void terminateProject(ProjectPublic projectPublic);

    /**
     * 查询可选择的发布的项目
     * @param projectPublicPageVO
     * @return
     */
    ProjectPublicPageVO queryOptionalProject(ProjectPublicPageVO projectPublicPageVO);

    /**
     * 业务成交详细信息
     * @param projectId
     * @return
     */
    BusinessNoticeDetailVO projectNoticeDetail(String projectId, String state);

    /**
     * 项目信息
     * @param page
     * @param params
     * @return
     */
    Page<ProjectPublicVOYs> projectPublicInfos(Page page, Map<String,Object> params);


    ProjectPublicVOYs convertToVO(ProjectPublicVOYs projectPublicVOYs,ProjectPublic projectPublic);

    /***
     * 查看超期未完成的项目
     * @param page
     * @param request
     * @return
     */
    Page<ProjectPublicVOYs> overdueProject(Page page, HttpServletRequest request);

    void projectDelete(List<String> ids) throws Exception;
}
