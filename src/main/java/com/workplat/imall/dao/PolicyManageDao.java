package com.workplat.imall.dao;

import com.workplat.approval.dao.BaseDao;
import com.workplat.imall.entity.PolicyBasis;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/1/19 16:27
 * Description:
 */
@Repository
public class PolicyManageDao extends BaseDao<PolicyBasis> {
    public int getMaxSort() {
        String countSql = "SELECT MAX(SORT) FROM IMALL_AGENCY_REVIEW_INFO";
        Integer i;
        try {
            BigDecimal bigCount = (BigDecimal) em.createNativeQuery(countSql).getResultList().get(0);
            i = bigCount.intValue();
        } catch (Exception e) {
            return 1;
        }
        return i == null ? 1 : i + 1;

    }
}
