package com.workplat.approval.imall.entity.provinceentity;

import java.util.Date;

public class AgentArchives {

    //中介机构名称
    private String name;
    //入驻时间
    private Date inTime;
    //统一社会信用代码
    private String creditCode;
    //注册地址
    private String registeredAddress;
    //法定代表人
    private String representativeName;
    //法定代表人（或负责人）身份证类型 10身份证 11军官证 12士兵证 13警官证
    // 14港澳居民来往内地通行证 15台湾居民来往大陆通行证
    // 16香港身份证 17澳门身份证 18台湾身份证 20护照 40其他有效个人身份证件
    private String representativeIdType;
    //法定代表人（或负责人）身份证号码
    private String representativeIdNumber;
    //注册资本（单位：万）
    private Integer registeredCapital;
    //注册资本币种代码
    private String registeredCapitalCurrency;
    //营业有效期限起始日期
    private Date businessBeginDate;
    //营业有效期限终止日期
    private Date businessEndDate;
    //经营范围
    private String businessScope;
    //办公地详细地址
    private String officeAddress;
    //联系人姓名
    private String contactName;
    //电子邮箱
    private String email;
    //手机
    private String cellphone;
    //联系电话
    private String telephone;
    //传真
    private String fax;
    //注册地行政区划代码
    private String registeredDivisioncode;
    //办公地行政区划代码
    private String officeDivisionCode;

}
