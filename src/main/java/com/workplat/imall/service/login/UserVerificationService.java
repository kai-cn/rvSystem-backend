package com.workplat.imall.service.login;

import com.workplat.imall.entity.login.LoginInfo;

/**
 * 登录用户验证
 */
public interface UserVerificationService {

    LoginInfo validateLogon(String username, String password) throws Exception ;

}
