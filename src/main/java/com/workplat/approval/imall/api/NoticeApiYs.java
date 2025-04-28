package com.workplat.approval.imall.api;

import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.imall.service.ProjectPublicYsService;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.utils.convert.notice.NoticeConvert;
import com.workplat.imall.vo.BusinessNoticeDetailVO;
import com.workplat.imall.vo.notice.ProjectRequireDetailVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicPageVO;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping(value = "/api/imall/noticys")
public class NoticeApiYs extends BaseWebController {

    @Autowired
    private ProjectPublicService projectPublicService;

    @Autowired
    private ProjectPublicYsService projectPublicYsService;

    @Autowired
    private QualityLevelService qualityLevelService;


    /*******************业务成交公告**********************/

    /**
     * 业务成交公告
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/business/complete",produces = "application/json; charset=utf-8")
    public GenericResult projectNoticeComplete(@RequestBody ProjectPublicPageVO projectPublicPageVO){
        //1.查询所有的项目信息
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO = projectPublicService.projectNotice(projectPublicPageVO,StateEnum.CLOSE_PROJECT.getState());
        return SuccessResult.create().setData(projectPublicPageVO);
    }

    /**
     * 根据业务成交公告查看详情
     * @param params
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/business/complete/detail",produces = "application/json; charset=utf-8")
    public GenericResult projectNoticeCompleteDetail(@RequestBody Map<String,String> params){
        String projectId = params.get("projectId");
        BusinessNoticeDetailVO businessNoticeDetailVO = projectPublicYsService.projectNoticeDetail(projectId,StateEnum.CLOSE_PROJECT.getState());
        return SuccessResult.create().setData(businessNoticeDetailVO);
    }

    /**
     * 业务公示公告
     * @return
     */
    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/business/inprocess",produces = "application/json; charset=utf-8")
    public GenericResult projectNoticeInProcess(@RequestBody ProjectPublicPageVO projectPublicPageVO){
        //1.查询所有的项目信息
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO = projectPublicService.projectNotice(projectPublicPageVO,StateEnum.IN_PROCESS.getState());
        return SuccessResult.create().setData(projectPublicPageVO);
    }

    /**
     * 根据业务公示公告查看详情
     * @param params
     * @return
     */
    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/business/inprocess/detail",produces = "application/json; charset=utf-8")
    public GenericResult projectNoticeInProcessDetail(@RequestBody Map<String,String> params){
        String projectId = params.get("projectId");
        BusinessNoticeDetailVO businessNoticeDetailVO = projectPublicYsService.projectNoticeDetail(projectId,StateEnum.IN_PROCESS.getState());
        return SuccessResult.create().setData(businessNoticeDetailVO);
    }

    /**
     * 项目需求公告详情
     * @param params
     * @return
     */
    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/project/require/detail",produces = "application/json; charset=utf-8")
    public GenericResult projectRequireDetail(@RequestBody Map<String,String> params){
        String projectId = params.get("projectId");
        ProjectPublic projectPublic = projectPublicService.findById(projectId);
        if(projectPublic == null) return SuccessResult.create().setData(new ProjectPublic());
        ProjectRequireDetailVO projectRequireDetailVO = NoticeConvert.convertLoginInfoVO(projectPublic);
        String qualificationLevel = projectPublic.getQualificationLevel();
        if(StringUtils.isNotBlank(qualificationLevel)){
            String id = projectPublic.getQualification().getId();
            Map<String, String> map = new HashMap<>();
            map.put("id",id);
            map.put("qualificationLevel",qualificationLevel);
            Map<String, String> qualityName = qualityLevelService.findQualityName(map);
            projectRequireDetailVO.setQualificationLevel(qualityName.get(qualificationLevel));
        }
        return SuccessResult.create().setData(projectRequireDetailVO);
    }


}
