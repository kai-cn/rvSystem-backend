package com.workplat.imall.vo.evalaute;

import com.workplat.imall.entity.evaluate.EvaluateDeductionMetadata;
import lombok.Data;

import java.util.List;

/**
 * @ClassName: EvaluateMetaDataListVo
 * @Description:展示评估指标列表
 * @Author: Yang Fan
 * @Date: 2021-07-19 16:52
 * @Version
 **/
@Data
public class EvaluateMetaDataListVo {

    private String id;

    /**
     * 指标名称
     */
    private String quotaName;

    /**
     * 描述
     */
    private String describe;
    /**
     * 指标分值
     */
    private Integer score;

    /**
     * 星级评价
     */
    private Double actualScore;

    private List<EvaluateDeductionMetadata> deductionMetadata;
}
