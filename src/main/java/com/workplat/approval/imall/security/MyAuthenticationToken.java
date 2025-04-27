package com.workplat.approval.imall.security;

import org.apache.shiro.authc.UsernamePasswordToken;
import org.springframework.util.StringUtils;

public class MyAuthenticationToken extends UsernamePasswordToken {

    private static final long serialVersionUID = 1L;
    /**
     * 登录方式(0：默认使用江苏政务网登录,1:内置帐号，2：银行)
     */
    private int loginType;

    public MyAuthenticationToken(String username, String password,int loginType) {
        super(username,password);
        if(StringUtils.isEmpty(loginType)){
            loginType = 0;
        }
        this.loginType = loginType;
    }

    public int getLoginType() {
        return loginType;
    }

    public void setLoginType(int loginType) {
        this.loginType = loginType;
    }
}
