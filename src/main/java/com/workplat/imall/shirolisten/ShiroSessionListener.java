package com.workplat.imall.shirolisten;

import org.apache.shiro.session.Session;
import org.apache.shiro.session.SessionListenerAdapter;

public class ShiroSessionListener extends SessionListenerAdapter {

    @Override
    public void onStart(Session session) {
        super.onStart(session);
    }

    @Override
    public void onStop(Session session) {
        super.onStop(session);
    }

    @Override
    public void onExpiration(Session session) {
        super.onExpiration(session);
    }
}
