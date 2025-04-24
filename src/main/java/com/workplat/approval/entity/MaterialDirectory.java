package com.workplat.approval.entity;

import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * @ClassName: MaterialDirectory
 * @Description: 申请材料目录表
 * @Author: shenjh
 * @Date: 2020/9/7 15:07
 * @Version V1.0
 **/
@Entity
@Table(name = "conf_yw_file")
public class MaterialDirectory {

    private String id;
    /**
     * 部门权力业务内部ID
     */
    private PowerBusiness business;
    /**
     * 附件类型
     * 默认3原件、复印件、原件和复印件
     */
    private String fileType;
    /**
     * 材料名称
     */
    private String fileName;
    /**
     * 材料填写样本名称
     * 获取附件上传的文件名称
     */
    private String sourceName;
    /**
     * 材料填写样本附件
     * 通过该字段获取文件夹的所有文件展示，该文件夹下一般会有多个文件，展示按照文件名称升序排序
     */
    private String sourceUrl;
    /**
     * 备注
     */
    private String fileRemark;
    /**
     * 份数（纸质）
     * 填报说明：只能输入纯数字，例如1,2,3
     */
    private String pageNum;
    /**
     * 是否需要电子版
     * 是否需要电子版(TRUE：是、FALSE：否)
     */
    private String ecPage;
    /**
     * 来源渠道
     * 见代码字典“来源渠道”，单选
     */
    private String fileSource;
    /**
     * 来源渠道具体内容
     * 对来源渠道选择具体内容时，进行补充说明
     */
    private String fileSourceContent;
    /**
     * 填报须知
     */
    private String fileExplian;
    /**
     * 受理标准
     * 填报说明：填写提供相关申请材料依据
     */
    private String fileLaw;
    /**
     * 是否要件
     * 当附件类型为“申请材料目录”时，此数据项为必填项。是否要件 (TRUE：是、FALSE：否)
     */
    private String important;
    /**
     * 排序
     * 排序给申请材料目录使用的
     */
    private String sort;
    /**
     * 创建时间
     */
    private Date createDateTime = new Date();

    /**
     * 更新状态  默认新增
     */
    private String updateType = "1";

    /**
     * 材料示例
     */
    private List<PowerBusinessAnnex> annexes;

    /**
     * 审查要点
     */
    private List<AnnexCheckPoint> checkPoints;

    /**
     * 材料使用部门
     */
    private String useDept;

    /**
     * 材料分类目录
     */
    private String catalog;

    /**
     * 材料必要性（1-必要，2-非必要，3-容缺后补）
     */
    private String needed;

    /**
     * 空白表格下载连接
     */
    private String formGuid;

    /**
     * 示例样表下载链接
     */
    private String exampleGuid;

    /**
     * 来源渠道（10-申请人自备，20-政府部门核发，99-其他）
     */
    private String sourceType;

    /**
     * 纸质材料规格
     */
    private String pageFormat;

    /**
     * 实施编码
     */
    private String askCode;

    /**
     * 要求提供材料的依据
     */
    private String byLaw;

    /**
     * 材料版本唯一标识，此值在版本变更中不会改变
     */
    private String materialId;

    /**
     * 材料形式（1-纸质，2-电子，3-电子、纸质）
     */
    private String materialType;

    /**
     * 材料编码  业务办理项编码+八位流水号
     */
    private String materialCode;

    /**
     * 业务办理项编码
     */
    private String ywCode;

    /**
     * 是否实现数据共享
     */
    private Boolean dataShare = false;

    /**
     * 同步区域
     */
    private String syncAreaCode;

    /**
     * 同步部门标识
     */
    private String syncOuGuid;

    /**
     * 同步时间  同步至前置库时间
     */
    private Date syncDate;

    /**
     * 是否支持电子签章
     */
    private Boolean eFile = false;

    /**
     * 是否是签证文件
     */
    private Boolean eLicense = false;

    /**
     * 过程中是否允许补传
     */
    private Boolean supplementUpload = false;

    /**
     * 并联审批code createBy xukang 多事项当前字段一致的视为相同材料
     */
    private String parallelingCode;

    @Id
    @GeneratedValue(generator = "system-uuid")
    @GenericGenerator(name = "system-uuid", strategy = "com.workplat.approval.commons.GUIDStringGenerator")
    @Column(name = "IDYW_FILE", length = 32)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @ManyToOne
    @JoinColumn(name = "DEPT_YW_ID")
    public PowerBusiness getBusiness() {
        return business;
    }

    public void setBusiness(PowerBusiness business) {
        this.business = business;
    }

    @Column(name = "FILE_TYPE", length = 1)
    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    @Column(name = "FILE_NAME", length = 400)
    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    @Column(name = "SOURCE_FILE_NAME", length = 400)
    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    @Column(name = "SOURCE_FILE_URL", length = 400)
    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    @Column(name = "FILE_REMARK", length = 4000)
    public String getFileRemark() {
        return fileRemark;
    }

    public void setFileRemark(String fileRemark) {
        this.fileRemark = fileRemark;
    }

    @Column(name = "PAGE_NUM", length = 50)
    public String getPageNum() {
        return pageNum;
    }

    public void setPageNum(String pageNum) {
        this.pageNum = pageNum;
    }

    @Column(name = "IF_EC_PAGE", length = 5)
    public String getEcPage() {
        return ecPage;
    }

    public void setEcPage(String ecPage) {
        this.ecPage = ecPage;
    }

    @Column(name = "FILE_SOURCE", length = 1)
    public String getFileSource() {
        return fileSource;
    }

    public void setFileSource(String fileSource) {
        this.fileSource = fileSource;
    }

    @Column(name = "FILE_SOURCE_EXPLAIN", length = 400)
    public String getFileSourceContent() {
        return fileSourceContent;
    }

