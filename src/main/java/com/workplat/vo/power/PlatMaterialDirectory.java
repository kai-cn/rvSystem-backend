package com.workplat.vo.power;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


/**
 * @Desc
 * @ClassName PlatMaterialDirectory
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/7/11 15:38
 * @Version 1.0
 */
@Data
@ApiModel(value = "申请材料")
public class PlatMaterialDirectory {

    @ApiModelProperty(value = "材料id")
    private String id;

    /**
     * 文件id
     */
    @ApiModelProperty(value = "业务名称")
    private String businessName;

    /**
     * 附件类型
     * 默认3代表申请材料
     */
    @ApiModelProperty(value = "附件类型")
    private String fileType;
    /**
     * 材料名称
     */
    @ApiModelProperty(value = "材料名称")
    private String fileName;
    /**
     * 备注
     */
    @ApiModelProperty(value = "材料备注")
    private String fileRemark;
    /**
     * 份数（纸质）
     * 填报说明：只能输入纯数字，例如1,2,3
     */
    @ApiModelProperty(value = "所需份数")
    private String pageNum;
    /**
     * 是否需要电子版
     * 是否需要电子版(TRUE：是、FALSE：否)
     */
    @ApiModelProperty(value = "是否需要电子文件")
    private String ecPage;
    /**
     * 来源渠道
     * 见代码字典“来源渠道”，单选
     */
    @ApiModelProperty(value = "来源渠道，字典")
    private String fileSource;
    /**
     * 填报须知
     */
    @ApiModelProperty(value = "填报需知")
    private String fileExplian;
    /**
     * 是否要件
     * 当附件类型为“申请材料目录”时，此数据项为必填项。是否要件 (TRUE：是、FALSE：否)
     */
    @ApiModelProperty(value = "是否必要")
    private String important;
    /**
     * 排序
     * 排序给申请材料目录使用的
     */
    @ApiModelProperty(value = "排序标志")
    private String sort;

    /**
     * 示例材料
     */
    @ApiModelProperty(value = "示例材料")
    private List<PlatPowerBusinessAnnex> sampleAnnexs;

    /**
     * 示例材料访问路径
     */
    @ApiModelProperty(value = "示例材料访问路径")
    private String exampleGuid;

    /**
     * 样表二维码URL地址->就是把这个访问路径[this.exampleGuid]转成二维码
     * base64
     */
    @ApiModelProperty(value = "示例材料二维码Url")
    private String qrCode;

    /**
     * 空白表格下载连接
     */
    @ApiModelProperty(value = "空白表格下载id")
    private String formGuid;
}
