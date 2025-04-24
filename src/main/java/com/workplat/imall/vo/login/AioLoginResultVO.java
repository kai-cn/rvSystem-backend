package com.workplat.imall.vo.login;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author jim.lv
 * @program: approval
 * @description: 单点返回结果VO
 * @date 2021-10-13 15:41:47
 */
@Data
@ApiModel(value = "登录状态")
public class AioLoginResultVO {
    @ApiModelProperty("登录代码")
    private Integer status = 200;
    @ApiModelProperty("原因")
    private String reason;
    @ApiModelProperty("返回对象")
    private Object data;
}
