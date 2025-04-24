package com.workplat.imall.imallenum;

import lombok.Getter;

@Getter
public enum SignUpEnum {

    HAS_SIGN_UP("1","已报名"),
    NOT_SIGN_UP("0","未报名");

    private String state;
    private String message;

    SignUpEnum(String state, String message) {
        this.state = state;
        this.message = message;
    }
}
