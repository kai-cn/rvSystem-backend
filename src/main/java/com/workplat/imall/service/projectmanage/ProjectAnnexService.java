package com.workplat.imall.service.projectmanage;

import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.vo.agencymanage.ContractMaterialsVO;
import com.workplat.imall.vo.investmentconstruction.ImallResultFileVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;

import java.util.List;
import java.util.Map;

public interface ProjectAnnexService {

    void saveAnnex(ProjectAnnex projectAnnex);

    /**
     * 查询
     * @param paramsMap
     * @return
     */
    List<ProjectAnnex> queryByParams(Map<String,Object> paramsMap);

    /**
     * 根据关系id查询
     * @param relationId
     * @return
     */
    List<ProjectAnnex> findByRelationId(String relationId);

    /**
     * 删除附件信息
     * @param projectAnnex
     */
    void deleteAnnex(ProjectAnnex projectAnnex) throws Exception;

    /**
     * 草稿箱中新增附件材料
     * @param projectPublicVO
     */
    List<String> addAnnex(ProjectPublicVO projectPublicVO) throws Exception;

    /**
     * 上传合同
     * @param contractMaterialsVO
     */
    void uploadContract(ContractMaterialsVO contractMaterialsVO) throws Exception;



    List<ProjectAnnex> findAnnexByRelationId(String relationId);

    /**
     * 查询附件是否都已上传
     * @return
     */
    Integer queryAttachments(String inviteId);

    /**
     * 查询中介机构是否上传了附件
     * @return
     */
    Integer queryIntermediaryAttachments(String inviteId);

    /**
     * 查询结果件
     */
    List<ImallResultFileVO> queryResultFileByProjectId(String projectId);

}
