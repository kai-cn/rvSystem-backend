package com.workplat.approval.controller.converter;

import com.workplat.nosql.entity.FileEntity;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;

/**
 * ${DESCRIPTION}
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-27 15:07
 **/
@Service
public class FileEntityConverter {

    /**
     * 将spring的上传文件转换成mongodb的存储对象
     * @param file
     * @return
     * @throws Exception
     */
    public FileEntity convert(MultipartFile file) throws Exception{

        if(file == null || file.getBytes() == null || file.getBytes().length == 0){
            return null;
        }
        FileEntity fileEntity = new FileEntity();
        fileEntity.setContent(file.getBytes());
        fileEntity.setFileName(file.getOriginalFilename());
        fileEntity.setCreateTime(new Date());
        fileEntity.setFileType(file.getContentType());
        fileEntity.setFileSize(file.getSize());
        fileEntity.setExt(file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1, file.getOriginalFilename().length()));
        //md5校验文件唯一性
        fileEntity.setMd5(DigestUtils.md5Hex(file.getBytes()));
        return fileEntity;
    }
}
