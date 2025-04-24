package com.workplat.plugins.pdfconvert.util;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Element;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.*;
import com.jacob.activeX.ActiveXComponent;
import com.jacob.com.ComThread;
import com.jacob.com.Dispatch;
import com.jacob.com.Variant;
import com.workplat.approval.commons.GUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

/**
 * @Desc pdf转换 调用MS原生方法
 * @ClassName PdfConvert
 * @Author <a href="zhanghui@workplat.com">zhanghui</a>
 * @Date 2019/9/2 15:49
 * @Version 1.0
 */
public class PdfConvertUtil {

    private static Logger logger = LoggerFactory.getLogger(PdfConvertUtil.class);

    private static String fileCenterPath = "/filecenter";
    /**
     * PDF 格式
     */
    static final int WS_FORMAT_PDF = 17;

    public static void convert(String inputFile, String outputFile) {
        logger.info("启动Word转换服务");
        long start = System.currentTimeMillis();
        ActiveXComponent app = null;
        Dispatch doc = null;
        try {
            app = new ActiveXComponent("Word.Application");
            app.setProperty("Visible", new Variant(false));
            Dispatch docs = app.getProperty("Documents").toDispatch();

            doc = Dispatch.call(docs, "Open", inputFile).toDispatch();
            logger.info("打开文档路径...{}", inputFile);
            logger.info("转换文档到PDF路径{}", outputFile);
            File tofile = new File(outputFile);
            if (tofile.exists()) {
                tofile.delete();
            }
            Dispatch.call(doc, "SaveAs", outputFile, WS_FORMAT_PDF);
            long end = System.currentTimeMillis();
            logger.info("转换完成..用时：" + (end - start) + "ms.");


        } catch (Exception e) {
            logger.error(e.getMessage());
            logger.error("========Error:文档转换失败：" + e.getMessage());
        } finally {
            Dispatch.call(doc, "Close", false);
            logger.info("关闭文档");
            if (app != null) {
                app.invoke("Quit", new Variant[]{});
            }
        }
        //如果没有这句话,winword.exe进程将不会关闭
        ComThread.Release();
    }

    /**
     * byte2file
     *
     * @param fileByte
     * @param outputFile
     * @return
     */
    public static File byte2File(byte[] fileByte, String outputFile) {
        File srcfile = new File(outputFile);
        FileOutputStream fos = null;
        BufferedOutputStream bos = null;
        try {
            fos = new FileOutputStream(srcfile);
            bos = new BufferedOutputStream(fos);
            bos.write(fileByte);
        } catch (FileNotFoundException e) {
            logger.error(e.getMessage());
        } catch (IOException e) {
            logger.error(e.getMessage());
        } finally {
            if (bos != null) {
                try {
                    bos.close();
                } catch (IOException e) {
                    logger.error(e.getMessage());
                }
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    logger.error(e.getMessage());
                }
            }
        }
        return srcfile;
    }

    /**
     * file转 byte[]
     *
     * @param file 文件
     * @return
     */
    public static byte[] file2Byte(File file) {
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            ByteArrayOutputStream bos = new ByteArrayOutputStream(1000);
            byte[] b = new byte[1000];
            int n;
            while ((n = fis.read(b)) != -1) {
                bos.write(b, 0, n);
            }
            fis.close();
            byte[] data = bos.toByteArray();
            bos.close();
            return data;
        } catch (Exception e) {
            logger.error(e.getMessage());
        }finally {
            try {
                if(fis != null){
                    fis.close();
                }
            } catch (IOException e) {
                logger.error(e.getMessage());
            }
        }
        return null;
    }


    /**
     * pdf 添加水印
     * @param sourceFile
     * @param markContent
     * @return
     */
    public static byte[] addWaterMark(byte[] sourceFile,String markContent){
        byte[] result = null;
        //读取pdf源文件
        try {
            PdfReader reader = new PdfReader(sourceFile);
            // 加完水印的文件文书
            String filePath = fileCenterPath + File.separator + new GUID().toStringBuffer().toString() + ".pdf";
            PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(filePath));

            int total = reader.getNumberOfPages() + 1;
            // 水印字体颜色设置
            PdfContentByte content;
            // 水印透明度设置
            PdfGState gs = new PdfGState();
            gs.setFillOpacity(1f);
            // 设置字体
            BaseFont base = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.EMBEDDED);
            // 循环对每页插入水印
            for (int i = 1; i < total; i++)
            {
                // 水印的起始
                content = stamper.getOverContent(i);
                Rectangle box = reader.getPageSizeWithRotation(i);

                content.setGState(gs);
                content.setFontAndSize(base, 20);
                // 开始
                content.beginText();
                // 设置颜色 默认为黑色
                content.setColorFill(BaseColor.RED);
                // 开始写入水印
                logger.debug("{}",box.getWidth());
                logger.debug("{}",box.getHeight());
                content.showTextAlignedKerned(Element.ALIGN_MIDDLE, markContent, box.getWidth() - 400, 150, 0);
                content.endText();
            }
            stamper.close();
            result = file2Byte(new File(filePath));
        }catch (Exception e){
            logger.error("pdf添加水印过程中出现异常:{}", e.getMessage());
        }
        return result;
    }
}
