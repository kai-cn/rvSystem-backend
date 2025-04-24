package com.workplat.imall.dao.evaluate;

import com.workplat.approval.dao.BaseDao;
import com.workplat.common.Page;
import com.workplat.imall.entity.evaluate.CommonEvaluateDetail;
import com.workplat.imall.vo.evalaute.CommentScore;
import com.workplat.imall.vo.evalaute.CommonEvaluateDataVo;
import com.workplat.imall.vo.evalaute.CommonEvaluateScoreVo;
import com.workplat.imall.vo.evalaute.EvaluateMetaDataListVo;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @ClassName: CommonEvaluateDetailDao
 * @Description:评分明细
 * @Author: Yang Fan
 * @Date: 2021-07-23 08:58
 * @Version
 **/
@Repository
public class CommonEvaluateDetailDao extends BaseDao<CommonEvaluateDetail> {

    public List<CommentScore> findAllScore() {
        String sql = "select t.AGENCY_ID, t.EVALUATE_TYPE, sum(t.score) score,max(t.count)\n" +
                "from (\n" +
                "         select a.AGENCY_ID, c.ID, c.EVALUATE_TYPE, round(AVG(b.SCORE),1) score, count(a.AGENCY_ID) count\n" +
                "         from imall_common_evaluate_info a,\n" +
                "              IMALL_COMMON_EVALUATE_DETAIL b,\n" +
                "              agency_evalaute_metadata c\n" +
                "         where b.META_DATA_ID = c.ID\n" +
                "           and a.ID = b.EVALUATE_INFO_ID\n" +
                "         group by a.AGENCY_ID, c.ID, c.EVALUATE_TYPE\n" +
                "     ) t\n" +
                "group by t.EVALUATE_TYPE, t.AGENCY_ID";


        List list = em.createNativeQuery(sql).getResultList();

        List<CommentScore> result = new ArrayList<>();


        for (Object o : list) {
            Object[] objs = (Object[]) o;
            CommentScore vo = new CommentScore();
            vo.setAgencyBaseId(objs[0].toString());
            vo.setEvaluateType(objs[1].toString());
            BigDecimal bigDecimal = (BigDecimal) objs[2];
            vo.setScore(Double.valueOf(bigDecimal.toString()));
            BigDecimal ScoreCount = (BigDecimal) objs[3];
            vo.setCount(Integer.parseInt(ScoreCount.toString()));
            result.add(vo);
        }

        return result;
    }


