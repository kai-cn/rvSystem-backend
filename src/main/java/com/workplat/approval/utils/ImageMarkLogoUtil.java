package com.workplat.approval.utils;

import javax.imageio.ImageIO;
import javax.print.*;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;

/**
 * 图片水印工具类
 * Created with ChenMengchao.
 * Project Name approval
 * User: ChenMengchao
 * Date: 2017/7/1
 * Time: 10:33
 */
public class ImageMarkLogoUtil {

    // 水印透明度
    private static float alpha = 0.5f;
    // 水印横向位置
    private static int positionWidth = 150;
    // 水印纵向位置
    private static int positionHeight = 300;
    // 水印文字字体
    private static Font font = new Font("宋体", Font.BOLD, 80);
    // 水印文字颜色
    private static Color color = Color.red;

    /**
     *
     * @param alpha
     *          水印透明度
     * @param positionWidth
     *          水印横向位置
     * @param positionHeight
     *          水印纵向位置
     * @param font
     *          水印文字字体
     * @param color
     *          水印文字颜色
     */
    public static void setImageMarkOptions(float alpha , int positionWidth , int positionHeight ,Font font,Color color){
        if(alpha!=0.0f)ImageMarkLogoUtil.alpha = alpha;
        if(positionWidth!=0)ImageMarkLogoUtil.positionWidth = positionWidth;
        if(positionHeight!=0)ImageMarkLogoUtil.positionHeight = positionHeight;
        if(font!=null)ImageMarkLogoUtil.font = font;
        if(color!=null)ImageMarkLogoUtil.color = color;
    }

    /**
     * 给图片添加水印图片
     *
     * @param iconPath
     *            水印图片路径
     * @param srcImgPath
     *            源图片路径
     * @param targerPath
     *            目标图片路径
     */
    public static void markImageByIcon(String iconPath, String srcImgPath,
                                       String targerPath) {
        markImageByIcon(iconPath, srcImgPath, targerPath, null);
    }

    /**
     * 给图片添加水印图片、可设置水印图片旋转角度
     *
     * @param iconPath
     *            水印图片路径
     * @param srcImgPath
     *            源图片路径
     * @param targerPath
     *            目标图片路径
     * @param degree
     *            水印图片旋转角度
     */
    public static void markImageByIcon(String iconPath, String srcImgPath,
                                       String targerPath, Integer degree) {
        OutputStream os = null;
        try {

            Image srcImg = ImageIO.read(new File(srcImgPath));

            BufferedImage buffImg = new BufferedImage(srcImg.getWidth(null),
                    srcImg.getHeight(null), BufferedImage.TYPE_INT_RGB);

            // 1、得到画笔对象
            Graphics2D g = buffImg.createGraphics();

            // 2、设置对线段的锯齿状边缘处理
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(srcImg.getScaledInstance(srcImg.getWidth(null), srcImg.getHeight(null), Image.SCALE_SMOOTH), 0, 0, null);
            // 3、设置水印旋转
            if (null != degree) {
                g.rotate(Math.toRadians(degree),(double) buffImg.getWidth() / 2, (double) buffImg.getHeight() / 2);
            }

            // 4、水印图片的路径 水印图片一般为gif或者png的，这样可设置透明度
            ImageIcon imgIcon = new ImageIcon(iconPath);

            // 5、得到Image对象。
            Image img = imgIcon.getImage();

            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP,alpha));

