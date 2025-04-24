package com.workplat.imall.service.projectmanage.impl;

import com.workplat.imall.dao.projectmanage.ProjectAnnexDao;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.utils.FileUtil;
import com.workplat.imall.utils.convert.projectmanage.ProjectConvert;
import com.workplat.imall.vo.agencymanage.ContractMaterialsVO;
import com.workplat.imall.vo.investmentconstruction.ImallResultFileVO;
import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;
import com.workplat.nosql.entity.FileEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class ProjectAnnexServiceImpl implements ProjectAnnexService {

    @Autowired
    private ProjectAnnexDao  projectAnnexDao;

    @Autowired
    private FileUtil fileUtil;

    @Override
    public void saveAnnex(ProjectAnnex projectAnnex) {
        projectAnnexDao.save(projectAnnex);
    }

    @Override
    public List<ProjectAnnex> queryByParams(Map<String, Object> paramsMap) {
        return null;
    }

    /**
     * 根据关系id查询
     *
     * @param relationId
     * @return
     */
    @Override
    public List<ProjectAnnex> findByRelationId(String relationId) {
        Map<String,Object> params = new HashMap<>(16);
        params.put("deleted", false);
        params.put("relationId", relationId);
        return projectAnnexDao.queryForList(params);
    }

    /**
     * 删除附件信息
     *
     * @param projectAnnex
     */
    @Override
    public void deleteAnnex(ProjectAnnex projectAnnex) throws Exception{
        try{
            projectAnnexDao.remove(projectAnnex);
            //删除服务器中的数据
            fileUtil.fileDelete(projectAnnex.getFileId());
        }catch (Exception e){
            throw new Exception("删除附件失败！");
        }

    }

    /**
     * 草稿箱中新增附件材料
     *
     * @param projectPublicVO
     */
    @Override
    public List<String> addAnnex(ProjectPublicVO projectPublicVO) throws Exception{
        try{
            List<String> annexIds = new ArrayList<>();
            projectPublicVO.getProjectAnnexVOS().forEach(e->{
                //保存材料信息
                ProjectAnnex projectAnnex = ProjectConvert.convertProjectAnnexDao(e);
                projectAnnex.setRelationId(projectPublicVO.getId());
                FileEntity fileEntity = fileUtil.saveFile(e.getFileBase64(),e.getFileName());
                if (fileEntity!=null){
                    projectAnnex.setFileId(fileEntity.getId());
                }
                saveAnnex(projectAnnex);
                annexIds.add(projectAnnex.getId());
            });
            return annexIds;
        }catch (Exception e){
            throw new Exception("上传附件失败");
        }

    }

    /**
     * 上传合同
     *
     * @param contractMaterialsVO
     */
    @Override
    public void uploadContract(ContractMaterialsVO contractMaterialsVO) throws Exception {
        try{
            List<ProjectAnnexVO> projectAnnexVOS = contractMaterialsVO.getProjectAnnexVOS();
            if(!CollectionUtils.isEmpty(projectAnnexVOS)){
                //该项目下所有的合同信息
                List<ProjectAnnex> projectAnnexes = findAnnexByRelationId(contractMaterialsVO.getProjectInviteId());
                //删除所有的合同信息
                if(!CollectionUtils.isEmpty(projectAnnexes)){
                    for(ProjectAnnex projectAnnex:projectAnnexes){
                        deleteAnnex(projectAnnex);
                    }
                }
                for (ProjectAnnexVO projectAnnexVO:projectAnnexVOS){
                    //保存材料信息
                    projectAnnexVO.setId(null);
                    ProjectAnnex projectAnnex = ProjectConvert.convertProjectAnnexDao(projectAnnexVO);
                    projectAnnex.setRelationId(contractMaterialsVO.getProjectInviteId());
                    projectAnnex.setIdentification(projectAnnexVO.getIdentification());
                    FileEntity fileEntity = fileUtil.saveFile(projectAnnexVO.getFileBase64(),projectAnnexVO.getFileName());
                    if (fileEntity!=null){
                        projectAnnex.setFileId(fileEntity.getId());
                    }
                    saveAnnex(projectAnnex);
                }
            }
        }catch (Exception e){
            throw new Exception("上传时发生错误！");
        }
    }


    @Override
    public List<ProjectAnnex> findAnnexByRelationId(String relationId) {
        Map<String,Object> params = new HashMap<>();
        params.put("relationId",relationId);
        params.put("deleted",false);
        return projectAnnexDao.queryForList(params);
    }

    /**
     * 查询附件是否都已上传
     *
     * @param inviteId
     * @return
     */
    @Override
    public Integer queryAttachments(String inviteId) {
        return projectAnnexDao.queryAttachments(inviteId);
    }

    /**
     * 查询中介机构是否上传了附件
     *
     * @param inviteId
     * @return
     */
    @Override
    public Integer queryIntermediaryAttachments(String inviteId) {
        return projectAnnexDao.queryIntermediaryAttachments(inviteId);
    }

    @Override
    public List<ImallResultFileVO> queryResultFileByProjectId(String projectId) {
        return null;
    }


}
