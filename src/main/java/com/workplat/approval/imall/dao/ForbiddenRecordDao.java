package com.workplat.approval.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.approval.imall.entity.ImallForbiddenRecord;
import com.workplat.approval.imall.vo.ImallForbiddenRecordVO;
import com.workplat.common.Page;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ForbiddenRecordDao extends BaseDao<ImallForbiddenRecord> {

    /**
     * 通过用户id查找封号记录
     * @param accountId
     * @return
     */
    public ImallForbiddenRecord findByAccountId(String accountId) {
        ImallForbiddenRecord imallForbiddenRecord = null;
        Map<String,Object> params = new HashMap<>();
        params.put("loginInfo.id",accountId);
        params.put("is_deleted",false);
        //根据解封时间倒序
        params.put("sort(release_date)","desc");
        List<ImallForbiddenRecord> imallForbiddenRecords = queryForList(params);
        if(!CollectionUtils.isEmpty(imallForbiddenRecords)){
            imallForbiddenRecord = imallForbiddenRecords.get(0);
        }
        return imallForbiddenRecord;
    }

    /**
     * 根据用户id删除封号记录
     * @param accountId
     */
    public void deleteByAccountId(String accountId) {
        String sql = " update IMALL_FORBIDDEN_RECORD set is_deleted = 1 where login_info_id = ?1";
        em.createNativeQuery(sql).setParameter(1,accountId).executeUpdate();
    }

    public List<ImallForbiddenRecordVO> findAccountsByDishonestyLevel(Page page,String dishonestyLevel){
        String sql = "select case A.FORBIDDEN_DURATION when '1' then '三个月' when '2' then '六个月' ELSE '一年' END ," +
                " A.FORBIDDEN_REASON, c.NAME, A.create_date from " +
                " imall_forbidden_record A INNER JOIN imall_login B on A.LOGIN_INFO_ID = B.ID" +
                " INNER JOIN imall_agency_base_info C on B.RELATION_ID = C.ID " +
                " where A.IS_DELETED = 0 and A.FORBIDDEN_DURATION = '"+dishonestyLevel+"'";
        if ("1".equals(dishonestyLevel)) {
            sql = "select case A.FORBIDDEN_DURATION when '1' then '三个月' when '2' then '六个月' ELSE '一年' END ," +
                    " A.FORBIDDEN_REASON,c.NAME, A.create_date from " +
                    " imall_forbidden_record A INNER JOIN imall_login B on A.LOGIN_INFO_ID = B.ID" +
                    " INNER JOIN imall_agency_base_info C on B.RELATION_ID = C.ID " +
                    " where A.IS_DELETED = 0 and A.FORBIDDEN_DURATION in ('"+dishonestyLevel+"', '2')";
        }
        if (page !=null){
            sql  = "select  a2.* FROM (SELECT ROWNUM AS rn,a1.*  FROM ("+sql+")a1)a2 where rn<='"+(page.getCurPage()*page.getPer())+"' AND rn> '"+(page.getCurPage()-1)*page.getPer()+"'";
        }
        sql += " ORDER BY create_date DESC ";
        List resultList = em.createNativeQuery(sql).getResultList();
        List<ImallForbiddenRecordVO> forbiddenRecordVOs = new ArrayList<>();
        for (Object o : resultList) {
            ImallForbiddenRecordVO forbiddenRecordVO = new ImallForbiddenRecordVO();
            Object[] objs = (Object[]) o;
            forbiddenRecordVO.setForbiddenDuration(objs[1] == null ? "" : objs[1].toString());
            forbiddenRecordVO.setForbiddenReason(objs[2] == null ? "" : objs[2].toString());
            forbiddenRecordVO.setName(objs[3] == null ? "" : objs[3].toString());
            forbiddenRecordVOs.add(forbiddenRecordVO);
        }
        return forbiddenRecordVOs;
    }

    /**
     * 查询失信名单总数
     * @param dishonestyLevel
     * @return
     */
    public int countAccountsByDishonestyLevel(String dishonestyLevel) {

        String sql = "select count(1) from " +
                " imall_forbidden_record A INNER JOIN imall_login B on A.LOGIN_INFO_ID = B.ID" +
                " INNER JOIN imall_agency_base_info C on B.RELATION_ID = C.ID " +
                " where A.IS_DELETED = 0 and A.FORBIDDEN_DURATION = '"+dishonestyLevel+"'";
        int count = queryForCount(sql);
        return count;
    }
}
