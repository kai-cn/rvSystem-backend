package com.workplat.file;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.*;
import java.util.Date;

/**
 * 文件管理（通用）
 * @author 张辉     E-mail:zhanghui@workplat.com
 * @package com.workplat.file.entity
 * @className Attachment
 * @date 2017年2月4日 上午9:19:43
 * @version v1.0
 * @description:
 */
@Entity
@Table(name="conf_commons_file")
public class Attachment extends BaseEntity{

	/**
	 * 创建人ID
	 */
	private String creator;

	/**
	 * 创建人DN
	 */
	private String creatorDN;

	/**
	 * 创建人所在部门
	 */
	private String creatorDept;

	/**
	 * 创建人姓名
	 */
	private String creatorName;

	/**
	 * 创建时间
	 */
	private Date createTime;

	/**
	 * 文件后缀
	 */
	private String ext;


	/**
	 * 文件名称
	 */
	private String fileName;

	/**
	 * 文件路径
	 */
	private String filePath;

	/**
	 * 临时文件路径
	 */
	private String fileTempPath;

	/**
	 * 文件大小
	 */
	private long fileSize;

	/**
	 * 文件类型
	 */
	private String fileType;

	/**
	 * 状态
	 */
	private String flag = "0";

	/**
	 * 实例ID
	 */
	private String instanceId;

	/**
	 * 排序标识
	 */
	private String tabIndex = "0";

	/**
	 * 文件名称
	 */
	private String title;

	/**
	 * 所属应用名称
	 */
	private String appName;

	/**
	 * 是否删除
	 */
	private String isDelete;


	@Column(name="creator")
	public String getCreator() {
		return creator;
	}

	public void setCreator(String creator) {
		this.creator = creator;
	}

	@Column(name="creatorDN")
	public String getCreatorDN() {
		return creatorDN;
	}

	public void setCreatorDN(String creatorDN) {
		this.creatorDN = creatorDN;
	}

	@Column(name="creatorDept")
	public String getCreatorDept() {
		return creatorDept;
	}

	public void setCreatorDept(String creatorDept) {
		this.creatorDept = creatorDept;
	}

	@Column(name="creatorName")
	public String getCreatorName() {
		return creatorName;
	}

	public void setCreatorName(String creatorName) {
		this.creatorName = creatorName;
	}

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="createTime")
	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Column(name="ext")
	public String getExt() {
		return ext;
	}

	public void setExt(String ext) {
		this.ext = ext;
	}

	@Column(name="fileName")
	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	@Column(name="filePath")
	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	@Column(name="fileSize")
	public long getFileSize() {
		return fileSize;
	}

	public void setFileSize(long fileSize) {
		this.fileSize = fileSize;
	}

	@Column(name="fileType")
	public String getFileType() {
		return fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}

	@Column(name="flag")
	public String getFlag() {
		return flag;
	}

	public void setFlag(String flag) {
		this.flag = flag;
	}

	@Column(name="instanceId")
	public String getInstanceId() {
		return instanceId;
	}

	public void setInstanceId(String instanceId) {
		this.instanceId = instanceId;
	}

	@Column(name="tabIndex")
	public String getTabIndex() {
		return tabIndex;
	}

	public void setTabIndex(String tabIndex) {
		this.tabIndex = tabIndex;
	}

	@Column(name="title")
	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	@Column(name="appName")
	public String getAppName() {
		return appName;
	}

	public void setAppName(String appName) {
		this.appName = appName;
	}

	@Column(name="isDelete")
	public String getIsDelete() {
		return isDelete;
	}

	public void setIsDelete(String isDelete) {
		this.isDelete = isDelete;
	}

	@Transient
	public String getFileTempPath() {
		return fileTempPath;
	}

	public void setFileTempPath(String fileTempPath) {
		this.fileTempPath = fileTempPath;
	}



}
