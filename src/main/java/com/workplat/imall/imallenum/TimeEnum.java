package com.workplat.imall.imallenum;

import lombok.Getter;

@Getter
public enum TimeEnum {

    YEAR("1","今年"),
    MOUTH("2","本月"),
    TODAY("3","今日"),
    LAST_YEAR("4","去年"),
    YEAR_BEFORE("5","前年"),
    GRAND_TOTAL("6","累计");



    private String code;
    private String name;

    TimeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
