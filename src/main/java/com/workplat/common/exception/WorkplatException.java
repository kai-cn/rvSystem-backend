package com.workplat.common.exception;

public class WorkplatException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -1691826001323412579L;

	public WorkplatException(String message) {
		super(message);
		printStackTrace();
	}

	public WorkplatException(String message,Throwable cause) {
		super(message,cause);
		cause.printStackTrace();
	}

}
