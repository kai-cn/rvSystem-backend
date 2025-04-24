package com.workplat.imall.dao.projectmanage;

import com.google.common.collect.Lists;
import com.workplat.approval.dao.BaseDao;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.vo.investmentconstruction.ImallResultFileVO;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProjectAnnexDao extends BaseDao<ProjectAnnex> {


    /**
     * 更具邀请表查询是否都上传了附件
     */
    public Integer queryAttachments (String inviteId){
        String sql = " select count(a.id) " +
                " from imall_project_invite a " +
                " left JOIN (select * from imall_project_annex where Identification = '0') b " +
                " on a.id = b.relation_id " +
                " left JOIN (select * from imall_project_annex where Identification = '1') c " +
                " on a.id = c.relation_id " +
                " where a.id = '"+inviteId+"' and b.id is not null and c.id is not null ";
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    /**
     * 根具邀请表查询中介机构是否上传了附件
     */
    public Integer queryIntermediaryAttachments (String inviteId){
        String sql = " select count(a.id) " +
                " from imall_project_invite a " +
                " left JOIN (select * from imall_project_annex where Identification = '0') b " +
                " on a.id = b.relation_id " +
                " where a.id = '"+inviteId+"' and b.id is not null";
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    /**
     * 根据项目查询附件信息
     */
    public List<ImallResultFileVO> queryResultFileByProjectId(String projectId){
        String sql = " select f.file_id as fileId ," +
                " f.file_name as fileName, " +
                " f.file_type as fileType " +
                " from imall_project_annex f " +
                " left join  imall_project_invite i on i.id = f.relation_id " +
                " where i.project_public_id = '"+projectId+"'" +
                " and f.material_type = '1' ";
        List list = em.createNativeQuery(sql).getResultList();
        List<ImallResultFileVO> imallResultFileVOS = Lists.newArrayList();
        for(Object o : list){
            ImallResultFileVO imallResultFileVO = new ImallResultFileVO();
            Object[] objs = (Object[]) o;
            imallResultFileVO.setFileId(objs[0] == null ? "" : objs[0].toString());
            imallResultFileVO.setFileName(objs[1] == null ? "" : objs[1].toString());
            imallResultFileVO.setFileType(objs[2] == null ? "" : objs[2].toString());
            imallResultFileVOS.add(imallResultFileVO);
        }
        return imallResultFileVOS;
    }



}
