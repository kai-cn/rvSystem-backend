package com.workplat.approval.imall.vo;

import com.workplat.imall.entity.login.LoginInfo;
import lombok.Data;

import java.util.Date;

@Data
public class ImallForbiddenRecordVO {


    private Boolean isDeleted;

    //解封时间
    private Date releaseDate;

    private Date createDate;

    //操作人员
    private String forbiddenPerson;

    //账号信息
    private LoginInfo loginInfo;
    /**
     * 机构名称
     */
    String name;

    /**
     * 封禁时长
     */
    String forbiddenDuration;

    /**
     * 封禁原因
     */
    String forbiddenReason;

}
