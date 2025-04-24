package com.workplat.imall.dao.evaluate;

import com.workplat.approval.dao.BaseDao;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.evaluate.CommonEvaluate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: CommonEvaluateDao
 * @Description:
 * @Author: Yang Fan
 * @Date: 2021-07-20 10:54
 * @Version
 **/
@Repository
public class CommonEvaluateDao extends BaseDao<CommonEvaluate> {

    /**
     * 评价机构信息
     * @param params
     * @param page
     * @return
     */
    public List<CommonEvaluate> evaluateList(Map<String, Object> params, Page page){
        StringBuilder sb = new StringBuilder();
        sb.append("select * from (select ROWNUM rowNo,ID,CATALOG_ID,AGENCY_ID,NAME,SHXYDM,FAREN,REG_CAPITAL from (");
        String sql = "select * from (select b.ID\n" +
                "                       , ATCI.CATALOG_ID\n" +
                "                       , ATCI.AGENCY_ID\n" +
                "                       , b.CREATE_TIME\n" +
                "                       , a.NAME\n" +
                "                       , a.SHXYDM\n" +
                "                       , a.FAREN\n" +
                "                       , a.REG_CAPITAL\n" +
                "                       , b.EVALUATOR_MOBILE\n" +
                "                       , row_number() over (partition by ATCI.AGENCY_ID order by b.CREATE_TIME) as group_idx\n" +
                "                  from imall_agency_base_info a\n" +
                "                           left Join imall_common_evaluate_info b on a.ID = b.AGENCY_ID\n" +
                "                           left join AGENCY_THEME_CATALOG_ITEM ATCI on a.ID = ATCI.AGENCY_ID";
        sb.append(sql);
        //主题id
        if(params.containsKey("catalog_id")){
            sb.append(" where catalog_id = '"+params.get("catalog_id")+"'");
        }
        //机构名称
        if(params.containsKey("name")){
            sb.append(" and name like '%"+params.get("name")+"%'");
        }
        //评论人手机号
        if(params.containsKey("evaluator_mobile")){
            sb.append(" and evaluator_mobile = '"+params.get("evaluator_mobile")+"'");
        }
        //评论账号
        if(params.containsKey("account")){
            sb.append(" and account = '"+params.get("account")+"'");
        }
        //评论类型
        if(params.containsKey("evaluateType")){
            sb.append(" and evaluateType = '"+params.get("evaluateType")+"'");
        }
        //机构类型
        if(params.containsKey("agencytype")){
            sb.append(" and a.agencytype = '"+params.get("agencytype")+"'");
        }
        //分页
        sb.append(")where 1 = 1 and GROUP_IDX = 1)");
        sb.append(" where ROWNUM <= " + page.getCurPage() * page.getPer());
        sb.append(")");
        sb.append(" where rowNo > " + (page.getCurPage() - 1) * page.getPer());
        List resultList = em.createNativeQuery(sb.toString()).getResultList();
        List<CommonEvaluate> commonEvaluates = new ArrayList<>();
        for (Object result : resultList) {
            CommonEvaluate commonEvaluate = new CommonEvaluate();
            Object[] objs = (Object[]) result;
            commonEvaluate.setId(objs[1] == null ? "" : objs[1].toString());
            AgencyBase agencyBase = new AgencyBase();
            agencyBase.setId(objs[3] == null ? "" : objs[3].toString());
            agencyBase.setName(objs[4] == null ? "" : objs[4].toString());
            agencyBase.setShxydm(objs[5] == null ? "" : objs[5].toString());
            agencyBase.setFaren(objs[6] == null ? "" : objs[6].toString());
            agencyBase.setRegCapital(objs[7] == null ? "" : objs[7].toString());
            commonEvaluate.setAgencyBase(agencyBase);
            commonEvaluates.add(commonEvaluate);
        }
        return commonEvaluates;
    }

    /**
     * 评论数量
     * @param params
     * @return
     */
    public int evaluateListCount(Map<String, Object> params) {
        StringBuilder sb = new StringBuilder();
        sb.append("select count(1)\n" +
                "from (select *\n" +
                "      from (\n" +
                "               select ATCI.ID\n" +
                "                    , ATCI.CATALOG_ID\n" +
                "                    , ATCI.AGENCY_ID\n" +
                "                    , b.ID                                                                   as evaluate_info_id\n" +
                "                    , b.CREATE_TIME\n" +
                "                    , a.NAME\n" +
                "                    , a.SHXYDM\n" +
                "                    , a.FAREN\n" +
                "                    , a.REG_CAPITAL\n" +
                "                    , b.EVALUATOR_MOBILE\n" +
                "                    , row_number() over (partition by ATCI.AGENCY_ID order by b.CREATE_TIME) as group_idx\n" +
                "               from imall_agency_base_info a\n" +
                "                        left Join imall_common_evaluate_info b on a.ID = b.AGENCY_ID\n" +
                "                        left join AGENCY_THEME_CATALOG_ITEM ATCI on a.ID = ATCI.AGENCY_ID");
        //主题id
        if(params.containsKey("catalog_id")){
            sb.append(" where catalog_id = '"+params.get("catalog_id")+"'");
        }
        //机构名称
        if(params.containsKey("name")){
            sb.append(" and name like '%"+params.get("name")+"%'");
        }
        //评论人手机号
        if(params.containsKey("evaluator_mobile")){
            sb.append(" and evaluator_mobile = '"+params.get("evaluator_mobile")+"'");
        }
        //评论账号
        if(params.containsKey("account")){
            sb.append(" and account = '"+params.get("account")+"'");
        }
        //评论类型
        if(params.containsKey("evaluateType")){
            sb.append(" and evaluateType = '"+params.get("evaluateType")+"'");
        }
        sb.append(") t where t.GROUP_IDX = 1 ) where 1 = 1");
        List<Integer> resultList = em.createNativeQuery(sb.toString()).getResultList();
        return Integer.parseInt(String.valueOf(resultList.get(0)));
    }

}
