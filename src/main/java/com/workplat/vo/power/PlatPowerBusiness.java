package com.workplat.vo.power;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Desc
 * @ClassName PlatPowerBusiness
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/7/11 13:49
 * @Version 1.0
 */
@Data
@ApiModel(value = "业务项信息")
public class PlatPowerBusiness {

    /**
     * 业务项id
     */
    @ApiModelProperty(value = "业务项主键")
    private String id;
    /**
     * 业务序号
     */
    @ApiModelProperty(value = "业务序号")
    private String businessSerial;
    /**
     * 业务编码
     */
    @ApiModelProperty(value = "业务编码")
    private String businessCode;
    /**
     * 业务名称
     */
    @ApiModelProperty(value = "业务名称")
    private String businessName;
    /**
     * 办件类型
     * J即办件,C承诺件
     */
    @ApiModelProperty(value = "业务类型")
    private String businessType;
    /**
     * 行使层级内容
     */
    @ApiModelProperty(value = "层级使用内容")
    private String useLevelContent;
    /**
     * 受理机构
     * 见代码字典“机构部门”，单选
     */
    @ApiModelProperty(value = "受理部门")
    private String acceptDept;
    /**
     * 决定机构
     */
    @ApiModelProperty(value = "决定机构")
    private String decideDept;
    /**
     * 其他共同办理部门
     * 见代码字典“机构部门”，可多选，用逗号隔开。若空，请展示“无其他共同办理部门”
     */
    @ApiModelProperty(value = "协同办理部门")
    private String assistDept;
    /**
     * 承诺办结期限
     */
    @ApiModelProperty(value = "承诺办结期限")
    private String promiseLimit;
    /**
     * 承诺办结期限单位
     * 见代码字典“时间类型”，单选
     */
    @ApiModelProperty(value = "承诺办结时限单位")
    private String promiseLimitUnit;
    /**
     * 法定办结期限
     */
    @ApiModelProperty(value = "法定办结期限")
    private String lowLimit;
    /**
     * 法定办结期限单位
     * 见代码字典“时间类型”，单选
     */
    @ApiModelProperty(value = "法定办结期限单位")
    private String lowLimitUnit;
    /**
     * 咨询方式
     * 应注明电话、信件、邮件等多种咨询方式。号码前加上区号，如有多个用逗号隔开，如025-85085323、……
     */
    @ApiModelProperty(value = "咨询方式")
    private String consultWay;
    /**
     * 办理进程及结果查询途径
     */
    @ApiModelProperty(value = "办理进程及结果查询途径")
    private String searchWay;
    /**
     * 监督投诉渠道
     */
    @ApiModelProperty(value = "监督投诉渠道")
    private String superviseWay;
    /**
     * 办公地址
     * 事项办理的详细地址，如:南京市XX区XX路XX号。接收申请材料办公地点与审批结果送达办公地点不一致的分别填写
     */
    @ApiModelProperty(value = "办公地址")
    private String handlePlace;
    /**
     * 办公时间
     * 与办公地址对应，对办理接待时间作详细说明。如：上午8:30-11:30，下午13:30-17:00。如果冬夏接待时间不同，则夏季：上午8:30-11:30，下午13:30-17:00；冬季：上午8:30-11:00，下午13:00-17:00。如有特殊时间要求请详细描述
     */
    @ApiModelProperty(value = "办公时间")
    private String handleTime;
    /**
     * 业务设定依据
     */
    @ApiModelProperty(value = "业务设定依据")
    private String byLow;
    /**
     * 申请条件
     * 应注明提出申请之前行政相对人需具备的条件。用序号一、二、三、……分别说明。如：一、年龄在25周岁以上；二、户籍地在杭州；三、工作满三年、……
     */
    @ApiModelProperty(value = "申请条件")
    private String condition;
    /**
     * 禁止性规定
     */
    @ApiModelProperty(value = "禁止性规定")
    private String prohibitLaw;
    /**
     * 是否收费
     * 是否收费(1：是、0：否)
     */
    @ApiModelProperty(value = "是否收费",notes = "1-收费，2-免费")
    private String charge;
    /**
     * 服务表格下载
     * 通过该字段获取文件夹的文件展示，该文件夹下一般会有多个文件，展示按照文件名称升序排序
     */
    private String serviceFile;
    /**
     * 流程图
     * 通过该字段获取文件夹的文件展示，只有一个文件夹
     */
    @ApiModelProperty(value = "流程图")
    private String flowChart;
    /**
     * 审批结果文件
     * 通过该字段获取文件夹的文件展示，该文件夹下一般会有多个文件，展示按照文件名称升序排序
     */
    @ApiModelProperty(value = "审批结果文件")
    private String resultFile;
    /**
     * 申请材料
     */
    @ApiModelProperty(value = "申请材料")
    private List<PlatMaterialDirectory> annex;
    /**
     * 权力项信息
     */
    @ApiModelProperty(value = "权力项信息")
    private PlatPowerItem item;

    @ApiModelProperty(value = "办事指南")
    private String bszn;

    @ApiModelProperty(value = "委办局编码")
    private String bureauCode;

    @ApiModelProperty(value = "委办局名称")
    private String bureauName;

    @ApiModelProperty(value = "委办局全称")
    private String fullBureauName;

    @ApiModelProperty(value = "常见问题JSON")
    private List<PlatFrequentQuestion> frequentQuestions;

    @ApiModelProperty(value = "是否网上办理")
    private Boolean onlineDeclare = false;

    @ApiModelProperty(value = "事项名称简称")
    private String qlShortName;

    @ApiModelProperty(value = "移动端是否对接单点登录")
    private String mobileEntry;

    @ApiModelProperty(value = "电脑端是否对接单点登录")
    private String needEntry;

    @ApiModelProperty(value = "到现场次数")
    private Integer limitSceneNum;

    @ApiModelProperty(value = "行政相对人性质说明")
    private String ywQlObjectRemark1;

    @ApiModelProperty(value = "行政相对人权利和义务")
    private String objectRemark;

    @ApiModelProperty(value = "特别程序")
    private String specialProgram;

    @ApiModelProperty(value = "扩展依据")
    private String byLawExtend;

    @ApiModelProperty(value = "实施主体")
    private String deptName;

}
