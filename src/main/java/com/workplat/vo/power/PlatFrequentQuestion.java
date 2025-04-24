package com.workplat.vo.power;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author 陆燚恺
 * @ClassName PlatFrequentQuestion
 * @Description
 * @Date 2021/2/19 1:35 下午
 * @Version 1.0.0
 **/
@Data
@ApiModel(value = "常见问题")
public class PlatFrequentQuestion {
    /**
     * 问题
     */
    @ApiModelProperty(value = "问题")
    private String question;
    /**
     * 答案
     */
    @ApiModelProperty(value = "答案")
    private String answer;
}