    public int findByEvaluateScore(String id) {
        String sql = "select * from (select sum(SCORE) from IMALL_COMMON_EVALUATE_DETAIL where EVALUATE_INFO_ID = '" + id + "') where 1=1 ";
        List<Integer> resultList = em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(resultList.get(0)));
    }

    /**
     * 我的评价
     *
     * @param params
     * @return
     */
    public List<EvaluateMetaDataListVo> findByAgencyScore(Map<String, Object> params) {
        StringBuilder sb = new StringBuilder();
        sb.append("select ID,QUOTA_NAME,actualScore,SCORE\n" +
                "from (\n" +
                "         select a.AGENCY_ID\n" +
                "              , a.EVALUATOR,a.account\n" +
                "              , a.EVALUATOR_MOBILE\n" +
                "              , a.CREATE_TIME\n" +
                "              , b.EVALUATE_INFO_ID\n" +
                "              , b.META_DATA_ID\n" +
                "              , c.ID\n" +
                "              , c.QUOTA_NAME\n" +
                "              , c.EVALUATE_TYPE\n" +
                "              , b.SCORE as actualScore\n" +
                "              , c.SCORE\n" +
                "         from imall_common_evaluate_info a,\n" +
                "              imall_common_evaluate_detail b,\n" +
                "              agency_evalaute_metadata c\n" +
                "         where b.META_DATA_ID = c.ID\n" +
                "           and a.ID = b.EVALUATE_INFO_ID\n" +
                "     ) t");
        //机构id
        if (params.containsKey("agency_id")) {
            sb.append(" where agency_id = '" + params.get("agency_id") + "'");
        }
        //评论人手机号
        if (params.containsKey("evaluator_mobile")) {
            sb.append(" and evaluator_mobile = '" + params.get("evaluator_mobile") + "'");
        }
        //评论账号
        if (params.containsKey("account")) {
            sb.append(" and account = '" + params.get("account") + "'");
        }
        //类型
        if (params.containsKey("evaluate_type")) {
            sb.append(" and evaluate_type = '" + params.get("evaluate_type") + "'");
        }
        List resultList = em.createNativeQuery(sb.toString()).getResultList();
        List<EvaluateMetaDataListVo> evaluateMetaDataListVos = new ArrayList<>();
        for (Object result : resultList) {
            EvaluateMetaDataListVo evaluateMetaDataListVo = new EvaluateMetaDataListVo();
            Object[] objs = (Object[]) result;
            evaluateMetaDataListVo.setId(objs[0] == null ? "" : objs[0].toString());
            evaluateMetaDataListVo.setQuotaName(objs[1] == null ? "" : objs[1].toString());
            BigDecimal ActualScore = (BigDecimal) objs[2];
            evaluateMetaDataListVo.setActualScore(Double.valueOf(ActualScore.toString()));
            BigDecimal Score = (BigDecimal) objs[3];
            evaluateMetaDataListVo.setScore(Integer.parseInt((Score.toString())));
            evaluateMetaDataListVos.add(evaluateMetaDataListVo);
        }
        return evaluateMetaDataListVos;
    }

    /**
     * 机构所有评价
     *
     * @param params
     * @return
     */
    public List<CommonEvaluateDataVo> findByAgencyAllScore(Page page, Map<String, Object> params) {
        StringBuilder sb = new StringBuilder();
        sb.append("select AGENCY_ID,NAME,EVALUATOR,EVALUATOR_MOBILE,sumscore,CREATE_TIME,EVALUATE_COMMENT,ACCOUNT,UNIT,PROJECTNAME from " +
                "(select ROWNUM rowNo,AGENCY_ID,NAME,EVALUATOR,EVALUATOR_MOBILE,CREATE_TIME,EVALUATE_COMMENT,sumscore, " +
                "EVALUATE_TYPE,ACCOUNT,UNIT,PROJECTNAME from (");
        sb.append("select AGENCY_ID,NAME,EVALUATOR,EVALUATOR_MOBILE,sumscore,to_char(CREATE_TIME,'yyyy-mm-dd hh24:mi') CREATE_TIME,EVALUATE_COMMENT,EVALUATE_TYPE,ACCOUNT,UNIT,PROJECTNAME\n" +
                "from (\n" +
                "         select a.AGENCY_ID\n" +
                "              , d.NAME\n" +
                "              , a.EVALUATOR\n" +
                "              , a.EVALUATOR_MOBILE, a.ACCOUNT,a.unit,a.projectName\n" +
                "              , a.CREATE_TIME\n" +
                "              , a.EVALUATE_COMMENT\n" +
                "              , b.EVALUATE_INFO_ID\n" +
                "              , c.EVALUATE_TYPE\n" +
                "              , sum(b.SCORE) over (partition by b.EVALUATE_INFO_ID)                as sumscore\n" +
                "              , row_number() over (partition by a.ID order by a.CREATE_TIME desc ) as group_idx\n" +
                "         from imall_common_evaluate_info a,\n" +
                "              imall_common_evaluate_detail b,\n" +
                "              agency_evalaute_metadata c,\n" +
                "              imall_agency_base_info d\n" +
                "         where b.META_DATA_ID = c.ID\n" +
                "           and a.ID = b.EVALUATE_INFO_ID\n" +
                "           and d.ID = a.AGENCY_ID)\n" +
                "where group_idx = 1 order by CREATE_TIME desc) t");
        //机构id
        if (params.containsKey("agency_id")) {
            sb.append(" where agency_id = '" + params.get("agency_id") + "'");
        }
        //评论人
        if (params.containsKey("unit")) {
            sb.append(" and unit like '%" + params.get("unit") + "%'");
        }
        //评论账号
        if (params.containsKey("account")) {
            sb.append(" and account = '" + params.get("account") + "'");
        }
        //类型
        if (params.containsKey("evaluate_type")) {
            sb.append(" and evaluate_type = '" + params.get("evaluate_type") + "'");
        }
        sb.append(" and ROWNUM <= " + page.getCurPage() * page.getPer());
        sb.append(")");
        sb.append(" where rowNo > " + (page.getCurPage() - 1) * page.getPer());
        List resultList = em.createNativeQuery(sb.toString()).getResultList();
        List<CommonEvaluateDataVo> commonEvaluateDataVos = new ArrayList<>();
        for (Object result : resultList) {
            CommonEvaluateDataVo vo = new CommonEvaluateDataVo();
            Object[] objs = (Object[]) result;
            vo.setAgencyId(objs[0] == null ? "" : objs[0].toString());
            vo.setName(objs[1] == null ? "" : objs[1].toString());
            vo.setEvaluator(objs[2] == null ? "" : objs[2].toString());
            vo.setEvaluatorMobile(objs[3] == null ? "" : objs[3].toString());
            BigDecimal sumScore = (BigDecimal) objs[4];
            vo.setSumScore(Double.valueOf(sumScore.toString()));
            vo.setEvaluatorTime(Optional.ofNullable(objs[5]).orElse("").toString());
            vo.setEvaluateComment(Optional.ofNullable(objs[6]).orElse("").toString());
            vo.setAccount(Optional.ofNullable(objs[7]).orElse("").toString());
            vo.setUnit(Optional.ofNullable(objs[8]).orElse("").toString());
            vo.setProjectName(Optional.ofNullable(objs[9]).orElse("").toString());
            commonEvaluateDataVos.add(vo);
        }
        return commonEvaluateDataVos;
    }

    /**
     * 机构所有评论数量
     *
     * @param params
     * @return
     */
    public int countByAgencyAllScore(Map<String, Object> params) {
        StringBuilder sb = new StringBuilder();
        sb.append("select count(1)\n" +
                "from (select ROWNUM rowNo,\n" +
                "                      AGENCY_ID,unit,\n" +
                "                      NAME,\n" +
                "                      EVALUATOR,\n" +
                "                      EVALUATOR_MOBILE,\n" +
                "                      to_char(CREATE_TIME, 'yyyy-mm-dd hh24:mi') CREATE_TIME,\n" +
                "                      EVALUATE_COMMENT,\n" +
                "                      sumscore,\n" +
                "                      EVALUATE_TYPE\n" +
                "               from (\n" +
                "                        select a.AGENCY_ID,a.unit\n" +
                "                             , d.NAME\n" +
                "                             , a.EVALUATOR\n" +
                "                             , a.EVALUATOR_MOBILE\n" +
                "                             , a.CREATE_TIME\n" +
                "                             , b.EVALUATE_INFO_ID\n" +
                "                             , c.EVALUATE_TYPE\n" +
                "                             , a.EVALUATE_COMMENT\n" +
                "                             , sum(b.SCORE) over (partition by b.EVALUATE_INFO_ID)          as sumscore\n" +
                "                             , row_number() over (partition by a.ID order by a.CREATE_TIME) as group_idx\n" +
                "                        from imall_common_evaluate_info a,\n" +
                "                             imall_common_evaluate_detail b,\n" +
                "                             agency_evalaute_metadata c,\n" +
                "                             imall_agency_base_info d\n" +
                "                        where b.META_DATA_ID = c.ID\n" +
                "                          and a.ID = b.EVALUATE_INFO_ID\n" +
                "                          and d.ID = a.AGENCY_ID)\n" +
                "               where group_idx = 1\n" +
                "               order by CREATE_TIME desc)");
        //主题id
        if (params.containsKey("agency_id")) {
            sb.append(" where agency_id = '" + params.get("agency_id") + "'");
        }
        //评论账号
        if (params.containsKey("account")) {
            sb.append(" and account = '" + params.get("account") + "'");
        }
        //类型
        if (params.containsKey("evaluate_type")) {
            sb.append(" and evaluate_type = '" + params.get("evaluate_type") + "'");
        }
        if (params.containsKey("unit")) {
            sb.append(" and unit like '%" + params.get("unit") + "%'");
        }
        List<Integer> resultList = em.createNativeQuery(sb.toString()).getResultList();
        return Integer.parseInt(String.valueOf(resultList.get(0)));
    }

    /**
     * 机构所有评价明细
     *
     * @param params
     * @return
     */
    public List<CommonEvaluateScoreVo> findByAgencyAllScoreDetail(Map<String, Object> params) {
        StringBuilder sb = new StringBuilder();
        sb.append("select * from(\n" +
                "select AGENCY_ID,\n" +
                "       ID,\n" +
                "       QUOTA_NAME,\n" +
                "       EVALUATE_TYPE,\n" +
                "       avgscore,\n" +
                "       sum(avgscore) over (partition by AGENCY_ID,EVALUATE_TYPE) score,\n" +
                "       sum(avgscore) over (partition by AGENCY_ID) sumscore\n" +
                "from (\n" +
                "         select a.AGENCY_ID\n" +
                "              , c.EVALUATE_TYPE\n" +
                "              , c.id\n" +
                "              , c.QUOTA_NAME\n" +
                "              , b.SCORE\n" +
                "              , round(avg(b.SCORE) over (partition by a.AGENCY_ID, c.ID, c.EVALUATE_TYPE), 1) as avgscore\n" +
                "              , count(a.AGENCY_ID) over ( partition by a.AGENCY_ID, c.ID, c.EVALUATE_TYPE )as  count\n" +
                "              , row_number() over (partition by c.ID,AGENCY_ID order by a.CREATE_TIME)        as group_idx\n" +
                "         from imall_common_evaluate_info a,\n" +
                "              imall_common_evaluate_detail b,\n" +
                "              agency_evalaute_metadata c\n" +
                "         where b.META_DATA_ID = c.ID\n" +
                "           and a.ID = b.EVALUATE_INFO_ID\n" +
                "     ) t\n" +
                "where group_idx = 1)");
        //机构id
        if (params.containsKey("agency_id")) {
            sb.append(" where agency_id = '" + params.get("agency_id") + "'");
        }
        List resultList = em.createNativeQuery(sb.toString()).getResultList();
        List<CommonEvaluateScoreVo> commonEvaluateScoreVos = new ArrayList<>();
        for (Object result : resultList) {
            CommonEvaluateScoreVo vo = new CommonEvaluateScoreVo();
            Object[] objs = (Object[]) result;
            vo.setAgencyId(objs[0] == null ? "" : objs[0].toString());
            vo.setQuotaId(objs[1] == null ? "" : objs[1].toString());
            vo.setQuotaName(objs[2] == null ? "" : objs[2].toString());
            vo.setEvaluateType(objs[3] == null ? "" : objs[3].toString());
            BigDecimal avgScore = (BigDecimal) objs[4];
            vo.setAvgScore(Double.valueOf(avgScore.toString()));
            BigDecimal typeSumScore = (BigDecimal) objs[5];
            vo.setTypeSumScore(Double.valueOf(typeSumScore.toString()));
            BigDecimal compositeScore = (BigDecimal) objs[6];
            vo.setCompositeScore(Double.valueOf(compositeScore.toString()));
            commonEvaluateScoreVos.add(vo);
        }
        return commonEvaluateScoreVos;
    }
}
