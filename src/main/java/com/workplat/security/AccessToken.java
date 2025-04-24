package com.workplat.security;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Desc
 * @ClassName AccessToken
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/7/4 18:03
 * @Version 1.0
 */
@Data
@Builder
@ApiModel("用户身份信息")
public class AccessToken implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * token 信息
     */
    @ApiModelProperty(value = "用户身份标识",example = "922e19b8-c020-4873-8ae9-0952f8728313")
    private String token;

    /**
     * 超期时间
     */
    @ApiModelProperty(value = "用户标识过期时间，单位：秒" , example = "1800")
    private long expires;
}
