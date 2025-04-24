package com.workplat.vo.bureau;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Desc
 * @ClassName PlatBureau
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/7/12 11:05
 * @Version 1.0
 */
@Data
@ApiModel(value = "部门信息")
public class PlatBureau {

    /**
     * 部门ID
     */
    @ApiModelProperty(value = "部门id")
    private String id;

    /**
     * 上级部门ID
     */
    @ApiModelProperty(value = "父节点id")
    private String parentId;

    /**
     * 机构名称
     */
    @ApiModelProperty(value = "部门全称")
    private String bureauName;

    /**
     * 机构简称
     */
    @ApiModelProperty(value = "部门简称")
    private String bureauShortName;

    /**
     * 所属行政区划代码
     */
    @ApiModelProperty(value = "区划代码")
    private String areaCode;

    /**
     * 业务项数量
     */
    @ApiModelProperty(value = "业务项数量")
    private int approveItemCount;
}
