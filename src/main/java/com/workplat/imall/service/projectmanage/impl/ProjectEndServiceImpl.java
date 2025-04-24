package com.workplat.imall.service.projectmanage.impl;

import com.workplat.imall.dao.projectmanage.ProjectAnnexDao;
import com.workplat.imall.dao.projectmanage.ProjectPublicDao;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.service.projectmanage.ProjectEndService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.utils.FileUtil;
import com.workplat.imall.vo.BusinessNoticeDetailVO;
import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.utils.HttpUtil;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class ProjectEndServiceImpl implements ProjectEndService {

    @Autowired
    ProjectPublicDao projectPublicDao;
    @Autowired
    ProjectAnnexDao projectAnnexDao;
    @Autowired
    FileUtil fileUtil;
    @Autowired
    ProjectInviteService projectInviteService;

    private static String SUCCESS_CODE = "1";
    private static String FAIL_CODE = "0";
    private static String URL = "http://2.35.100.140/api/projectzjfw/intermediary/serviceAdd";

    @Override
    public void saveProjectInfo(List<ProjectAnnexVO> projectAnnexVOS) throws Exception {
        //保存信息
        projectAnnexVOS.forEach(e->{
            ProjectAnnex projectAnnex=new ProjectAnnex();
            BeanUtils.copyProperties(e,projectAnnex);
            projectAnnexDao.save(projectAnnex);
        });
        //推送信息
        //获取项目信息
        if(!CollectionUtils.isEmpty(projectAnnexVOS)){
            ProjectAnnexVO projectAnnexVO = projectAnnexVOS.get(0);
            //项目信息
            String projectId = projectAnnexVO.getRelationId();
            ProjectPublic projectPublic = projectPublicDao.findLoad(projectId);
            BusinessNoticeDetailVO businessNoticeDetailVO = projectPublicDao.businessNoticeDetail(projectId, StateEnum.CLOSE_PROJECT.getState());
            JSONObject object = new JSONObject();
            object.put("projectBaseId",projectPublic.getProjectNumber());
            object.put("agencyShxydm",businessNoticeDetailVO.getAgencyShxydm());
            object.put("agencyName",businessNoticeDetailVO.getAgencyName());
            object.put("wtr",projectPublic.getAgencyRegisterBase().getUnitName());
            object.put("wtrCode",projectPublic.getAgencyRegisterBase().getSocialCreditCode());
            object.put("agencyItemId",projectPublic.getAgencyRegisterBase().getSocialCreditCode());
            JSONArray jsonArray = new JSONArray();
            projectAnnexVOS.forEach(e->{
                JSONObject fileObject = new JSONObject();
                fileObject.put("fileId",e.getFileId());
                jsonArray.add(fileObject);
            });
            object.put("files",jsonArray);
            HttpUtil.postGeneralUrl(URL,"application/json",JSONObject.fromObject(object).toString(),"UTF-8");
            //更新项目状态
            projectPublic.setPushState(SUCCESS_CODE);
            projectPublicDao.update(projectPublic);
        }
    }

    @Override
    public JSONArray getUploadInfo(String projectNumber) {
        //1.根据projectNumber找到项目
        Map<String,Object> queryForProjectCondition= new HashMap<>();
        queryForProjectCondition.put("projectNumber",projectNumber);
        queryForProjectCondition.put("deleted",false);
        List<ProjectPublic>projectList=projectPublicDao.queryForList(queryForProjectCondition);
        if(CollectionUtils.isEmpty(projectList)){
           return null;
        }
        JSONArray jsonArray = new JSONArray();
        for(int i=0;i<projectList.size();i++){
            JSONObject item = new JSONObject();
            ProjectPublic projectPublic=projectList.get(i);
            //2.根据项目找到中介事项服务名
            String serviceName=projectPublic.getAgencyItem().getServiceName();
            //3.根据项目id找到材料文件id和文件名字
            Map<String,Object> queryForAnnexCondition= new HashMap<>();
            queryForAnnexCondition.put("relationId",projectPublic.getId());
            queryForAnnexCondition.put("deleted",false);
            List<ProjectAnnex> projectAnnexList=projectAnnexDao.queryForList(queryForAnnexCondition);
            ProjectAnnex projectAnnex=projectAnnexList.get(0);
            JSONArray fileList = new JSONArray();
            String fileId=projectAnnex.getFileId();
            String fileName=projectAnnex.getFileName();
            JSONObject file = new JSONObject();
            file.put("fileId",fileId);
            file.put("fileName",fileName);
            fileList.add(file);
            item.put("serviceName",serviceName);
            item.put("file",fileList);
            jsonArray.add(item);
        }
        //4.返回一个JSONArray对象
        return jsonArray;
    }

    @Override
    public JSONArray getResultFiles(String projectId) {
        Map<String,Object> queryForAnnexCondition= new HashMap<>();
        queryForAnnexCondition.put("relationId",projectId);
        queryForAnnexCondition.put("deleted",false);
        List<ProjectAnnex> projectAnnexList=projectAnnexDao.queryForList(queryForAnnexCondition);
        JSONArray jsonArray = new JSONArray();
        for(int i=0;i<projectAnnexList.size();i++){
            JSONObject item = new JSONObject();
            ProjectAnnex projectAnnex=projectAnnexList.get(i);
            item.put("fileId",projectAnnex.getFileId());
            item.put("name",projectAnnex.getFileName());
            jsonArray.add(item);
        }
        return jsonArray;
    }

    @Override
    public void deleteProjectAnnex(String fileId) {
        //删除mongodb上的数据
        fileUtil.fileDelete(fileId);
        Map<String,Object> queryForAnnexCondition= new HashMap<>();
        queryForAnnexCondition.put("fileId",fileId);
        List<ProjectAnnex> projectAnnexList=projectAnnexDao.queryForList(queryForAnnexCondition);
        ProjectAnnex projectAnnex = projectAnnexList.get(0);
        projectAnnex.setDeleted(true);
        projectAnnexDao.update(projectAnnex);
    }

    @Override
    public ProjectAnnexVO uploadFile(ProjectAnnexVO projectAnnexVO) {
        FileEntity fileEntity = fileUtil.saveFile(projectAnnexVO.getFileBase64(),projectAnnexVO.getFileName());
        if(fileEntity!=null){
            projectAnnexVO.setFileId(fileEntity.getId());
            projectAnnexVO.setFileName(fileEntity.getFileName());
            projectAnnexVO.setFileSize(fileEntity.getFileSize());
            projectAnnexVO.setFileType(fileEntity.getFileType());
        }
        return projectAnnexVO;
    }
}
