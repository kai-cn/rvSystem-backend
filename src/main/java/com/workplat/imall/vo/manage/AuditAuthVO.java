package com.workplat.imall.vo.manage;

import com.workplat.imall.entity.AgencyBase;
import lombok.Data;

import java.util.List;

@Data
public class AuditAuthVO {

    private String id;

    /**
     * 中介机构
     */
    private AgencyBase agencyBase;

    /**
     * 姓名
     */
    private String personnelName;

    /**
     * 证件类型
     */
    private String certificateType;

    /**
     * 证件号
     */
    private String certificateNumber;

    /**
     * 手机号码
     */
    private String phoneNumber;

    /**
     * 服务类型
     */
    private String serviceType;

    /**
     * 服务名称
     */
    private String serviceName;


    /**
     * 目录信息
     */
    private List<BaseInfoVO> baseInfoDirectories;

}
