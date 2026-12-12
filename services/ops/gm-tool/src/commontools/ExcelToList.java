package commontools;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.StringBufferInputStream;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.camelgames.slg.gmtools.bean.EamilText;
import com.camelgames.slg.gmtools.log.LoggerService;

public class ExcelToList {
    private static int Counter = 0;
    private static DecimalFormat fmt = new DecimalFormat("#.####");

    public static List<Map<String, Object>> gen(byte[] excelFileData) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(excelFileData);
        XSSFWorkbook wb = new XSSFWorkbook(in);
        XSSFSheet indexSheet = wb.getSheetAt(0);//sheet页面
        int validSheetNum = indexSheet.getPhysicalNumberOfRows() - 1;//一共多少行数据-1，除了标题以为
        int coloumNum=indexSheet.getRow(0).getPhysicalNumberOfCells();//获取列数
        DataFormatter formatter = new DataFormatter();
        List<Map<String, Object>> values = new ArrayList<Map<String, Object>>();
        List<String> headStrings = new ArrayList<String>();
        for(int j = 0; j < coloumNum; j++){
            String outputFileName = formatter.formatCellValue(indexSheet.getRow(0).getCell(j));
            headStrings.add(outputFileName);
        }
        HashMap<String,Object> hashMap = new HashMap<String, Object>();
        String flge = "";
        for (int index = 1; index <= validSheetNum; index++) {
            for(int j = 0; j < coloumNum; j++){
                String outputFileName = formatter.formatCellValue(indexSheet.getRow(index).getCell(j));
                if(outputFileName.equals("Total_Rows")){
                    index = validSheetNum;
                    break;
                }
                hashMap.put(headStrings.get(j), outputFileName);
            }
            flge = (String) hashMap.get("Vendor Identifier");
            if(!flge.equals("com.camelgames.littleEmpire.mojo.pack0")){
                values.add(hashMap);
            }
           
        }
        return values;
    }
    
    public static List<Map>waoOverseasCostImport(byte[] excelFileData) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(excelFileData);
        XSSFWorkbook wb = new XSSFWorkbook(in);
        XSSFSheet indexSheet = wb.getSheetAt(0);//sheet页面
        int validSheetNum = indexSheet.getPhysicalNumberOfRows() - 1;//一共多少行数据-1，除了标题以为
        int coloumNum=indexSheet.getRow(0).getPhysicalNumberOfCells();//获取列数
        DataFormatter formatter = new DataFormatter();
        List<Map> values = new LinkedList();
        List<String> headStrings = new ArrayList<String>();
        String outputFileName = "";
        for(int j = 0; j < coloumNum; j++){
            outputFileName = formatter.formatCellValue(indexSheet.getRow(0).getCell(j));
            if(outputFileName.equals("平台")){
                outputFileName="platform";
            }else if(outputFileName.equals("梯度")){
                outputFileName = "rate";
            }else if(outputFileName.equals("Media Source (pid)")){
                outputFileName = "MediaSource";
            } else if(outputFileName.equals("Agency/PMD (af_prt)")){
                outputFileName = "Agency";
            }
            headStrings.add(outputFileName);  
            
           
        }
       
        for (int index = 1; index <= validSheetNum; index++) {
            HashMap<String,Object> hashMap = new HashMap<String, Object>();
            for(int j = 0; j < coloumNum; j++){
                String outputFileNameOut = formatter.formatCellValue(indexSheet.getRow(index).getCell(j));
                hashMap.put(headStrings.get(j), outputFileNameOut);
            }
            values.add(hashMap);
            if(index % 500 ==0){
                LoggerService.debug("取到"+index+"数据");
            }
        }
       
        return values;
    }
    
    
    public static EamilText readEamil(byte[] excelFileData) throws Exception {
        EamilText eamilText = new EamilText();
        ByteArrayInputStream in = new ByteArrayInputStream(excelFileData);
        XSSFWorkbook wb = new XSSFWorkbook(in);
        XSSFSheet indexSheet = wb.getSheetAt(0);//sheet页面
        int validSheetNum = indexSheet.getPhysicalNumberOfRows() - 1;//一共多少行数据-1，除了标题以为
        int coloumNum=indexSheet.getRow(0).getPhysicalNumberOfCells();//获取列数
        DataFormatter formatter = new DataFormatter();
        List<Map> values = new LinkedList();
        List<String> headStrings = new ArrayList<String>();
        String row = "";
        String cell ="";
        Map resultMap = new HashMap();
        StringBuffer titile = new StringBuffer();
        StringBuffer urls = new StringBuffer();
        StringBuffer content = new StringBuffer();
        for(int i =1;i<=validSheetNum;i++){
            for(int j = 2; j < coloumNum; j++){
                String flag = formatter.formatCellValue(indexSheet.getRow(i).getCell(1));
                row = formatter.formatCellValue(indexSheet.getRow(i).getCell(j));
                eamilText.putList(flag, row);
            }
        }
        for(int i = 0;i <eamilText.getCountryList().size();i++){
            String country = eamilText.getCountryList().get(i);
            String title = eamilText.getTitileList().get(i);
            String url = eamilText.getUrlsList().get(i);
            String cotent = eamilText.getContentList().get(i);
            titile.append("\""+country+"\"" +":" +"\""+title+"\""+",");
            urls.append("\""+country+"\"" +":" +"\""+url+"\""+",");
            content.append("\""+country+"\"" +":" +"\""+cotent+"\""+",");  
        }
        String titleString = StringTool.formatString(titile);
        String urlString = StringTool.formatString(urls);
        String cotentString = StringTool.formatString(content);
        resultMap.put("title", titleString);
        resultMap.put("urls", urlString);
        resultMap.put("content", cotentString);
        eamilText.setResult(resultMap);
        String result = eamilText.jsonResult();
        return eamilText;
}
    
    
    
    
    
    
//            String sp = indexSheet.getRow(index).getCell(0).getRawValue();
//            if(StringUtils.isEmpty(sp.trim())){
//                continue;
//            }
//            int pageNume = Integer.parseInt(sp);
//            if(indexSheet.getRow(index).getCell(1) == null){           
//                    throw new Exception("index sheet ,row "+index+" page num "+pageNume+" page name is empty");
//
//            }
//            DataFormatter formatter = new DataFormatter();
//            String outputFileName = formatter.formatCellValue(indexSheet.getRow(index).getCell(1));
//            //String outputFileName = indexSheet.getRow(index).getCell(1).getStringCellValue();
//            if(StringUtils.isEmpty(outputFileName)){
//                throw new Exception("index sheet ,row "+index+" page num "+pageNume+" page name is empty");
//            }
//            
//            
//            //第二页
//            XSSFSheet sheet = wb.getSheetAt(pageNume);
//            XSSFRow nameRow = sheet.getRow(1);
//
//            int columns = nameRow.getLastCellNum();
//            for (int j = 2; j < sheet.getPhysicalNumberOfRows(); j++) {
//                XSSFRow dataRow = sheet.getRow(j);
//                if(dataRow==null){
//                    continue;
//                }
//              
//                XSSFCell datafirestCell = dataRow.getCell(0);
//                if (datafirestCell== null || StringUtils.isEmpty(datafirestCell.getRawValue()) ) {
//                    continue;
//                }
//                for (int k = 0; k < columns; k++) {
//                    XSSFCell cellTitle = nameRow.getCell(k);
//                    if (cellTitle != null) {
//                        String cellTitleStr = cellTitle.getStringCellValue();
//                        if (!cellTitleStr.trim().isEmpty()) {
//                            XSSFCell cell = null;                           
//                            cell = dataRow.getCell(k);                           
//                            String cellContent = "";                           
//                            if (cell != null) {
//                                if (cell.getCellType() == 0) {
//                                    if (HSSFDateUtil.isCellDateFormatted(cell)) {
//                                        Date date = cell.getDateCellValue();
//                                        cellContent = "";
//                                    } else {
//                                        cellContent = fmt.format(cell.getNumericCellValue());
//                                    }
//                                } else if (cell.getCellType() == 1)
//                                    cellContent = cell.getStringCellValue();
//                                else if (cell.getCellType() == 2) {
//                                    cellContent = String.valueOf(cell.getRawValue());
//                                }
//
//                            }
//                        }
//                    }
//                }
//            }
//
//            // System.out.println(Counter + " 读取:\t" + file.getName() +
//            // "--Sheet: " + sheet.getSheetName() + "--生成:" + outputFileName);
//        }
//        if (wb != null) {
//            wb.close();
//        }
//        return null;
//    }

    public static void main(String[] args) {
        System.out.println(53084169>>16);
       try {

            byte[] aaa = FileUtil.getBytesFromFile(new File("C:\\Users\\lhm\\Desktop\\tmp_test\\20160928新消耗活动机制.xlsx"));
            String str = ExcelToXml.gen(aaa);
            FileUtil.WriteStringToFile(str, "E:\\tmp.xml", "utf-8");
      
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

}
