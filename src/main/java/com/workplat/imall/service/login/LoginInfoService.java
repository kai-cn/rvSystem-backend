package com.workplat.imall.service.login;

import com.workplat.common.Page;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.vo.accountmanage.AccountVO;
import com.workplat.imall.vo.login.AioLoginInfoVO;
import com.workplat.imall.vo.login.AioLoginResultVO;
import com.workplat.imall.vo.login.LoginInfoVO;

import java.util.Map;

public interface LoginInfoService {

    /**
     * 保存账号信息
     * @param loginInfoVO
     */
    void save(LoginInfoVO loginInfoVO);


    /**
     * 查询登录信息
     * @param username
     * @return
     */
    LoginInfo findByUsername(String username);

    /**
     * 获取用户名长度
     * @param username
     * @return int
     */
    int getUsernameLength(String username);

    /**
     * 校验用户名唯一性
     */
    void checkLoginInfo(LoginInfoVO loginInfoVO) throws Exception;


    void update(LoginInfo loginInfo);

    /**
     * 根据关系id查询
     */
    LoginInfo findByRelationId(String relationId);

    /**
     * 查询所有的账户信息
     * @param page
     * @param params
     * @return
     */
    Page<AccountVO> queryAllAccounts(Page page, Map<String, Object> params);

    /**
     * 禁用账号
     * @param accountId
     * @return
     */
    void accountForbidden(String accountId) throws Exception;

    /**
     * 启用账号
     * @param accountId
     * @return
     */
    void accountEnable(String accountId) throws Exception;

    /**
     * 删除账号
     * @param accountId
     * @throws Exception
     */
    void deleteAccount(String accountId) throws Exception;

    /**
     * 正在进行的项目无法被删除或者禁用
     * @param accountId
     * @return
     */
    Boolean verification(String accountId);

    /**
     * 查询所有的账户信息
     * @param page
     * @param params
     * @return
     */
    Page<AccountVO> queryAllAccountsYs(Page page, Map<String, Object> params);

    /***
     * 通过id查找
     * @param id
     * @return
     */
    LoginInfo findById(String id);

    /**
     * 查找状态为未删除的用户信息
     * @param username
     * @return
     */
    LoginInfo findNotDeletedByUsername(String username);

    /**
     * 重置信息
     */
    void reset(String accountId);

    /**
     * 一网通办单点登录
     * @param aioLoginInfoVO
     */
    AioLoginResultVO aioLogin(AioLoginInfoVO aioLoginInfoVO);

    /**
     * 完善账号信息
     * @param userId
     * @param username
     * @param password
     */
    void completeAccount(String userId,String username,String password);

    /**
     * 更新登录信息
     */
    void updateLoginInfo(LoginInfo loginInfo);


    void doForbidden(String accountId, String forbiddenDuration, String forbiddenReason, String userName) throws Exception;
}