            // 6、水印图片的位置
            g.drawImage(img, positionWidth, positionHeight, null);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER));
            // 7、释放资源
            g.dispose();

            // 8、生成图片
            os = new FileOutputStream(targerPath);
            ImageIO.write(buffImg, "JPG", os);

            //System.out.println("图片完成添加水印图片");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (null != os)
                    os.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 给图片添加水印文字
     *
     * @param logoText
     *          水印文字
     * @param srcImgPath
     *          源图片路径
     * @param targerPath
     *          目标图片路径
     */
    public static void markImageByText(String logoText, String srcImgPath,
                                       String targerPath) {
        markImageByText(logoText, srcImgPath, targerPath, null);
    }

    /**
     * 给图片添加水印文字、可设置水印文字的旋转角度
     *
     * @param logoText
     * @param srcImgPath
     * @param targerPath
     * @param degree
     */
    public static void markImageByText(String logoText, String srcImgPath,
                                       String targerPath, Integer degree) {

        InputStream is = null;
        OutputStream os = null;
        try {
            // 1、源图片
            Image srcImg = ImageIO.read(new File(srcImgPath));
            BufferedImage buffImg = new BufferedImage(srcImg.getWidth(null),srcImg.getHeight(null), BufferedImage.TYPE_INT_RGB);

            // 2、得到画笔对象
            Graphics2D g = buffImg.createGraphics();
            // 3、设置对线段的锯齿状边缘处理
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(srcImg.getScaledInstance(srcImg.getWidth(null), srcImg.getHeight(null), Image.SCALE_SMOOTH), 0, 0, null);
            // 4、设置水印旋转
            if (null != degree) {
                g.rotate(Math.toRadians(degree),(double) buffImg.getWidth() / 2, (double) buffImg.getHeight() / 2);
            }
            // 5、设置水印文字颜色
            g.setColor(color);
            // 6、设置水印文字Font
            g.setFont(font);
            // 7、设置水印文字透明度
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP,alpha));
            // 8、第一参数->设置的内容，后面两个参数->文字在图片上的坐标位置(x,y)
            g.drawString(logoText, positionWidth, positionHeight);
            // 9、释放资源
            g.dispose();
            // 10、生成图片
            os = new FileOutputStream(targerPath);
            ImageIO.write(buffImg, "JPG", os);

            //System.out.println("图片完成添加水印文字");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (null != is)
                    is.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                if (null != os)
                    os.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * 给图片添加水印文字、可设置水印文字的旋转角度
     * @param logoText
     * @param bytes
     * @param degree
     */
    public static byte[] markImageByTextIO(String logoText, byte[] bytes, Integer degree) {

//        InputStream is = null;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        //C:\Users\cmc\Desktop\e850352ac65c10380538f2aeb0119313b07e8913.jpg
        InputStream inputStream = new ByteArrayInputStream(bytes);
        try {
            // 1、源图片
        	Image srcImg = ImageIO.read(inputStream);
//            Image srcImg = ImageIO.read(new File("C:/Users/cmc/Desktop/e850352ac65c10380538f2aeb0119313b07e8913.jpg"));
            int imgWidth = srcImg.getWidth(null);
            int imgHeight = srcImg.getHeight(null);
            BufferedImage buffImg = new BufferedImage(imgWidth,imgHeight, BufferedImage.TYPE_INT_RGB);

            // 2、得到画笔对象
            Graphics2D g = buffImg.createGraphics();
            // 3、设置对线段的锯齿状边缘处理
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            g.drawImage(srcImg.getScaledInstance(srcImg.getWidth(null), srcImg.getHeight(null), Image.SCALE_SMOOTH), 0, 0, null);
            // 4、设置水印旋转
            if (null != degree) {
                g.rotate(Math.toRadians(degree),(double) buffImg.getWidth() / 2, (double) buffImg.getHeight() / 2);
            }
            // 5、设置水印文字颜色
            g.setColor(color);
            // 6、设置水印文字Font
            g.setFont(new Font("宋体", Font.BOLD, 60));
            // 7、设置水印文字透明度
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP,alpha));
            // 8、第一参数->设置的内容，后面两个参数->文字在图片上的坐标位置(x,y)
            int textWidth = g.getFontMetrics().charsWidth(logoText.toCharArray(), 0, logoText.toCharArray().length);
            int textHeight = g.getFontMetrics().getHeight();
            int p_width = (imgWidth-textWidth)/2;
            int p_height = (imgHeight-textHeight)/2;
            g.drawString(logoText, p_width, p_height);
            // 9、释放资源
            g.dispose();
            // 10、生成图片
//            os = new ByteArrayOutputStream();
            ImageIO.write(buffImg, "JPG", outputStream);

