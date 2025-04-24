package com.workplat.imall.entity.evaluate;

import com.workplat.basic.entity.BasicEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

/**
 * @ClassName: EvaluateDedectMetaData
 * @Description:评价指标元数据扣分明细管理
 * @Author: Yang Fan
 * @Date: 2021-09-18 14:57
 * @Version
 **/
@Getter
@Setter
@Entity
@Table(name = "evalaute_deduction_metadata")
public class EvaluateDeductionMetadata extends BasicEntity {

    /**
     * 元数据指标
     */
    @ManyToOne
    @JoinColumn(name = "meta_data_id")
    private EvaluateMetaData metaData;

    /**
     * 描述
     */
    @Column(name = "describe")
    private String describe;

    /**
     * 扣分分值
     */
    @Column(name = "score")
    private Integer score;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private Date createTime = new Date();

    /**
     * 更新时间
     */
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "update_time")
    private Date updateTime;

    /**
     * 是否删除
     */
    @Column(name = "is_deleted")
    private boolean delete = false;

    /**
     * 创建人
     */
    @Column(name = "create_by")
    private String createBy;

    /**
     * 排序号
     */
    @Column(name = "sort", nullable = false,columnDefinition = "int default 9999")
    private Integer sort = 9999;
}
