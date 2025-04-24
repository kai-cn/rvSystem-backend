package com.workplat.direct.util;

import com.aspose.words.Document;
import com.aspose.words.SaveFormat;
import com.google.common.collect.Maps;
import com.workplat.imall.vo.BusinessNoticeDetailVO;
import com.workplat.plugins.pdfconvert.util.PdfConvertUtil;
import com.workplat.plugins.signature.util.Word2PdfUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * @author jim.lv
 * @program: approval
 * @description:
 * @date 2021-12-24 10:38:52
 */
public class ImallDFUtil {

    Logger logger = LoggerFactory.getLogger(ImallDFUtil.class);

    public byte[]  downloadPDF(BusinessNoticeDetailVO businessNoticeDetailVO,HttpServletResponse response){
        String purchaseNumber = businessNoticeDetailVO.getPurchaseNumber();
        Map<String, Object> params = getDataParam(businessNoticeDetailVO);
        String templateFilePath = this.getClass().getClassLoader().getResource("中介超市中选通知书.docx").getPath();
        File file = new File(templateFilePath);
        byte[] content = PdfConvertUtil.file2Byte(file);
        String outputFile = File.separator + "temp" + File.separator + "通知书" + purchaseNumber + ".docx";
        String outputFileTemp = File.separator + "temp" + File.separator + "通知书" + purchaseNumber + "-" + "1" + ".docx";
        String outputPDFFile = File.separator + "temp" + File.separator + "通知书" + purchaseNumber + ".pdf";
        InputStream is = null;
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        try {
            is = new ByteArrayInputStream(content);
            fos = new FileOutputStream(outputFile);
            bos = new BufferedOutputStream(fos);
            bos.write(content);
            if (!Word2PdfUtils.getLicense()) {
                throw new RuntimeException("aspose未获取到授权信息");
            }
            Document document = new Document(outputFile);
            params.forEach((k, v) -> {
                try {
                    document.getRange().replace(k, replaceBlank(v == null ? "" : v.toString()) + "", true, false);
                } catch (Exception e) {
                    logger.error("下载通知书失败:{}",e.getMessage());
                }
            });
            document.save(outputFileTemp);
            try {
                File pdfFile = new File(outputPDFFile); // 新建一个空白pdf文档
                FileOutputStream os = new FileOutputStream(pdfFile);
                Document doc = new Document(outputFileTemp); // Address是将要被转化的word文档
                doc.save(os, SaveFormat.PDF);
            } catch (Exception e) {
                logger.error("文档转换失败:{}",e.getMessage());
            }
            File filePdf = new File(outputPDFFile);
            byte[] result = PdfConvertUtil.file2Byte(filePdf);
            return result;
        } catch (Exception e) {
            logger.error("下载通知书失败:{}",e.getMessage());
        } finally {
            try {
                bos.close();
                fos.close();
                is.close();
            } catch (Exception e) {
                logger.error("关闭流异常:{}",e.getMessage());
            }
        }
        return null;
    }

    private Map<String, Object> getDataParam(BusinessNoticeDetailVO businessNoticeDetailVO) {
        Map<String, Object> dataParam = Maps.newHashMap();
        dataParam.put("#agencyName", businessNoticeDetailVO.getAgencyName());
        dataParam.put("#projectOwner", businessNoticeDetailVO.getProjectOwner());
        dataParam.put("#agencyItemName", businessNoticeDetailVO.getAgencyItemName());
        dataParam.put("#purchaseNumber", businessNoticeDetailVO.getPurchaseNumber());
        dataParam.put("#selectionMode", businessNoticeDetailVO.getSelectionMode());
        dataParam.put("#serviceAmount", businessNoticeDetailVO.getServiceAmount());
        dataParam.put("#year", DateTime.now().getYear());
        dataParam.put("#mouth", DateTime.now().getMonthOfYear());
        dataParam.put("#day", DateTime.now().getDayOfMonth());
        return dataParam;
    }

    private void download(byte[] result,HttpServletResponse response){
        OutputStream os  = null;
        try{
            os = response.getOutputStream();
            response.setContentType("multipart/form-data");
            //2.设置文件头：最后一个参数是设置下载文件名(假如我们叫a.pdf)
            response.setHeader("Content-Disposition", "attachment;filename="+System.currentTimeMillis()+".pdf");
            os.write(result);
        } catch (Exception e){
            logger.error("下载时发生异常:{}",e.getMessage());
        } finally {
            try {
                if(os != null){
                    os.flush();
                    os.close();
                }
            } catch (Exception e){
                logger.error("关闭流发生异常:{}",e.getMessage());
            }
        }
    }

    public static String replaceBlank(String str) {
        String dest = "";
        if (str != null) {
            Pattern p = Pattern.compile("\\s*|\t|\r|\n");
            Matcher m = p.matcher(str);
            dest = m.replaceAll("");
        }
        return dest;
    }

}
