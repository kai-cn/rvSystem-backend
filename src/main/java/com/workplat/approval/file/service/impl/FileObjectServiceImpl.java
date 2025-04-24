package com.workplat.approval.file.service.impl;

import com.workplat.approval.file.dao.FileObjectDao;
import com.workplat.approval.file.service.FileObjectService;
import com.workplat.common.Page;
import com.workplat.file.FileObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Service
@Transactional
public class FileObjectServiceImpl implements FileObjectService {
	@Resource
	private FileObjectDao fileObjectDao;
	@Override
	public List<FileObject> getFilesByObjectAndAttribute(String objectId,
			String objectType, String attributeType) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("objectType", objectType);
		params.put("attributeType", attributeType);
		params.put("objectId", objectId);
		params.put("valid", true);
		//params.put("sort(fileInfo.createDateTime)", "asc");
		return fileObjectDao.queryForList(params);
	}

	@Override
	public void save(FileObject fileObject) {
		fileObjectDao.save(fileObject);
	}

	@Override
	public FileObject loadById(String id) {
		return fileObjectDao.findLoad(id);
	}

	@Override
	public void update(FileObject fileObject) {
		fileObjectDao.update(fileObject);
	}

	@Override
	public void deleteById(String id) {
		FileObject fileObject = loadById(id);
		fileObjectDao.remove(fileObject);
	}

	@Override
	public List<FileObject> getFilesByObjectId(String objectId) {

		Map<String, Object> params = new HashMap<String, Object>();
		params.put("objectId", objectId);
		params.put("valid", true);
		//params.put("sort(fileInfo.createDateTime)", "asc");
		return fileObjectDao.queryForList(params);
	}

	@Override
	public void deleteFilesByObjectAndAttribute(String objectId, String objectType, String attributeType) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("objectId", objectId);
		params.put("objectType", objectType);
		params.put("attributeType", attributeType);
		params.put("valid", true);
		List<FileObject> fileObjects = this.fileObjectDao.queryForList(params);
		for(FileObject fileObject : fileObjects){
			fileObjectDao.remove(fileObject);
		}
	}

	@Override
	public void deleteFileByFileId(String fileId) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("fileId", fileId);
		List<FileObject> fileObjects = this.fileObjectDao.queryForList(params);
		for(FileObject fileObject : fileObjects){
			fileObjectDao.remove(fileObject);
		}
	}

	@Override
	public List<FileObject> queryForList(Map<String, Object> map) {
		List<FileObject> fileObjects = this.fileObjectDao.queryForList(map);
		return fileObjects;
	}

	@Override
	public List<FileObject> queryForPage(Page<FileObject> page, Map<String, Object> map) {
		return fileObjectDao.queryForPage(page,map);
	}

	@Override
	public int count(Map<String, Object> map) {
		return fileObjectDao.queryForCount(map);
	}

}
