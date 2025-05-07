package com.workplat.approval.controller.api;

import com.ruoyi.framework.aspectj.lang.annotation.Anonymous;
import com.workplat.approval.controller.BaseApiController;
import com.workplat.approval.controller.converter.FileEntityConverter;
import com.workplat.approval.exception.BusinessException;
import com.workplat.approval.file.service.FileEntityService;
import com.workplat.approval.file.service.FileObjectService;
import com.workplat.approval.utils.ImageMarkLogoUtil;
import com.workplat.nosql.entity.FileEntity;
import com.workplat.plugins.signature.util.BASE64DecodedMultipartFile;
import com.workplat.restapi.model.FailureResult;
import com.workplat.restapi.model.GenericResult;
import com.workplat.restapi.model.SuccessResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sun.misc.BASE64Decoder;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 文件上传下载统一处理
 *
 * @author <a href='zhanghui@workplat.com'>张辉</a>
 * @create 2017-06-27 14:57
 **/
@Controller
@RequestMapping("/api/attachment")
public class AttachmentApi extends BaseApiController {
    @Autowired
    private FileEntityConverter fileEntityConverter;
    @Autowired
    private FileEntityService fileEntityService;
    @Resource
    private FileObjectService fileObjectService;


    private static String MATCH_FILE_FILTER = "jpg,jpeg,png,gif,doc,docx,pdf,zip,rar,xls,xlsx,dwg,mp4,wmv,avi";

    /**
     * 文件上传
     *
     * @param file
     * @return
     */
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
        // TODO 临时解决高拍仪照片没有文件类型无法上传问题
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
            return FailureResult.create("文件上传失败！"+e.getMessage());
        }
        return SuccessResult.create().setData(fileEntity);
    }

    /**
     * 文件下载
     *
     * @param fileId
     * @param response
     */
    @Anonymous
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
            //2.设置文件头：最后一个参数是设置下载文件名(假如我们叫a.pdf)
            response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");
            response.addHeader("Content-Length", "" + fileEntity.getFileSize());
            os.write(fileEntity.getContent());
            os.flush();
            os.close();
        }
        return;
    }

    /**
     * 文件下载
     *
     * @param fileId
     * @param response
     */
    @RequestMapping(value = "/pdf/download")
    @CrossOrigin
    public void pdfDownload(String fileId, HttpServletResponse response, HttpServletRequest request) throws Exception {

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

            response.setContentType("application/pdf");
            response.setCharacterEncoding("utf-8");
            //2.设置文件头：最后一个参数是设置下载文件名(假如我们叫a.pdf)
            response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");
            response.addHeader("Content-Length", "" + fileEntity.getFileSize());
            os.write(fileEntity.getContent());
            os.flush();
            os.close();
        }
        return;
    }


    /**
     * 图片加水印
     *
     * @param fileId
     * @param response
     */
    @RequestMapping(value = "/img/mark")
    public void mark(String fileId, String contractId, HttpServletResponse response, HttpServletRequest request) throws Exception {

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
            //2.设置文件头：最后一个参数是设置下载文件名(假如我们叫a.pdf)
            response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");

            response.addHeader("Content-Length", "" + fileEntity.getFileSize());
            os.write(fileEntity.getContent());

            os.flush();
            os.close();
        }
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

    /**
     * 删除证照
     *
     * @param id
     * @return
     */
    @RequestMapping(value = "/delete/{id}")
    @ResponseBody
    public GenericResult delFile(@PathVariable("id") String id) {
        fileEntityService.delete(id);
        return SuccessResult.create();
    }

    /**
     * pdf在线预览
     * @param fileId
     * @param model
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/pdf/view/{fileId}")
    public GenericResult viewPdf(@PathVariable String fileId, Model model) {
        Map<String, Object> resultMap = new LinkedHashMap<>();
        FileEntity fileEntity = fileEntityService.findById(fileId);
        if (fileEntity == null) {
            throw new BusinessException("未找到对应文件");
        }
        resultMap.put("file", fileEntity);
        return SuccessResult.create().setData(resultMap);
//        return "/plugins/pdf_view";
    }


    /**
     * 文件上传
     *
     * @param request
     * @return
     * @throws Exception
     */
    @RequestMapping(value = "/upload/base64")
    @ResponseBody
    public GenericResult uploadBase64(HttpServletRequest request) throws Exception {

        String base64Str = request.getParameter("base64Str");
        MultipartFile file = base64Convert(base64Str);

        FileEntity fileEntity = fileEntityConverter.convert(file);
        //判断文件类型是否在可上传的文件类里
        String fileName = fileEntity.getFileName();
        String fileType = fileName.substring(fileName.lastIndexOf(".") + 1, fileName.length());
        // TODO 临时解决高拍仪照片没有文件类型无法上传问题
        if (fileName.contains("blob")) {
            fileType = "jpg";
        }
        if (MATCH_FILE_FILTER.indexOf(fileType.toLowerCase()) < 0) {
            return FailureResult.create("系统暂不自持" + fileType + "文件类型的上传");
        }
        if (fileEntity == null) {
            throw new Exception("文件不能为空");
        }
        try {
            fileEntity = fileEntityService.create(fileEntity);
        } catch (Exception e) {
            logger.error(e.getMessage());
        }

        return SuccessResult.create().setData(fileEntity);
    }

    public MultipartFile base64Convert(String base64) {
        try {
            String[] baseStr = base64.split(",");

            BASE64Decoder decoder = new BASE64Decoder();
            byte[] b = new byte[0];
            b = decoder.decodeBuffer(baseStr[1]);

            for (int i = 0; i < b.length; ++i) {
                if (b[i] < 0) {
                    b[i] += 256;
                }
            }
            return new BASE64DecodedMultipartFile(b, baseStr[0]);
        } catch (IOException e) {
            return null;
        }
    }
}
