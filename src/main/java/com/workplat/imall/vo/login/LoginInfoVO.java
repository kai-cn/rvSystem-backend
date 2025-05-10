package com.workplat.imall.vo.login;

import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

import java.util.Date;

@Data
public class LoginInfoVO {

    private String id;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Length(max = 255,message = "用户名太长")
    private String username;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Length(max = 255,message = "密码太长")
    private String password;

    /**
     * 关联机构或者是项目的id
     */
    private String relationId;

    /**
     * 关联类型（为0时代表机构的账号，为1时代表项目委托的账号）
     */
    private String relationType;

    /**
     * 是否有效
     */
    private boolean deleted = false;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 联系电话
     */
    @NotBlank(message = "联系电话不能为空")
    @Length(max = 255,message = "联系电话太长")
    private String linkManPhone;

    /**
     * 验证码
     */
    private String verificationCode;

    /**
     * 时间戳
     */
    private String timeStamp;

    /**
     * 账号状态(0正常，1停用)
     */
    private String state = "0";


}
