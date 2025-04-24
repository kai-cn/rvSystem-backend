package com.workplat.approval.exception;

/**
 * @Desc
 * @ClassName AuthenticationException
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2020/9/9 9:57
 * @Version 1.0
 */
public class AuthenticationException extends RuntimeException{

    public AuthenticationException(String message){
        super(message);
    }
}
