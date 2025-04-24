package com.workplat.imall.service;

import com.workplat.common.Page;
import com.workplat.imall.entity.PolicyBasis;

import java.util.List;
import java.util.Map;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/1/19 16:28
 * Description:
 */
public interface PolicyBasisService {

    PolicyBasis loadPolicy(String id);

    void deletePolicy(PolicyBasis policyBasis);

    void savePolicy(PolicyBasis policyBasis);

    void updatePolicy(PolicyBasis policyBasis);

    List<PolicyBasis> queryForValidList();

    void queryForPage(Page page, Map<String, Object> param);

    int getMaxSort();

    void modifyPolicyState(PolicyBasis policyBasis);

    List<PolicyBasis> queryForValidList(Map<String, Object> param);
}
