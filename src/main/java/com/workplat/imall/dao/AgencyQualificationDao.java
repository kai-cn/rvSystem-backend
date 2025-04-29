package com.workplat.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyQualification;
import com.workplat.imall.vo.AgencyQualificationVO;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class AgencyQualificationDao extends BaseDao<AgencyQualification>{
    public List<String> findAgencyIdByBureauCode(String bureauCode) {
        String sql = "select AGENCY_ID from IMALL_AGENCY_QUALIFY_INFO a where EXISTS(select 1 from IMALL_QUALIFICATION_INFO b where b.DEPT_ID = ?1 and b.IS_DELETE=0 and b.id =  a.QUALI_ID) and a.IS_DELETED=0";
        List resultList = em.createNativeQuery(sql).setParameter(1, bureauCode).getResultList();
        return resultList;
    }


    public List<AgencyQualificationVO> queryForStarRating(Page page, Map<String, Object> params) {
        String sql = "select A.STAR_RATING,B.name,B.SHXYDM,C.quality_name,A.id from IMALL_AGENCY_QUALIFY_INFO A\n" +
                "LEFT JOIN IMALL_AGENCY_BASE_INFO B on A.AGENCY_ID = B.id\n" +
                "LEFT JOIN IMALL_QUALIFICATION_INFO C on A.QUALI_ID = C.id\n" +
//                "LEFT JOIN IMALL_QUALITY_AUDIT D on A.QUALITY_AUDIT_ID = D.id\n" +
                " where A.IS_DELETED = '0' and B.IS_DELETED = '0' /*and D.is_adopt = '1'*/";
        if(params.containsKey("shxydm")){
            sql+=" and B.shxydm like '"+params.get("shxydm").toString()+"%'";
        }
        if(params.containsKey("name")){
            sql+=" and B.name like '%"+params.get("name").toString()+"%'";
        }
        if(params.containsKey("starRating")){
            sql+=" and A.star_rating like '"+params.get("starRating").toString()+"%'";
        }
        sql+= "ORDER BY B.name ";
        if (page !=null){
            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sql+")a1)a2 where rn<='"+(page.getCurPage()*page.getPer())+"' AND rn> '"+(page.getCurPage()-1)*page.getPer()+"'";
        }
        List list = em.createNativeQuery(sql).getResultList();
        List<AgencyQualificationVO> qualificationVOS = new ArrayList<>();
        for(Object o : list){
            AgencyQualificationVO agencyQualificationVO = new AgencyQualificationVO();
            Object[] objs = (Object[]) o;
            agencyQualificationVO.setStarRating(objs[1] == null ? "" : objs[1].toString());
            agencyQualificationVO.setAgencyName(objs[2] == null ? "" : objs[2].toString());
            agencyQualificationVO.setShxydm(objs[3] == null ? "" : objs[3].toString());
            agencyQualificationVO.setQualityName(objs[4] == null ? "" : objs[4].toString());
            agencyQualificationVO.setId(objs[5] == null ? "" : objs[5].toString());
            qualificationVOS.add(agencyQualificationVO);
        }
        return qualificationVOS;
    }

    public int queryForStarRatingCount(Map<String, Object> params) {
        String sql = "select count(1) " +
                "from IMALL_AGENCY_QUALIFY_INFO A\n" +
                "LEFT JOIN IMALL_AGENCY_BASE_INFO B on A.AGENCY_ID = B.id\n" +
                "LEFT JOIN IMALL_QUALIFICATION_INFO C on A.QUALI_ID = C.id\n" +
//                "LEFT JOIN IMALL_QUALITY_AUDIT D on A.QUALITY_AUDIT_ID = D.id\n" +
                " where A.IS_DELETED = '0' and B.IS_DELETED = '0' /*and D.is_adopt = '1'*/";
        if(params.containsKey("shxydm")){
            sql+=" and B.shxydm like '"+params.get("shxydm").toString()+"%'";
        }
        if(params.containsKey("name")){
            sql+=" and B.name like '%"+params.get("name").toString()+"%'";
        }
        if(params.containsKey("starRating")){
            sql+=" and A.star_rating like '"+params.get("starRating").toString()+"%'";
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    public List<String> findAllAgencyId() {
        String sql = "select AGENCY_ID from IMALL_AGENCY_QUALIFY_INFO a where EXISTS(select 1 from IMALL_QUALIFICATION_INFO b where b.IS_DELETE=0 and b.id =  a.QUALI_ID) and a.IS_DELETED=0";
        List resultList = em.createNativeQuery(sql).getResultList();
        return resultList;
    }
}
