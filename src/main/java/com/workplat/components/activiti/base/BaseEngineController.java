package com.workplat.components.activiti.base;

import com.workplat.approval.base.PropertiesLoader;
import com.workplat.approval.base.SessionModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-07-17 13:46
 **/
public class BaseEngineController {

    protected static final String propertiesName = "web-conf.properties";

    protected static PropertiesLoader propertiesLoader = new PropertiesLoader(propertiesName);

    protected Logger logger = LoggerFactory.getLogger(this.getClass());

    private SessionModel sessionModel;

    public SessionModel getSessionModel() {
        return sessionModel;
    }

    public void setSessionModel(SessionModel sessionModel) {
        this.sessionModel = sessionModel;
    }

}
