package com.workplat.imall.vo;

import lombok.Data;

import java.util.List;

@Data
public class AuthPersonnelVOS {

    /**
     * 机构id
     */
    private String agencyId;


    List<AuthPersonnelVO> authPersonnelVOS;

}
