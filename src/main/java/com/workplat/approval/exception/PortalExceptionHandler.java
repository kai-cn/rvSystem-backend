package com.workplat.approval.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @Descrption:
 * @Author: zhanghui
 * @Data: 2017/11/13  17:25
 */
public class PortalExceptionHandler implements HandlerExceptionResolver {

    private static final Logger logger = LoggerFactory.getLogger(HandlerExceptionResolver.class);

    @Override
    public ModelAndView resolveException(HttpServletRequest request, HttpServletResponse response, Object handler, Exception e) {

        ModelAndView mv = new ModelAndView();

        logger.error("统一异常处理机制捕获异常：" + request.getRequestURI() + ",exception:" + e.getMessage());


        return mv;
    }
}
