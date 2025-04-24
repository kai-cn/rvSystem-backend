package com.workplat.approval.exception;

/**
 * 参数错误接口
 * @author Administrator
 *
 */
public class ParameterNullException extends RuntimeException{

	public ParameterNullException(){

	}

	public ParameterNullException(String column){
		super(column+"参数异常");
	}

}
