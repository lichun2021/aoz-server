package commontools;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.StringBufferInputStream;
import java.text.DecimalFormat;
import java.util.Date;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelToXml {
    private static int Counter = 0;
    private static DecimalFormat fmt = new DecimalFormat("#.####");

    public static String gen(byte[] excelFileData) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(excelFileData);
        XSSFWorkbook wb = new XSSFWorkbook(in);
        XSSFSheet indexSheet = wb.getSheetAt(0);
        int validSheetNum = indexSheet.getPhysicalNumberOfRows() - 1;

        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\r\n");
        sb.append("<root>\r\n");
        for (int index = 1; index <= validSheetNum; index++) {
            if(indexSheet.getRow(index)==null){
                continue;
            }
            String sp = indexSheet.getRow(index).getCell(0).getRawValue();
            if(StringUtils.isEmpty(sp) || StringUtils.isEmpty(sp.trim())){
                continue; 
            }
            int pageNume = Integer.parseInt(sp);
            if(indexSheet.getRow(index).getCell(1) == null){           
                    throw new Exception("index sheet ,row "+index+" page num "+pageNume+" page name is empty");

            }
            String outputFileName = indexSheet.getRow(index).getCell(1).getStringCellValue();
            if(StringUtils.isEmpty(outputFileName)){
                throw new Exception("index sheet ,row "+index+" page num "+pageNume+" page name is empty");
            }
            
            sb.append("<" + outputFileName + ">").append("\r\n");
            XSSFSheet sheet = wb.getSheetAt(pageNume);
            XSSFRow nameRow = sheet.getRow(1);

            int columns = nameRow.getLastCellNum();
            for (int j = 2; j < sheet.getPhysicalNumberOfRows(); j++) {
                XSSFRow dataRow = sheet.getRow(j);
                if(dataRow==null){
                    continue;
                }
              
                XSSFCell datafirestCell = dataRow.getCell(0);
                if (datafirestCell== null || StringUtils.isEmpty(datafirestCell.getRawValue()) ) {
                    continue;
                }
                sb.append("  <item>\r\n");
                for (int k = 0; k < columns; k++) {
                    XSSFCell cellTitle = nameRow.getCell(k);
                    if (cellTitle != null) {
                        String cellTitleStr = cellTitle.getStringCellValue();
                        if (!cellTitleStr.trim().isEmpty()) {
                            XSSFCell cell = null;                           
                            cell = dataRow.getCell(k);                           
                            String cellContent = "";                           
                            if (cell != null) {
                                if (cell.getCellType() == 0) {
                                    if (HSSFDateUtil.isCellDateFormatted(cell)) {
                                        Date date = cell.getDateCellValue();
                                        cellContent = "";
                                    } else {
                                        cellContent = fmt.format(cell.getNumericCellValue());
                                    }
                                } else if (cell.getCellType() == 1)
                                    cellContent = cell.getStringCellValue();
                                else if (cell.getCellType() == 2) {
                                    cellContent = String.valueOf(cell.getRawValue());
                                }

                            }
                            sb.append("    <" + nameRow.getCell(k) + ">" + cellContent + "</" + nameRow.getCell(k) + ">\r\n");
                        }
                    }
                }
                sb.append("  </item>\r\n");
            }
            sb.append("</" + outputFileName + ">").append("\r\n");

            // System.out.println(Counter + " 读取:\t" + file.getName() +
            // "--Sheet: " + sheet.getSheetName() + "--生成:" + outputFileName);
        }
        sb.append("</root>");
        if (wb != null) {
            wb.close();
        }
        return sb.toString();
    }

    public static void main(String[] args) {
      
        try {

            byte[] aaa = FileUtil.getBytesFromFile(new File("E:\\临时文件\\【大于7天】拉活跃_联盟一家人_1124_1126.xlsm"));
            String str = ExcelToXml.gen(aaa);
            FileUtil.WriteStringToFile(str, "e:\\临时文件\\tmp.xml", "utf-8");
      
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

}
