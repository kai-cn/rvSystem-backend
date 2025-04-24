package com.workplat.imall.entity;

import com.workplat.basic.entity.BasicEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.util.Date;

/**
 * @Desc 中介机构主题目录
 * @ClassName AgencyThemeCatalog
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2021/7/1213:26
 * @Version 1.0
 */
@Getter
@Setter
@Entity
@Table(name = "agency_theme_catalog")
public class ThemeCatalog extends BasicEntity {

    /**
     * 主题目录
     */
    @Column(name = "catalog_name")
    private String catalogName;

    /**
     * 描述信息
     */
    @Column(name = "describe")
    private String describe;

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
