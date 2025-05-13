package com.workplat.imall.api;

import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.imall.imallenum.TimeEnum;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.service.trustregister.AgencyRegisterService;
import com.workplat.imall.utils.FileUtil;
import com.workplat.imall.vo.*;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/agency")
public class AgencyApi extends BaseWebController {


    @Autowired
    private AgencyService agencyService;
    @Autowired
    private FileUtil fileUtil;
    @Autowired
    AgencyRegisterService agencyRegisterService;
    @Autowired
    ProjectPublicService projectPublicService;


   /************************首页的机构接口**********************/

    /**
     * 显示所有的中介机构服务列表
     * @param agencyBasePageVO
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/show/pageInfo",produces = "application/json; charset=utf-8")
    public GenericResult showPageInfo(@RequestBody AgencyBasePageVO agencyBasePageVO){
        if(agencyBasePageVO.getPerPage() != null && agencyBasePageVO.getPerPage() > 0){
            agencyBasePageVO.setPer(agencyBasePageVO.getPerPage());
        } else {
            agencyBasePageVO.setPer(10);
        }
        agencyBasePageVO = agencyService.findPageInfo(agencyBasePageVO);
        return SuccessResult.create().setData(agencyBasePageVO);
    }

    /**
     * 首页显示所有的中介机构服务
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/show/info",produces = "application/json; charset=utf-8")
    public GenericResult showInfo(){
        List<AgencyBaseListVO> result = agencyService.findList();
        return SuccessResult.create().setData(result);
    }

    /**
     * 机构详情页面
     * @param agencyBaseVO
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/institutional/details",produces = "application/json; charset=utf-8")
    public GenericResult institutionalDetails(@RequestBody AgencyBaseVO agencyBaseVO){
        AgencyBaseVO result = agencyService.findDetailById(agencyBaseVO);
        return SuccessResult.create().setData(result);
    }

    /**
     * 中介机构注册(窗口)
     * @return
     */
    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/register/info",produces = "application/json; charset=utf-8")
    public GenericResult registerWin(){
        Map<String,Object> result = agencyService.showEditInfo();
        return SuccessResult.create().setData(result);
    }

    /**
     * 首页数据展示
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/statistics",produces = "application/json; charset=utf-8")
    public GenericResult getStatistics(){
        StatisticsVO statisticsVO = new StatisticsVO();
        statisticsVO.setNumberOfEntryAgencies(agencyService.registerNum());
        statisticsVO.setProjectNum(agencyRegisterService.registers().size());
        statisticsVO.setDayProjectNum(projectPublicService.projectPublishNum(TimeEnum.TODAY.getCode()));
        statisticsVO.setDaySelectNum(projectPublicService.projectSelectedNum(TimeEnum.TODAY.getCode()));
        statisticsVO.setMonthSelectNum(projectPublicService.projectSelectedNum(TimeEnum.MOUTH.getCode()));
        statisticsVO.setTotalNumber(projectPublicService.projectSelectedNum(TimeEnum.GRAND_TOTAL.getCode()));
        return SuccessResult.create().setData(statisticsVO);
    }



    /******************项目端机构接口**********************/

    /**
     * 查询可选择的机构列表
     * @param agencyBasePageVO
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/select/agency",produces = "application/json; charset=utf-8")
    public GenericResult showSelectAgency(@RequestBody AgencyBasePageVO agencyBasePageVO){
        if(agencyBasePageVO.getPerPage() != null && agencyBasePageVO.getPerPage() > 0){
            agencyBasePageVO.setPer(agencyBasePageVO.getPerPage());
        } else {
            agencyBasePageVO.setPer(10);
        }
        agencyBasePageVO = agencyService.showSelectAgency(agencyBasePageVO);
        return SuccessResult.create().setData(agencyBasePageVO);
    }


    /**
     * 上传材料
     * @param agencyAnnexVO
     * @return
     */
    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/upload/attachment",produces = "application/json; charset=utf-8")
    public GenericResult uploadAttachment(@RequestBody AgencyAnnexVO agencyAnnexVO){
        FileEntity fileEntity = fileUtil.saveFile(agencyAnnexVO);
        if(fileEntity!=null){
            agencyAnnexVO.setFileId(fileEntity.getId());
            agencyAnnexVO.setFileName(fileEntity.getFileName());
            agencyAnnexVO.setFileSize(fileEntity.getFileSize());
            agencyAnnexVO.setFileType(fileEntity.getFileType());
        }
        return SuccessResult.create().setData(agencyAnnexVO);
    }

    /**
     * 删除附件
     * @param agencyAnnexVO
     * @return
     */
    @Anonymous
    @CrossOrigin
    @PostMapping(value = "/delete/attachment",produces = "application/json; charset=utf-8")
    public GenericResult deleteAttachment(@RequestBody AgencyAnnexVO agencyAnnexVO){
        fileUtil.fileDelete(agencyAnnexVO.getFileId());
        return SuccessResult.create();
    }

    /**
     * 查询机构测试
     * @return
     */
    @ApiOperation(value = "查询机构测试")
    @CrossOrigin
    @GetMapping("/show/agency/test")
    public GenericResult findShuangFengAgency(){

        List<AgencyBaseListVO> agencyBaseVOList = agencyService.findList();
        return SuccessResult.create().setData(agencyBaseVOList);
    }


}
