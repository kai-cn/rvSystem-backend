package com.workplat.file;

import com.workplat.approval.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table(name="sys_pdf_object")
public class PdfObject extends BaseEntity{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String fileId;
	
	private String originalFileId;
	/**
	 * 关联对象类型
	 */
	private String objectType;
	/**
	 * 关联对象id
	 */
	private String objectId;

    /**
     * 是否标记为需要修改文件
     */
	private String isMarked = "0";
	/**
	 * 关联对象字段类型
	 */
	private String attributeType;
	private boolean valid = true;

	/**
	 * 0买卖双方 1买方 2卖方 3都不要  签名
	 */
	private String type;

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	@Column(name="file_id",length=32)
	public String getFileId() {
		return fileId;
	}
	public void setFileId(String fileId) {
		this.fileId = fileId;
	}
	@Column(name="object_type",length=20)
	public String getObjectType() {
		return objectType;
	}
	public void setObjectType(String objectType) {
		this.objectType = objectType;
	}
	@Column(name="object_id",length=32)
	public String getObjectId() {
		return objectId;
	}
	public void setObjectId(String objectId) {
		this.objectId = objectId;
	}
	@Column(name="attribute_type",length=20)
	public String getAttributeType() {
		return attributeType;
	}
	public void setAttributeType(String attributeType) {
		this.attributeType = attributeType;
	}
	@Column(name="is_valid")
	public boolean isValid() {
		return valid;
	}
	public void setValid(boolean valid) {
		this.valid = valid;
	}
    @Column(name = "is_marked")
    public String getIsMarked() {
        return isMarked;
    }
    public void setIsMarked(String isMarked) {
        this.isMarked = isMarked;
    }
    @Column(name = "original_fileId",length=50)
	public String getOriginalFileId() {
		return originalFileId;
	}

	public void setOriginalFileId(String originalFileId) {
		this.originalFileId = originalFileId;
	}
}
