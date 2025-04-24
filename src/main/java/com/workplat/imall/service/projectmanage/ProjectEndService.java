package com.workplat.imall.service.projectmanage;

import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import net.sf.json.JSONArray;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public interface ProjectEndService {
    void saveProjectInfo(List<ProjectAnnexVO> projectAnnexVOS)throws Exception;
    JSONArray getUploadInfo(String projectId);
    JSONArray getResultFiles(String projectId);
    void deleteProjectAnnex(String fileId);

    ProjectAnnexVO uploadFile(ProjectAnnexVO projectAnnexVO);
}
