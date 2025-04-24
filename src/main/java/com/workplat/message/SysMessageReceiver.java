package com.workplat.message;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Desc 系统消息接收人信息
 * @ClassName SysMessageReceiver
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/10/14 15:34
 * @Version 1.0
 */
@Data
@Builder
@ApiModel("消息接收人")
public class SysMessageReceiver implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息接收人id
     */
    @ApiModelProperty(value = "消息接收人id", notes = "接收人id,仅用作对内消息")
    private String receiverId;

    /**
     * 消息接收人
     */
    @ApiModelProperty(value = "消息接收人信息", example = "张辉")
    private String receiverName;

    /**
     * 消息接收人手机号
     */
    @ApiModelProperty(value = "消息接收人手机号", example = "13913754934")
    private String receiverMobile;
}
