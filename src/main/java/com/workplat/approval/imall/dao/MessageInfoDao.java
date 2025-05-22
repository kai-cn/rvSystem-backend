package com.workplat.approval.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.approval.imall.constant.ImallConstant;
import com.workplat.approval.imall.entity.ImallMessageInfo;
import com.workplat.approval.imall.vo.ImallMessageInfoVo;
import com.workplat.common.Page;
import net.sf.json.JSONArray;
import net.sf.json.JSONObject;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

@Repository
public class MessageInfoDao extends BaseDao<ImallMessageInfo> {

    protected SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public List<ImallMessageInfoVo> list(Map<String, Object> param, Page page) {
        StringBuilder sb = new StringBuilder();
        sb.append("select * from (select ROWNUM rowNo,id,receiver_id,receiverName,sender_id,sender_name,create_date,status,content from (");
        String sql = "select * from (select a.id,a.receiver_id,b.name as receiverName,a.sender_id,a.sender_name,a.create_date,a.status,a.content from imall_message_info a " +
                " inner join imall_agency_base_info b on a.receiver_id = b.id " +
                ") where 1=1 ";
        sb.append(sql);
        if (param.containsKey("senderId")) {
            sb.append(" and (sender_id = '" + param.get("senderId") + "' or receiver_id = '" + param.get("senderId") + "')");
        }
        //接收人名称
        if (param.containsKey("receiverName")) {
            sb.append(" and receiverName like '%" + param.get("receiverName") + "%'");
        }
        //发送人名称
        if (param.containsKey("sender")) {
            sb.append(" and sender_name like '%" + param.get("sender") + "%'");
        }
        //内容
        if (param.containsKey("content")) {
            sb.append(" and content like '%" + param.get("content") + "%'");
        }
        //排除收件箱
        sb.append(" and receiver_id not in ('09b06a07ffffffffb8908f050000004e')");
        //按发送的时间倒序排序
        sb.append(" order by create_date desc, receiver_id desc ");
        sb.append(")");
        //分页
        sb.append(" where ROWNUM <= " + page.getCurPage() * page.getPer());
        sb.append(")");
        sb.append(" where rowNo > " + (page.getCurPage() - 1) * page.getPer());
        List resultList = em.createNativeQuery(sb.toString()).getResultList();
        List<ImallMessageInfoVo> imallMessageInfoVos = new ArrayList<>();
        for (Object result : resultList) {
            ImallMessageInfoVo imallMessageInfoVo = new ImallMessageInfoVo();
            Object[] objs = (Object[]) result;
            imallMessageInfoVo.setId(objs[1] == null ? "" : objs[1].toString());
            imallMessageInfoVo.setReceiverId(Collections.singletonList(objs[2] == null ? "" : objs[2].toString()));
            imallMessageInfoVo.setReceiverName(objs[3] == null ? "" : objs[3].toString());
            imallMessageInfoVo.setSenderId(objs[4] == null ? "" : objs[4].toString());
            imallMessageInfoVo.setSender(objs[5] == null ? "" : objs[5].toString());
            imallMessageInfoVo.setCreateDate(dateTimeFormat.format(objs[6]));
            imallMessageInfoVo.setStatus(objs[7] == null ? "" : objs[7].toString());
            imallMessageInfoVo.setContent(objs[8] == null ? "" : objs[8].toString());
            imallMessageInfoVos.add(imallMessageInfoVo);
        }
        return imallMessageInfoVos;
    }

    public int listCount(Map<String, Object> param) {
        String sql = "select count(1) from (select a.id,a.receiver_id,b.name as receiverName,a.sender_id,a.sender_name,a.create_date,A .\"CONTENT\" AS neirong,a.state from imall_message_info a " +
                " inner join imall_agency_base_info b on a.receiver_id = b.id " +
                " ) where 1=1 ";
        if (param.containsKey("senderId")) {
            sql += " and (sender_id = '" + param.get("senderId") + "' or receiver_id = '" + param.get("senderId") + "')";
        }
        //接收人名称
        if (param.containsKey("receiverName")) {
            sql += " and receiverName like '%" + param.get("receiverName") + "%'";
        }
        //内容
        if (param.containsKey("content")) {
            sql += " and neirong like '%" + param.get("content") + "%'";
        }
        List<Integer> resultList = em.createNativeQuery(sql).getResultList();
        return Integer.parseInt(String.valueOf(resultList.get(0)));
    }

    /**
     * 查询所有委托方和机构方的名称和id
     *
     * @return
     */
    public JSONArray queryUser(String userType) {
        StringBuilder sb = new StringBuilder();
        if ("1".equals(userType)) {
            sb.append("select id ,name from imall_agency_base_info where is_deleted = 0 and agencyType = '0' ");
        } else if ("2".equals(userType)) {
            sb.append("select id,unit_name from imall_agency_register_info where is_deleted = 0");
        } else {
            sb.append("select id ,name from imall_agency_base_info where is_deleted = 0");
            /*sb.append(" union all ");
            sb.append("select id,unit_name from imall_agency_register_info where is_deleted = 0");*/
        }
//        String sql = "select id ,name from imall_agency_base_info where is_deleted = 0" +
//                " union all " +
//                " select id,unit_name from imall_agency_register_info where is_deleted = 0";
        List resultList = em.createNativeQuery(sb.toString()).getResultList();
        JSONArray jsonArray = new JSONArray();
        for (Object o : resultList) {
            Object[] objs = (Object[]) o;
            Map<String, String> map = new HashMap<>();
//            map.put(objs[0].toString(),objs[1].toString());
            map.put("name", objs[1].toString());
            map.put("value", objs[0].toString());
            JSONObject jsonObject = JSONObject.fromObject(map);
            jsonArray.add(jsonObject);
        }
        return jsonArray;
    }

    /**
     * 批量保存
     *
     * @param list
     */
    @Transactional(readOnly = false)
    public void saveAll(List<ImallMessageInfo> list) {
        for (int i = 0; i < list.size(); i++) {
            ImallMessageInfo imallMessageInfo = list.get(i);
            em.persist(imallMessageInfo);
            if (i % 200 == 0 || i == (list.size() - 1)) { // 每200条数据执行一次，或者最后不足200条时执行
                em.flush();
                em.clear();
            }
        }
    }

    public int updateStatusById(String id) {
        String sql = "update imall_message_info set status = '" + ImallConstant.MESSAGE_STATE_1 + "' where id = ?1";
        int result = em.createNativeQuery(sql).setParameter(1, id).executeUpdate();
        return result;
    }

    public int updateStatusByReceiverId(String receiverId) {
        String sql = "update imall_message_info set status = '" + ImallConstant.MESSAGE_STATE_1 + "' where receiver_id = ?1";
        int result = em.createNativeQuery(sql).setParameter(1, receiverId).executeUpdate();
        return result;
    }
}
