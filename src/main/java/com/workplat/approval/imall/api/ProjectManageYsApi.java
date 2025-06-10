package com.workplat.approval.imall.api;

import com.ruoyi.framework.aspectj.lang.annotation.Log;
import com.ruoyi.framework.aspectj.lang.enums.BusinessType;
import com.workplat.approval.imall.service.ProjectPublicYsService;
import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.approval.imall.utils.ProjectConvertYs;
import com.workplat.approval.imall.vo.ProjectPublicVOYs;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.entity.Qualification;
import com.workplat.imall.entity.projectmanage.ProjectAnnex;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.interceptors.InterceptRequest;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.service.projectmanage.ProjectAnnexService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.utils.convert.projectmanage.ProjectConvert;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.AgencyItemVO;
import com.workplat.imall.vo.projectmanage.ProjectAnnexVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicPageVO;
import com.workplat.imall.vo.projectmanage.ProjectPublicVO;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static com.workplat.imall.imallenum.TypeEnum.AGENCY_TYPE;
import static com.workplat.imall.imallenum.TypeEnum.PROJECT_TYPE;

/**
 * 中介超市项目管理接口
 */
@Slf4j
@RestController
@RequestMapping(value = "/api/imall/project/manageys")
public class ProjectManageYsApi {

    @Autowired
    private ProjectPublicYsService projectPublicYsService;

    @Autowired
    private AgencyService agencyService;

    @Autowired
    private ProjectPublicService projectPublicService;

    @Autowired
    private ProjectAnnexService projectAnnexService;

    @Autowired
    private QualificationCategoryService qualificationCategoryService;

    @Autowired
    private QualityLevelService qualityLevelService;


    /**
     * 更新草稿箱信息
     * @param projectPublicVO
     * @return
     */
    @Log(isSaveRequestData = false, title = "项目发布", businessType = BusinessType.UPDATE)
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/draft/update",produces = "application/json; charset=utf-8")
    public GenericResult draftUpdate(@Validated  @RequestBody ProjectPublicVO projectPublicVO){
        if(StringUtils.isBlank(projectPublicVO.getId())){
            return FailureResult.create("id不能为空！");
        }
        //1.校验排除机构的数目不能超过5个（玉山需求）
        // 2023-09-06改为10个
        List<AgencyBaseVO> agencyBaseVOS = excludeAgencyList(projectPublicVO.getAgencyIds());
        if (agencyBaseVOS.size() > 10){
            return FailureResult.create("排除机构不能超过十家！");
        }
        try{
            projectPublicYsService.update(projectPublicVO);
        }catch (Exception e){
            return FailureResult.create("项目发布失败！原因：" + e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 将排除机构转成对象
     * @param agencyIds
     * @return
     */
    private List<AgencyBaseVO> excludeAgencyList(String agencyIds) {
        List<AgencyBaseVO> agencyBaseVOS = new ArrayList<>();
        if (StringUtils.isNotBlank(agencyIds)) {
            String[] agencyIdArr = agencyIds.split(",");
            for (int i = 0; i < agencyIdArr.length; i++) {
                AgencyBase agencyBase = agencyService.findById(agencyIdArr[i]);
                AgencyBaseVO agencyBaseVO = Convert.convertAgencyBaseVO(agencyBase);
                agencyBaseVOS.add(agencyBaseVO);
            }
        }
        return agencyBaseVOS;
    }

    @Log(title = "已经发布的项目", businessType = BusinessType.DELETE)
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/project/delete", produces = "application/json; charset=utf-8")
    public GenericResult projectDelete(@RequestBody ProjectPublicVO projectPublicVO) {
        try {
            projectPublicYsService.projectDelete(projectPublicVO.getIds());
        } catch (Exception e) {
            return FailureResult.create(e.getMessage());
        }
        return SuccessResult.create();
    }

    /**
     * 修改项目信息
     * @param projectPublicVO
     * @return
     */
    @InterceptRequest(type = PROJECT_TYPE)
    @CrossOrigin
    @PostMapping(value = "/modify/infoys",produces = "application/json; charset=utf-8")
    public GenericResult modifyInfo(@RequestBody ProjectPublicVO projectPublicVO){
        try{
            projectPublicYsService.modifyInfo(projectPublicVO);
        }catch (Exception e){
            return FailureResult.create("修改项目信息失败！");
        }
        return SuccessResult.create();
    }

    /**
     *
     * @param projectPublicPageVO
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/optional/project",produces = "application/json; charset=utf-8")
    public GenericResult  optionalProject(@RequestBody ProjectPublicPageVO projectPublicPageVO){
        if(projectPublicPageVO.getPerPage() != null && projectPublicPageVO.getPerPage() > 0){
            projectPublicPageVO.setPer(projectPublicPageVO.getPerPage());
        }
        projectPublicPageVO = projectPublicYsService.queryOptionalProject(projectPublicPageVO);
        return SuccessResult.create().setData(projectPublicPageVO);
    }

    /**
     * 查询项目详情详情
     * @param projectPublicVO
     * @return
     */
    @CrossOrigin
    @PostMapping(value = "/projectPublic/detail",produces = "application/json; charset=utf-8")
    public GenericResult projectPublicDetail(@RequestBody ProjectPublicVOYs projectPublicVO){
        ProjectPublic projectPublic = projectPublicService.findById(projectPublicVO.getId());
        projectPublicVO = ProjectConvertYs.convertProjectPublicVO(projectPublic);
        List<ProjectAnnex> projectAnnexes = projectAnnexService.findByRelationId(projectPublicVO.getId());
        List<ProjectAnnexVO> projectAnnexVOS = new ArrayList<>();
        projectPublicVO.setExcludeAgency(excludeAgencyList(projectPublic.getAgencyIds()));
        Qualification qualification = projectPublic.getQualification();
        projectPublicVO.setQualificationIds(qualificationCategoryService.qualificationRequire(qualification));
        projectAnnexes.forEach(e->{
            ProjectAnnexVO annexVO = ProjectConvert.convertProjectAnnexVO(e);
            projectAnnexVOS.add(annexVO);
        });
        projectPublicVO.setProjectAnnexVOS(projectAnnexVOS);
        AgencyItem agencyItem = projectPublic.getAgencyItem();
        if(agencyItem!=null){
            AgencyItemVO agencyItemVO = Convert.convertAgencyItemVO(agencyItem);
            projectPublicVO.setAgencyItemVO(agencyItemVO);
        }
        //发布的没有保存 资质等级
        /*Map<String,String> params = new HashMap<>();
        params.put("id",qualification.getId());
        params.put("qualificationLevel",projectPublicVO.getQualificationLevel());
        Map<String, String> qualityName = qualityLevelService.findQualityName(params);
        projectPublicVO.setQualificationLevelName(qualityName.get(projectPublicVO.getQualificationLevel()));*/
        return SuccessResult.create().setData(projectPublicVO);
    }

}
