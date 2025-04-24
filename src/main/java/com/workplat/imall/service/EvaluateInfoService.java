package com.workplat.imall.service;

import com.workplat.imall.entity.EvaluateInfo;
import com.workplat.imall.vo.EvaluateInfoVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(rollbackFor = Exception.class)
public interface EvaluateInfoService {

    /**
     * 保存评价信息
     * @param evaluateInfo
     */
    void save(EvaluateInfo evaluateInfo) throws Exception;

    /**
     * 根据报名id来查询评价信息
     * @param projectInviteId
     * @return
     */
    EvaluateInfo findByProjectInviteId(String projectInviteId);


    /**
     * 根据机构id查询所有评价信息
     * @param agencyId
     * @return
     */
    List<EvaluateInfo> queryAllEvaluateInfoByAgencyId(String agencyId);

    void createEvaluteInfo(EvaluateInfoVO evaluateInfoVO) throws Exception;

}
