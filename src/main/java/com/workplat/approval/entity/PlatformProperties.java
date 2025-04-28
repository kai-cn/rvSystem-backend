package com.workplat.approval.entity;

import javax.persistence.*;
import java.util.Date;

/**
 * @Descrption: 平台参数设置
 * @Author: zhanghui
 * @Data: 2018/2/8  10:16
 */
@Entity
@Table(name = "sys_platform_properties")
public class PlatformProperties extends BaseEntity{

    /**
     * 属性描述
     */
    private String propertiesDesc;

    /**
     * 属性名称
     */
    private String propertiesName;

    /**
     * 属性值
     */
    private String propertiesValue;

    /**
     * 分类
     */
    private String propertiesCatlog;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    @Column(name = "properties_name")
    public String getPropertiesName() {
        return propertiesName;
    }

    public void setPropertiesName(String propertiesName) {
        this.propertiesName = propertiesName;
    }

    @Column(name = "properties_value")
    public String getPropertiesValue() {
        return propertiesValue;
    }

    public void setPropertiesValue(String propertiesValue) {
        this.propertiesValue = propertiesValue;
    }

    @Column(name = "properties_catlog")
    public String getPropertiesCatlog() {
        return propertiesCatlog;
    }

    public void setPropertiesCatlog(String propertiesCatlog) {
        this.propertiesCatlog = propertiesCatlog;
    }

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "createtime")
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updateTime")
    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    @Column(name = "properties_desc")
    public String getPropertiesDesc() {
        return propertiesDesc;
    }

    public void setPropertiesDesc(String propertiesDesc) {
        this.propertiesDesc = propertiesDesc;
    }
}
