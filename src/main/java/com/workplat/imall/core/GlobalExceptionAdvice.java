package com.workplat.imall.core;

import com.workplat.imall.exception.ForbiddenException;
import com.workplat.imall.exception.UnAuthenticated;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import javax.servlet.http.HttpServletRequest;

/**
 * 监听拦截异常
 */
@ControllerAdvice
public class GlobalExceptionAdvice {

    /**
     * 处理未授权异常
     * @param request
     * @param unAuthenticated
     * @return
     */
    @ExceptionHandler(UnAuthenticated.class)
    @ResponseBody
    @ResponseStatus(code = HttpStatus.UNAUTHORIZED)
    public UnifyResponse handleUnAuthenticated(HttpServletRequest request, UnAuthenticated unAuthenticated){
        String requestUrl = request.getRequestURI();
        String method = request.getMethod();
        UnifyResponse message = new UnifyResponse(unAuthenticated.getCode(),"token不存在或者已经过期！",method+" "+requestUrl);
        return message;
    }

    /**
     * 处理登录类型不匹
     * @param request
     * @param forbiddenException
     * @return
     */
    @ExceptionHandler(ForbiddenException.class)
    @ResponseBody
    @ResponseStatus(code = HttpStatus.UNAUTHORIZED)
    public UnifyResponse handleForbiddenException(HttpServletRequest request, ForbiddenException forbiddenException){
        String requestUrl = request.getRequestURI();
        String method = request.getMethod();
        UnifyResponse message = new UnifyResponse(forbiddenException.getCode(),"登录类型不匹配！",method+" "+requestUrl);
        return message;
    }

}
