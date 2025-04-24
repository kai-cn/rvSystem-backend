package com.workplat.imall.entity.evaluate;

import com.workplat.basic.entity.BasicEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

/**
 * @Desc 评价指标元数据管理
 * @ClassName EvaluteMetaData
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2021/7/149:43
 * @Version 1.0
 */
@Getter
@Setter
@Entity
@Table(name = "agency_evalaute_metadata")
public class EvaluateMetaData extends BasicEntity {

    /**
     * 指标名称
     */
    @Column(name = "quota_name")
    private String quotaName;

    /**
     * 描述
     */
    @Column(name = "describe")
    private String describe;

    /**
     * 评价类型 A
     */
    @Column(name = "evaluate_type")
    private String evaluateType;

    /**
     * 指标分值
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
