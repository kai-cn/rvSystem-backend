package com.workplat.imall.vo;

import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

@Data
public class AuthPersonnelVO {

    /**
     * 授权人id
     */
    private String id;

    /**
     * 机构Id
     */
    private String agencyId;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空")
    @Length(max = 127,message = "姓名太长")
    private String personnelName;


    /**
     * 手机号码
     */
    @NotBlank(message = "手机号码不能为空")
    @Length(max = 255,message = "手机号码太长")
    private String phoneNumber;

    /**
     * 服务类型
     */
    @NotBlank(message = "服务类型不能为空")
    private String serviceType;

    /**
     * 服务名称
     */
    private String serviceName;

    /**
     * 删除
     */
    private Boolean deleted = false;


}
