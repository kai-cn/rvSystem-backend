package com.workplat.imall.imallenum;

import lombok.Getter;

@Getter
public enum StateEnum {

    WAIT_SELECT("0","等待选取"),
    IN_PROCESS("1","选取结束"),
    CLOSE_PROJECT("2","完结"),
    SIGNED("3","已签约"),
    EXPIRE("4","已逾期"),
    TERMINATED("5","已终结");

    private String state;
    private String name;

    StateEnum(String state, String name) {
        this.state = state;
        this.name = name;
    }

    public static String getValue(String state) {
        for (StateEnum ele : values()) {
            if(ele.getState().equals(state)) return ele.getName();
        }
        return null;
    }
}
