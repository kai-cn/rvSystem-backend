package com.workplat.imall.interceptors;

import com.workplat.imall.imallenum.TypeEnum;
import org.springframework.stereotype.Component;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE_PARAMETER, ElementType.METHOD})
@Component
public @interface InterceptRequest {

    TypeEnum type();

}
