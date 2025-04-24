package com.workplat.imall.vo.login;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author jim.lv
 * @program: approval
 * @description: 一网通办登录VO
 * @date 2021-10-11 13:35:19
 */
@ApiModel("一网通办单点登录")
@Data
public class AioLoginInfoVO {

    @ApiModelProperty("机构名称（公司名称）")
    private String name;
    /**
     * 默认为1为企业
     */
    @ApiModelProperty("单位性质")
    private String unitType="1";
    @ApiModelProperty("法人代表")
    private String faren;
    @ApiModelProperty("社会信用代码")
    private String shxydm;
    /**
     * 默认为1为身份证
     */
    @ApiModelProperty("身份证类型")
    private String idCardType;
    @ApiModelProperty("法人代表身份证号码")
    private String idCardNo;
    @ApiModelProperty("办公地址")
    private String bgAddr;

    @ApiModelProperty("登录联系人电话")
    private String linkManPhone;

}
