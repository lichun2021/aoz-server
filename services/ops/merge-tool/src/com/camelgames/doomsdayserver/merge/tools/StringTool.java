
package com.camelgames.doomsdayserver.merge.tools;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.DecimalFormat;
import java.text.MessageFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.tools.JsonUtils;



/**
 * StringUtil: 字符串操作辅助类
 *@author liuhaiming
 *@version 1.0 2007-10-11
 */
public class StringTool {
    /**
     * 16进制数字字符集
     */
    private static String hexString="0123456789ABCDEF";
    /**
     * 将字符串编码成16进制数字,适用于所有字符（包括中文）
     */
    public static String encode(String str)
    {
        
        try{
//  根据默认编码获取字节数组
    byte[] bytes=str.getBytes();
    StringBuilder sb=new StringBuilder(bytes.length*2);
//  将字节数组中每个字节拆解成2位16进制整数
    for(int i=0;i<bytes.length;i++)
    {
    sb.append(hexString.charAt((bytes[i]&0xf0)>>4));
    sb.append(hexString.charAt((bytes[i]&0x0f)>>0));
       }
    return sb.toString();
        }catch(Exception e){
            LoggerService.error("StringUtil.encode error, source:"+str,e); 
            return null;
        }
    }
    /**
     * 将16进制数字解码成字符串,适用于所有字符（包括中文）
     */
    public static String decode(String bytes)
    {
        try{
        bytes=bytes.toUpperCase();
    ByteArrayOutputStream baos=new ByteArrayOutputStream(bytes.length()/2);
//  将每2位16进制整数组装成一个字节
    for(int i=0;i<bytes.length();i+=2)
    baos.write((hexString.indexOf(bytes.charAt(i))<<4 |hexString.indexOf(bytes.charAt(i+1))));
    return new String(baos.toByteArray());
        }catch(Exception e){
            LoggerService.error("StringUtil.decode error, source:"+bytes,e);   
            return null;
        }
    }
    
    
    
/**正则表达式替换  
 * @param sourceStr 原字符串
 * @param regEx 要替换的匹配正则表达式
 * @param targetStr 要替换的新的字符串
 * @return String 替换后的字符串
 * 
 * */
    public static String regExReplace(String sourceStr,String regEx,String targetStr){
        try{
    Pattern p=Pattern.compile(regEx);
    Matcher m=p.matcher(sourceStr);    
    return m.replaceFirst(targetStr);
        }catch(Exception e){
            LoggerService.error("StringUtil.regExReplace error, source:"+sourceStr+" regEx:"+regEx+" targetStr:"+targetStr,e); 
            return null;
        }
    }
    /**正则表达式替换  替换所有
     * @param sourceStr 原字符串
     * @param regEx 要替换的匹配正则表达式
     * @param targetStr 要替换的新的字符串
     * @return String 替换后的字符串
     * 
     * */
    public static String regExReplaceAll(String sourceStr,String regEx,String targetStr){
        try{
    Pattern p=Pattern.compile(regEx);
    Matcher m=p.matcher(sourceStr);     
    return m.replaceAll(targetStr);
        }catch(Exception e){
            LoggerService.error("StringUtil.regExReplace error, source:"+sourceStr+" regEx:"+regEx+" targetStr:"+targetStr,e); 
            return null;
        }
    }
    
    /**
     * 替换oldStr的字符串中的字符
     *
     * @param oldStr 要转化的字符串
     * @param sourceStr 要替换的字符串
     * @param target 新的字符串
     * @param 替换的位置 从1开始,0为全部
     * **/  
    public static String regExReplace(String oldStr,String sourceStr,String target, int index){
        //5 active, 128 total, 7 maximum concurrent
        String newString="";
         if(index==0){
             return regExReplaceAll(oldStr, sourceStr, target);
         }
            int i=1;
          while(regExfind(oldStr, sourceStr)){
               if(index==i){
                return   newString+regExReplace(oldStr, sourceStr, target);
               }else{
                   newString=newString+oldStr.substring(0,oldStr.indexOf(sourceStr)+sourceStr.length());
                   oldStr=oldStr.substring(oldStr.indexOf(sourceStr)+sourceStr.length());
               }
          }
          return newString+oldStr;
        
        } 
    /**正则表达式查找  
     * @param sourceStr 原字符串
     * @param regEx 要查找字符串的匹配正则表达式 
     * @return boolean 返回查找结果    * 
     * */   
    public static boolean regExfind(String sourceStr,String regEx){
        try{
        Pattern p=Pattern.compile(regEx);
        Matcher m=p.matcher(sourceStr);     
        return m.find();
        }catch(Exception e){
            LoggerService.error("StringUtil.regExfind error, source:"+sourceStr+" regEx:"+regEx,e);    
            return false;
          }
        }
    
