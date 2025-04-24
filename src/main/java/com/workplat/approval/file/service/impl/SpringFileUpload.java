package com.workplat.approval.file.service.impl;

import com.workplat.approval.file.service.FileInfoService;
import com.workplat.approval.file.service.FileUpload;
import com.workplat.approval.file.service.SimpleFileUploadObject;
import com.workplat.file.FileInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
/**
 * springmvc实现的文件上传
 *
 */
@Service(value="springFileUpload")
@Transactional
public class SpringFileUpload implements FileUpload {
	@Resource
	private FileInfoService fileInfoService;
	@Override
	public List<FileInfo> uploadFiles(HttpServletRequest request,SimpleFileUploadObject uploadObject) {
		List<FileInfo> fileInfos = null;
		try{
			fileInfos = new ArrayList<FileInfo>();
			MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest)request;
			Iterator<String> it = multipartRequest.getFileNames();
			if(it.hasNext()){
				List<MultipartFile> multipartFiles = multipartRequest.getFiles(it.next());
				for(MultipartFile multipartFile:multipartFiles){
					if(multipartFile!=null&&!multipartFile.isEmpty()){
						String originalFilename = multipartFile.getOriginalFilename();
						String newFileName = FileUtils.getRandomFileName(originalFilename);
						String fileType = multipartFile.getContentType();
						fileType = FileUtils.getFileTypeBySpring(fileType);
						String filePath = FileUtils.getRandomFilePath()+newFileName;
						long fileSize = multipartFile.getSize();
						multipartFile.transferTo(new File(filePath));
						FileInfo fileInfo = new FileInfo();
						fileInfo.setFileName(originalFilename);
						fileInfo.setFilePath(filePath);
						fileInfo.setFileType(fileType);
						fileInfo.setCreatePersonId(uploadObject.getObjectId());
						fileInfo.setCreatePersonType(uploadObject.getObjectType());
						fileInfo.setCreatePersonName(uploadObject.getObjectName());
						fileInfo.setCreateDateTime(new Date());
						fileInfo.setFileSize(fileSize);
						fileInfoService.save(fileInfo);
						fileInfos.add(fileInfo);
					}
				}
			}
		}catch(Exception e){
			e.printStackTrace();
			return fileInfos;
		}
		return fileInfos;
	}

	@Override
	public FileInfo uploadFile(HttpServletRequest request,SimpleFileUploadObject uploadObject){
		FileInfo fileInfo = null;
		try{
			MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest)request;
			MultipartFile multipartFile = null;
			Iterator<String> it = multipartRequest.getFileNames();
			if(it.hasNext()){
				multipartFile = multipartRequest.getFile(it.next());
			}
			if(multipartFile!=null&&!multipartFile.isEmpty()){
				String originalFilename = multipartFile.getOriginalFilename();
				String newFileName = FileUtils.getRandomFileName(originalFilename);
				String fileType = multipartFile.getContentType();
				fileType = FileUtils.getFileTypeBySpring(fileType);
				String filePath = FileUtils.getRandomFilePath()+newFileName;
				long fileSize = multipartFile.getSize();
				multipartFile.transferTo(new File(filePath));
				fileInfo = new FileInfo();
				fileInfo.setFileName(originalFilename);
				fileInfo.setFilePath(filePath);
				fileInfo.setFileType(fileType);
				fileInfo.setCreatePersonId(uploadObject.getObjectId());
				fileInfo.setCreatePersonType(uploadObject.getObjectType());
				fileInfo.setCreatePersonName(uploadObject.getObjectName());
				fileInfo.setFileSize(fileSize);
				fileInfoService.save(fileInfo);
			}
		}catch(Exception e){
			e.printStackTrace();
			return fileInfo;
		}
		return fileInfo;
	}

}
