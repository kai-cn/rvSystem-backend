package com.workplat.approval.entity;

import javax.persistence.*;
import java.util.Date;

/**
 * 委办局信息
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-14 14:11
 **/
@Entity
@Table(name = "conf_bureau")
public class Bureau {

    /**
     * 部门ID
     */
    private String id;

    /**
     * 上级部门ID
     */
    private String parentId;

    /**
     * 机构名称
     */
    private String bureauName;

    /**
     * 机构简称
     */
    private String bureauShortName;

    /**
     * 所属行政区划代码
     */
    private String areaCode;

    /**
     * 是否垂直管理
     */
    private boolean cg = false;

    /**
     * 排序标识
     */
    private Integer sortId;

    /**
     * 是否禁用
     */
    private boolean disabled = false;

    /**
     * 同步标志
     */
    private String syncSign;

    /**
     * 同步时间
     */
    private Date syncDate;

    /**
     * 同步错误描述
     */
    private String syncErrorDesc;

    /**
     * 取书标识
     */
    private String updateSign;

    /**
     * 取数时间
     */
    private Date updateTime;

    /**
     * 取数据错误描述
     */
    private String updateErrorDesc;

    /**
     * 是否进驻中心
     */
    private boolean enterCenter = false;

    /**
     * 社会信用统一代码
     */
    private String orgCode;

    /**
     * 中介机构Id
     */

    private String agencyId;


    @Id
    @Column(name = "IDORG")
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Column(name = "IDPARENTORG")
    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }


    @Column(name = "ORGNAME")
    public String getBureauName() {
        return bureauName;
    }

    public void setBureauName(String bureauName) {
        this.bureauName = bureauName;
    }

    @Column(name = "ORGSHORTNAME")
    public String getBureauShortName() {
        return bureauShortName;
    }

    public void setBureauShortName(String bureauShortName) {
        this.bureauShortName = bureauShortName;
    }

    @Column(name = "IDAREA_CODE")
    public String getAreaCode() {
        return areaCode;
    }

    public void setAreaCode(String areaCode) {
        this.areaCode = areaCode;
    }

    @Column(name = "ord")
    public Integer getSortId() {
        return sortId;
    }

    public void setSortId(Integer sortId) {
        this.sortId = sortId;
    }

    @Column(name = "isdisabled")
    public boolean isDisabled() {
        return disabled;
    }

    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }

    @Column(name="if_cg")
    public boolean isCg() {
        return cg;
    }

    public void setCg(boolean cg) {
        this.cg = cg;
    }

    @Column(name = "sync_sign")
    public String getSyncSign() {
        return syncSign;
    }

    public void setSyncSign(String syncSign) {
        this.syncSign = syncSign;
    }

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "sync_date")
    public Date getSyncDate() {
        return syncDate;
    }

    public void setSyncDate(Date syncDate) {
        this.syncDate = syncDate;
    }

    @Column(name = "sync_error_desc")
    public String getSyncErrorDesc() {
        return syncErrorDesc;
    }

    public void setSyncErrorDesc(String syncErrorDesc) {
        this.syncErrorDesc = syncErrorDesc;
    }

    @Column(name = "update_sign")
    public String getUpdateSign() {
        return updateSign;
    }

    public void setUpdateSign(String updateSign) {
        this.updateSign = updateSign;
    }

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "update_date")
    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    @Column(name = "update_error_desc")
    public String getUpdateErrorDesc() {
        return updateErrorDesc;
    }

    public void setUpdateErrorDesc(String updateErrorDesc) {
        this.updateErrorDesc = updateErrorDesc;
    }

    @Column(name = "is_enter_center")
    public boolean isEnterCenter() {
        return enterCenter;
    }

    public void setEnterCenter(boolean enterCenter) {
        this.enterCenter = enterCenter;
    }

    @Column(name = "org_code")
    public String getOrgCode() {
        return orgCode;
    }

    public void setOrgCode(String orgCode) {
        this.orgCode = orgCode;
    }

    @Column(name = "agency_id")
    public String getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(String agencyId) {
        this.agencyId = agencyId;
    }
}
