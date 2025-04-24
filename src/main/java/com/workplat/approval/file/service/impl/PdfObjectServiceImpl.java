package com.workplat.approval.file.service.impl;

import com.workplat.approval.file.dao.PdfObjectDao;
import com.workplat.approval.file.service.PdfObjectService;
import com.workplat.file.PdfObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class PdfObjectServiceImpl implements PdfObjectService {
	@Resource
	private PdfObjectDao pdfObjectDao;

	@Override
	public List<PdfObject> getFilesByObjectAndAttribute(String objectId, String objectType, String attributeType) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("objectType", objectType);
		params.put("attributeType", attributeType);
		params.put("objectId", objectId);
		params.put("valid", true);
		return pdfObjectDao.queryForList(params);
	}

	@Override
	public List<PdfObject> getFilesByObjectAndType(String objectId, List<String> types) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("objectId", objectId);
		params.put("in(type)", types);
		return pdfObjectDao.queryForList(params);
	}

	@Override
	public void save(PdfObject pdfObject) {
		pdfObjectDao.save(pdfObject);
	}

	@Override
	public PdfObject loadById(String id) {
		return pdfObjectDao.findLoad(id);
	}

	@Override
	public void update(PdfObject pdfObject) {
		pdfObjectDao.update(pdfObject);
	}

	@Override
	public void deleteById(String id) {
		PdfObject pdfObject = pdfObjectDao.findLoad(id);
		pdfObjectDao.remove(pdfObject);
	}

	@Override
	public List<PdfObject> getFilesByObjectId(String objectId) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("objectId", objectId);
		params.put("valid", true);
		return pdfObjectDao.queryForList(params);
	}

	@Override
	public void deleteFilesByObjectAndAttribute(String objectId, String objectType, String attributeType) {
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("objectId", objectId);
		params.put("objectType", objectType);
		params.put("attributeType", attributeType);
		params.put("valid", true);
		List<PdfObject> fileObjects = this.pdfObjectDao.queryForList(params);
		for(PdfObject pdfObject : fileObjects){
			pdfObjectDao.remove(pdfObject);
		}
	}
}
