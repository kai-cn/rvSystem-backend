package com.workplat.imall.entity.evaluate;

import com.workplat.basic.entity.BasicEntity;
import com.workplat.imall.entity.AgencyBase;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

/**
 * @ClassName: CommonEvaluateDeduction
 * @Description:扣分记录表
 * @Author: Yang Fan
 * @Date: 2021-09-18 15:21
 * @Version
 **/
@Getter
@Setter
@Entity
@Table(name = "common_evaluate_deduction")
public class CommonEvaluateDeduction extends BasicEntity {

    /**
     * 中介机构信息
     */
    @ManyToOne
    @JoinColumn(name = "agency_id")
    private AgencyBase agencyBase;

    /**
     * 元数据指标
     */
    @ManyToOne
    @JoinColumn(name = "meta_data_id")
    private EvaluateMetaData metaData;


    /**
     * 扣分项指标
     */
    @OneToOne
    @JoinColumn(name = "deduct_id")
    private EvaluateDeductionMetadata deductionMetadata;
}
