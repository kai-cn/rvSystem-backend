package com.workplat.imall.vo.manage;

import com.workplat.imall.entity.AgencyBase;
import com.workplat.imall.entity.AgencyQualityAudit;
import com.workplat.imall.entity.Qualification;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class AuditQualityVO {

    private String id;

    private AgencyBase agencyBase;

    /**
     * 根资质
     */
    private Qualification parentQualification;


    /**
     * 资质证书编号
     */
    private String certificateNumber;

    /**
     * 部门
     */
    private String department;

    /**
     * 出证部门行政区划分
     */
    private String areaDivide;

    /**
     * 证书有效期
     */
    private String validityStartTime;

    /**
     * 证书有效终止日期
     */
    private String validityEndTime;


    /**
     * 业务范围
     */
    private String businessScope;

    /**
     * 收费标准
     */
    private String charges;

    /**
     * 服务承诺
     */
    private String servicePromise;


    /**
     * 子资质
     */
    private String childQualification;

    /**
     * 资质等级
     */
    private String qualificationLevel;

    /**
     * 资质等级名称
     */
    private String qualityLevelName;

    /**
     * 资质审核机关
     */
    private String zzshjg;

    /**
     * 批准文号
     */
    private String pzwh;

    /**
     * 批准时间
     */
    private Date pzsj;

    /**
     * 有效日期
     */
    private Date yxrq;

    /**
     * 状态状态 0-待审核 1-不通过  2-通过 3 过期
     */
    private Integer state = 0;

    /**
     * 删除
     */
    private Boolean deleted = false;

    /**
     * 创建时间
     */
    private Date createDate = new Date();

    /**
     * 更新时间
     */
    private Date updateDate;

    /**
     * 资质审核
     */
    private AgencyQualityAudit agencyQualityAudit;

    /**
     * 目录信息
     */
    private List<BaseInfoVO> baseInfoDirectories;

    private boolean canAudit;

}
