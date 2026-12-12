package commontools;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import au.com.bytecode.opencsv.CSVWriter;

public class CSVUtil {
    public static void writeCSVFile(String writeFilePath, List<String[]> csvFileFirstRowList, List<String[]> contentArrayList, String characters) throws IOException{  
                    
        //判断文件是否存在，如果存在，先删除  
        File file = new File(writeFilePath);  
          
        if (file.exists())  
            file.delete();  
          
        CSVWriter writer = null;    
        if (",".equalsIgnoreCase(characters)){  
            //初始化CSVWriter  
            writer = new CSVWriter(new FileWriter(file));    
        } else{  
            //初始化CSVWriter，带分隔符  
            writer = new CSVWriter(new FileWriter(file),characters.toCharArray()[0]);    
        }  
          
        //csv表头数据+表体数据  
        csvFileFirstRowList.addAll(contentArrayList);  
        writer.writeAll(csvFileFirstRowList);  
          
        //关闭流  
        writer.close();  
    }  
    public static void writeListToCSVFile(String writeFilePath, String[] title, List<List<String>> contentArrayList, String characters) throws IOException{  
        
        //判断文件是否存在，如果存在，先删除  
        File file = new File(writeFilePath);  
          
        if (file.exists())  
            file.delete();  
          
        CSVWriter writer = null;    
        if (",".equalsIgnoreCase(characters)){  
            //初始化CSVWriter  
            writer = new CSVWriter(new FileWriter(file));    
        } else{  
            //初始化CSVWriter，带分隔符  
            writer = new CSVWriter(new FileWriter(file),characters.toCharArray()[0]);    
        } 
        writer.writeNext(title);
        for(List<String> content:contentArrayList){
            writer.writeNext(content.toArray(new String[]{}));
        }    
        writer.close();  
    }  
    
  public static void appandListToCSVFile(String writeFilePath, String[] title, List<List<String>> contentArrayList, String characters) throws IOException{  
        
        //判断文件是否存在，如果存在，先删除  
        File file = new File(writeFilePath);  
         boolean isappend = false;
         if(file.exists() && file.length()>0){
            isappend= true;
         }
        CSVWriter writer = null;    
        if (",".equalsIgnoreCase(characters)){  
            //初始化CSVWriter  
            writer = new CSVWriter(new FileWriter(file,isappend));    
        } else{  
            //初始化CSVWriter，带分隔符  
            writer = new CSVWriter(new FileWriter(file, isappend),characters.toCharArray()[0]);    
        } 
        if(isappend){
        writer.writeNext(title);
        }
        for(List<String> content:contentArrayList){
            writer.writeNext(content.toArray(new String[]{}));
        }    
        writer.close();  
    }  
  
  
}
