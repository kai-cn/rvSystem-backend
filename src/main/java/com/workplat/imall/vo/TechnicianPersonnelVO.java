package com.workplat.imall.vo;

import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

@Data
public class TechnicianPersonnelVO {

    /**
     * 技术人员人id
     */
    private String id;

    /**
     * 机构Id
     */
    private String agencyId;

    /**
     * 姓名
     */
    @NotBlank(message = "技术人员姓名不能为空")
    @Length(max = 127,message = "姓名太长")
    private String personnelName;


    /**
     * 手机号码
     */
    @NotBlank(message = "手机号码不能为空")
    @Length(max = 255,message = "手机号码太长")
    private String phoneNumber;

    /**
     * 删除
     */
    private Boolean deleted = false;

    //附件
    private List<AttachmentVO> attachmentVOList;


}
