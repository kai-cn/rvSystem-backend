package com.workplat.approval.controller;

import com.ruoyi.common.utils.Threads;
import com.workplat.common.exception.ExceptionUtil;
import com.workplat.common.exception.WorkplatException;
import com.workplat.restapi.model.FailureResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class BaseCtl {
	private static final Logger logger = LoggerFactory.getLogger(Threads.class);

	@ExceptionHandler
	public String exp(HttpServletRequest request,HttpServletResponse response, Exception ex) {
		logger.error("系统发生异常", ex);
		String requestType = request.getHeader("X-Requested-With");
		if(!StringUtils.isEmpty(requestType)
				&&"XMLHttpRequest".equals(requestType)) {//ajax请求
			PrintWriter writer = null;
			try {
                writer = response.getWriter();
                String errorMessage = ex.getLocalizedMessage();
                if(StringUtils.isEmpty(errorMessage)) {
                	errorMessage = "系统异常";
                }
                writer.write(FailureResult.create(errorMessage, errorMessage).toJsonString());
                writer.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }finally {
                if(writer != null){
                	writer.close();
                }
            }
			return null;
		}else {
			request.setAttribute("ex", ex);
			request.setAttribute("exStr", ExceptionUtil.exceptionToHtmlString(ex));
			// 根据不同错误转向不同页面
			if (ex instanceof WorkplatException) {
				return "error/error";
			} else {
				return "error/error";
			}
		}
	}
}
