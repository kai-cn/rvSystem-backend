package com.workplat.approval.file.service;

import com.workplat.file.PdfObject;

import java.util.List;

public interface PdfObjectService {
	/**
	 * 获取某个对象某个字段的所有有效附件
	 * @param objectId
	 * @param objectType
	 * @param attributeType
	 * @return
	 */
	public List<PdfObject> getFilesByObjectAndAttribute(String objectId, String objectType, String attributeType);

	public List<PdfObject> getFilesByObjectAndType(String objectId,List<String> types);
	
	public void save(PdfObject pdfObject);
	
	public PdfObject loadById(String id);
	
	public void update(PdfObject pdfObject);
	
	public void deleteById(String id);

	public List<PdfObject> getFilesByObjectId(String objectId);

	public void deleteFilesByObjectAndAttribute(String objectId, String objectType, String attributeType);
	
}
