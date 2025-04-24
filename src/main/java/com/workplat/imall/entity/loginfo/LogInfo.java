package com.workplat.imall.entity.loginfo;

import com.workplat.approval.entity.BaseEntity;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Data
@Table(name = "imall_log_info")
public class LogInfo extends BaseEntity {

    /**
     * 操作用户id
     */
    @Column(name = "operationUserId")
    private String operationUserId;

    /**
     * 操作用户名称
     */
    @Column(name = "operationUserName")
    private String operationUserName;

    /**
     * 操作时间
     */
    @Column(name = "operationTime")
    private Date operationTime = new Date();

    /**
     * 选取模式
     */
    @Column(name = "selectionMode")
    private String selectionMode;

    /**
     * 选取模式名称
     */
    @Column(name = "selectionModeName")
    private String selectionModeName;

    /**
     * 项目id
     */
    @Column(name = "projectId")
    private String projectId;

    /**
     * 项目名称
     */
    @Column(name = "projectName")
    private String projectName;

    /**
     * 中选的机构id
     */
    @Column(name = "agencyId")
    private String agencyId;

    /**
     * 中选的机构名称
     */
    @Column(name = "agencyName")
    private String agencyName;

}
