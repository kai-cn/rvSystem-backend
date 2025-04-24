package com.workplat.imall.vo.investmentconstruction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author jim.lv
 * @program: approval
 * @description: 投资建设调用中介事项VO
 * @date 2022-01-04 16:42:37
 */
@Data
@ApiModel("投资建设调用中介事项VO")
public class ImallAgencyItemVO {

    public ImallAgencyItemVO(String id, String serviceName, String itemName, String deptName) {
        this.id = id;
        this.serviceName = serviceName;
        this.itemName = itemName;
        this.deptName = deptName;
    }

    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private String id;
    /**
     * 中介服务项目名称
     */
    @ApiModelProperty(value = "中介服务项目名称")
    private String serviceName;
    /**
     * 行政服务事项名称
     */
    @ApiModelProperty(value = "行政服务事项名称")
    private String itemName;
    /**
     * 所属部门名称
     */
    @ApiModelProperty(value = "所属部门名称")
    private String deptName;



}
