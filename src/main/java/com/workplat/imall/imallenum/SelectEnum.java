package com.workplat.imall.imallenum;

import lombok.Getter;

@Getter
public enum SelectEnum {

    RANDOM_SELECTION("1","随机选取"),
    DIRECT_SELECTION("2","直接选取"),
    BIDDING_SELECTION("3","竞价选取"),
    SIMPLE_SELECTION("4","精简选取"),
    WIN_BIDDER_UPDATER_SELECTION("5","WIN_BIDDER_UPDATER直接指定");

    private String code;
    private String message;

    SelectEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
