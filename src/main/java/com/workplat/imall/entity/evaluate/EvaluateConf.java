package com.workplat.imall.entity.evaluate;

import com.workplat.basic.entity.BasicEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

/**
 * @ClassName: EvaluateAgencyConf
 * @Description:评价人配置
 * @Author: Yang Fan
 * @Date: 2021-08-12 10:46
 * @Version v1.0.0
 **/
@Getter
@Setter
@Entity
@Table(name = "evaluate_conf")
public class EvaluateConf extends BasicEntity {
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
     * 机构区域（以 ， 分开）
     */
    @Lob
    @Column(name = "agency_area", columnDefinition = "CLOB")
    private String agencyArea;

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
     * 账号
     */
    @Column(name = "account")
    private String account;

    /**
     * 密码
     */
    @Column(name = "password")
    private String password;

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
