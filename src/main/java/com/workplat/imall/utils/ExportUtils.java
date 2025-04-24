package com.workplat.imall.utils;

import com.workplat.approval.manage.system.impl.CacheDict;
import com.workplat.common.DictionaryConstants;
import com.workplat.imall.entity.AgencyQualification;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * @author jim.lv
 * @program: approval
 * @description: 中介机构导出工具类
 * @date 2021-06-21 16:08:03
 */
@Slf4j
public class ExportUtils {

    public static void ExportAgencyExecl(HttpServletResponse response, String title, String[] rowName, List<AgencyQualification> exportList){
        try {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet(title);
            Row rowm = sheet.createRow(0);
            Cell cellTiltle = rowm.createCell(0);
            rowm.setHeight((short) (25 * 35)); //设置高度
            //sheet样式定义【getColumnTopStyle()/getStyle()均为自定义方法 - 在下面  - 可扩展】
            CellStyle columnTopStyle = getColumnTopStyle1(workbook);//获取列头样式对象
            CellStyle style = getStyle1(workbook);                    //单元格样式对象
            // 定义所需列数
            int columnNum = rowName.length;
            Row rowRowName = sheet.createRow(0);                // 在索引2的位置创建行(最顶端的行开始的第二行)
            rowRowName.setHeight((short) (25 * 25)); //设置高度

            // 将列头设置到sheet的单元格中
            for (int n = 0; n < columnNum; n++) {
                Cell cellRowName = rowRowName.createCell(n);                //创建列头对应个数的单元格
                cellRowName.setCellType(CellType.STRING);                //设置列头单元格的数据类型
                XSSFRichTextString text = new XSSFRichTextString(rowName[n]);
                cellRowName.setCellValue(text);                                    //设置列头单元格的值
                cellRowName.setCellStyle(columnTopStyle);                        //设置列头单元格样式
            }

            //将查询出的数据设置到sheet对应的单元格中
            for (int i = 0; i < exportList.size(); i++) {
                AgencyQualification agencyQualification = exportList.get(i);
                Cell cell = null;
                Row row = sheet.createRow(i + 1);//创建所需的行数
                row.setHeight((short) (25 * 20)); //设置高度
                cell = row.createCell(0, CellType.NUMERIC);
                cell.setCellValue(i + 1);
                cell = row.createCell(1, CellType.NUMERIC);
                cell.setCellValue(agencyQualification.getDepartment());
                cell = row.createCell(2, CellType.NUMERIC);
                cell.setCellValue(agencyQualification.getAgencyBase().getName());
                cell = row.createCell(3, CellType.NUMERIC);
                cell.setCellValue(agencyQualification.getAgencyBase().getBgAddr());
                cell = row.createCell(4, CellType.NUMERIC);
                cell.setCellValue(agencyQualification.getAgencyBase().getLinkManName());
                cell = row.createCell(5, CellType.NUMERIC);
                cell.setCellValue(agencyQualification.getAgencyBase().getLinkManPhone());
                cell = row.createCell(6, CellType.NUMERIC);
                cell.setCellValue(agencyQualification.getParentQualification().getQualityName());
                cell = row.createCell(7, CellType.NUMERIC);
                if(agencyQualification.getQualificationLevel()!=null){
                    cell.setCellValue(CacheDict.dictMap.get(DictionaryConstants.ZJCS_QUALIFICATION_LEVEL).get(agencyQualification.getQualificationLevel()));
                }else{
                    cell.setCellValue("");
                }
                cell = row.createCell(8, CellType.NUMERIC);
                cell.setCellValue(agencyQualification.getValidityEndTime());
            }
            //让列宽随着导出的列长自动适应
            for (int colNum = 0; colNum < columnNum; colNum++) {
                int columnWidth = sheet.getColumnWidth(colNum) / 256;
                for (int rowNum = 0; rowNum < sheet.getLastRowNum(); rowNum++) {
                    Row currentRow;
                    //当前行未被使用过
                    if (sheet.getRow(rowNum) == null) {
                        currentRow = sheet.createRow(rowNum);
                    } else {
                        currentRow = sheet.getRow(rowNum);
                    }
                    if (currentRow.getCell(colNum) != null) {
                        Cell currentCell = currentRow.getCell(colNum);
                        if (currentCell.getCellType() == CellType.STRING) {
                            int length = currentCell.getStringCellValue().getBytes().length;
                            if (columnWidth < length) {
                                columnWidth = length;
                            }
                        }
                    }
                }
                if (colNum == 0) {
                    sheet.setColumnWidth(colNum, (columnWidth - 2) * 128);
                } else {
                    sheet.setColumnWidth(colNum, (columnWidth + 4) * 256);
                }
            }
            if (workbook != null) {
                try {
                    String fileName = title;
                    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                    /*response.setContentType("application/vnd.ms-excel;charset=utf-8");*/
                    //转码防止乱码
                    response.addHeader("Content-Disposition", "attachment;filename=" + new String(fileName.getBytes("gb2312"), "ISO8859-1") + ".xlsx");
                    OutputStream out = response.getOutputStream();
                    workbook.write(out);
                    out.flush();
                    out.close();
                } catch (IOException e) {
                    log.error("导出中介机构申请表时发生异常:{}",e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("导出中介机构申请表时发生异常:{}",e.getMessage());
        }
    }

    /*
     * 列头单元格样式
     */
    public static CellStyle getColumnTopStyle1(Workbook workbook) {
        // 设置字体
        Font font = workbook.createFont();
        //设置字体大小
        font.setFontHeightInPoints((short) 11);
        //字体加粗
        font.setBold(true); // 替换已弃用的setBoldweight方法
        //设置字体名字
        font.setFontName("Courier New");
        //设置样式;
        CellStyle style = workbook.createCellStyle();
        //设置底边框;
        style.setBorderBottom(BorderStyle.THIN); // 使用BorderStyle枚举替代常量
        //设置底边框颜色;
        style.setBottomBorderColor(IndexedColors.BLACK.getIndex()); // 使用IndexedColors替代HSSFColor
        //设置左边框;
        style.setBorderLeft(BorderStyle.THIN);
        //设置左边框颜色;
        style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        //设置右边框;
        style.setBorderRight(BorderStyle.THIN);
        //设置右边框颜色;
        style.setRightBorderColor(IndexedColors.BLACK.getIndex());
        //设置顶边框;
        style.setBorderTop(BorderStyle.THIN);
        //设置顶边框颜色;
        style.setTopBorderColor(IndexedColors.BLACK.getIndex());
        //在样式用应用设置的字体;
        style.setFont(font);
        //设置自动换行;
        style.setWrapText(false);
        //设置水平对齐的样式为居中对齐;
        style.setAlignment(HorizontalAlignment.CENTER); // 使用HorizontalAlignment枚举
        //设置垂直对齐的样式为居中对齐;
        style.setVerticalAlignment(VerticalAlignment.CENTER); // 使用VerticalAlignment枚举
        //设置单元格背景颜色
        style.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND); // 使用FillPatternType枚举

        return style;
    }

    /*
     * 列数据信息单元格样式
     */
    public static CellStyle getStyle1(Workbook workbook) {
        // 设置字体
        Font font = workbook.createFont();
        //设置字体大小
        //font.setFontHeightInPoints((short)10);
        //字体加粗
        //font.setBold(true); // 替换已弃用的setBoldweight方法
        //设置字体名字
        font.setFontName("Courier New");
        //设置样式;
        CellStyle style = workbook.createCellStyle();
        //设置底边框;
        style.setBorderBottom(BorderStyle.THIN); // 使用BorderStyle枚举
        //设置底边框颜色;
        style.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        //设置左边框;
        style.setBorderLeft(BorderStyle.THIN);
        //设置左边框颜色;
        style.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        //设置右边框;
        style.setBorderRight(BorderStyle.THIN);
        //设置右边框颜色;
        style.setRightBorderColor(IndexedColors.BLACK.getIndex());
        //设置顶边框;
        style.setBorderTop(BorderStyle.THIN);
        //设置顶边框颜色;
        style.setTopBorderColor(IndexedColors.BLACK.getIndex());
        //在样式用应用设置的字体;
        style.setFont(font);
        //设置自动换行;
        style.setWrapText(false);
        //设置水平对齐的样式为居中对齐;
        style.setAlignment(HorizontalAlignment.CENTER);
        //设置垂直对齐的样式为居中对齐;
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        return style;
    }
}
