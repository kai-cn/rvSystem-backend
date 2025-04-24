package com.workplat.approval.entity;

import javax.persistence.*;
import java.util.Date;

/**
 * @Descrption: 审查要点
 * @Author: zhanghui
 * @Data: 2018/3/20  10:24
 */
@Entity
@Table(name = "CONF_YW_FILE_CHECK_POINT")
public class AnnexCheckPoint extends BaseEntity {

    private MaterialDirectory material;

    /**
     * 审查要点内容
     */
    private String content;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 创建人
     */
    private String creatorId;

    /**
     * 创建人
     */
    private String creator;

    /**
     * 排序标志
     */
    private Integer sortId;

    @ManyToOne
    @JoinColumn(name = "material_id")
    public MaterialDirectory getMaterial() {
        return material;
    }

    public void setMaterial(MaterialDirectory material) {
        this.material = material;
    }

    @Column(name = "content",length = 2000)
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Column
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Column(name = "creatorId")
    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    @Column(name = "creator")
    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    @Column(name = "sortId")
    public Integer getSortId() {
        return sortId;
    }

    public void setSortId(Integer sortId) {
        this.sortId = sortId;
    }
}
