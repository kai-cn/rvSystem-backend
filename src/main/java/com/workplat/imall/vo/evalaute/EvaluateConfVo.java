package com.workplat.imall.vo.evalaute;

import com.workplat.basic.entity.BasicEntity;
import lombok.Data;

/**
 * @ClassName: EvaluateAgencyConf
 * @Description:评价人配置
 * @Author: Yang Fan
 * @Date: 2021-08-12 10:46
 * @Version v1.0.0
 **/
@Data
public class EvaluateConfVo extends BasicEntity {
    /**
     * 评价人
     */
    private String evaluator;

    /**
     * 评价人手机号码
     */
    private String evaluatorMobile;

    /**
     * 账号
     */
    private String account;


    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 所属单位
     */
    private String unit;
}
