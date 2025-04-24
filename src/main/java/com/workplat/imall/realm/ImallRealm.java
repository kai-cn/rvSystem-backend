package com.workplat.imall.realm;

import com.workplat.approval.base.ApplicationContextFactory;
import com.workplat.imall.entity.login.LoginInfo;
import com.workplat.imall.service.login.LoginInfoService;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;

public class ImallRealm extends AuthorizingRealm {
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principalCollection) {
        return null;
    }

    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authenticationToken) throws AuthenticationException {
        String username = (String)authenticationToken.getPrincipal();
        //获取容器中的登录service
        LoginInfoService loginInfoService = (LoginInfoService)ApplicationContextFactory.getApplicationContext().getBean("loginInfoServiceImpl");
        LoginInfo loginInfo = loginInfoService.findByUsername(username);
        if(org.springframework.util.StringUtils.isEmpty(loginInfo)){
            throw new UnknownAccountException();
        }
        SimpleAuthenticationInfo authenticationInfo = new SimpleAuthenticationInfo(loginInfo,loginInfo.getPassword(),username);
        return authenticationInfo;
    }
}
