package com.workplat.listener;

import com.workplat.approval.base.SessionModel;
import com.workplat.common.Constants;

import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import java.util.HashMap;
import java.util.Map;

/**
 * @author NIDAYANG
 * @ClassName SessionListener
 * @Description
 * @Date 2021/5/30 10:27
 * @Version 1.0.0
 **/

public class SessionListener implements HttpSessionListener {
    public static Map<String, String> LOGIN_USER_MAP = new HashMap<>();
    public static Map<String, String> LOGOUT_USER_MAP = new HashMap<>();

    @Override
    public void sessionCreated(HttpSessionEvent event) {
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        //正常注销退出系统 或者 非正常退出系统 由session的过期时间来调用此方法
        HttpSession session = event.getSession();
        SessionModel sessionModel = (SessionModel) session.getAttribute(Constants.RISEUSER);
        if(sessionModel != null){
            LOGIN_USER_MAP.remove(sessionModel.getId(),session.getId());
            session.removeAttribute(Constants.RISEUSER);
        }
    }
}