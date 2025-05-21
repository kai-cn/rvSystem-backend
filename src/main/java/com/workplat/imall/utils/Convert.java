package com.workplat.imall.utils;

import com.workplat.approval.entity.PowerItem;
import com.workplat.imall.entity.*;
import com.workplat.imall.imallenum.AuditEnum;
import com.workplat.imall.vo.*;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

public class Convert {

    /**
     * 将机构vo转实体
     * @param agencyBaseVO
     * @return
     */
    public static AgencyBase convertAgencyBaseDao(AgencyBaseVO agencyBaseVO){
        AgencyBase agencyBase = new AgencyBase();
        BeanUtils.copyProperties(agencyBaseVO,agencyBase);
        return agencyBase;
    }

    /**
     * 将附件vo转实体
     * @param agencyAnnexVO
     * @return
     */
    public static AgencyAnnex convertAgencyAnnexDao(AgencyAnnexVO agencyAnnexVO){
        AgencyAnnex agencyAnne = new AgencyAnnex();
        BeanUtils.copyProperties(agencyAnnexVO,agencyAnne);
        return agencyAnne;
    }

    /**
     * 将资质vo转实体
     * @param agencyQualificationVO
     * @return
     */
    public static AgencyQualification convertAgencyQualificationDao(AgencyQualificationVO agencyQualificationVO){
        AgencyQualification agencyQualification = new AgencyQualification();
        BeanUtils.copyProperties(agencyQualificationVO,agencyQualification);
        return agencyQualification;
    }


    /**
     * 将授权人vo转实体
     * @param authPersonnelVO
     * @return
     */
    public static AuthorizedPersonnel convertAuthPersonnelDao(AuthPersonnelVO authPersonnelVO){
        AuthorizedPersonnel authorizedPersonnel = new AuthorizedPersonnel();
        BeanUtils.copyProperties(authPersonnelVO,authorizedPersonnel);
        return authorizedPersonnel;
    }

    public static AuthPersonnelVO convertAuthPersonnelVO(AuthorizedPersonnel authorizedPersonnel){
        AuthPersonnelVO authPersonnelVO = new AuthPersonnelVO();
        BeanUtils.copyProperties(authorizedPersonnel,authPersonnelVO);
        return authPersonnelVO;
    }


    public static TechnicianPersonnel convertTechPersonnelDao(TechnicianPersonnelVO technicianPersonnelVO){
        TechnicianPersonnel technicianPersonnel = new TechnicianPersonnel();
        BeanUtils.copyProperties(technicianPersonnelVO,technicianPersonnel);
        return technicianPersonnel;
    }

    public static TechnicianPersonnelVO convertTechPersonnelVO(TechnicianPersonnel technicianPersonnel){
        TechnicianPersonnelVO technicianPersonnelVO = new TechnicianPersonnelVO();
        BeanUtils.copyProperties(technicianPersonnel,technicianPersonnelVO);
        return technicianPersonnelVO;
    }

    /**
     * 将资质实体转
     * @param agencyQualification
     * @return
     */
    public static AgencyQualificationVO convertAgencyQualificationVO(AgencyQualification agencyQualification){
        AgencyQualificationVO agencyQualificationVO = new AgencyQualificationVO();
        BeanUtils.copyProperties(agencyQualification,agencyQualificationVO);
        QualificationVO qualificationVO = convertQualificationVO(agencyQualification.getParentQualification());
        agencyQualificationVO.setQualificationVO(qualificationVO);
        return agencyQualificationVO;
    }

    /**
     * 将上传附件转vo
     * @param agencyAnnex
     * @return
     */
    public static AgencyAnnexVO convertAgencyAnnexVO(AgencyAnnex agencyAnnex){
        AgencyAnnexVO agencyAnnexVO = new AgencyAnnexVO();
        BeanUtils.copyProperties(agencyAnnex,agencyAnnexVO);
        return agencyAnnexVO;
    }

