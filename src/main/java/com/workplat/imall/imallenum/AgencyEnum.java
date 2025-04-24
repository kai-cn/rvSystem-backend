package com.workplat.imall.imallenum;

import lombok.Getter;

@Getter
public enum AgencyEnum {
    FORBIDDEN("1","禁止"),
    ENABLE("0","启用");
    private String state;
    private String name;

    AgencyEnum(String state, String name) {
        this.state = state;
        this.name = name;
    }
}
