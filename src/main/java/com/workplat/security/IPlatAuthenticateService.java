package com.workplat.security;

import com.workplat.approval.base.SessionModel;

/**
 * @Desc 平台认证统一接口
 * @ClassName IPlatAuthenticateService
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/7/4 17:51
 * @Version 1.0
 */
public interface IPlatAuthenticateService {

    /**
     * 用户登录
     *
     * @param loginName 用户账号
     * @param password  用户密码
     * @return 用户身份标识
     * @throws RuntimeException
     */
    AccessToken login(String loginName, String password) throws RuntimeException;

    /**
     * 根据用户id登入
     *
     * @param userId
     * @return
     */
    AccessToken loginByUserId(String userId);

    /**
     * 获取用户身份信息
     *
     * @param accessToken 用户标识
     * @return
     * @throws RuntimeException
     */
    SessionModel getPrincipals(String accessToken) throws RuntimeException;

    /**
     * 根据ssoid获取用户信息
     *
     * @param ssoid
     * @return
     * @throws RuntimeException
     */
    SessionModel getPrincipalsBySsoId(String ssoid) throws RuntimeException;

    /**
     * 用户注销
     *
     * @param accessToken 用户标识
     * @throws RuntimeException
     */
    void logout(String accessToken) throws RuntimeException;

    /**
     * 密码修改
     *
     * @param password
     */
    void updatePassword(String ssoid, String password);

    /**
     * 根据考勤号获取用户信息
     *
     * @param attendanceId
     * @param bureauCode
     * @return
     * @throws Exception
     */
    SessionModel getUserInfoByAttendanceId(String attendanceId, String bureauCode) throws Exception;

    /**
     * 根据用户名获取用户信息
     *
     * @param loginName
     * @return
     * @throws Exception
     */
    SessionModel getUserInfoByLoginName(String loginName) throws Exception;

    /**
     * 根据手机号码获取用户信息
     *
     * @param mobileNumber
     * @return
     * @throws Exception
     */
    SessionModel getUserInfoByMobileNumber(String mobileNumber) throws Exception;

    /**
     * 根据用户的userId解锁用户
     * @param userId
     */
    void unlockUser(String userId);
}
