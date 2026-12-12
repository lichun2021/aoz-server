import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;

import org.apache.commons.lang.StringUtils;


public class ReportTextToSql {

    public static void main(String[] args){
        String string = "rq2 5 80,jake174 6,z44 795 618,1526476789,夭夭,1 8 6 7 9 7 6 0 0 8 1,w417 266,VX,WX,245 038 389 ,gtr 1648,２０３９－２１８－７０６,131 6991 0257,南篱";
        String [] s= string.split(",");
        for(String s1:s){
            System.out.println("INSERT INTO `activity`.`ban_shu` (`word`) VALUES (\'"+s1+"\');");
            System.out.println("INSERT INTO `activity`.`bad_word_name` (`word`) VALUES (\'"+s1+"\');");
            System.out.println("INSERT INTO `activity`.`bad_word` (`word`) VALUES (\'"+s1+"\');");
        }
       
        
    }
    
    private static void inputToSql() throws IOException{
        String fromFile = "E:\\临时文件\\wao海外花费-导入1024.txt";
        String toFile = "E:\\临时文件\\wao海外花费-导入1024.sql";
        
        BufferedReader breader;

        breader = new BufferedReader(new FileReader(fromFile));
         int i=0;         
         
         OutputStreamWriter osw = null;
         FileOutputStream fos = null;
         BufferedWriter out = null;
         
             fos = new FileOutputStream(toFile);
             osw = new OutputStreamWriter(fos, "utf-8");

             out = new BufferedWriter(osw);
         
        while (breader.ready()){
            i++;
          String line =  breader.readLine();
           if(line!=null){
               if(StringUtils.isEmpty(line)|| line.contains("平台")){
                   continue;
               }
               String[] lineArray = line.split("\t");
             if(lineArray.length<8){
                 System.out.println("第"+i+"行数据错误");
             }  else{
                 out.write("insert into wao_overseas_cost2018 (platform,date_str,date,country,agency,media_source,install,cost,tier) values ("
                   + "'"+lineArray[0]+"',"
                   +"'"+lineArray[1]+"'"
                   +",unix_timestamp('"+lineArray[1]+"')," 
                   +"'"+lineArray[2]+"',"
                   +"'"+lineArray[3]+"',"
                   +"'"+lineArray[4]+"',"
                   +""+lineArray[5]+","
                   +""+lineArray[6]+","
                   +""+lineArray[7]+");\n");
                 out.newLine();
             }
               
           } 
            
        }
          
        breader.close();
        out.close();
        fos.close();
        osw.close();
        
    }
}
