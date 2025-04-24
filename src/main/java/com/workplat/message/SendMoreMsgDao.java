package com.workplat.message;

import com.workplat.approval.dao.BaseDao;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author zhangjiafeng
 * @date 2020/9/11 16:44
 */
@Repository
public class SendMoreMsgDao extends BaseDao<SendMoreMsg> {
    public SendMoreMsg findByItemName(String s) {
        String hql = "from SendMoreMsg where remove='0' and start = '1' and businessName = ?";
        List<SendMoreMsg> list =  em.createQuery(hql).setParameter(1,s).getResultList();

        if(list.size()>0){
            return list.get(0);
        }
        return null;
    }

    public List<SendMoreMsg> findByBusinessName(String s) {
        String hql = "from SendMoreMsg where remove='0' and start = '1' and  businessName = ?";
        List<SendMoreMsg> list =  em.createQuery(hql).setParameter(1,s).getResultList();

        return list;
    }

    public List<SendMoreMsg> findBylicenseName(String licenseName) {
        String hql = "from SendMoreMsg where remove='0' and start = '1' and  licenseName = ?";
        List<SendMoreMsg> list =  em.createQuery(hql).setParameter(1,licenseName).getResultList();

        return list;
    }
}
