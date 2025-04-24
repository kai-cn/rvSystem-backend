package com.workplat.message;

import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zhangjiafeng
 * @date 2020/9/11 16:27
 */
@Entity
@Table(name = "SEND_MORE_MSG")
public class SendMoreMsg {



    private String id;
    /**
     * 创建时间
     */
    private Date createTime = new Date();

    /**
     * 事项名称
     */
    private String businessName;

    /**
     * 数据字典项-编号
     * 1 跳过发送短信的过程
     */
    private String messageType = "1";


    /**
     * 是否删除-逻辑删除
     */
    private boolean remove = false;

    /**
     * 是否启用
     */
    private boolean start = true;


    /**
     *
     * 是否发送多条短信
     * @return
     */
    private boolean sendTwo;

    /**
     * 多发短信的短信模板号
     * @return
     */
    private String templeteCode;

    /**
     * 证照目录名称
     */
    private String licenseName;



    @Id
    @GeneratedValue(generator = "system-uuid")
    @GenericGenerator(name = "system-uuid", strategy = "com.workplat.approval.commons.GUIDStringGenerator")
    @Column(name = "id", length = 32)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Column(name="createTime")
    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }



    @Column(name="powerBusiness_name")
    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    @Column(name="message_type")
    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    @Column(name="isdelete")
    public boolean isRemove() {
        return remove;
    }

    public void setRemove(boolean remove) {
        this.remove = remove;
    }


    @Column(name="isstart")
    public boolean isStart() {
        return start;
    }

    public void setStart(boolean start) {
        this.start = start;
    }


    @Column(name = "send_two")
    public boolean isSendTwo() {
        return sendTwo;
    }

    public void setSendTwo(boolean sendTwo) {
        this.sendTwo = sendTwo;
    }

    @Column(name = "templete_code")
    public String getTempleteCode() {
        return templeteCode;
    }

    public void setTempleteCode(String templeteCode) {
        this.templeteCode = templeteCode;
    }

    @Column(name = "licenseName")
    public String getLicenseName() {
        return licenseName;
    }

    public void setLicenseName(String licenseName) {
        this.licenseName = licenseName;
    }
}
