package com.workplat.imall.api;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.workplat.approval.controller.BaseWebController;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.StateEnum;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.vo.investmentconstruction.ImallAgencyItemVO;
import com.workplat.imall.vo.investmentconstruction.ImallProjectVO;
import com.workplat.imall.vo.investmentconstruction.ImallResultFileVO;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * @author jim.lv
 * @program: approval
 * @description: 投资建设调用的接口
 * @date 2022-01-04 15:19:09
 */
@Api(tags = "投资建设调用接口", value = "投资建设调用接口")
@RestController
@CrossOrigin
@RequestMapping("/api/investment")
public class InvestmentConstructionApi extends BaseWebController {

    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private ProjectAnnexService projectAnnexService;

    /**
     * 根据编码查询项目
     */
    @ApiOperation(value = "根据编码查询项目")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "projectCode", value = "项目代码", required = true, dataType = "String", paramType = "query"),
    })
    @GetMapping(value = "/getProjectsByCode")
    public GenericResult getProjectsByCode(String projectCode){
        Map<String,Object> params = Maps.newHashMap();
        params.put("projectNumber",projectCode);
        params.put("editCompleted",Boolean.TRUE);
        // 查询审核中，进行中，完结的项目
        params.put("sqlstring", "state in ('0','1','2')");
        List<ProjectPublic> projects = projectPublicService.queryByParams(params);
        List<ImallProjectVO> imallProjectVOS = projects.stream().map(e->{
            return new ImallProjectVO(e);
        }).collect(Collectors.toList());
        return SuccessResult.create().setData(imallProjectVOS);
    }

    /**
     * 查询项目编码下所有涉及的中介事项
     */
    @ApiOperation(value = "查询项目编码下所有涉及的中介事项")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "projectCode", value = "项目代码", required = true, dataType = "String", paramType = "query"),
    })
    @GetMapping(value = "/getItemsByProjectCode")
    public GenericResult getItemsByProjectCode(String projectCode){
        Map<String,Object> params = Maps.newHashMap();
        params.put("projectNumber",projectCode);
        params.put("state",StateEnum.CLOSE_PROJECT.getState());
        List<ProjectPublic> projects = projectPublicService.queryByParams(params);
        List<ImallAgencyItemVO> agencyItems = projects.stream().map(i-> {
            AgencyItem agencyItem = i.getAgencyItem();
            return new ImallAgencyItemVO(agencyItem.getId(),agencyItem.getServiceName(),agencyItem.getItemName(),agencyItem.getDeptName());
        }).collect(Collectors.toList());
        Set<ImallAgencyItemVO> set = new TreeSet<ImallAgencyItemVO>((a, b)->a.getId().compareTo(b.getId()));
        set.addAll(agencyItems);
        return SuccessResult.create().setData(set);
    }

    /**
     * 获取结果件
     */
    @ApiOperation(value = "获取结果件")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "projectCode", value = "项目代码", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "itemId", value = "中介事项id", required = true, dataType = "String", paramType = "query")
    })
    @GetMapping(value = "/getResultFile")
    public GenericResult getResultFile(String projectCode,String itemId){
        // 查询项目
        Map<String,Object> params = Maps.newHashMap();
        params.put("projectNumber",projectCode);
        params.put("agencyItem.id",itemId);
        params.put("state",StateEnum.CLOSE_PROJECT.getState());
        List<ProjectPublic> projects = projectPublicService.queryByParams(params);
        List<ImallResultFileVO> imallResultFileVOS = Lists.newArrayList();
        projects.forEach(e->{
            List<ImallResultFileVO> list = projectAnnexService.queryResultFileByProjectId(e.getId());
            imallResultFileVOS.addAll(list);
        });
        return SuccessResult.create().setData(imallResultFileVOS);
    }











}
