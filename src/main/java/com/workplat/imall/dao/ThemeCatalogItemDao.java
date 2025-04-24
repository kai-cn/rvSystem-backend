package com.workplat.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.ThemeCatalog;
import com.workplat.imall.entity.ThemeCatalogItem;
import com.workplat.imall.vo.evalaute.CommonEvaluateDetailVo;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: ThemeCatalogItemDao
 * @Description:
 * @Author: Yang Fan
 * @Date: 2021-07-13 15:10
 * @Version
 **/
@Repository
public class ThemeCatalogItemDao extends BaseDao<ThemeCatalogItem> {

    /**
     * 主题下机构信息
     * @param params
     * @param page
     * @return
     */
    public List<ThemeCatalogItem> list(Map<String, Object> params, Page page){
        StringBuilder sb = new StringBuilder();
        sb.append("select * from (select ROWNUM rowNo,ID,CATALOG_ID,AGENCY_ID,NAME,SHXYDM,FAREN,REG_CAPITAL from (");
        String sql = "select * from (select a.ID,a.CATALOG_ID,a.AGENCY_ID,b.NAME,b.SHXYDM,b.FAREN,b.REG_CAPITAL from agency_theme_catalog_item a inner join imall_agency_base_info b on a.AGENCY_ID = b.ID) where 1=1 ";
        sb.append(sql);
        //主题id
        if(params.containsKey("catalog_id")){
            sb.append(" and catalog_id = '"+params.get("catalog_id")+"'");
        }
        //机构名称
        if(params.containsKey("name")){
            sb.append(" and name like '%"+params.get("name")+"%'");
        }
        //分页
        sb.append(")");
        sb.append(" where ROWNUM <= " + page.getCurPage() * page.getPer());
        sb.append(")");
        sb.append(" where rowNo > " + (page.getCurPage() - 1) * page.getPer());
        List resultList = em.createNativeQuery(sb.toString()).getResultList();
        List<ThemeCatalogItem> themeCatalogItems = new ArrayList<>();
        for (Object result : resultList) {
            ThemeCatalogItem themeCatalogItemVo = new ThemeCatalogItem();
            Object[] objs = (Object[]) result;
            themeCatalogItemVo.setId(objs[1] == null ? "" : objs[1].toString());
            final ThemeCatalog themeCatalog = new ThemeCatalog();
            themeCatalog.setId(objs[2] == null ? "" : objs[2].toString());
            themeCatalogItemVo.setCatalog(themeCatalog);
            final AgencyBase agencyBase = new AgencyBase();
            agencyBase.setId(objs[3] == null ? "" : objs[3].toString());
            agencyBase.setName(objs[4] == null ? "" : objs[4].toString());
            agencyBase.setShxydm(objs[5] == null ? "" : objs[5].toString());
            agencyBase.setFaren(objs[6] == null ? "" : objs[6].toString());
            agencyBase.setRegCapital(objs[7] == null ? "" : objs[7].toString());
            themeCatalogItemVo.setAgency(agencyBase);
            themeCatalogItems.add(themeCatalogItemVo);
        }
        return themeCatalogItems;
    }

