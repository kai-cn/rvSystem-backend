package com.workplat.vo.power;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Desc: 示例材料
 * @ClassName: 示例材料
 * @Author: shenjingheng
 * @Date: 2019/9/23 13:33
 */
@Data
@ApiModel(value = "示例材料")
public class PlatPowerBusinessAnnex {

    /**
     * 文件id
     */
    @ApiModelProperty(value = "文件Id")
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

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 访问路径
     */
    @ApiModelProperty(value = "访问路径")
    private String src;

    /**
     * 样表二维码URL地址->就是把这个访问路径[this.src]转成二维码
     * base64
     */
    @ApiModelProperty(value = "二维码Url")
    private String qrCode;
}