    public void setFileSourceContent(String fileSourceContent) {
        this.fileSourceContent = fileSourceContent;
    }

    @Column(name = "FILE_EXPLIAN", length = 400)
    public String getFileExplian() {
        return fileExplian;
    }

    public void setFileExplian(String fileExplian) {
        this.fileExplian = fileExplian;
    }

    @Column(name = "FILE_LAW", length = 4000)
    public String getFileLaw() {
        return fileLaw;
    }

    public void setFileLaw(String fileLaw) {
        this.fileLaw = fileLaw;
    }

    @Column(name = "IF_NEED", length = 5)
    public String getImportant() {
        return important;
    }

    public void setImportant(String important) {
        this.important = important;
    }

    @Column(name = "ORD", length = 32)
    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    @Column(name = "CREATE_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    public Date getCreateDateTime() {
        return createDateTime;
    }

    public void setCreateDateTime(Date createDateTime) {
        this.createDateTime = createDateTime;
    }

    @Column(name = "UPDATE_TYPE", length = 1)
    public String getUpdateType() {
        return updateType;
    }

    public void setUpdateType(String updateType) {
        this.updateType = updateType;
    }

    @OneToMany(mappedBy = "materialDirectory", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    public List<PowerBusinessAnnex> getAnnexes() {
        return annexes;
    }

    public void setAnnexes(List<PowerBusinessAnnex> annexes) {
        this.annexes = annexes;
    }

    @OneToMany(mappedBy = "material", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    public List<AnnexCheckPoint> getCheckPoints() {
        return checkPoints;
    }

    public void setCheckPoints(List<AnnexCheckPoint> checkPoints) {
        this.checkPoints = checkPoints;
    }

    @Column(name = "use_dept")
    public String getUseDept() {
        return useDept;
    }

    public void setUseDept(String useDept) {
        this.useDept = useDept;
    }

    @Column(name = "catalog")
    public String getCatalog() {
        return catalog;
    }

    public void setCatalog(String catalog) {
        this.catalog = catalog;
    }

    @Column(name = "needed")
    public String getNeeded() {
        return needed;
    }

    public void setNeeded(String needed) {
        this.needed = needed;
    }

    @Column(name = "form_guid", length = 500)
    public String getFormGuid() {
        return formGuid;
    }

    public void setFormGuid(String formGuid) {
        this.formGuid = formGuid;
    }

    @Column(name = "example_guid", length = 500)
    public String getExampleGuid() {
        return exampleGuid;
    }

    public void setExampleGuid(String exampleGuid) {
        this.exampleGuid = exampleGuid;
    }

    @Column(name = "source_type")
    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    @Column(name = "page_format")
    public String getPageFormat() {
        return pageFormat;
    }

    public void setPageFormat(String pageFormat) {
        this.pageFormat = pageFormat;
    }

    @Column(name = "ask_code")
    public String getAskCode() {
        return askCode;
    }

    public void setAskCode(String askCode) {
        this.askCode = askCode;
    }

    @Column(name = "by_law", length = 4000)
    public String getByLaw() {
        return byLaw;
    }

    public void setByLaw(String byLaw) {
        this.byLaw = byLaw;
    }

    @Column(name = "material_id")
    public String getMaterialId() {
        return materialId;
    }

    public void setMaterialId(String materialId) {
        this.materialId = materialId;
    }

    @Column(name = "material_type")
    public String getMaterialType() {
        return materialType;
    }

    public void setMaterialType(String materialType) {
        this.materialType = materialType;
    }

    @Column(name = "material_code")
    public String getMaterialCode() {
        return materialCode;
    }

    public void setMaterialCode(String materialCode) {
        this.materialCode = materialCode;
    }

    @Column(name = "yw_code")
    public String getYwCode() {
        return ywCode;
    }

    public void setYwCode(String ywCode) {
        this.ywCode = ywCode;
    }

    @Column(name = "data_share", columnDefinition = "int default 0")
    public Boolean getDataShare() {
        return dataShare;
    }

    public void setDataShare(Boolean dataShare) {
        this.dataShare = dataShare;
    }

    @Column(name = "sync_area_code")
    public String getSyncAreaCode() {
        return syncAreaCode;
    }

    public void setSyncAreaCode(String syncAreaCode) {
        this.syncAreaCode = syncAreaCode;
    }

    @Column(name = "sync_ou_guid")
    public String getSyncOuGuid() {
        return syncOuGuid;
    }

    public void setSyncOuGuid(String syncOuGuid) {
        this.syncOuGuid = syncOuGuid;
    }

    @Column(name = "sync_datetime")
    @Temporal(TemporalType.TIMESTAMP)
    public Date getSyncDate() {
        return syncDate;
    }

    public void setSyncDate(Date syncDate) {
        this.syncDate = syncDate;
    }

    @Column(name = "e_file", columnDefinition = "INT default 0")
    public Boolean geteFile() {
        return eFile;
    }

    public void seteFile(Boolean eFile) {
        this.eFile = eFile;
    }

    @Column(name = "e_license", columnDefinition = "INT default 0")
    public Boolean geteLicense() {
        return eLicense;
    }

    public void seteLicense(Boolean eLicense) {
        this.eLicense = eLicense;
    }

    @Column(name = "supplement_upload", columnDefinition = "int default 0")
    public Boolean getSupplementUpload() {
        return supplementUpload;
    }

    public void setSupplementUpload(Boolean supplementUpload) {
        this.supplementUpload = supplementUpload;
    }

    @Column(name = "parallelingCode")
    public String getParallelingCode() {
        return parallelingCode;
    }

    public void setParallelingCode(String parallelingCode) {
        this.parallelingCode = parallelingCode;
    }
}

