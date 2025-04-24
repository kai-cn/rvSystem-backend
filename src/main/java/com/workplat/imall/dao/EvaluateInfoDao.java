package com.workplat.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.imall.entity.EvaluateInfo;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class EvaluateInfoDao extends BaseDao<EvaluateInfo> {


    public List<EvaluateInfo> queryAllEvaluateInfoByAgencyId(String agencyId){
        String sql = " select a.comprehensive_evaluation as comprehensiveEvaluation, " +
                " a.quality_evaluation as qualityEvaluation, " +
                " a.time_limit_evaluation as timeLimitEvaluation,  " +
                " a.attitude_evaluation as attitudeEvaluation,  " +
                " a.toll_evaluation as tollEvaluation " +
                " from imall_evalute_info a " +
                " left join imall_project_invite b on a.project_invite_id = b.id " +
                " left join imall_project_public c on c.id = b.project_public_id " +
                " where c.state = '2' and c.is_deleted='0' and b.is_deleted='0' ";
        sql+=" and b.agency_id = '"+agencyId+"'";
        List list = em.createNativeQuery(sql).getResultList();
        List<EvaluateInfo> evaluateInfos = new ArrayList<>();
        for(Object o : list){
            EvaluateInfo evaluateInfo = new EvaluateInfo();
            Object[] objs = (Object[]) o;
            evaluateInfo.setComprehensiveEvaluation(objs[0] == null ? "" : objs[0].toString());
            evaluateInfo.setQualityEvaluation(objs[1] == null ? "" : objs[1].toString());
            evaluateInfo.setTimeLimitEvaluation(objs[2] == null ? "" : objs[2].toString());
            evaluateInfo.setAttitudeEvaluation(objs[3] == null ? "" : objs[3].toString());
            evaluateInfo.setTollEvaluation(objs[4] == null ? "" : objs[4].toString());
            evaluateInfos.add(evaluateInfo);
        }
        return evaluateInfos;

    }

    public List<EvaluateInfo> queryAllEvaluateInfoByAgencyQualificationId(String qualificationId){
        String sql = " select a.comprehensive_evaluation as comprehensiveEvaluation, " +
                " a.quality_evaluation as qualityEvaluation, " +
                " a.time_limit_evaluation as timeLimitEvaluation,  " +
                " a.attitude_evaluation as attitudeEvaluation,  " +
                " a.toll_evaluation as tollEvaluation " +
                " from imall_evalute_info a " +
                " left join imall_project_invite b on a.project_invite_id = b.id " +
                " left join imall_project_public c on c.id = b.project_public_id " +
                " where c.is_deleted='0' and b.is_deleted='0' ";
        sql+=" and a.agency_qualification_id = '"+qualificationId+"'";
        List list = em.createNativeQuery(sql).getResultList();
        List<EvaluateInfo> evaluateInfos = new ArrayList<>();
        for(Object o : list){
            EvaluateInfo evaluateInfo = new EvaluateInfo();
            Object[] objs = (Object[]) o;
            evaluateInfo.setComprehensiveEvaluation(objs[0] == null ? "" : objs[0].toString());
            evaluateInfo.setQualityEvaluation(objs[1] == null ? "" : objs[1].toString());
            evaluateInfo.setTimeLimitEvaluation(objs[2] == null ? "" : objs[2].toString());
            evaluateInfo.setAttitudeEvaluation(objs[3] == null ? "" : objs[3].toString());
            evaluateInfo.setTollEvaluation(objs[4] == null ? "" : objs[4].toString());
            evaluateInfos.add(evaluateInfo);
        }
        return evaluateInfos;

    }
}
