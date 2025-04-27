package com.workplat.project.entity.provinceApiEntity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BidWinRecord {
    //项目编码
    private String projectCode;
    //中选中介企业名称
    private String agentName;
    //中选中介企业组织机构代码或信用代码
    private String agentOrgCode;
    //登记中选时间
    private String registerTime;
    //中选金额
    private Integer price;
}
