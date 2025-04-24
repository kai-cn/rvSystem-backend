package com.workplat.security;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @Desc 平台资源权限
 * @ClassName PlatResourcePermission
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/7/9 14:07
 * @Version 1.0
 */
@Data
@Builder
@ApiModel("平台资源权限")
public class PlatResourcePermission{

    /**
     * 资源权限id
     */
    @ApiModelProperty(value = "资源权限id", example = "")
    private String id;

    /**
     * 栏目名称
     */
    @ApiModelProperty(value = "资源名称", example = "网上申报")
    private String name;

    /**
     * 栏目链接
     */
    @ApiModelProperty(value = "资源url", example = "situtl_/app/home")
    private String url;

    /**
     * 栏目模块名称
     */
    @ApiModelProperty(value = "资源模块标志", example = "declare")
    private String modular;

    /**
     * 排序标志
     */
    @ApiModelProperty(value = "排序标志", example = "1")
    private String sort;

    /**
     * 栏目层级
     */
    @ApiModelProperty(value = "资源层级", example = "1")
    private Integer level;

    /**
     * 资源英文标志
     */
    @ApiModelProperty(value = "资源英文标识",example = "ecode")
    private String ecode;

    /**
     * 父栏目id
     */
    @ApiModelProperty(value = "父栏目id",example = "")
    private String pId;

    /**
     * 应用图标
     */
    @ApiModelProperty(value = "应用图标",example = "")
    private String icon;

    /**
     * target指向
     */
    @ApiModelProperty(value = "target指向",example = "_blank")
    private String target;

    private List<PlatResourcePermission> childMenus;
}
