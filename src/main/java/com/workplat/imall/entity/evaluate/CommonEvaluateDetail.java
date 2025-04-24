package com.workplat.imall.entity.evaluate;

import com.workplat.basic.entity.BasicEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

/**
 * @Desc 通用评价模块明细
 * @ClassName CommonEvaluate
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2021/7/1911:21
 * @Version 1.0
 */
@Getter
@Setter
@Entity
@Table(name = "imall_common_evaluate_detail")
public class CommonEvaluateDetail extends BasicEntity {

    /**
     * 元数据指标
     */
    @OneToOne
    @JoinColumn(name = "meta_data_id")
    private EvaluateMetaData metaData;

    /**
     * 评价
     */
    @OneToOne
    @JoinColumn(name = "evaluate_info_id")
    private CommonEvaluate commonEvaluate;

    /**
     * 得分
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
}
