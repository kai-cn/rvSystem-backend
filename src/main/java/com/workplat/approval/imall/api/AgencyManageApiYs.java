package com.workplat.approval.imall.api;

import com.workplat.approval.imall.service.QualityLevelService;
import com.workplat.approval.imall.vo.AgencyQualificationVOYs;
import com.workplat.imall.entity.AgencyAnnex;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyQualityAudit;
import com.workplat.imall.entity.BaseInfoDirectory;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.interceptors.InterceptRequest;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.BaseInfoDirectoryService;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.utils.convert.login.LoginConvert;
import com.workplat.imall.vo.*;
import com.workplat.imall.vo.login.LoginInfoVO;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import com.workplat.utils.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.workplat.imall.imallenum.TypeEnum.AGENCY_TYPE;
import static com.workplat.imall.utils.Convert.convertToAttachmentVOList;

/**
 * 机构端接口
 */
@RestController
@RequestMapping(value = "/api/agency/manage/ys")
public class AgencyManageApiYs {

    @Autowired
    private AgencyService agencyService;
    @Autowired
    private LoginInfoService loginInfoService;
    @Autowired
    private BaseInfoDirectoryService baseInfoDirectoryService;
    @Autowired
    private QualityLevelService qualityLevelService;

    /**
     * 回显机构信息
     * @param agencyBaseVO
     * @return
     */
    @InterceptRequest(type = AGENCY_TYPE)
    @CrossOrigin
    @PostMapping(value = "/find/agencyBaseInfo",produces = "application/json; charset=utf-8")
    public GenericResult findAgencyBaseInfo(@RequestBody AgencyBaseVO agencyBaseVO){
        AgencyBase agencyBase = agencyService.findById(agencyBaseVO.getId());
        Map<String,Object> result = convertToVO(agencyBase);
        return SuccessResult.create().setData(result);
    }

    /**
     * 返回具体的注册信息（包括附件信息）
     * @param agencyBase
     * @return
     */
    private Map<String,Object> convertToVO(AgencyBase agencyBase) {
        Map<String,Object> resultMap = new HashMap<>();
        AgencyBaseVO agencyBaseVO = new AgencyBaseVO();
        BeanUtils.copyProperties(agencyBase, agencyBaseVO);
        List<AgencyQualificationVOYs> agencyQualificationVOS = new ArrayList<>();
        agencyBase.getQualificationList().forEach(e->{
            List<BaseInfoDirectory>baseInfoDirectories = baseInfoDirectoryService.findByBaseInfoId(e.getId());
            List<AgencyMaterialDirectoryVO> agencyMaterialDirectoryVOS = convertDirectoryVO(baseInfoDirectories);
            AgencyQualificationVO agencyQualificationVO = Convert.convertAgencyQualificationVO(e);
            agencyQualificationVO.setAgencyMaterialDirectoryVOS(agencyMaterialDirectoryVOS);
            agencyQualificationVO.setLevelCode(e.getParentQualification().getLevelCode());
            String id = e.getParentQualification().getId();
            String qualificationLevel = agencyQualificationVO.getQualificationLevel();
            Map<String, String> map = new HashMap<>();
            map.put("id",id);
            map.put("qualificationLevel",qualificationLevel);
            Map<String, String> qualityName = qualityLevelService.findQualityName(map);
            String qualitylevelName = qualityName.get(qualificationLevel);
            AgencyQualificationVOYs agencyQualificationVOYs = new AgencyQualificationVOYs();
            BeanUtils.copyProperties(agencyQualificationVO,agencyQualificationVOYs);
            agencyQualificationVOYs.setQualificationLevelName(qualitylevelName);
            AgencyQualityAudit agencyQualityAudit = e.getAgencyQualityAudit();
            if(null != agencyQualityAudit && !StringUtils.isEmpty(agencyQualityAudit.getAdopt()))
            {
                int state = Integer.parseInt(agencyQualityAudit.getAdopt());
                agencyQualificationVOYs.setState(state);
            }
            agencyQualificationVOS.add(agencyQualificationVOYs);
        });
        List<AuthPersonnelVO> authPersonnelVOS = new ArrayList<>();
        agencyBase.getAuthorizedPersonnels().forEach(e->{
            AuthPersonnelVO authPersonnelVO = new AuthPersonnelVO();
            BeanUtils.copyProperties(e,authPersonnelVO);
            authPersonnelVOS.add(authPersonnelVO);
        });
        List<TechnicianPersonnelVO> techAuthVOS = new ArrayList<>();
        agencyBase.getTechnicianPersonnels().forEach(technicianPersonnel -> {
            TechnicianPersonnelVO technicianPersonnelVO = new TechnicianPersonnelVO();
            BeanUtils.copyProperties(technicianPersonnel, technicianPersonnelVO);
            List<AttachmentVO> attachmentVOS = convertToAttachmentVOList(technicianPersonnel.getAttachments());
            technicianPersonnelVO.setAttachmentVOList(attachmentVOS);
            techAuthVOS.add(technicianPersonnelVO);
        });

        List<BaseInfoDirectory>baseInfoDirectories = baseInfoDirectoryService.findByBaseInfoId(agencyBase.getId());
        List<AgencyMaterialDirectoryVO> agencyMaterialDirectoryVOS = convertDirectoryVO(baseInfoDirectories);
        agencyBaseVO.setAgencyMaterialDirectoryVOS(agencyMaterialDirectoryVOS);
        LoginInfo loginInfo = loginInfoService.findByRelationId(agencyBase.getId());
        LoginInfoVO loginInfoVO =  LoginConvert.convertLoginInfoVO(loginInfo);
        resultMap.put("agencyBaseVO",agencyBaseVO);
        resultMap.put("agencyQualificationVOS",agencyQualificationVOS);
        resultMap.put("authPersonnelVOS",authPersonnelVOS);
        resultMap.put("loginInfoVO",loginInfoVO);
        resultMap.put("techAuthVOS",techAuthVOS);
        return resultMap;
    }

    /**
     * 获取目录及附件信息
     * @param baseInfoDirectories
     * @return
     */
    private List<AgencyMaterialDirectoryVO> convertDirectoryVO(List<BaseInfoDirectory> baseInfoDirectories) {
        List<AgencyMaterialDirectoryVO> agencyMaterialDirectoryVOS = new ArrayList<>();
        baseInfoDirectories.forEach(e->{
            AgencyMaterialDirectoryVO agencyMaterialDirectoryVO = new AgencyMaterialDirectoryVO();
            List<AgencyAnnex> agencyAnnexes = e.getAgencyAnnexes();
            List<AgencyAnnexVO> agencyAnnexVOS = new ArrayList<>();
            agencyAnnexes.forEach(a->{
                AgencyAnnexVO agencyAnnexVO = Convert.convertAgencyAnnexVO(a);
                agencyAnnexVOS.add(agencyAnnexVO);
            });
            agencyMaterialDirectoryVO.setAgencyAnnexVOS(agencyAnnexVOS);
            agencyMaterialDirectoryVO.setId(e.getAgencyMaterialDirectory().getId());
            agencyMaterialDirectoryVO.setBaseInfoDirectoryId(e.getId());
            agencyMaterialDirectoryVOS.add(agencyMaterialDirectoryVO);
        });
        return agencyMaterialDirectoryVOS;
    }
}
