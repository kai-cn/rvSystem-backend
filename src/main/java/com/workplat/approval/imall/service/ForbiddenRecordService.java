package com.workplat.approval.imall.service;

import com.workplat.approval.imall.entity.ImallForbiddenRecord;
import com.workplat.approval.imall.vo.ImallForbiddenRecordVO;
import com.workplat.common.Page;

import java.util.Map;

public interface ForbiddenRecordService {
    /***
     * 保存禁用记录
     * @param accountId
     * @param forbiddenDuration
     * @param forbiddenReason
     * @param userName
     */
    void save(String accountId, String forbiddenDuration, String forbiddenReason, String userName);

    /***
     * 根据用户账号判断是否存在禁用记录
     * @param username
     */
    void validateForbiddenRecordByUserName(String username) throws Exception;

    /**
     * 根据用户id查找记录
     * @param accountId
     * @return
     */
    ImallForbiddenRecord findByAccountId(String accountId);

    /**
     * 根据用户id删除封号记录（逻辑删除）
     * @param accountId
     */
    void deleteByAccountId(String accountId);

    /**
     * 根据失信等级查询失信名单
     * @param page
     * @param dishonestyLevel
     * @return
     */
    Page findAccountsByDishonestyLevel(Page page, String dishonestyLevel);

    Page<ImallForbiddenRecordVO> search(Page page, Map<String, Object> params);
}