    /**
     * 将机构转vo
     * @param agencyBase
     * @return
     */
    public static AgencyBaseVO convertAgencyBaseVO(AgencyBase agencyBase){
        AgencyBaseVO agencyBaseVO = new AgencyBaseVO();
        BeanUtils.copyProperties(agencyBase,agencyBaseVO);
        List<AgencyQualification> agencyQualifications = agencyBase.getQualificationList();
        if(!CollectionUtils.isEmpty(agencyQualifications)){
            List<AgencyQualificationVO> qualificationVOList = new ArrayList<>();
            agencyQualifications.forEach(e->{
                // 过滤审核通过的
                if(e.getAgencyQualityAudit().getAdopt().equals(AuditEnum.AUDIT_PASS.getState())){
                    qualificationVOList.add(convertAgencyQualificationVO(e));
                }
            });
            agencyBaseVO.setQualificationVOList(qualificationVOList);
        }
        List<AuthorizedPersonnel> authorizedPersonnels = agencyBase.getAuthorizedPersonnels();
        if(!CollectionUtils.isEmpty(authorizedPersonnels)){
            List<AuthPersonnelVO> authPersonnelVOS = new ArrayList<>();
            authorizedPersonnels.forEach(e->{
                authPersonnelVOS.add(convertAuthPersonnelVO(e));
            });
            agencyBaseVO.setAuthPersonnelVOS(authPersonnelVOS);
        }
        return agencyBaseVO;
    }

    /**
     * 将资质转vo
     * @param qualification
     * @return
     */
    public static QualificationVO convertQualificationVO(Qualification qualification){
        QualificationVO qualificationVO = new QualificationVO();
        BeanUtils.copyProperties(qualification,qualificationVO);
        return qualificationVO;
    }


    /**
     * 将法律依据转换成vo对象
     * @param policyBasis
     * @return
     */
    public static PolicyBasisVO convertPolicyBasisVO(PolicyBasis policyBasis){
        PolicyBasisVO policyBasisVO = new PolicyBasisVO();
        BeanUtils.copyProperties(policyBasis,policyBasisVO);
        return policyBasisVO;
    }

    /**
     * 将中介服务事项转换成vo对象
     */
    public static AgencyItemVO convertAgencyItemVO(AgencyItem agencyItem){
        AgencyItemVO agencyItemVO = new AgencyItemVO();
        BeanUtils.copyProperties(agencyItem,agencyItemVO);
//        PolicyBasis policyBasis = agencyItem.getPolicyBasis();
//        if(policyBasis!=null){
//            PolicyBasisVO policyBasisVO = convertPolicyBasisVO(policyBasis);
//            agencyItemVO.setPolicyBasisVO(policyBasisVO);
//        }
        if(agencyItem.getQualification() != null){
            agencyItemVO.setLevelCode(agencyItem.getQualification().getLevelCode());
        }
        return agencyItemVO;
    }

    /**
     * 将行政权力事项转成vo对象
     */
    public static PowerItemVO convertAgencyItemVO(PowerItem powerItem){
        PowerItemVO powerItemVO = new PowerItemVO();
        BeanUtils.copyProperties(powerItem,powerItemVO);
        return powerItemVO;
    }

    /**
     * 将行评价信息转成Dao
     */
    public static EvaluateInfo convertEvaluateInfoDao(EvaluateInfoVO evaluateInfoVO){
        EvaluateInfo evaluateInfo = new EvaluateInfo();
        BeanUtils.copyProperties(evaluateInfoVO,evaluateInfo);
        return evaluateInfo;
    }

    /**
     * 将行评价信息转成VO
     * @param evaluateInfo
     * @return
     */
    public static EvaluateInfoVO convertEvaluateInfoVO(EvaluateInfo evaluateInfo){
        EvaluateInfoVO evaluateInfoVO = new EvaluateInfoVO();
        BeanUtils.copyProperties(evaluateInfo,evaluateInfoVO);
        return evaluateInfoVO;
    }


    public static String convertToAttachmentStr(List<AttachmentVO> attachmentVOList) {
        // 附件保存
        if(!CollectionUtils.isEmpty(attachmentVOList)) {
            StringBuilder stringBuilder = new StringBuilder();
            for (AttachmentVO attachmentVO : attachmentVOList) {
                stringBuilder.append("|").append(attachmentVO.getFileId()).append("|").append(attachmentVO.getFileName());
            }
            stringBuilder = new StringBuilder(stringBuilder.substring(1));
            return stringBuilder.toString();
        }else {
            return "";
        }
    }

    public static List<AttachmentVO> convertToAttachmentVOList(String attachments) {
        // 附件查看
        if(StringUtils.isNotEmpty(attachments)) {
            String[] tmp = attachments.split("\\|");
            List<AttachmentVO> attachmentVOList = new ArrayList<>();
            AttachmentVO attachmentVO;
            for (int i = 0; i < tmp.length / 2; i++) {
                attachmentVO = new AttachmentVO();
                attachmentVO.setFileId(tmp[i*2]);
                attachmentVO.setFileName(tmp[i*2 + 1]);
                attachmentVOList.add(attachmentVO);
            }
            return attachmentVOList;
        }
        return new ArrayList<>();
    }


}
