package com.workplat.imall.exception;

public class UnAuthenticated extends HttpException {
    public UnAuthenticated(int code){
        this.code = code;
        this.httpStatusCode = 401;
    }
}
