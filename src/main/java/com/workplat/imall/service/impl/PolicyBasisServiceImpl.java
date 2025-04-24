package com.workplat.imall.service.impl;

import com.google.common.collect.Maps;
import com.workplat.common.Page;
import com.workplat.imall.dao.PolicyManageDao;
import com.workplat.imall.entity.PolicyBasis;
import com.workplat.imall.service.PolicyBasisService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/1/19 16:28
 * Description:
 */
@Service
@Transactional
public class PolicyBasisServiceImpl implements PolicyBasisService {

    @Resource
    PolicyManageDao policyManageDao;

    @Override
    public PolicyBasis loadPolicy(String id) {
        return policyManageDao.findLoad(id);
    }

    @Override
    public void deletePolicy(PolicyBasis policyBasis) {
        policyManageDao.remove(policyBasis);
    }

    @Override
    public void savePolicy(PolicyBasis policyBasis) {
        policyManageDao.save(policyBasis);
    }

    @Override
    public void updatePolicy(PolicyBasis policyBasis) {
        policyManageDao.update(policyBasis);
    }

    @Override
    public List<PolicyBasis> queryForValidList() {
        Map<String, Object> param = Maps.newHashMap();
        param.put("deleted", false);
        param.put("sort(sort)", "asc");
        return policyManageDao.queryForList(param);
    }

    @Override
    public void queryForPage(Page page, Map<String, Object> param) {
        List<PolicyBasis> list = policyManageDao.queryForPage(page, param);
        page.page(policyManageDao.queryForCount(param));
        page.setResultList(list);
    }

    @Override
    public int getMaxSort() {
        return policyManageDao.getMaxSort();
    }

    @Override
    public void modifyPolicyState(PolicyBasis policyBasis) {
        policyBasis.setDeleted(!policyBasis.getDeleted());
        policyManageDao.update(policyBasis);
    }

    @Override
    public List<PolicyBasis> queryForValidList(Map<String, Object> param) {
        param.put("deleted", false);
        param.put("sort(sort)", "asc");
        return policyManageDao.queryForList(param);
    }
}
