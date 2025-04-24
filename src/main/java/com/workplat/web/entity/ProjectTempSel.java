package com.workplat.web.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * ProjectTempSel Description
 *
 * @author Alec
 * @date 2023-03-20 14:33
 */
@Entity
@Table(name = "PROJECT_TEMP_SEL")
public class ProjectTempSel {

    private String id;

    private String invitedid;

    @Id
    @Column(length = 32)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Column(name = "invitedid")
    public String getInvitedid() {
        return invitedid;
    }

    public void setInvitedid(String invitedid) {
        this.invitedid = invitedid;
    }
}
