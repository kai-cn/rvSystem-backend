package com.workplat.imall.service.login.impl;

import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.service.login.LoginInfoService;
import com.workplat.imall.service.login.UserVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(rollbackFor = Exception.class)
public class userVerificationServiceImpl implements UserVerificationService {

    @Autowired
    private LoginInfoService loginInfoService;

    @Override
    public LoginInfo validateLogon(String username, String password) throws Exception {
        LoginInfo loginInfo = loginInfoService.findByUsername(username);
        if(StringUtils.isEmpty(loginInfo)||!password.equals(loginInfo.getPassword())){
            throw new Exception("用户名或密码不正确！");
        }
        return loginInfo;
    }
}
