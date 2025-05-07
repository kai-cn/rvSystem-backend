package com.workplat.imall.imallenum;

import lombok.Getter;

/**
 * 注解中传的类型（0.机构，1业主）
 */
@Getter
public enum TypeEnum {

    AGENCY_TYPE("0"),
    PROJECT_TYPE("1");

    private String value;

    TypeEnum(String value) {
        this.value = value;
    }
}
