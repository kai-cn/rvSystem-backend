package com.workplat.imall.vo.investmentconstruction;

import com.workplat.imall.entity.projectmanage.ProjectPublic;
import com.workplat.imall.imallenum.StateEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author jim.lv
 * @program: approval
 * @description: 项目信息VO
 * @date 2022-01-05 09:41:56
 */
@Data
@ApiModel("投资建设调用项目信息VO")
public class ImallProjectVO {

    public ImallProjectVO(ProjectPublic projectPublic) {
        this.id = projectPublic.getId();
        this.projectName = projectPublic.getProjectName();
        this.purchaseNumber = projectPublic.getPurchaseNumber();
        this.selectTime = projectPublic.getSelectTime();
        this.stateCode = projectPublic.getState();
        this.stateName = StateEnum.getValue(projectPublic.getState());
        this.createDate = projectPublic.getCreateDate();
    }


    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private String id;
    /**
     * 项目名称
     */
    @ApiModelProperty(value = "项目名称")
    private String projectName;
    /**
     * 服务采购编号
     */
    @ApiModelProperty(value = "服务采购编号")
    private String purchaseNumber;
    /**
     * 选取项目时间
     */
    @ApiModelProperty(value = "选取项目时间")
    private Date selectTime;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createDate;
    /**
     * 项目状态码
     */
    @ApiModelProperty(value = "项目状态码")
    private String stateCode;
    /**
     * 项目状态名称
     */
    @ApiModelProperty(value = "项目状态名称")
    private String stateName;

}
