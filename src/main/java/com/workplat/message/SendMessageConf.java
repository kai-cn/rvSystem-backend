package com.workplat.message;

import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;

/**
 * @author zjf
 * @date 2020/7/24 11:08
 */
@Entity
@Table(name = "SEND_MESSAGE_CONF")
public class SendMessageConf {


    private String id;
    /**
     * 创建时间
     */
    private Date createTime = new Date();
    /**
     * 权利事项id
     */
    private String powerBusiness;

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
     *  地址
     */
    private String address;

    /**
     * 是否删除-逻辑删除
     */
    private boolean remove = false;

    /**
     * 是否启用
     */
    private boolean start = true;

    /**
     * 受理是否发送短信
     */
    private boolean register;

    /**
     * 批准或不批准是否发送短信
     * @return
     */
    private boolean approvalState;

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

    @Column(name="powerBusiness_id")
    public String getPowerBusiness() {
        return powerBusiness;
    }

    public void setPowerBusiness(String powerBusiness) {
        this.powerBusiness = powerBusiness;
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

    @Column(name="register")
    public boolean isRegister() {
        return register;
    }

    public void setRegister(boolean register) {
        this.register = register;
    }

    @Column(name = "approval_state")
    public boolean isApprovalState() {
        return approvalState;
    }

    public void setApprovalState(boolean approvalState) {
        this.approvalState = approvalState;
    }

    @Column(name = "address")
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
