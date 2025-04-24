package com.workplat.imall.imallenum;

import lombok.Getter;

@Getter
public enum BidEnum {
    LOST_BID("0","未中选"),
    WIN_BID("1","已中选");
    private String state;
    private String name;
    BidEnum(String state, String name) {
        this.state = state;
        this.name = name;
    }
}
