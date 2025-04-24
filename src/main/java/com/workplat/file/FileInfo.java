package com.workplat.file;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Table(name="sys_file")
public class FileInfo extends BaseEntity{

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;
	private String fileName;
	private String fileType;
	private String filePath;
	private String createPersonId;
	private String createPersonType;
	private String createPersonName;
	private Date createDateTime;
	private long fileSize;
	private boolean encrypt = false;
	private boolean zip = false;
	@Column(name="file_name")
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	@Column(name="file_type",length=20)
	public String getFileType() {
		return fileType;
	}
	public void setFileType(String fileType) {
		this.fileType = fileType;
	}
	@Column(name="file_path")
	public String getFilePath() {
		return filePath;
	}
	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}
	@Column(name="create_personid",length=32)
	public String getCreatePersonId() {
		return createPersonId;
	}
	public void setCreatePersonId(String createPersonId) {
		this.createPersonId = createPersonId;
	}
	@Column(name="create_persontype",length=10)
	public String getCreatePersonType() {
		return createPersonType;
	}
	public void setCreatePersonType(String createPersonType) {
		this.createPersonType = createPersonType;
	}
	@Column(name="create_personname",length=30)
	public String getCreatePersonName() {
		return createPersonName;
	}
	public void setCreatePersonName(String createPersonName) {
		this.createPersonName = createPersonName;
	}
	@Column(name="create_datetime")
	public Date getCreateDateTime() {
		return createDateTime;
	}
	public void setCreateDateTime(Date createDateTime) {
		this.createDateTime = createDateTime;
	}
	@Column(name="file_size")
	public long getFileSize() {
		return fileSize;
	}
	public void setFileSize(long fileSize) {
		this.fileSize = fileSize;
	}
	@Column(name="is_encrypt")
	public boolean isEncrypt() {
		return encrypt;
	}
	public void setEncrypt(boolean encrypt) {
		this.encrypt = encrypt;
	}
	@Column(name="is_zip")
	public boolean isZip() {
		return zip;
	}
	public void setZip(boolean zip) {
		this.zip = zip;
	}
}
