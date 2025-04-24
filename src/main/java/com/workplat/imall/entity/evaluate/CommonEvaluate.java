package com.workplat.imall.entity.evaluate;

import com.workplat.basic.entity.BasicEntity;
import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.projectmanage.ProjectPublic;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

/**
 * @Desc 通用评价模块
 * @ClassName CommonEvaluate
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2021/7/1911:21
 * @Version 1.0
 */
@Getter
@Setter
@Entity
@Table(name = "imall_common_evaluate_info")
public class CommonEvaluate extends BasicEntity {


    /**
     * 评价人
     */
    @Column(name = "evaluator")
    private String evaluator;

    /**
     * 评价人手机号码
     */
    @Column(name = "evaluator_mobile")
    private String evaluatorMobile;
    /**
     * 项目基本信息（可为空）
     */
    @OneToOne
    @JoinColumn(name = "project_id")
    private ProjectPublic project;

    /**
     * 中介机构信息
     */
    @ManyToOne
    @JoinColumn(name = "agency_id")
    private AgencyBase agencyBase;

    /**
     * 评价内容
     */
    @Column(name = "evaluate_comment")
    private String evaluateComment;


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

    @Column(name = "evaluateType")
    private String evaluateType;

    /**
     * 账号
     */
    @Column(name = "account")
    private String account;

    /**
     * 项目名称
     */
    @Column(name = "projectName")
    private String projectName;

    /**
     * 所属单位
     */
    @Column(name = "unit")
    private String unit;
}