//            System.out.println("图片完成添加水印文字");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (null != outputStream)
                    outputStream.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return outputStream.toByteArray();
    }

    /**
     * 给图片添加水印文字、可设置水印文字的旋转角度
     * @param logoText
     * @param bytes
     * @param degree
     */
    public static byte[] markImageByTextIOFonrSize(String logoText, byte[] bytes, Integer degree,Integer fontSize) {

//        InputStream is = null;
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        //C:\Users\cmc\Desktop\e850352ac65c10380538f2aeb0119313b07e8913.jpg
        InputStream inputStream = new ByteArrayInputStream(bytes);
        try {
            // 1、源图片
        	Image srcImg = ImageIO.read(inputStream);
//            Image srcImg = ImageIO.read(new File("C:/Users/cmc/Desktop/e850352ac65c10380538f2aeb0119313b07e8913.jpg"));
            int imgWidth = srcImg.getWidth(null);
            int imgHeight = srcImg.getHeight(null);
            BufferedImage buffImg = new BufferedImage(imgWidth,imgHeight, BufferedImage.TYPE_INT_RGB);

            // 2、得到画笔对象
            Graphics2D g = buffImg.createGraphics();
            // 3、设置对线段的锯齿状边缘处理
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);

            g.drawImage(srcImg.getScaledInstance(srcImg.getWidth(null), srcImg.getHeight(null), Image.SCALE_SMOOTH), 0, 0, null);
            // 4、设置水印旋转
            if (null != degree) {
                g.rotate(Math.toRadians(degree),(double) buffImg.getWidth() / 2, (double) buffImg.getHeight() / 2);
            }
            // 5、设置水印文字颜色
            g.setColor(color);
            // 6、设置水印文字Font
            g.setFont(new Font("宋体", Font.BOLD, fontSize));
            // 7、设置水印文字透明度
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_ATOP,alpha));
            // 8、第一参数->设置的内容，后面两个参数->文字在图片上的坐标位置(x,y)
            int textWidth = g.getFontMetrics().charsWidth(logoText.toCharArray(), 0, logoText.toCharArray().length);
            int textHeight = g.getFontMetrics().getHeight();
            int p_width = (imgWidth-textWidth)/2;
            int p_height = (imgHeight-textHeight)/2;
            g.drawString(logoText, p_width, p_height);
            // 9、释放资源
            g.dispose();
            // 10、生成图片
//            os = new ByteArrayOutputStream();
            ImageIO.write(buffImg, "JPG", outputStream);

//            System.out.println("图片完成添加水印文字");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (null != outputStream)
                    outputStream.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return outputStream.toByteArray();
    }

    /**
     * 打印
     *
     * @param fileName
     *            [图片的路径]
     */
    public static void printImage(String fileName,InputStream fin) {
        try {
            DocFlavor dof = null;
            // 根据用户选择不同的图片格式获得不同的打印设备
            if (fileName.endsWith(".gif")) {
                // gif
                dof = DocFlavor.INPUT_STREAM.GIF;
            } else if (fileName.endsWith(".jpg")) {
                // jpg
                dof = DocFlavor.INPUT_STREAM.JPEG;
            } else if (fileName.endsWith(".png")) {
                // png
                dof = DocFlavor.INPUT_STREAM.PNG;
            }
            // 字节流获取图片信息
//            FileInputStream fin = new FileInputStream(fileName);
            // 获得打印属性
            PrintRequestAttributeSet pras = new HashPrintRequestAttributeSet();
            // 每一次默认打印一页
            pras.add(new Copies(1));
            // 获得打印设备 ，字节流方式，图片格式
            PrintService pss[] = PrintServiceLookup.lookupPrintServices(dof,
                    pras);
            // 如果没有获取打印机
            if (pss.length == 0) {
                // 终止程序
                return;
            }
            // 获取第一个打印机
            PrintService ps = pss[0];
            System.out.println("Printing image..........." + ps);
            // 获得打印工作
            DocPrintJob job = ps.createPrintJob();

            // 设置打印内容
            Doc doc = new SimpleDoc(fin, dof, null);
            // 出现设置对话框
            PrintService service = ServiceUI.printDialog(null, 50, 50, pss, ps,
                    dof, pras);
            if (service != null) {
                // 开始打印
                job = service.createPrintJob();
                job.print(doc, pras);
                fin.close();
            }
        } catch (IOException ie) {
            // 捕获io异常
            ie.printStackTrace();
        } catch (PrintException pe) {
            // 捕获打印异常
            pe.printStackTrace();
        }
    }
}
