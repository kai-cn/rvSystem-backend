package com.workplat.approval.imall.dao;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.utils.SecurityUtils;
import com.workplat.approval.dao.BaseDao;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyQualification;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class AgencyDaoYs extends BaseDao<AgencyBase> {

    public List<AgencyBase> showSelectAgencySql(Map<String, Object> params) {

        String sql = " select DISTINCT a.id, " +
                " a.name as name, " +
                " a.register_addr as registerAddr, " +
                " a.linkman_name as linkManName, " +
                " a.linkman_phone as linkManPhone, " +
                " a.CREATE_DATE as createDate " +
                " from imall_agency_base_info a " +
                " left join imall_agency_qualify_info b on a.id = b.agency_id " +
                " left join imall_qualification_info c on b.quali_id = c.id " +
                " left join imall_agency_audit d on a.review_info_id = d.id " +
                " INNER JOIN imall_login l on l.RELATION_ID = a.ID and l.is_deleted='0' "+
                " left join imall_forbidden_record r on r.LOGIN_INFO_ID = l.ID"+
//                " left join imall_quality_audit e on b.QUALITY_AUDIT_ID = e.ID " +
                " where d.is_adopt='1' and a.is_deleted='0' and b.is_deleted='0' and current_timestamp <= TO_TIMESTAMP(b.VALIDITY_ENDTIME, 'YYYY-MM-DD HH24:MI:SS') and a.agency_state = '0' and (r.id is null or current_timestamp > r.RELEASE_DATE)";
        sql+=" and a.dept_in_charge = '"+ SecurityUtils.getLoginUser().getUser().getAgencyId() + "'";
        if(params.containsKey("levelCode")){
            sql+=" and instr(b.child_qualification,'"+params.get("levelCode").toString()+"')>0";
        }
        /*if(params.containsKey("starRating")){
            sql+=" and b.star_rating >= "+params.get("starRating");//没有查询starRating，无重复数据
        }*/
        Object obj = params.get("qualificationLevel");
        String qualificationLevel;
        if(obj != null && StringUtils.isNotBlank(qualificationLevel = obj.toString())){
            if("1".equals(qualificationLevel)){
                //甲级
                sql+=" and b.qualification_level ='1' ";
            } else if("2".equals(qualificationLevel)){
                //甲1级包括甲级，甲1级
                sql+=" and b.qualification_level in ('1','2') ";
            } else if("3".equals(qualificationLevel)){
                //甲2级包括甲级，甲1级，甲2级
                sql+=" and b.qualification_level in ('1','2','3') ";
            } else if("4".equals(qualificationLevel)){
                //乙级包括甲级，甲1级，甲2级，乙级
                sql+=" and b.qualification_level in ('1','2','3','4') ";
            }else if("5".equals(qualificationLevel)){
                //丙级包括甲级，甲1级，甲2级，乙级，丙级
                sql+=" and b.qualification_level in ('1','2','3','4','5') ";
            }else if("6".equals(qualificationLevel)){
                //丁级包括甲级，甲1级，甲2级，乙级，丙级，丁级
                sql+=" and b.qualification_level in ('1','2','3','4','5','6') ";
            }
        }

        if(params.containsKey("isLocalCompany")){
            sql+=" and a.is_local_company = "+params.get("isLocalCompany");
        }
        if(params.containsKey("isRecordedCompany")){
            sql+=" and a.is_recorded_company = "+params.get("isRecordedCompany");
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
        sql+= " order by a.CREATE_DATE DESC";
        List list = em.createNativeQuery(sql).getResultList();
        List<AgencyBase> agencyBases = new ArrayList<>();
        for(Object o : list){
            AgencyBase agencyBase = new AgencyBase();
            Object[] objs = (Object[]) o;
            agencyBase.setId(objs[0] == null ? "" : objs[0].toString());
            agencyBase.setLinkManPhone(objs[4] == null ? "" : objs[4].toString());

            Object o1 = params.get("levelCode");
            String levelCode;
            if(o1 != null && StringUtils.isNotBlank(levelCode = o1.toString()))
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
}
