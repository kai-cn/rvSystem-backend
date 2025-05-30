package com.workplat.imall.dao;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.SecurityUtils;
import com.workplat.approval.dao.BaseDao;
import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyQualification;
import com.workplat.imall.imallenum.BidEnum;
import com.workplat.imall.vo.AgencyBaseListVO;
import com.workplat.imall.vo.AgencyBaseVO;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Repository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class AgencyDao extends BaseDao<AgencyBase> {

    protected SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public List<AgencyBaseListVO> queryForPageSql(Page page, Map<String, Object> params){
        String sql = " select DISTINCT a.id, " +
                " a.name as name, " +
                " a.unit_type as unitType,  " +
                " a.register_dept_area as registerDeptArea,  " +
                " a.CREATE_DATE as createDate," +
                " a.shxydm as shxydm" +
//                " a.star_rating as starRating " +
                " from imall_agency_base_info a " +
                " left join imall_agency_qualify_info b on a.id = b.agency_id " +
//                " left join imall_quality_audit iqa on iqa.id = b.quality_audit_id " +
                " left join imall_qualification_info c on b.quali_id = c.id " +
                " left join imall_agency_audit d on a.review_info_id = d.id " +
                " INNER JOIN imall_login l on l.RELATION_ID = a.ID and l.is_deleted='0'"+
                " left join imall_forbidden_record r on r.LOGIN_INFO_ID = l.ID"+
                " where d.is_adopt='1' " +
                " and a.is_deleted='0'" +
                " and b.is_deleted='0' and current_timestamp <= TO_TIMESTAMP(b.VALIDITY_ENDTIME, 'YYYY-MM-DD HH24:MI:SS')" +
                " and a.agency_state = '0' and (r.id is null or current_timestamp > r.RELEASE_DATE)";
//                " and iqa.is_adopt= '1' ";
        /*if(params.containsKey("levelCode")){
            sql+=" and c.level_code like '"+params.get("levelCode").toString()+"%'";
        }*/
        sql+=" and a.dept_in_charge = '"+ SecurityUtils.getLoginUser().getUser().getAgencyId() + "'";
        if(params.containsKey("levelCode")){
            sql+=" and instr(b.child_qualification,'"+params.get("levelCode").toString()+"')>0";
        }
        if(params.containsKey("name")){
            sql+=" and a.name like '%"+params.get("name").toString()+"%'";
        }
        if(params.containsKey("isLocalCompany")){
            sql+=" and a.is_local_company = "+params.get("isLocalCompany");
        }
//        if(params.containsKey("starRating")){ // 对资质等级过滤
//            sql+=" and to_number(b.star_rating)  >= "+params.get("starRating").toString()+ " ";
//        }
        sql+= " order by a.CREATE_DATE DESC";
        if (page !=null){
            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sql+")a1)a2 where rn<='"+(page.getCurPage()*page.getPer())+"' AND rn> '"+(page.getCurPage()-1)*page.getPer()+"'";
        }
        List list = em.createNativeQuery(sql).getResultList();
        List<AgencyBaseListVO> agencyBaseListVOS = new ArrayList<>();
        for(Object o : list){
            AgencyBaseListVO agencyBaseListVO = new AgencyBaseListVO();
            Object[] objs = (Object[]) o;
            agencyBaseListVO.setId(objs[1] == null ? "" : objs[1].toString());
            agencyBaseListVO.setName(objs[2] == null ? "" : objs[2].toString());
            agencyBaseListVO.setUnitType(CacheDict.dictMap.get(DictionaryConstants.IMALL_ORGANIZATION_CODE).get(objs[3].toString()));
            agencyBaseListVO.setRegisterAddr(objs[4] == null ? "" : objs[4].toString());
            agencyBaseListVO.setShxydm(objs[6] == null ? "" : objs[6].toString());
//            agencyBaseListVO.setStarRating(objs[7] == null ? "" : objs[7].toString());
            agencyBaseListVOS.add(agencyBaseListVO);
        }
        return agencyBaseListVOS;
    }

    public int queryForCountSql( Map<String,Object> params){
        String sql=" select  count(DISTINCT a.id) as count " +
                " from imall_agency_base_info a " +
                " left join imall_agency_qualify_info b on a.id = b.agency_id " +
                " left join imall_qualification_info c on b.quali_id = c.id " +
                " left join imall_agency_audit d on a.review_info_id = d.id " +
                " INNER JOIN imall_login l on l.RELATION_ID = a.ID and l.is_deleted='0'"+
                " left join imall_forbidden_record r on r.LOGIN_INFO_ID = l.ID"+
                " where d.is_adopt='1' and a.is_deleted='0' and b.is_deleted='0' and current_timestamp <= TO_TIMESTAMP(b.VALIDITY_ENDTIME, 'YYYY-MM-DD HH24:MI:SS') and a.agency_state = '0' and (r.id is null or current_timestamp > r.RELEASE_DATE)";
        /*if(params.containsKey("levelCode")){
            sql+=" and c.level_code like '"+params.get("levelCode").toString()+"%'";
        }*/
        sql+=" and a.dept_in_charge = '"+ SecurityUtils.getLoginUser().getUser().getAgencyId() + "'";
        if(params.containsKey("levelCode")){
            sql+=" and instr(b.child_qualification,'"+params.get("levelCode").toString()+"')>0";
        }
        if(params.containsKey("name")){
            sql+=" and a.name like '%"+params.get("name").toString()+"%'";
        }
        if(params.containsKey("isLocalCompany")){
            sql+=" and a.is_local_company = "+params.get("isLocalCompany");
        }
//        if(params.containsKey("starRating")){
//            sql+=" and to_number(b.star_rating)  >= "+params.get("starRating").toString()+ " ";
//        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));

    }

    public int queryNum(Map<String,Object> params){
        String sql=" select  count(*) as count " +
                " from imall_agency_base_info a " +
                " left join imall_agency_qualify_info b on a.id = b.agency_id " +
//                " left join imall_quality_audit c on b.quality_audit_id = c.id " +
                " where 1=1 and b.is_deleted='0' ";
        if(params.containsKey("id")){
            sql+=" and a.id = '"+params.get("id").toString()+"'";
        }
//        sql+=" AND c.is_adopt!='1'";
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    public int queryOperationAuth(Map<String,Object> params){
        String sql=" select  count(*) as count " +
                " from imall_agency_base_info a " +
                " left join imall_agency_qualify_info b on a.id = b.agency_id " +
                " left join imall_qualification_info c on b.quali_id = c.id " +
                " where 1=1 and b.is_deleted='0' ";
        if(params.containsKey("id")){
            sql+=" and a.id = '"+params.get("id").toString()+"'";
        }
        if(params.containsKey("deptId")){
            sql+=" and c.dept_id = '"+params.get("deptId").toString()+"'";
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }


    public List<AgencyBaseListVO> showSelectAgencySql(Page page, Map<String,Object> params){
        String sql = " select DISTINCT a.id, " +
                " a.name as name, " +
                " a.register_addr as registerAddr, " +
                " a.linkman_name as linkManName, " +
                " a.linkman_phone as linkManPhone, " +
                " a.CREATE_DATE as createDate" +
//                " a.star_rating as starRating " +
                " from imall_agency_base_info a " +
                " left join imall_agency_qualify_info b on a.id = b.agency_id " +
                " left join imall_qualification_info c on b.quali_id = c.id " +
                " left join imall_agency_audit d on a.review_info_id = d.id " +
                " INNER JOIN imall_login l on l.RELATION_ID = a.ID and l.is_deleted='0'"+
                " left join imall_forbidden_record r on r.LOGIN_INFO_ID = l.ID"+
//                " left join imall_quality_audit e on b.QUALITY_AUDIT_ID = e.ID " +
                " where d.is_adopt='1' and a.is_deleted='0' and b.is_deleted='0' and current_timestamp <= TO_TIMESTAMP(b.VALIDITY_ENDTIME, 'YYYY-MM-DD HH24:MI:SS') and a.agency_state = '0' and (r.id is null or current_timestamp > r.RELEASE_DATE)";
        sql+=" and a.dept_in_charge = '"+ SecurityUtils.getLoginUser().getUser().getAgencyId() + "'";
        if(params.containsKey("levelCode")){
            sql+=" and instr(b.child_qualification,'"+params.get("levelCode").toString()+"')>0";
        }
        if(params.containsKey("isLocalCompany")){
            sql+=" and a.is_local_company = "+params.get("isLocalCompany");
        }
//        if(params.containsKey("starRating")){
//            sql+=" and b.star_rating >= "+params.get("starRating");
//        }
        if(params.containsKey("qualificationLevel")) {
            Object obj = params.get("qualificationLevel");
            String qualificationLevel;
            if(obj != null && (StringUtils.isNotBlank(qualificationLevel = obj.toString()))) {
                if("1".equals(qualificationLevel)){
                    //甲级
                    sql+=" and b.qualification_level ='1' ";
                } else if("2".equals(qualificationLevel)){
                    //乙级包括甲级，乙级
                    sql+=" and b.qualification_level in ('1','2') ";
                } else if("3".equals(qualificationLevel)){
                    //丙级包括甲乙丙
                    sql+=" and b.qualification_level in ('1','2','3') ";
                } else if("4".equals(qualificationLevel)){
                    //丁级包括甲乙丙丁
                    sql+=" and b.qualification_level in ('1','2','3','4') ";
                } else if("6".equals(qualificationLevel)){
                    //全部资质等级
                    sql+=" and b.qualification_level in ('1','2','3','4','5')";
                }else {
                    //其他
                    sql+=" and b.qualification_level = '5'";
                }
            }
        }
        if(params.containsKey("ids")){
            List<String> ids = (ArrayList)params.get("ids");
            String param = " and a.id not in (";
            for(int i = 0;i<=ids.size()-1;i++){
                param = param+"'"+ids.get(i)+"'";
                if(i == ids.size()-1){
                    break;
                }
                param = param + ",";
            }
            sql = sql+param+")\n";
        }
//        if(params.containsKey("preferential")){
//            boolean preferential = (boolean)params.get("preferential");
//            if(preferential){
//                sql+="and b.star_rating > 3 ";
//            }
//        }
        sql+= " order by a.CREATE_DATE DESC";
//        if (page != null){
//            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sql+")a1)a2 where rn<='"+(page.getCurPage()*page.getPer())+"' AND rn> '"+(page.getCurPage()-1)*page.getPer()+"'";
//        }
        List list = em.createNativeQuery(sql).getResultList();
        List<AgencyBaseListVO> agencyBaseListVOS = new ArrayList<>();
        for(Object o : list){
            AgencyBaseListVO agencyBaseListVO = new AgencyBaseListVO();
            Object[] objs = (Object[]) o;
            agencyBaseListVO.setId(objs[0] == null ? "" : objs[0].toString());
            agencyBaseListVO.setName(objs[1] == null ? "" : objs[1].toString());
            agencyBaseListVO.setRegisterAddr(objs[2] == null ? "" : objs[2].toString());
            agencyBaseListVO.setLinkManName(objs[3] == null ? "" : objs[3].toString());
            agencyBaseListVO.setLinkManPhone(objs[4] == null ? "" : objs[4].toString());
//            agencyBaseListVO.setStarRating(objs[6] == null ? "" : objs[6].toString());
            Object levelCodeObj = params.get("levelCode");
            String levelCode;
            if(levelCodeObj != null && StringUtils.isNotBlank(levelCode = levelCodeObj.toString()))
            {
                /*
                 * 进一步匹配levelCode
                 */
                AgencyBase load = this.findLoad(agencyBaseListVO.getId());
                List<AgencyQualification> qualificationList = load.getQualificationList();
                if(!qualificationList.isEmpty())
                {
                    loop:
                    for (AgencyQualification aq : qualificationList) {
                        if(StringUtils.isNotBlank(aq.getChildQualification())) {
                            JSONArray objects = JSON.parseArray("[" + aq.getChildQualification() + "]");
                            for (int i = 0; i < objects.size(); i++) {
                                JSONObject object = objects.getJSONObject(i);
                                if (null != object && !object.isEmpty()) {
                                    String string = object.getString("id");
                                    if (StringUtils.isNotBlank(string)) {
                                        if (levelCode.startsWith(string) || string.startsWith(levelCode)) {
                                            agencyBaseListVOS.add(agencyBaseListVO);
                                            break loop;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else {
                agencyBaseListVOS.add(agencyBaseListVO);
            }
        }
        if(null != page)
        {
            int size = agencyBaseListVOS.size();
            int i = page.getCurPage() * page.getPer();
            int j = (page.getCurPage() - 1) * page.getPer();
            if(i > size)
            {
                i = size;
            }
            if(j < 0)
            {
                j = 0;
            }
            agencyBaseListVOS = agencyBaseListVOS.subList(j, i);
        }
        return agencyBaseListVOS;
    }

    public Integer countSelectAgency(Map<String, Object> params){
//        String sql=" select  count(DISTINCT a.id) as count " +
        String sql=" select DISTINCT a.id " +
                " from imall_agency_base_info a " +
                " left join imall_agency_qualify_info b on a.id = b.agency_id " +
                " left join imall_qualification_info c on b.quali_id = c.id " +
                " left join imall_agency_audit d on a.review_info_id = d.id " +
                " INNER JOIN imall_login l on l.RELATION_ID = a.ID and l.is_deleted='0'"+
                " left join imall_forbidden_record r on r.LOGIN_INFO_ID = l.ID"+
                " where d.is_adopt='1' and a.is_deleted='0' and b.is_deleted='0' and current_timestamp <= TO_TIMESTAMP(b.VALIDITY_ENDTIME, 'YYYY-MM-DD HH24:MI:SS') and a.agency_state = '0' and (r.id is null or current_timestamp > r.RELEASE_DATE)";
        sql+=" and a.dept_in_charge = '"+ SecurityUtils.getLoginUser().getUser().getAgencyId() + "'";
        if(params.containsKey("levelCode")){
            sql+=" and instr(b.child_qualification,'"+params.get("levelCode").toString()+"')>0";
        }
        if(params.containsKey("isLocalCompany")){
            sql+=" and a.is_local_company = "+params.get("isLocalCompany");
        }
//        if(params.containsKey("starRating")){
//            sql+=" and b.star_rating >= "+params.get("starRating");
//        }
        if(params.containsKey("qualificationLevel")){
            Object obj = params.get("qualificationLevel");
            String qualificationLevel;
            if(obj != null && (StringUtils.isNotBlank(qualificationLevel = obj.toString()))) {
                if("1".equals(qualificationLevel)){
                    //甲级
                    sql+=" and b.qualification_level ='1' ";
                } else if("2".equals(qualificationLevel)){
                    //乙级包括甲级，乙级
                    sql+=" and b.qualification_level in ('1','2') ";
                } else if("3".equals(qualificationLevel)){
                    //丙级包括甲乙丙
                    sql+=" and b.qualification_level in ('1','2','3') ";
                } else if("4".equals(qualificationLevel)){
                    //丁级包括甲乙丙丁
                    sql+=" and b.qualification_level in ('1','2','3','4') ";
                } else if("6".equals(qualificationLevel)){
                    //全部资质等级
                    sql+=" and b.qualification_level in ('1','2','3','4','5')";
                }else {
                    //其他
                    sql+=" and b.qualification_level = '5'";
                }
            }
        }

        if(params.containsKey("ids")){
            List<String> ids = (ArrayList)params.get("ids");
            String param = " and a.id not in (";
            for(int i = 0;i<=ids.size()-1;i++){
                param = param+"'"+ids.get(i)+"'";
                if(i == ids.size()-1){
                    break;
                }
                param = param + ",";
            }
            sql = sql+param+")\n";
        }
//        if(params.containsKey("preferential")){
//            boolean preferential = (boolean)params.get("preferential");
//            if(preferential){
//                sql+="and b.star_rating > 3 ";
//            }
//        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        int i = 0;
        for(Object o : list){
            String id = o == null ? "" : o.toString();
            Object levelCoodeObj = params.get("levelCode");
            String levelCode;
            if(levelCoodeObj != null && StringUtils.isNotBlank(levelCode = levelCoodeObj.toString()))
            {

                /*
                 * 进一步匹配levelCode
                 */
                AgencyBase load = this.findLoad(id);
                List<AgencyQualification> qualificationList = load.getQualificationList();
                if(!qualificationList.isEmpty())
                {
                    loop:
                    for (AgencyQualification aq : qualificationList) {
                        if(StringUtils.isNotBlank(aq.getChildQualification())) {
                            JSONArray objects = JSON.parseArray("[" + aq.getChildQualification() + "]");
                            for (int j = 0; j < objects.size(); j++) {
                                JSONObject object = objects.getJSONObject(j);
                                if (null != object && !object.isEmpty()) {
                                    String string = object.getString("id");
                                    if (StringUtils.isNotBlank(string)) {
                                        if (levelCode.startsWith(string) || string.startsWith(levelCode)) {
                                            i++;
                                            break loop;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }else {
                i++;
            }
        }
        return i;
    }

    public List<AgencyBase> showSelectAgencySql(Map<String,Object> params){

        String sql = " select DISTINCT a.id, " +
                " a.name as name, " +
                " a.register_addr as registerAddr, " +
                " a.linkman_name as linkManName, " +
                " a.linkman_phone as linkManPhone, " +
                " a.CREATE_DATE as createDate " +
                " from imall_agency_base_info a " +
                " left join imall_agency_qualify_info b on a.id = b.agency_id " +
//                " left join imall_quality_audit iqa on b.quality_audit_id = iqa.id  " +
                " left join imall_qualification_info c on b.quali_id = c.id " +
                " left join imall_agency_audit d on a.review_info_id = d.id " +
                " where d.is_adopt='1' " +
                " and a.is_deleted='0' " +
                " and b.is_deleted='0'  and current_timestamp <= TO_TIMESTAMP(b.VALIDITY_ENDTIME, 'YYYY-MM-DD HH24:MI:SS')" +
                " and a.agency_state = '0' ";
//                " and iqa.is_adopt='1' ";
        if(params.containsKey("levelCode")){
            sql+=" and instr(b.child_qualification,'"+params.get("levelCode").toString()+"')>0";
        }
        Object obj = params.get("qualificationLevel");
        String qualificationLevel;
        if(obj != null && (StringUtils.isNotBlank(qualificationLevel = obj.toString()))) {
            if("1".equals(qualificationLevel)){
                //甲级
                sql+=" and b.qualification_level ='1' ";
            } else if("2".equals(qualificationLevel)){
                //乙级包括甲级，乙级
                sql+=" and b.qualification_level in ('1','2') ";
            } else if("3".equals(qualificationLevel)){
                //丙级包括甲乙丙
                sql+=" and b.qualification_level in ('1','2','3') ";
            } else if("4".equals(qualificationLevel)){
                //丁级包括甲乙丙丁
                sql+=" and b.qualification_level in ('1','2','3','4') ";
            } else if("6".equals(qualificationLevel)){
                //全部资质等级
                sql+=" and b.qualification_level in ('1','2','3','4','5')";
            }else {
                //其他
                sql+=" and b.qualification_level = '5'";
            }
        }
        if(params.containsKey("isLocalCompany")){
            sql+=" and a.is_local_company = "+params.get("isLocalCompany");
        }
//        if(params.containsKey("preferential")){
//            boolean preferential = (boolean)params.get("preferential");
//            if(preferential){
//                sql+="and b.star_rating > 3 ";
//            }
//        }
        if(params.containsKey("ids")){
            List<String> ids = (ArrayList)params.get("ids");
            String param = " and a.id not in (";
            for(int i = 0;i<=ids.size()-1;i++){
                param = param+"'"+ids.get(i)+"'";
                if(i == ids.size()-1){
                    break;
                }
                param = param + ",";
            }
            sql = sql+param+")\n";
        }
//        if(params.containsKey("preferential")){
//            boolean preferential = (boolean)params.get("preferential");
//            if(preferential){
//                sql+="and b.star_rating > 3 ";
//            }
//        }
        sql+= " order by a.CREATE_DATE DESC";
        List list = em.createNativeQuery(sql).getResultList();
        List<AgencyBase> agencyBases = new ArrayList<>();
        for(Object o : list){
            AgencyBase agencyBase = new AgencyBase();
            Object[] objs = (Object[]) o;
            agencyBase.setId(objs[0] == null ? "" : objs[0].toString());
            agencyBase.setLinkManPhone(objs[4] == null ? "" : objs[4].toString());

            String levelCode = params.get("levelCode").toString();
            if(StringUtils.isNotBlank(levelCode))
            {
                /*
                 * 进一步匹配levelCode
                 */
                AgencyBase load = this.findLoad(agencyBase.getId());
                List<AgencyQualification> qualificationList = load.getQualificationList();
                if(!qualificationList.isEmpty())
                {
                    loop:
                    for (AgencyQualification aq : qualificationList) {
                        if(StringUtils.isNotBlank(aq.getChildQualification())) {
                            JSONArray objects = JSON.parseArray("[" + aq.getChildQualification() + "]");
                            for (int i = 0; i < objects.size(); i++) {
                                JSONObject object = objects.getJSONObject(i);
                                if (null != object && !object.isEmpty()) {
                                    String string = object.getString("id");
                                    if (StringUtils.isNotBlank(string)) {
                                        if (levelCode.startsWith(string) || string.startsWith(levelCode)) {
                                            agencyBases.add(agencyBase);
                                            break loop;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }else {
                agencyBases.add(agencyBase);
            }
        }
        return agencyBases;
    }

    /**
     * 报名机构的列表
     * @return
     */
    public List<AgencyBaseVO> signUpAgencys(Map<String, Object> params){
        String sql = " select DISTINCT a.id, " +
                " a.name as name, " +
                " a.unit_type as unitType,  " +
                " a.register_dept_area as registerDeptArea,  " +
                " a.CREATE_DATE as createDate," +
                " a.shxydm as shxydm," +
                " b.id as inviteId," +
                " a.bg_addr as bgAddr," +
                " a.faren as faren," +
                " b.win_bid as winBid," +
                " b.quoted_price as quotedPrice," +
                " b.apply_time as applyTime," +
                " b.enrollment_status as enrollmentStatus " +
                " from imall_agency_base_info a " +
                " left join imall_project_invite b on a.id = b.agency_id " +
                " left join imall_project_public c on b.project_public_id = c.id " +
                " left join imall_agency_audit d on a.review_info_id = d.id " +
                " where a.is_deleted='0' and b.enrollment_status = '1' and d.is_adopt='1' and a.agency_state = '0' AND b.is_deleted='0' ";

        if(params.containsKey("projectId")){
            sql+=" and c.id = '"+params.get("projectId").toString()+"'";
        }
        List list = em.createNativeQuery(sql).getResultList();
        List<AgencyBaseVO> agencyBaseVOS = new ArrayList<>();
        for(Object o : list){
            AgencyBaseVO agencyBaseVO = new AgencyBaseVO();
            Object[] objs = (Object[]) o;
            agencyBaseVO.setId(objs[0] == null ? "" : objs[0].toString());
            agencyBaseVO.setName(objs[1] == null ? "" : objs[1].toString());
            agencyBaseVO.setUnitType(CacheDict.dictMap.get(DictionaryConstants.IMALL_ORGANIZATION_CODE).get(objs[2].toString()));
            agencyBaseVO.setRegisterAddr(objs[3] == null ? "" : objs[3].toString());
            agencyBaseVO.setShxydm(objs[5] == null ? "" : objs[5].toString());
            agencyBaseVO.setProjectInviteId(objs[6] == null ? "" : objs[6].toString());
            agencyBaseVO.setBgAddr(objs[7] == null ? "" : objs[7].toString());
            agencyBaseVO.setFaren(objs[8] == null ? "" : objs[8].toString());
            String winbid = objs[9].toString();
            if(winbid.equals(BidEnum.WIN_BID.getState())){
                agencyBaseVO.setWinBid(BidEnum.WIN_BID.getName());
            }else {
                agencyBaseVO.setWinBid(BidEnum.LOST_BID.getName());
            }
            agencyBaseVO.setQuotedPrice(objs[10] == null ? "" : objs[10].toString());
            if(objs[11]!=null){
                agencyBaseVO.setApplyTime(dateTimeFormat.format(objs[11]));
            }
            agencyBaseVO.setEnrollmentStatus(objs[12] == null ? "" : objs[12].toString());
            agencyBaseVOS.add(agencyBaseVO);
        }
        return agencyBaseVOS;
    }


    /**
     * 一个项目下参加机构的数量
     * @param projectId
     * @return
     */
    public Integer joinAgencysNum(String projectId){
        String sql =" select count(a.id)  " +
                " from imall_agency_base_info a " +
                " left join imall_agency_audit c on a.review_info_id = c.id " +
                " left join imall_project_invite ipi on ipi.agency_id = a.id " +
                " where a.is_deleted='0' " +
                " and ipi.enrollment_status='1' " +
                " and c.is_adopt='1' " +
                " and a.agency_state = '0' " +
                " AND ipi.is_deleted='0' ";
        sql+=" and ipi.project_public_id = '"+projectId+"'";
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));
    }

    /**
     * 参加的中介机构列表
     * @param projectId
     */
    public List<AgencyBaseVO> joinAgencys (String projectId){
        String sql =" select " +
                " a.id as id," +
                " a.name as name," +
//                " a.star_rating as starRating," +
                " ipi.id as invitId  " +
                " from imall_agency_base_info a " +
                " left join imall_agency_audit c on a.review_info_id = c.id " +
                " left join imall_project_invite ipi on ipi.agency_id = a.id " +
                " where a.is_deleted='0' " +
                " and ipi.enrollment_status='1' " +
                " and c.is_adopt='1' " +
                " and a.agency_state = '0'" +
                " and ipi.is_deleted='0'  ";
        sql+=" and ipi.project_public_id = '"+projectId+"'";
        List list = em.createNativeQuery(sql).getResultList();
        List<AgencyBaseVO> agencyBaseVOS = new ArrayList<>();
        for(Object o : list){
            AgencyBaseVO agencyBaseVO = new AgencyBaseVO();
            Object[] objs = (Object[]) o;
            agencyBaseVO.setId(objs[0].toString());
            agencyBaseVO.setName(objs[1] == null ? "" : objs[1].toString());
//            agencyBaseVO.setStarRating(objs[2] == null ? "" : objs[2].toString());
            agencyBaseVO.setProjectInviteId(objs[2].toString());
            agencyBaseVOS.add(agencyBaseVO);
        }
        return agencyBaseVOS;
    }

}
