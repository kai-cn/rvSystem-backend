package com.workplat.portal.context;
/**
 * Created by atlantisholic on 2019/2/14.
 */

/**
 * @ClassName RequestContextHolder
 * @Description TODO
 * @Author 郁晓勇
 * @Date 2019/2/14 14:14
 * @Version 1.0.0
 **/
public final class RequestContextHolder {

    private RequestContextHolder(){}

    private static ThreadLocal<RequestContext> requestContextHolder = new ThreadLocal<>();

    /**
     * 设置当前请求的requestContext
     * @param requestContext
     */
    public static void setRequestContext(RequestContext requestContext){
        requestContextHolder.set(requestContext);
    }

    /**
     * 获取当前请求的requestContext
     * @return
     */
    public static RequestContext getRequestContext(){
        return requestContextHolder.get();
    }

    /**
     * 清空当前请求的requestContext
     */
    public static void remove(){
        requestContextHolder.remove();
    }

}
