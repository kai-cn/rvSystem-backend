package com.workplat.file;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * 网上申报材料
 *
 * @auther:chenk
 * @createDate:2017/6/26
 */
@Entity
@Table(name = "conf_declare_att")
public class DeclareAttachment extends BaseEntity{
    public DeclareAttachment(){

    }

    public DeclareAttachment(String declareSn,String fileId,String attachmentId,String fileType){
        this.declareSn = declareSn;
        this.fileId = fileId;
        this.attachmentId = attachmentId;
        this.fileType = fileType;
    }

    private String declareId;
    private String declareSn;//申报受理号
    private String fileId; //文件id
    private String fileType;//文件格式
    private String attachmentId;//事项材料id

    private Date createDate = new Date();


    @Column(name = "declareId")
    public String getDeclareId() {
        return declareId;
    }

    public void setDeclareId(String declareId) {
        this.declareId = declareId;
    }

    @Column(name = "declareSn")
    public String getDeclareSn() {
        return declareSn;
    }

    public void setDeclareSn(String declareSn) {
        this.declareSn = declareSn;
    }

    @Column(name = "fileId")
    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }

    @Temporal(TemporalType.DATE)
    @Column(name = "createDate")
    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    @Column(name = "attachmentId")
    public String getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(String attachmentId) {
        this.attachmentId = attachmentId;
    }

    @Column(name = "fileType")
    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
}
