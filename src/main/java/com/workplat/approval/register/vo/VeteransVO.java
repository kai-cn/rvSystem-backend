package com.workplat.approval.register.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ClassName VeteransVO
 * @Description 退役军人申请表
 * @Author 朱孝
 * @Date 2021/8/5 13:15
 * @Version 1.0
 */
@Data
@ApiModel("退役军人申请表")
public class VeteransVO {

    @ApiModelProperty("主键")
    private String guid;

    @ApiModelProperty("姓名")
    private String xm;

    @ApiModelProperty("性别")
    private String xb;

    @ApiModelProperty("出生日期年")
    private String csrqn;

    @ApiModelProperty("出生日期月")
    private String srqy;

    @ApiModelProperty("出生日期日")
    private String csrqr;

    @ApiModelProperty("籍贯")
    private String jg;

    @ApiModelProperty("名族")
    private String mz;

    @ApiModelProperty("身份证件号")
    private String sfzjh;

    @ApiModelProperty("联系方式")
    private String lxfs;

    @ApiModelProperty("入伍前户籍地址")
    private String rwqhjdz;

    @ApiModelProperty("户口登记")
    private String hkdj;

    @ApiModelProperty("社保卡首次申请")
    private String sbkscsq;

    @ApiModelProperty("基本养老保险接续")
    private String jbylbxjx;

    @ApiModelProperty("社(医)保缴费")
    private String sybjf;

    @ApiModelProperty("医保二选一")
    private String yb;

    @ApiModelProperty("拟投靠户主姓名")
    private String ntkhzxm;

    @ApiModelProperty("与户主关系")
    private String yhzgx;

    @ApiModelProperty("户主联系方式")
    private String hzlxfs;

    @ApiModelProperty("落户地址")
    private String lhdz;

    @ApiModelProperty("户口簿领取方式")
    private String lqfs;

    @ApiModelProperty("社保卡")
    private String yh;

    @ApiModelProperty("邮寄地址")
    private String yjdz;

    @ApiModelProperty("联系人")
    private String lxr;

    @ApiModelProperty("联系电话")
    private String lxdh;

}
