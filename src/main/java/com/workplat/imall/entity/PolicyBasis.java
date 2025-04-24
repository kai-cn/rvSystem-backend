package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * @Descrption:法律依据
 * @Author: zhuxiao
 * @Data: 2020/1/9 15:06
 */
@Entity
@Table(name = "imall_agency_review_info")
public class PolicyBasis extends BaseEntity implements Serializable {

    /**
     * 法律法规名称
     */
    private String name;

    /**
     * 依据文号
     */
    private String wenhao;

    /**
     * 颁布机关
     */
    private String deptName;

    /**
     * 条款号
     */
    private String clauseNo;

    /**
     * 条款具体内容
     */
    private String context;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 创建日期
     */
    private Date createDate = new Date();

    /**
     * 是否删除
     */
    private Boolean deleted = false;

    @Column(name = "name")
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Column(name = "wenhao")
    public String getWenhao() {
        return wenhao;
    }

    public void setWenhao(String wenhao) {
        this.wenhao = wenhao;
    }

    @Column(name = "dept_name")
    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    @Column(name = "clause_no")
    public String getClauseNo() {
        return clauseNo;
    }

    public void setClauseNo(String clauseNo) {
        this.clauseNo = clauseNo;
    }

    @Column(name = "context")
    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }

    @Column(name = "sort")
    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    @Column(name = "create_date")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "is_deleted")
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}
