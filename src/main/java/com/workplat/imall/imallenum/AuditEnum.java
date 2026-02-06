package com.workplat.imall.imallenum;

import lombok.Getter;

@Getter
public enum AuditEnum {

    WAIT_AUDIT("0","等待审核"),
    AUDIT_PASS("1","审核通过"),
    AUDIT_FAIL("2","审核失败"),
    /*
     * 资质审核（AgencyQualityAudit）状态增加；2023-07-25变更
     */
    EXPIRED("3","已过期"),
    DEACTIVATED("4","已停用"),
    REVIEWFAIL("5", "年审失败");

    private String state;
    private String name;

    AuditEnum(String state, String name) {
        this.state = state;
        this.name = name;
    }


}
