package com.workplat.message;


import com.workplat.approval.dao.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author zjf
 * @date 2020/7/24 12:47
 */
@Repository
public class SendMessageConfDao extends BaseDao<SendMessageConf> {
    public SendMessageConf findByItemName(String s) {
        String hql = "from SendMessageConf where remove='0' and start = '1' and businessName = ?";
        List<SendMessageConf> list =  em.createQuery(hql).setParameter(1,s).getResultList();

        if(list.size()>0){
            return list.get(0);
        }
        return null;
    }
}
