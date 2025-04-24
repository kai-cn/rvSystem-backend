package com.workplat.imall.imallenum;

import lombok.Getter;

/**
 * 账号状态
 */
@Getter
public enum AccountStateEnum {

    FORBIDDEN("1","禁止"),
    ENABLE("0","启用");

    private String state;
    private String name;

    AccountStateEnum(String state, String name) {
        this.state = state;
        this.name = name;
    }
}
