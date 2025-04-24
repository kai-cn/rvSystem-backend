package com.workplat.imall.api;

import com.workplat.approval.controller.BaseWebController;
import com.workplat.imall.service.projectmanage.ProjectEndService;
import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import net.sf.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@Controller
@RequestMapping(value = "/api/endProject")
public class ProjectEndApi extends BaseWebController {

    @Autowired
    ProjectEndService projectEndService;

    /**
     * 完结项目上传材料到数据库
     * **/
    @CrossOrigin
    @PostMapping(value = "/upload",produces = "application/json; charset=utf-8")
    @ResponseBody
    public GenericResult uploadFile(@RequestBody List<ProjectAnnexVO> projectAnnexVOS){
        try{
            projectEndService.saveProjectInfo(projectAnnexVOS);
        }catch (Exception e){
            return FailureResult.create("推送失败");
        }

        return SuccessResult.create();
    }

    /**
     * 投资建设对接接口
     * @param projectNumber
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/getUploadInfo",produces = "application/json; charset=utf-8")
    @ResponseBody
    public JSONArray getUploadInfo(String projectNumber){
        return projectEndService.getUploadInfo(projectNumber);
    }


    /**
     * 保存到MongoDB
     * **/
    @CrossOrigin
    @PostMapping(value = "/uploadFileToMG",produces = "application/json; charset=utf-8")
    @ResponseBody
    public GenericResult uploadFileToMG(@RequestBody ProjectAnnexVO projectAnnexVO){
        projectAnnexVO = projectEndService.uploadFile(projectAnnexVO);
        return SuccessResult.create().setData(projectAnnexVO);
    }


    /**
     * 完结项目上传材料回显
     * **/
    @CrossOrigin
    @PostMapping(value = "/getResultFiles",produces = "application/json; charset=utf-8")
    @ResponseBody
    public JSONArray getResultFiles(String projectId){
        return projectEndService.getResultFiles(projectId);
    }

    /**
     * 删除上传材料
     * **/
    @CrossOrigin
    @PostMapping(value = "/deleteProjectAnnex",produces = "application/json; charset=utf-8")
    @ResponseBody
    public GenericResult deleteProjectAnnex(@RequestBody Map<String,String> map){
        String fileId = map.get("fileId");
        projectEndService.deleteProjectAnnex(fileId);
        return SuccessResult.create();
    }
}
