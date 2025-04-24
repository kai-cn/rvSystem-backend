package com.workplat.approval.file.service.impl;

import com.workplat.approval.file.service.FileDownload;
import com.workplat.file.FileInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
@Service(value="simpleFileDownload")
@Transactional
public class SimpleFileDownload implements FileDownload {

	@Override
	public void download(HttpServletRequest request, HttpServletResponse response,FileInfo fileInfo) {
		String fileName = fileInfo.getFileName();
		try{
			if (request.getHeader("User-Agent").toUpperCase().indexOf("MSIE") > 0) {
				fileName = URLEncoder.encode(fileName, "UTF-8");
			} else {
				fileName = new String(fileName.getBytes("UTF-8"), "ISO8859-1");
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		String filePath = fileInfo.getFilePath();
		response.setCharacterEncoding("utf-8");
	    response.setContentType("multipart/form-data");
	    response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName+"\"");
	    response.addHeader("Content-Length", "" + fileInfo.getFileSize());
	    InputStream inputStream = null;
	    OutputStream os = null;
	    try {
	        //打开本地文件流
	        inputStream = new FileInputStream(filePath);
	        //激活下载操作
	        os = response.getOutputStream();
	        //循环写入输出流
	        byte[] b = new byte[2048];
	        int length;
	        while ((length = inputStream.read(b)) > 0) {
	            os.write(b, 0, length);
	        }
	        // 这里主要关闭。
	        os.close();
	        inputStream.close();
	    } catch (Exception e){
	        e.printStackTrace();
	    }finally{
	    	if(inputStream!=null){
	    		try {
					inputStream.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
	    	}
	    	if(os!=null){
	    		try {
					os.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
	    	}
	    }
	}

}
