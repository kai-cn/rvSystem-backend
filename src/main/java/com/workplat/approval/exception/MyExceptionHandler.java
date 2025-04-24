package com.workplat.approval.exception;

import com.workplat.common.exception.WorkplatException;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class MyExceptionHandler implements HandlerExceptionResolver {

    public ModelAndView resolveException(HttpServletRequest request, HttpServletResponse response, Object handler,
            Exception ex) {
    	ModelAndView modelAndView = new ModelAndView("/error/error");
    	modelAndView.addObject("ex", ex);
        ex.printStackTrace();
        // 根据不同错误转向不同页面
        if(ex instanceof WorkplatException) {

        }else {

        }
        return modelAndView;
    }

}
