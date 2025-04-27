package com.workplat.approval.imall.vo;

import com.alibaba.fastjson.JSONObject;
import com.workplat.imall.vo.AgencyAnnexVO;
import com.workplat.imall.vo.AgencyBaseVO;
import com.workplat.imall.vo.AgencyMaterialDirectoryVO;
import com.workplat.imall.vo.QualificationVO;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.NotBlank;

import java.util.Date;
import java.util.List;

@Data
public class AgencyQualificationVOYs {
    private String id;

    /**
     * 资质等级
     */
    private String grade;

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
     * 状态状态
     * 是否通过（0等待审核，1审核通过，2审核不通过）
     * 变更：增加‘3’已过期，‘4’已停用等状态；2023-07-25变更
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
     * 资质类型
     */
    @NotBlank(message = "资质类型不能为空")
    private String levelCode;


    /**
     * 资质证书编号
     */
    @NotBlank(message = "资质证书编号不能为空")
    @Length(max = 255,message = "资质证书编号太长")
    private String certificateNumber;

    /**
     * 部门
     */
    @NotBlank(message = "出证部门不能为空")
    @Length(max = 127,message = "出证部门太长")
    private String department;

    /**
     * 出证部门行政区划分
     */
    @NotBlank(message = "出证部门行政区划分不能为空")
    private String areaDivide;

    /**
     * 证书有效期
     */
    @NotBlank(message = "证书有效期起不能为空")
    private String validityStartTime;

    /**
     * 证书有效终止日期
     */
    @NotBlank(message = "证书有效期止不能为空")
    private String validityEndTime;

    /**
     * 业务范围
     */
    @NotBlank(message = "业务范围不能为空")
    @Length(max = 127,message = "业务范围太长")
    private String businessScope;

    /**
     * 收费标准
     */
    @Length(max = 127,message = "收费标准太长")
    private String charges;

    /**
     * 服务承诺
     */
    @Length(max = 127,message = "服务承诺太长")
    private String servicePromise;


    /**
     * 保存资质
     */
    private String childQualification;

    /**
     * 企业名称
     */
    private String agencyName;

    /**
     * 资质类型(名称)
     */
    private String qualityName;

    /**
     * 资质说明
     */
    private String requireExplain;

    /**
     * 根资质
     */
    private QualificationVO qualificationVO;

    /**
     * 目录集合
     */
    private List<AgencyMaterialDirectoryVO> agencyMaterialDirectoryVOS;

    /**
     * 对应机构信息
     */
    private AgencyBaseVO agencyBaseVO;

    /**
     * 资质等级（1,2,3,4...）
     */
    @NotBlank(message = "资质等级不能为空")
    private String qualificationLevel;

    /**
     * 资质等级（甲级，乙级，丙级，丁级...）
     */
    private String qualificationLevelName;

    /**
     * 是否需要补全信息（0:否，1:是）
     */
    private String completion = "0";

    /***************展示字段***************/

    /**
     * 材料集合（查看资质详情时方便展示使用）
     */
    List<AgencyAnnexVO>agencyAnnexVOS;

    /**
     * 封装资质成json（详情时展示使用）
     */
    private JSONObject childQualificationJson;

    /****************用于逻辑操作**********/
    /**
     * 中介机构id
     */
    private String agencyId;
}
