package com.workplat.imall.service.impl;

import com.workplat.imall.dao.EvaluateInfoDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyQualification;
import com.workplat.imall.entity.EvaluateInfo;
import com.workplat.imall.entity.message.Complaint;
import com.workplat.imall.entity.projectmanage.ProjectInvite;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.service.AgencyQualificationService;
import com.workplat.imall.service.AgencyService;
import com.workplat.imall.service.EvaluateInfoService;
import com.workplat.imall.service.QualificationCategoryService;
import com.workplat.imall.service.message.ComplaintService;
import com.workplat.imall.service.projectmanage.ProjectInviteService;
import com.workplat.imall.service.projectmanage.ProjectPublicService;
import com.workplat.imall.utils.Convert;
import com.workplat.imall.vo.EvaluateInfoVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(rollbackFor = Exception.class)
public class EvaluateInfoServiceImpl implements EvaluateInfoService {

    @Autowired
    private EvaluateInfoDao evaluateInfoDao;
    @Autowired
    private ComplaintService complaintService;
    @Autowired
    private AgencyService agencyService;
    @Autowired
    private ProjectInviteService projectInviteService;
    @Autowired
    private ProjectPublicService projectPublicService;
    @Autowired
    private QualificationCategoryService qualificationCategoryService;
    @Autowired
    private AgencyQualificationService agencyQualificationService;

    /**
     * 保存评价信息
     *
     * @param evaluateInfo
     */
    @Override
    public void save(EvaluateInfo evaluateInfo) throws Exception {
        try{
            evaluateInfoDao.save(evaluateInfo);
        }catch (Exception e){
            throw new Exception("评价失败！");
        }
    }

    /**
     * 根据报名id来查询评价信息
     *
     * @param projectInviteId
     * @return
     */
    @Override
    public EvaluateInfo findByProjectInviteId(String projectInviteId) {
        Map<String,Object> params = new HashMap<>();
        params.put("projectInviteId",projectInviteId);
        List<EvaluateInfo> evaluateInfos = evaluateInfoDao.queryForList(params);
        if(CollectionUtils.isEmpty(evaluateInfos)){
            return null;
        }
        return evaluateInfos.get(0);
    }

    /**
     * 根据机构id查询所有评价信息
     *
     * @param agencyId
     * @return
     */
    @Override
    public List<EvaluateInfo> queryAllEvaluateInfoByAgencyId(String agencyId) {
        List<EvaluateInfo> evaluateInfos = evaluateInfoDao.queryAllEvaluateInfoByAgencyId(agencyId);
        return evaluateInfos;
    }

    @Override
    public void createEvaluteInfo(EvaluateInfoVO evaluateInfoVO) throws Exception {
        EvaluateInfo evaluateInfo = Convert.convertEvaluateInfoDao(evaluateInfoVO);
        ProjectInvite invite = projectInviteService.findById(evaluateInfoVO.getProjectInviteId());
        ProjectPublic projectPublic = projectPublicService.findById(invite.getProjectPublicId());
        String levelCode = projectPublic.getQualification().getLevelCode();
        Map<String,Object> params = new HashMap<>();
        params.put("agencyBase.id",invite.getAgencyId());
        params.put("parentQualification.levelCode",levelCode.substring(0, 4));
        params.put("deleted",false);
        List<AgencyQualification> agencyQualifications = agencyQualificationService.queryForParams(params);
        AgencyQualification agencyQualification = agencyQualifications.get(0);
        evaluateInfo.setAgencyQualification(agencyQualification);
        //1.保存委托方对机构的评价信息
        save(evaluateInfo);
        //2.查询该机构下的所有的评价信息来总结该机构的服务等级
//        List<EvaluateInfo> evaluateInfos = queryAllEvaluateInfoByAgencyId(evaluateInfoVO.getAgencyId());
        List<EvaluateInfo> evaluateInfos = evaluateInfoDao.queryAllEvaluateInfoByAgencyQualificationId(agencyQualification.getId());
        //3.总结机构服务等级
        String evaluateLevel = "";
        if (!CollectionUtils.isEmpty(evaluateInfos)) {
            evaluateLevel = serviceLevelCalculation(evaluateInfos);
        }
        //4.更新机构的服务评价
        AgencyBase agencyBase = agencyService.findById(evaluateInfoVO.getAgencyId());
        //服务评价同步省平台
//        OkHttpClient client = new OkHttpClient().newBuilder()
//                .build();
//        MediaType mediaType = MediaType.parse("text/plain");
//        okhttp3.RequestBody body = okhttp3.RequestBody.create(mediaType, "");
//        Request request = new Request.Builder()
//                .url("http://10.175.106.11/api/provice/project/sync/evaluation?projectInviteId="+evaluateInfo.getProjectInviteId())
//                .method("POST", body)
//                .build();
//        try{
//            Response response = client.newCall(request).execute();
//        }catch (Exception e){
//            e.printStackTrace();
//        }
        if (StringUtils.isNotBlank(evaluateLevel)) {
            //玉山需求(评价满星5,但是评级不能超过4)
            try{
                float star = Float.parseFloat(evaluateLevel);
                int star1 = (int) star;
                String evaluateLevel1 = String.valueOf(star1);
                if(star1 == 5 && !("5").equals(agencyQualification.getStarRating())){
                    evaluateLevel1 = "4";
                }
                agencyQualification.setStarRating(evaluateLevel1);
            }catch (Exception e){
                e.printStackTrace();
            }
            agencyQualificationService.update(agencyQualification);
        }
        //5.是否有投诉信息
        String complaintContent = evaluateInfoVO.getComplaintContent();
        if (StringUtils.isNotBlank(complaintContent)) {
            Complaint complaint = new Complaint();
            complaint.setAgencyId(agencyBase.getId());
            complaint.setAgencyName(agencyBase.getName());
            complaint.setComplaintContent(complaintContent);
            complaint.setProjectId(evaluateInfoVO.getProjectId());
            complaint.setProjectName(evaluateInfoVO.getProjectName());
            complaint.setEntrustId(evaluateInfoVO.getEntrustId());
            complaint.setEntrustName(evaluateInfoVO.getEntrustName());
            complaintService.saveComplaint(complaint);
        }
    }

    /**
     * 计算机构的评价服务
     *
     * @param evaluateInfos
     * @return
     */
    private String serviceLevelCalculation(List<EvaluateInfo> evaluateInfos) {
        BigDecimal sum = BigDecimal.ZERO;
        for (EvaluateInfo e : evaluateInfos) {
            BigDecimal attitudeEvaluation = new BigDecimal(e.getAttitudeEvaluation());
            BigDecimal comprehensiveEvaluation = new BigDecimal(e.getComprehensiveEvaluation());
            BigDecimal timeLimitEvaluation = new BigDecimal(e.getTimeLimitEvaluation());
            BigDecimal qualityEvaluation = new BigDecimal(e.getQualityEvaluation());
            BigDecimal tollEvaluation = new BigDecimal(e.getTollEvaluation());
            sum = sum.add(attitudeEvaluation).add(comprehensiveEvaluation).add(timeLimitEvaluation).add(qualityEvaluation).add(tollEvaluation);
        }
        Integer num = evaluateInfos.size() * 5;
        BigDecimal result = sum.divide(new BigDecimal(num.toString()),BigDecimal.ROUND_DOWN);
        return result.toString();
    }

}
