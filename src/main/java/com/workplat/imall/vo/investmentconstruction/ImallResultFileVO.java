package com.workplat.imall.vo.investmentconstruction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author jim.lv
 * @program: approval
 * @description: 结果件上传
 * @date 2022-01-05 10:53:17
 */
@Data
@ApiModel("投资建设调用结果件VO")
public class ImallResultFileVO {

    /**
     * 文件ID
     */
    @ApiModelProperty(value = "文件ID")
    private String fileId;

    /**
     * 文件名称
     */
    @ApiModelProperty(value = "文件名称")
    private String fileName;

    /**
     * 文件类型
     */
    @ApiModelProperty(value = "文件类型")
    private String fileType;

}
