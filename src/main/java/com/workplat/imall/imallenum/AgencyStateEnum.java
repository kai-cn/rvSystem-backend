package com.workplat.imall.imallenum;

import lombok.Getter;

/**
 * 机构类型（1.机构类型，2资质类型）
 */
@Getter
public enum AgencyStateEnum {

    AGENCY_STATE("1","机构"),QUALIFICATIONS_STATE("2","资质");

    private String code;

    private String name;

    AgencyStateEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
