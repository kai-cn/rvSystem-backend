/**
 * Creation Date:2016年10月10日-下午5:09:49
 * 
 * Copyright 2010-2016 © 中格软件 Inc. All Rights Reserved
 */
package com.workplat.approval.exception;


/**
 * Description Of The Class<br/>
 * QQ:603470086
 * 
 * @author 	郁晓勇
 * @version 1.0.0, 2016年10月10日-下午5:09:49
 * @since 2016年10月10日-下午5:09:49
 */
public class CertificationException extends Exception{

	private static final long serialVersionUID = 1L;

	public CertificationException() {}
	
	public CertificationException(String message) {
		super(message);
	}
	
	public CertificationException(String message, Throwable throwable) {
		super(message, throwable);
	}
}

