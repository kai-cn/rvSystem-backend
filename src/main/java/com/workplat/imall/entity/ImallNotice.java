package com.workplat.imall.entity;

import com.workplat.approval.entity.BaseEntity;
import com.workplat.approval.entity.Bureau;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * @author CSpy(陈宇鹏)
 * Create Time: 2020/2/20 13:53
 * Description:
 */
@Entity
@Table(name = "imall_notice_info")
public class ImallNotice extends BaseEntity {

    /**
     * 公告名称
     */
    private String title;

    /**
     * 公告内容
     */
    private String content;

    /**
     * 创建日期
     */
    private Date createDate = new Date();

    /**
     * 结束日期
     */
    private Date endDate;

    /**
     * 是否删除
     */
    private Boolean deleted = false;

    /**
     * 发布机关
     */
    private Bureau publisher;

    /**
     * 公告类型
     */
    private String type;

    /**
     * 附件
     */
    private List<ImallNoticeFile> noticeFiles;



    @Column
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Column(name = "content", columnDefinition = "CLOB")
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Column
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column
    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    @Column
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @ManyToOne
    @JoinColumn(name = "bureau_id")
    public Bureau getPublisher() {
        return publisher;
    }

    public void setPublisher(Bureau publisher) {
        this.publisher = publisher;
    }

    @Column
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @OneToMany(mappedBy = "notice", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    public List<ImallNoticeFile> getNoticeFiles() {
        return noticeFiles;
    }

    public void setNoticeFiles(List<ImallNoticeFile> noticeFiles) {
        this.noticeFiles = noticeFiles;
    }
}
