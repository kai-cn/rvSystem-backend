package com.workplat.approval.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/sys/error")
public class ErrorCtl extends BaseCtl{

	@RequestMapping("/{errorCode}")
	public String error(@PathVariable String errorCode, String errorContent, Model model) {
		if(!StringUtils.isEmpty(errorCode)) {
			return "/error/error"+errorCode;
		}else {
			model.addAttribute("errStr",errorContent);
			return "/error/error";
		}
	}
	
}
