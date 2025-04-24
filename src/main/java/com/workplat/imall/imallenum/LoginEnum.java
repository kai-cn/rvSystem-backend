package com.workplat.imall.imallenum;

import lombok.Getter;

@Getter
public enum LoginEnum {

    AGENCY_LOGIN("0","机构"),
    PROJECT_LOGIN("1","项目");

    private String code;

    private String name;

    LoginEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }


}
