package com.workplat.message;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * @author NIDAYANG
 * @ClassName SendMessageFilter
 * @Description 发送短信事项过滤表
 * @Date 2022/1/4 10:50
 * @Version 1.0.0
 **/
@Entity
@Table(name = "SEND_MESSAGE_Filter")
public class SendMessageFilter extends BaseEntity {
    /**
     * 权力项id
     */
    private String ywId;

    @Column(name = "yw_id", length = 50)
    public String getYwId() {
        return ywId;
    }

    public void setYwId(String ywId) {
        this.ywId = ywId;
    }
}
