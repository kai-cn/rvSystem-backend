package com.workplat.imall.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.List;

@Data
public class AgencyItemVO {

    private String Id;


    /**
     * 中介服务项目名称
     */
    private String serviceName;

    /**
     * 中介服务事项编码
     */
    private String serviceCode;

    /**
     * 对应部门
     */
    private String deptName;

    /**
     * 服务类型
     */
    private String serviceType;

    /**
     * 涉及行政事项
     */
    private String itemName;




    /**
     * 依据Id
     */
    @JsonIgnore
    private String policybasisId;

    /**
     * 资金来源
     */
    private String moneySource;

    /**
     * 设立依据说明
     */
    private String policyBasisRemark;

    /**
     * 法律依据
     */
    private List<PolicyBasisVO> policyBasisVOS;

    /**
     * 行政事项
     */
    private List<PowerItemVO> powerItemVOS;

    /**
     * 关联服务
     */
    private QualificationVO qualificationVO;

    /**
     * 发布时间
     */
    private String releaseTime;

    /**
     * 服务内容
     */
    private String useLevelContents;

    /**
     * 服务结果
     */
    private String serviceResults;

    /**
     * 时限要求
     */
    private String timeLimitRequires;

    /**
     * 时限说明
     */
    private String timeLimitExplains;

    /**
     * 价格管理方式
     */
    private String priceControls;

    /**
     * 行使层级
     */
    private String useLevels;

    /**
     * 备注
     */
    private String remarks;


    /**
     * 资质层级代码（0001 0001 0001）
     */
    private String levelCode;


}
