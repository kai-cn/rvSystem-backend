package com.workplat.project.entity.provinceApiEntity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignUpRecord {
    //项目编码
    private String projectCode;
    //中介企业名称
    private String agentName;
    //中介企业组织机构代码或信用代码
    private String agentOrgCode;
    //报名时间
    private String signUpTime;
    //联系地址
    private String address;
    //邮编
    private String postalCode;
    //移动电话
    private String cellphone;
    //固定电话
    private String telephone;
    //联系邮箱
    private String email;
    //是否参与现场投标
    private boolean isEnterBiding;
    //业务联系人姓名
    private String bsContactName;
    //业务联系人电话
    private String bsContactCellphone;
}
