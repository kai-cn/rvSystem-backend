package com.workplat.portal.interceptor;

import com.workplat.approval.base.PropertiesLoader;
import com.workplat.portal.context.RequestContext;
import com.workplat.portal.context.RequestContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;

/**
 * @Desc 请求花费时间
 * @ClassName WebRequestAppender
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2020/7/2 23:25
 * @Version 1.0
 */
@Slf4j
public class WebRequestAppender {

    private static final String propertiesName = "web-conf.properties";
    protected static PropertiesLoader propertiesLoader = new PropertiesLoader(propertiesName);

    public void printRequestExpenses() {
        RequestContext requestContext = RequestContextHolder.getRequestContext();
        HttpServletRequest request = requestContext.getRequest();
        long startTime = requestContext.getStartTime();
        long endTime = System.currentTimeMillis();
        StringBuilder builder = new StringBuilder(request.getRequestURL().toString());
        if(StringUtils.isNotEmpty(request.getQueryString())){
            builder.append("?").append(request.getQueryString());
        }
        builder.append("\t").append(endTime-startTime).append("ms");
        Enumeration<String> names = request.getParameterNames();
        while(names.hasMoreElements()){
            String name = names.nextElement();
            builder.append("\r\n").append(name).append(" : ").append(request.getParameter(name));
        }
        if (propertiesLoader.getProperty("site.url").contains("localhost")){
            log.info(builder.toString());
        }
    }
}