    /**正则表达式提取  
     * @param sourceStr 原字符串
     * @param regEx 要查找字符串的匹配正则表达式 
     * @return String[] 提取出的子字符串的数组(包括原字符串本身,从0开始)
     * */   
    public static String[] regExExtraction(String sourceStr,String regEx){
        try{
        Pattern p=Pattern.compile(regEx);
        Matcher m=p.matcher(sourceStr);     
        
         boolean rs=m.find();        
         if(!rs){
             return null;
         }
        
         String[] s=new String[m.groupCount()+1];
         for(int i=0;i<=m.groupCount();i++){
         s[i]=m.group(i);
         }
         return s;
        }catch(Exception e){
            LoggerService.error("StringUtil.regExExtraction error, source:"+sourceStr+" regEx:"+regEx,e);  
            return null;
          }
        }
    /**正则表达式提取  
     * @param sourceStr 原字符串
     * @param regEx 要查找字符串的匹配正则表达式 
     * @param getIndex 要得到字符串的组id(包括原字符串本身,从0开始)
     * @return String 提取出的子字符串的数组(不包括原字符串本身)
     * */   
    public static String regExExtraction(String sourceStr,String regEx,int getIndex){
        try{            
        Pattern p=Pattern.compile(regEx);
        Matcher m=p.matcher(sourceStr);     
        
         boolean rs=m.find();        
         if(!rs){
             return null;
             }  
        return m.group(getIndex);       
        }catch(Exception e){
            LoggerService.error("StringUtil.regExExtraction error, source:"+sourceStr+" regEx:"+regEx,e);  
            return null;
          }
        }
    
    
     /**字符串翻转 "abc" to "cba"
       * @param srcString 要翻转的字符串   
       * @return String 转换后的字符串
       * */
    public static String stringReverse(String srcString){
        if(srcString==null){
            return null;
        }
        StringBuffer buffer=new StringBuffer();
        for(int i=srcString.length()-1;i>=0;i--){
            buffer.append(srcString.charAt(i));
        }
        return buffer.toString();
    }
    /**正则表达式分割  
     * @param sourceStr 原字符串
     * @param regEx 要分割字符串的分割符
     * @return String[] 分割后的字符数组
     * */   
    public static String[] regExSplit(String sourceStr,String regEx){
        try{
        Pattern p=Pattern.compile(regEx);   
        String[] s=p.split(sourceStr);
         return s;
        }catch(Exception e){
            LoggerService.error("StringUtil.regExSplit error, source:"+sourceStr+" regEx:"+regEx,e);   
            return null;
          }
        }   




     /**使用默认的######0.##格式化数字为字符串
       * @param obj 数据对象    
       * @return String 转换后的字符串
       * */
    public static String  formatNumberToString(Object obj){
    DecimalFormat format = new DecimalFormat("######0.##");
    String returnStr="0";
    try{
        returnStr=format.format(obj);       
    }catch(Exception e){
        LoggerService.error("format Number to String error obj="+obj);
    }
    return returnStr;
    }
     /**格式化数字字符串
       * @param obj 数据对象
       * @param formatStr 格式化字符串    ######0.##
       * @return String 转换后的字符串
       * */
    public static String  formatNumberToString(Object obj,String formatStr){
        DecimalFormat format = new DecimalFormat(formatStr);
        String returnStr="0";
        try{
            returnStr=format.format(obj);       
        }catch(Exception e){
            LoggerService.error("format Number to String error obj="+obj);
        }
        return returnStr;
        }
    

