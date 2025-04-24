package com.workplat.vo.power;

import com.alibaba.fastjson.JSONArray;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Desc
 * @ClassName PlatPowerItem
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/7/11 13:49
 * @Version 1.0
 */
@Data
@ApiModel(value = "权力项信息")
public class PlatPowerItem {

    @ApiModelProperty(value = "权力项id",example = "402881536970e0d2016971084c8303ee")
    private String id;
    /**
     * 部门权力事项内部PARENT_ID
     */
    @ApiModelProperty(value = "权力项父节点id", example = "402881536970e0d2016971084c8303ee")
    private String parentId;
    /**
     * 权力类型代码
     * 见代码字典“权力类型”，单选
     */
    @ApiModelProperty(value = "权力类型")
    private String powerType;
    /**
     * 权力基本编码
     * 10位基本码,参照发文《江苏省行政权力事项编码规则》
     */
    @ApiModelProperty(value = "权力基本编码(旧)")
    private String powerCode;

    /**
     * 权力基本编码
     * 10位基本码,参照发文《江苏省行政权力事项编码规则》
     */
    @ApiModelProperty(value = "权力基本编码（新）")
    private String catalogCode;
    /**
     * 实施编码
     */
    @ApiModelProperty(value = "实施编码")
    private String taskCode;
    /**
     * 事项编码
     * 32位事项编码后台自动生成
     */
    @ApiModelProperty(value = "事项编码")
    private String itemCode;
    /**
     * 权力名称
     */
    @ApiModelProperty(value = "权力项名称")
    private String itemName;
    /**
     * 事项名称简称
     * 为了方便取号机以及大屏展示使用，可以给事项名称取相应的简称
     */
    @ApiModelProperty(value = "权力项简称")
    private String itemShortName;
    /**
     * 实施主体
     * 见代码字典“机构部门”，单选
     */
    @ApiModelProperty(value = "所属机构")
    private String implementSubject;
    /**
     * 权力所属部门
     */
    @ApiModelProperty(value = "权力所属部门")
    private String dept;
    /**
     * 部门层级
     */
    @ApiModelProperty(value = "部门层级")
    private String deptLevel;
    /**
     * 设定依据(非行政处罚时为必填项)
     */
    @ApiModelProperty(value = "设定依据")
    private String byLow;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;
    /**
     * 行使层级 add by sjh 2019/09/23
     */
    @ApiModelProperty(value = "行使层级")
    private String useLevel;
    /**
     * 权力子项
     */
    @ApiModelProperty(value ="权力子项")
    private List<PlatPowerItem> platPowerItems;

    /**
     * 业务项
     */
    @ApiModelProperty(value ="业务项")
    private JSONArray businesses;
}
