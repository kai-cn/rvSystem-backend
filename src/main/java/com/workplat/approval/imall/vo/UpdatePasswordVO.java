package com.workplat.approval.imall.vo;

import lombok.Data;

/**
 * @author hsy
 * @version 1.0.0
 * @description
 * @create 2022/12/6 21:23
 */
@Data
public class UpdatePasswordVO {

    /**
     * 用户名
     */
    private String username;

    /**
     * 旧密码
     */
    private String passwordOld;

    /**
     * 新密码
     */
    private String passwordNew;

    private String agencyId;

    private String password;
}
