package com.workplat.approval.imall.entity.provinceentity;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class PurDeptArchives {

    //单位名称
    private String name;

    //机构类型代码 1企业 3事业单位 5社会组织
    private String organizationType;

    //统一社会信用代码
    private String creditCode;

    //组织机构代码
    private String orgCode;

    //归属地行政区划代码
    private String attributionDivisionCode;

    //入驻时间
    private Date enterTime;

    //成立日期
    private Date establishedDate;

    //法定代表人姓名
    private String representativeName;

    //法定代表人证件类型 10身份证 11军官证 12士兵证 13警官证
    // 14港澳居民来往内地通行证 15台湾居民来往大陆通行证
    // 16香港身份证 17澳门身份证 18台湾身份证 20护照 40其他有效个人身份证件
    private String representativeIdType;

    //法定代表人证件号码
    private String representativeIdNumber;

    //注册地行政区划代码
    private String registeredDivisioncode;

    //注册地址
    private String registeredAddress;

    //营业有效期限起始日期
    private Date businessBeginDate;

    //营业有效期限终止日期
    private Date businessEndDate;

    //经营范围
    private String businessScope;

    //经济类型代码
    private String economicType;

    //行业类型代码
    private String industrialType;

    //货币种类代码
    private String registeredCapitalCurrency;

    //注册或开办资金（单位：万）
    private Integer registeredCapital;

    //办公地行政区划代码
    private String officeDivisionCode;

    //办公地址
    private String officeAddress;

    //投资国别地区代码
    private String investmentCountry;

    //从业人数
    private Integer employeeCount;

    //联系人姓名
    private String contactName;

    //联系人证件类型
    private String contactIdType;

    //联系人证件号码
    private String contactId;

    //电子邮箱
    private String email;

    //移动电话
    private String cellphone;

    //固定电话
    private String telephone;

    //传真
    private String fax;

    //备注
    private String remark;

    @Override
    public String toString() {
        return "PurDeptArchives{" +
                "name='" + name + '\'' +
                ", organizationType='" + organizationType + '\'' +
                ", creditCode='" + creditCode + '\'' +
                ", orgCode='" + orgCode + '\'' +
                ", attributionDivisionCode='" + attributionDivisionCode + '\'' +
                ", enterTime=" + enterTime +
                ", establishedDate=" + establishedDate +
                ", representativeName='" + representativeName + '\'' +
                ", representativeIdType='" + representativeIdType + '\'' +
                ", representativeIdNumber='" + representativeIdNumber + '\'' +
                ", registeredDivisioncode='" + registeredDivisioncode + '\'' +
                ", registeredAddress='" + registeredAddress + '\'' +
                ", businessBeginDate=" + businessBeginDate +
                ", businessEndDate=" + businessEndDate +
                ", businessScope='" + businessScope + '\'' +
                ", economicType='" + economicType + '\'' +
                ", industrialType='" + industrialType + '\'' +
                ", registeredCapitalCurrency='" + registeredCapitalCurrency + '\'' +
                ", registeredCapital=" + registeredCapital +
                ", officeDivisionCode='" + officeDivisionCode + '\'' +
                ", officeAddress='" + officeAddress + '\'' +
                ", investmentCountry='" + investmentCountry + '\'' +
                ", employeeCount=" + employeeCount +
                ", contactName='" + contactName + '\'' +
                ", contactIdType='" + contactIdType + '\'' +
                ", contactId='" + contactId + '\'' +
                ", email='" + email + '\'' +
                ", cellphone='" + cellphone + '\'' +
                ", telephone='" + telephone + '\'' +
                ", fax='" + fax + '\'' +
                ", remark='" + remark + '\'' +
                '}';
    }
}
