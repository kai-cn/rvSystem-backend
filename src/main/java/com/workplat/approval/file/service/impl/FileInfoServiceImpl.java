package com.workplat.approval.file.service.impl;

import com.workplat.approval.file.dao.FileInfoDao;
import com.workplat.approval.file.service.FileInfoService;
import com.workplat.file.FileInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
@Service
@Transactional
public class FileInfoServiceImpl implements FileInfoService {
	@Resource
	private FileInfoDao fileInfoDao;

	@Override
	public void save(FileInfo fileInfo) {
		fileInfo.setCreateDateTime(new Date());
		fileInfoDao.save(fileInfo);
	}

	@Override
	public FileInfo loadById(String id) {
		return fileInfoDao.load(id);
	}

}
