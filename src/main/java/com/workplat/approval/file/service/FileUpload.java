package com.workplat.approval.file.service;

import com.workplat.file.FileInfo;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface FileUpload {
	/**
	 * 多附件上传
	 * @param request
	 * @return
	 */
	public List<FileInfo> uploadFiles(HttpServletRequest request,SimpleFileUploadObject uploadObject);
	/**
	 * 单附件上传
	 * @param request
	 * @return
	 */
	public FileInfo uploadFile(HttpServletRequest request,SimpleFileUploadObject uploadObject);
}
