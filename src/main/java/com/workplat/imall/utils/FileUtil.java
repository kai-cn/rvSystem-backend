package com.workplat.imall.utils;

import com.workplat.approval.file.service.FileEntityService;
import com.workplat.imall.entity.AgencyAnnex;
import com.workplat.imall.vo.AgencyAnnexVO;
import com.workplat.nosql.entity.FileEntity;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import sun.misc.BASE64Decoder;

import java.io.IOException;
import java.util.Date;

@Component
public class FileUtil {

    @Autowired
    private FileEntityService fileEntityService;


    public FileEntity saveFile(AgencyAnnexVO agencyAnnexVO) {
        FileEntity fileEntity = null;
        if(StringUtils.isNotBlank(agencyAnnexVO.getFileBase64())){
            String base64String = java.net.URLDecoder.decode(agencyAnnexVO.getFileBase64());
            MultipartFile file = base64Convert(base64String);
            // 文件
            fileEntity = new FileEntity();
            fileEntity.setFileType(file.getContentType());
            fileEntity.setCreateTime(new Date());
            fileEntity.setFileName(agencyAnnexVO.getFileName());
            fileEntity.setFileSize(file.getSize());
            try {
                fileEntity.setContent(file.getBytes());
            } catch (IOException e) {
                e.printStackTrace();
            }
            fileEntityService.create(fileEntity);
        }
        return fileEntity;
    }

    /**
     * 保存文件通用方法
     * @param agencyAnnex 中介机构上传文件信息
     * @param imgBase64    上传的base64
     * @return
     */
    public FileEntity saveFile(AgencyAnnex agencyAnnex,String imgBase64) {
        FileEntity fileEntity = null;
        if(StringUtils.isNotBlank(imgBase64)){
            String base64String = java.net.URLDecoder.decode(imgBase64);
            MultipartFile file = base64Convert(base64String);
            // 文件
            fileEntity = new FileEntity();
            fileEntity.setFileType(file.getContentType());
            fileEntity.setCreateTime(new Date());
            fileEntity.setFileName(agencyAnnex.getFileName());
            fileEntity.setFileSize(file.getSize());
            try {
                fileEntity.setContent(file.getBytes());
            } catch (IOException e) {
                e.printStackTrace();
            }
            fileEntityService.create(fileEntity);
        }
        return fileEntity;
    }

    public FileEntity saveFile(String fileBase64,String fileName) {
        FileEntity fileEntity = null;
        if(StringUtils.isNotBlank(fileBase64)){
            String base64String = java.net.URLDecoder.decode(fileBase64);
            MultipartFile file = base64Convert(base64String);
            // 文件
            fileEntity = new FileEntity();
            fileEntity.setFileType(file.getContentType());
            fileEntity.setCreateTime(new Date());
            fileEntity.setFileName(fileName);
            fileEntity.setFileSize(file.getSize());
            try {
                fileEntity.setContent(file.getBytes());
            } catch (IOException e) {
                e.printStackTrace();
            }
            fileEntityService.create(fileEntity);
        }
        return fileEntity;
    }

    public MultipartFile base64Convert(String base64) {
        try {
            String[] baseStr = base64.split(",");

            BASE64Decoder decoder = new BASE64Decoder();
            byte[] b = new byte[0];
            b = decoder.decodeBuffer(baseStr[1]);

            for(int i = 0; i < b.length; ++i) {
                if (b[i] < 0) {
                    b[i] += 256;
                }
            }

            return new BASE64DecodedMultipartFile(b, baseStr[0]);
        } catch (IOException e) {
            return null;
        }
    }

    public void fileDelete(String fileId){
        fileEntityService.delete(fileId);
    }

    /**
     * 查询图片服务器上的图片
     * @param fileId
     * @return
     */
    public FileEntity findFileById(String fileId){
        return fileEntityService.findById(fileId);
    }

}
