package com.workplat.imall.api;

import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.utils.convert.notice.NoticeConvert;
import com.workplat.imall.vo.BusinessNoticeDetailVO;
import com.workplat.imall.vo.notice.ProjectRequireDetailVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicPageVO;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping(value = "/api/imall/notic")
public class NoticeApi extends BaseWebController {

    @Autowired
    private ProjectPublicService projectPublicService;


    /*******************业务成交公告**********************/

    /**
     * 业务成交公告
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/business/close",produces = "application/json; charset=utf-8")
    public GenericResult projectNotice(@RequestBody ProjectPublicPageVO projectPublicPageVO){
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
    @PostMapping(value = "/business/close/detail",produces = "application/json; charset=utf-8")
    public GenericResult projectNoticeDetail(@RequestBody Map<String,String> params){
        String projectId = params.get("projectId");
        BusinessNoticeDetailVO businessNoticeDetailVO = projectPublicService.projectNoticeDetail(projectId,StateEnum.CLOSE_PROJECT.getState());
        return SuccessResult.create().setData(businessNoticeDetailVO);
    }


    /**
     * 项目需求公告
     * @param projectPublicPageVO
     * @return
     */
    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/project/require",produces = "application/json; charset=utf-8")
    public GenericResult projectRequire(@RequestBody ProjectPublicPageVO projectPublicPageVO){
        //1.查询所有的项目信息
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO = projectPublicService.projectRequire(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }

    /**
     * 项目需求公告详情
     * @param params
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/project/require/detail",produces = "application/json; charset=utf-8")
    public GenericResult projectRequireDetail(@RequestBody Map<String,String> params){
        String projectId = params.get("projectId");
        ProjectPublic projectPublic = projectPublicService.findById(projectId);
        ProjectRequireDetailVO projectRequireDetailVO = NoticeConvert.convertLoginInfoVO(projectPublic);
        return SuccessResult.create().setData(projectRequireDetailVO);
    }


}
