package com.workplat.approval.file.service;

import com.workplat.common.Page;
import com.workplat.file.FileObject;

import java.util.List;
import java.util.Map;

public interface FileObjectService {
	/**
	 * 获取某个对象某个字段的所有有效附件
	 * @param objectId
	 * @param objectType
	 * @param attributeType
	 * @return
	 */
	public List<FileObject> getFilesByObjectAndAttribute(String objectId,String objectType,String attributeType);

	public void save(FileObject fileObject);

	public FileObject loadById(String id);

	public void update(FileObject fileObject);

	public void deleteById(String id);

	public List<FileObject> getFilesByObjectId(String objectId);

	public void  deleteFilesByObjectAndAttribute(String objectId,String objectType,String attributeType);

	public void  deleteFileByFileId(String fileId);

	public List<FileObject> queryForList(Map<String,Object> map);

	public List<FileObject> queryForPage(Page<FileObject> page,Map<String, Object> map);

	public int count(Map<String, Object> map);
}
