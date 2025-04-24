package com.workplat.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.common.Page;
import com.workplat.imall.entity.AgencyItem;
import com.workplat.imall.vo.AgencyItemListVO;
import org.springframework.stereotype.Repository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Repository
public class IntermediaryDao extends BaseDao<AgencyItem> {

    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd ");

    public List<AgencyItemListVO> queryForPageSql(Page page,Map<String, Object> params){
        String sql =
                " select DISTINCT a.id, " +
                " a.SERVICE_NAME as serviceName, " +
                " a.ITEM_NAME as itemName, " +
                " a.DEPT_NAME as deptName, " +
                " a.CREATE_DATE as createDate, " +
                " rownum as rn " +
                " from imall_agency_item a " +
                " left join imall_qualification_info b on a.id = b.agencyItem_id " +
                " where 1=1 ";

        if(params.containsKey("levelCode")){
            sql+=" and b.level_code like '"+params.get("levelCode").toString()+"%'";
        }
        if(params.containsKey("serviceName")){
            sql+=" and a.SERVICE_NAME like '%" +params.get("serviceName").toString()+"%'";
        }
        if (page !=null){
            sql  = "select a1.* from ("+sql+" and rownum <= '"+(page.getCurPage()*page.getPer())+"' order by a.CREATE_DATE desc )a1 where rn > '"+(page.getCurPage()-1)*page.getPer()+"'";
        }
        List list =new ArrayList();
        try{
            list = em.createNativeQuery(sql).getResultList();
        }catch (Exception e){
            log.error(e.getMessage());
        }

        List<AgencyItemListVO> agencyItemListVOS = new ArrayList<>();
        for(Object o : list){
            AgencyItemListVO agencyItemListVO = new AgencyItemListVO();
            Object[] objs = (Object[]) o;
            agencyItemListVO.setId(objs[0] == null ? "" : objs[0].toString());
            agencyItemListVO.setServiceName(objs[1] == null ? "" : objs[1].toString());
            agencyItemListVO.setItemName(objs[2] == null ? "" : objs[2].toString());
            agencyItemListVO.setDeptName(objs[3] == null ? "" : objs[3].toString());
            agencyItemListVO.setReleaseTime(timeFormat(objs[4]));
            agencyItemListVOS.add(agencyItemListVO);
        }
        return agencyItemListVOS;

    }

    String timeFormat(Object object){
        Date date = (Date) object;
        String dateStr = sdf.format(date);
        return  dateStr;
    }

    public int queryForCountSql( Map<String,Object> params){
        String sql=" select  count(DISTINCT a.id) as count " +
                " from imall_agency_item a " +
                " left join imall_qualification_info b on a.id = b.agencyItem_id " +
                " where 1=1 ";

        if(params.containsKey("levelCode")){
            sql+=" and b.level_code like '"+params.get("levelCode").toString()+"%'";
        }
        if(params.containsKey("serviceName")){
            sql+=" and a.SERVICE_NAME like '%" +params.get("serviceName").toString()+"%'";
        }
        List<Integer> list=em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(list.get(0)));

    }
}