    /**
     * 主题下机构数量
     * @param params
     * @return
     */
    public int listCount(Map<String, Object> params) {
        String sql = "select count(1) from (select a.CATALOG_ID,a.AGENCY_ID,b.NAME,b.SHXYDM,b.FAREN from agency_theme_catalog_item a inner join imall_agency_base_info b on a.AGENCY_ID = b.ID) where 1=1 ";
        //主题id
        if(params.containsKey("catalog_id")){
            sql += " and catalog_id = '"+params.get("catalog_id")+"'";
        }
        //机构名称
        if(params.containsKey("name")){
            sql += " and name like '%"+params.get("name")+"%'";
        }
        List<Integer> resultList = em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(resultList.get(0)));
    }


    /**
     * 主题下机构信息的综合分数
     * @param params
     * @param page
     * @return
     */
    public List<CommonEvaluateDetailVo> themeEvaluateDetaillist(Map<String, Object> params, Page page){
        StringBuilder sb = new StringBuilder();
        sb.append("select * from (select ROWNUM rowNo,AGENCY_ID,NAME,LINKMAN_NAME,LINKMAN_PHONE,SUMSCORE from (");
        String sql = "select * from (\n" +
                "select CATALOG_ID,AGENCY_ID,NAME,LINKMAN_NAME,LINKMAN_PHONE,\n" +
                "                sum(avgscore) over (partition by AGENCY_ID)  sumscore,\n" +
                "                row_number() over (partition by AGENCY_ID order by CREATE_TIME)  as group_idx\n" +
                "         from (\n" +
                "                  select e.CATALOG_ID\n" +
                "                       , a.AGENCY_ID\n" +
                "                       , c.EVALUATE_TYPE\n" +
                "                       , c.id\n" +
                "                       , c.QUOTA_NAME\n" +
                "                       , b.SCORE\n" +
                "                       ,a.CREATE_TIME\n" +
                "                       ,d.NAME,d.LINKMAN_NAME,d.LINKMAN_PHONE\n" +
                "                       , round(avg(b.SCORE) over (partition by a.AGENCY_ID, c.ID, c.EVALUATE_TYPE), 1) as avgscore\n" +
                "                       , count(a.AGENCY_ID) over ( partition by a.AGENCY_ID, c.ID, c.EVALUATE_TYPE )   as count\n" +
                "                       , row_number() over (partition by c.ID,a.AGENCY_ID order by a.CREATE_TIME)        as group_idx\n" +
                "                  from imall_common_evaluate_info a,\n" +
                "                       imall_common_evaluate_detail b,\n" +
                "                       agency_evalaute_metadata c,\n" +
                "                       imall_agency_base_info d,\n" +
                "                       agency_theme_catalog_item e\n" +
                "                  where b.META_DATA_ID = c.ID\n" +
                "                    and a.ID = b.EVALUATE_INFO_ID and d.ID = a.AGENCY_ID and e.AGENCY_ID=d.ID\n" +
                "              ) t\n" +
                "         where group_idx = 1 order by sumscore desc) where 1=1 and group_idx = 1";
        sb.append(sql);
        //主题id
        if(params.containsKey("catalog_id")){
            sb.append(" and catalog_id = '"+params.get("catalog_id")+"'");
        }
        //机构名称
        if(params.containsKey("name")){
            sb.append(" and name like '%"+params.get("name")+"%'");
        }
        //评分
        if(params.containsKey("score")){
            sb.append(params.get("score"));
        }
        //分页
        sb.append(")");
        sb.append(" where ROWNUM <= " + page.getCurPage() * page.getPer());
        sb.append(")");
        sb.append(" where rowNo > " + (page.getCurPage() - 1) * page.getPer());
        List resultList = em.createNativeQuery(sb.toString()).getResultList();
        List<CommonEvaluateDetailVo> voList = new ArrayList<>();
        for (Object result : resultList) {
            CommonEvaluateDetailVo vo = new CommonEvaluateDetailVo();
            Object[] objs = (Object[]) result;
            vo.setRowNo(objs[0] == null ? "" : objs[0].toString());
            vo.setAgencyBaseId(objs[1] == null ? "" : objs[1].toString());
            vo.setName(objs[2] == null ? "" : objs[2].toString());
            vo.setLinkManName(objs[3] == null ? "" : objs[3].toString());
            vo.setLinkManPhone(objs[4] == null ? "" : objs[4].toString());
            BigDecimal Score = (BigDecimal) objs[5];
            vo.setSumScore(Double.valueOf(Score.toString()));
            voList.add(vo);
        }
        return voList;
    }

    /**
     * 主题下机构信息的综合分数数量
     * @param params
     * @return
     */
    public int themeEvaluateDetaillistCount(Map<String, Object> params) {
        String sql = "select count(1) from (\n" +
                "select CATALOG_ID,AGENCY_ID,NAME,LINKMAN_NAME,LINKMAN_PHONE,\n" +
                "                sum(avgscore) over (partition by AGENCY_ID)  sumscore,\n" +
                "                row_number() over (partition by AGENCY_ID order by CREATE_TIME)  as group_idx\n" +
                "         from (\n" +
                "                  select e.CATALOG_ID\n" +
                "                       , a.AGENCY_ID\n" +
                "                       , c.EVALUATE_TYPE\n" +
                "                       , c.id\n" +
                "                       , c.QUOTA_NAME\n" +
                "                       , b.SCORE\n" +
                "                       ,a.CREATE_TIME\n" +
                "                       ,d.NAME,d.LINKMAN_NAME,d.LINKMAN_PHONE\n" +
                "                       , round(avg(b.SCORE) over (partition by a.AGENCY_ID, c.ID, c.EVALUATE_TYPE), 1) as avgscore\n" +
                "                       , count(a.AGENCY_ID) over ( partition by a.AGENCY_ID, c.ID, c.EVALUATE_TYPE )   as count\n" +
                "                       , row_number() over (partition by c.ID,a.AGENCY_ID order by a.CREATE_TIME)        as group_idx\n" +
                "                  from imall_common_evaluate_info a,\n" +
                "                       imall_common_evaluate_detail b,\n" +
                "                       agency_evalaute_metadata c,\n" +
                "                       imall_agency_base_info d,\n" +
                "                       agency_theme_catalog_item e\n" +
                "                  where b.META_DATA_ID = c.ID\n" +
                "                    and a.ID = b.EVALUATE_INFO_ID and d.ID = a.AGENCY_ID and e.AGENCY_ID=d.ID\n" +
                "              ) t\n" +
                "         where group_idx = 1 order by CREATE_TIME) where 1=1 and group_idx = 1 ";
        //主题id
        if(params.containsKey("catalog_id")){
            sql += " and catalog_id = '"+params.get("catalog_id")+"'";
        }
        //机构名称
        if(params.containsKey("name")){
            sql += " and name like '%"+params.get("name")+"%'";
        }
        //评分
        if(params.containsKey("score")){
            sql += params.get("score");
        }
        List<Integer> resultList = em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(resultList.get(0)));
    }
}
