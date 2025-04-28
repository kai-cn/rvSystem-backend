package com.workplat.portal.context;/**
 * Created by atlantisholic on 2019/2/14.
 */

import org.springframework.web.method.HandlerMethod;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @ClassName RequestContext
 * @Description TODO
 * @Author 郁晓勇
 * @Date 2019/2/14 14:14
 * @Version 1.0.0
 **/
public final class RequestContext {

    /**
     * 请求开始访问时间
     */
    private long startTime = System.currentTimeMillis();
    /**
     * 当前HttpServletRequest对象
     */
    private HttpServletRequest request;
    /**
     * 当前HttpServletResponse对象
     */
    private HttpServletResponse response;
    /**
     * 当前请求对应的Controller处理方法
     */
    private HandlerMethod handlerMethod;
    /**
     * 当前请求返回值对象
     */
    private Object responseBody;
    /**
     * 当前请求的异常信息
     */
    private Throwable throwable;

    public RequestContext(HttpServletRequest request, HttpServletResponse response) {
        this.request = request;
        this.response = response;
    }

    public RequestContext(HttpServletRequest request, HttpServletResponse response, HandlerMethod handlerMethod) {
        this.request = request;
        this.response = response;
        this.handlerMethod = handlerMethod;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public HttpServletRequest getRequest() {
        return request;
    }

    public void setRequest(HttpServletRequest request) {
        this.request = request;
    }

    public HttpServletResponse getResponse() {
        return response;
    }

    public void setResponse(HttpServletResponse response) {
        this.response = response;
    }

    public HandlerMethod getHandlerMethod() {
        return handlerMethod;
    }

    public void setHandlerMethod(HandlerMethod handlerMethod) {
        this.handlerMethod = handlerMethod;
    }

    public Object getResponseBody() {
        return responseBody;
    }

    public void setResponseBody(Object responseBody) {
        this.responseBody = responseBody;
    }

    public Throwable getThrowable() {
        return throwable;
    }

    public void setThrowable(Throwable throwable) {
        this.throwable = throwable;
    }
}
