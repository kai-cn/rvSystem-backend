package com.workplat.approval.file.service;

import com.workplat.file.FileInfo;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface FileDownload {

	public void download(HttpServletRequest request, HttpServletResponse response,FileInfo fileInfo);
}