     /**转换成Base64字符串
       * @param str 字符串 
       * @return String 转换后的字符串
       * */
      public static String Base64Encode(String str){
          BASE64Encoder be=new BASE64Encoder();
          byte[] byteA=str.getBytes();
            for(int i=0;i<byteA.length;i++){
            
                byteA[i]=(byte)((byteA[i]&0xff)+10);
                
            }
            return be.encode(byteA);
        }
      /**Base64解码字符串
       * @param str base64字符串   
       * @return String 解码后的字符串
       * */
      public static String Base64Decode(String str) throws IOException{
           BASE64Decoder decoder = new BASE64Decoder(); 
            
                byte[] picBinary =decoder.decodeBuffer(str);
                 for(int i=0;i<picBinary.length;i++){
                        
                     picBinary[i]=(byte)((picBinary[i]-10)&0xff);
                    
                 }
                
                return new String(picBinary);
       
      }
     
      /**组装字符串
       * @param str 字符串
       * @param args 参数
       * @return String 组合好的字符串
       * */
   /*   public static String formatString(String str,String[] args){
              if(args==null){
                  return str;
              }
                MessageFormat sf=new MessageFormat(str);
                return sf.format(args);

            
        }*/
      /**组装字符串
       * @param str 字符串
       * @param args 参数
       * @return String 组合好的字符串
       * */
	public static String formatString(String str, String... args) {
	 try{
		if (args == null) {
			return str;
		}
		if (str.contains("'")) {
			str = str.replaceAll("'", "/`");
		}
		MessageFormat sf = new MessageFormat(str);
		String resStr = sf.format(args);
		if (resStr.contains("/`")) {
			resStr = resStr.replaceAll("/`", "'");
		}
		return resStr;
	  }catch(Exception e){
		LoggerService.error("format string error.source:"+str+ " param:"+JsonUtils.toString(args),e);
		return str;
		}
	}

      /**把数组转换成字符串
       * @param Object[] objs
       * @param splitstr 分隔符
       * @return String 组合好的字符串
       * */
        public static String ArrayToString(Object[] objs, String splitstr) {
            StringBuffer str = new StringBuffer();
             if(objs==null){
                 return null;
             }
            for (int i = 0; i < objs.length; i++) {
                if(objs!=null){
                    if(str.length()>0){
                        str.append(splitstr);   
                    }
                    str.append(objs[i].toString());
                }
               
            }
            return str.toString();
        }
        
        
public static String printEToString(Exception e){
     if(e==null){
         return "";
     }
     StringWriter   sw   =   new   StringWriter(); 
     e.printStackTrace(new   PrintWriter(sw)); 
      return sw.toString();
}   

public static String trimString(String value){
    if(value==null){
        return null;
    }
    return value.trim();
}

/**利用正则表达式把表格形式的字符串,分解成数组   
 * @param sourceStr 原字符串
 * @param rowSplit 要分割字符串行的分隔符
 * @param columSplit 要分割字符列的分隔符
 * @return String[][] 分割后的字符数组
 * */       
public static String[][] parserStandardTableStrToTableArray(String tableStr,String rowSplit,String columSplit){
    try{
        rowSplit= "("+rowSplit+")+";
        columSplit="("+columSplit+")+";
    String[] temp=regExSplit(tableStr.trim(),rowSplit);
    String[][] tableArray=new String[temp.length][];
       for(int i=0;i<temp.length;i++){
           tableArray[i]=regExSplit(temp[i].trim(),columSplit);
       }
       temp=null;
       return tableArray;
    }catch(Exception e){
        LoggerService.error(" ParserUtil.parserStandardTableStrToTableArray error tableStr="+tableStr+"\r\nregExRowSplit="+rowSplit+"\r\nregExColumSplit="+columSplit,e);
        return null;
       }
}

public static void main(String[] args){
    String a="{\"cs\":true,\"commResp\":{\"srv_t\":1465223178},\"t\":26491,\"succ\":true,\"err\":0,\"nu\":118,\"action\":100028,\"err_t\":0,\"sid\":0}";
           
    	System.out.println(StringTool.regExfind(a, "\"t\":2\\d{4}"));
    
}
      }