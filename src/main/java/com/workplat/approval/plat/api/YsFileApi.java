package com.workplat.approval.plat.api;

import com.workplat.approval.controller.BaseWebController;
import com.workplat.approval.controller.converter.FileEntityConverter;
import com.workplat.approval.file.service.FileEntityService;
import com.workplat.approval.utils.ImageMarkLogoUtil;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;

/**
 * 文件上传下载
 *
 * @author RuwenZhang
 * @version 1.0.0
 * @description YsFileApi
 * @email 1442625707@qq.com
 * @since 2022/4/21 15:52
 */
@RestController
@RequestMapping("/api/plat/file")
public class YsFileApi extends BaseWebController {

    private static String MATCH_FILE_FILTER = "jpg,jpeg,png,gif,doc,docx,pdf,zip,rar,xls,xlsx,dwg,mp4,wmv,avi";

    @Autowired
    private FileEntityConverter fileEntityConverter;
    @Autowired
    private FileEntityService fileEntityService;

    /**
     * 文件下载
     *
     * @param fileId
     * @param response
     */
    @CrossOrigin
    @RequestMapping(value = "/download")
    public void download(String fileId, HttpServletResponse response, HttpServletRequest request) throws Exception {
        FileEntity fileEntity = fileEntityService.findById(fileId);
        if (fileEntity == null) {
            throw new Exception("文件不存在");
        } else {
            OutputStream os = response.getOutputStream();
            String fileName = fileEntity.getFileName();
            try {
                if (request.getHeader("User-Agent").toUpperCase().indexOf("MSIE") > 0) {
                    fileName = URLEncoder.encode(fileName, "UTF-8");
                } else {
                    fileName = new String(fileName.getBytes("UTF-8"), "ISO8859-1");
                }
            } catch (Exception e) {
                logger.error(e.getMessage());
            }
            response.setContentType("multipart/form-data");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");
            response.addHeader("Content-Length", "" + fileEntity.getFileSize());
            os.write(fileEntity.getContent());
            os.flush();
            os.close();
        }
        return;
    }

    /**
     * 文件上传
     * post
     *
     * @param file
     * @return
     */
    @CrossOrigin
    @RequestMapping(value = "/upload")
    @ResponseBody
    public GenericResult upload(@RequestParam MultipartFile file) throws Exception {

        FileEntity fileEntity = fileEntityConverter.convert(file);
        if (fileEntity == null) {
            throw new Exception("文件不能为空");
        }
        //判断文件类型是否在可上传的文件类里
        String fileName = fileEntity.getFileName();
        String fileType = fileName.substring(fileName.lastIndexOf(".") + 1, fileName.length());
        if (fileName.contains("blob")) {
            fileType = "jpg";
        }
        if (MATCH_FILE_FILTER.indexOf(fileType.toLowerCase()) < 0) {
            return FailureResult.create("系统暂不自持" + fileType + "文件类型的上传");
        }
        try {
            fileEntity = fileEntityService.create(fileEntity);
        } catch (Exception e) {
            logger.error(e.getMessage());
            return FailureResult.create("文件上传失败！" + e.getMessage());
        }
        return SuccessResult.create().setData(fileEntity);
    }

    /**
     * 图片加水印
     *
     * @param fileId
     * @param response
     */
    @RequestMapping(value = "/img/mark")
    public void mark(String fileId, String contractId, HttpServletResponse response, HttpServletRequest request) throws Exception {
        return;
    }

    /**
     * 打印图片
     *
     * @param fileIds
     * @param response
     * @param request
     * @throws Exception
     */
    @RequestMapping("/print")
    public GenericResult printImg(String fileIds, HttpServletResponse response, HttpServletRequest request) throws Exception {
        if (fileIds.contains(",")) {
            String[] f = fileIds.split(",");
            for (int i = 0; i < f.length; i++) {
                if (f[i] != null && !"".equals(f[i])) {
                    FileEntity fileEntity = fileEntityService.findById(f[i]);

                    if (fileEntity == null) {
                        throw new Exception("文件不存在");
                    } else {
                        String fileName = fileEntity.getFileName();
                        InputStream input = new ByteArrayInputStream(fileEntity.getContent());
                        ImageMarkLogoUtil.printImage(fileName, input);
                        input.close();
                    }
                }
            }
            return SuccessResult.create();
        } else {
            return FailureResult.create("打印失败", null, FailureResult.RETCODE_FAILURE);
        }
    }
}
