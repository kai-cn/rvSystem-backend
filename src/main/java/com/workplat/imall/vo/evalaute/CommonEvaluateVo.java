package com.workplat.imall.vo.evalaute;

import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

/**
 * @ClassName: CommonEvaluateVo
 * @Description:保存评价返回
 * @Author: Yang Fan
 * @Date: 2021-07-20 10:14
 * @Version
 **/
@Data
public class CommonEvaluateVo {

    private String id;
    /**
     * 评价人
     */
    private String evaluator;

    /**
     * 评价人手机号码
     */
    private String evaluatorMobile;

    /**
     * 评价账号
     */
    private String account;

    /**
     * 所属单位
     */
    private String unit;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 元数据指标
     */
    List<EvaluateMetaDataListVo> evaluateMetaDataListVoList;

    /**
     * 项目基本信息（可为空）
     */
    private String projectId;

    /**
     * 中介机构信息
     */
    @NotBlank(message = "中介机构信息不能为空")
    private String agencyBaseId;

    /**
     * 评价内容
     */
    private String evaluateComment;

    /**
     * 评价类型
     */
    private String evaluateType;
}
