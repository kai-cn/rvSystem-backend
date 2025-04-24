package com.workplat.message;

import com.workplat.approval.dao.BaseDao;
import org.springframework.stereotype.Repository;

/**
 * @author zhanghui
 * @Discription:
 * @date 2019/2/19.
 */
@Repository
public class ApprovalMessageInboxDao extends BaseDao<ApprovalMessageInbox> {

    public void setReadAllSiteMessage(String userId){

        String sql = "update sys_message_inbox x set x.is_read = 1 where x.receiver_id = :userId and x.type='site' and x.is_delete = 0";

        em.createNativeQuery(sql).setParameter("userId",userId).executeUpdate();

    }

    public void updateRemindSign(String id){
        String sql = "update sys_message_inbox x set x.is_remind = 1 where x.id = :id";

        em.createNativeQuery(sql).setParameter("id",id).executeUpdate();
    }
}
