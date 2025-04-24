package com.workplat.imall.vo.accountmanage;

import lombok.Data;

@Data
public class AccountVO {

    /**
     * id
     */
    private String id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 机构名/业主名
     */
    private String name;

    /**
     * 关联类型（为0时代表机构的账号，为1时代表项目委托的账号）
     */
    private String relationType;

    /**
     * 账号状态
     */
    private String accountState;

    /**
     * 创建时间
     */
    private String createDate;

    /**
     * 是否本地机构
     */
    private Boolean isLocalCompany;

    /**
     * 是否已备案机构
     */
    private Boolean isRecordedCompany;

    /**
     * 机构主键
     */
    private String baseId;
}
