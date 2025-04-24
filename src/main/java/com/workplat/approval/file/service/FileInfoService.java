package com.workplat.approval.file.service;

import com.workplat.file.FileInfo;

public interface FileInfoService {
	
	public void save(FileInfo fileInfo);
	
	public FileInfo loadById(String id);

}