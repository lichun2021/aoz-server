
package commontools;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

import org.dom4j.Attribute;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.Node;
import org.dom4j.io.SAXReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <p>Title: XMLUtil</p> 
 * <p>Description: </p> 
 * @author liuhm
 * @version 1.0 2010-8-17
 */
public class XMLUtil {

	private static final Logger logger = LoggerFactory.getLogger(XMLUtil.class); 
	  /**
	    * 把String转化成Document对象
	    * @param xmlStr - xml的String对象
	    * @return Document null 
	    * 
	    */
	   public static Document parseStringToDocument(String xmlStr) 
	   {   
		   try {
			   Document document =DocumentHelper.parseText(xmlStr);	
			   return document;
		}
		catch (Exception e) {
			logger.error(" parser String to xml error.xmlStr="+xmlStr,e);
			return null;
		}
	   }
	   
   
   /**
    * 把String转化成Element对象
    * @param xmlStr - xml的String对象
    * @return Element null
    * 
    */
   public static Element parseStringToElement(String xmlStr) 
   {   
	   
		   Document document =parseStringToDocument(xmlStr);	
		   if(document!=null){
		   return document.getRootElement();
		   }else{
			   return null;
		   }
	
   }
   
 
   /**
    * 把Element转换成String
    * @param element - Element对象
    * @return java.lang.String
    * 
    */
   public static String parseElementToString(Element element) 
   {
	   return element.asXML();
   }
   
   /**
    * 把Document转换成String
    * @param Document - document对象
    * @return java.lang.String
    * 
    */
   public static String parseDocumentToString(Document document) 
   {
	   return document.asXML();
   }
   
   /**
    * 读取XML文件到Document对象
    * @param filePath
    * @return javax.swing.text.Document
 * @throws DocumentException 
    * @throws DocumentException 
    * @roseuid 46D3FA47029F
    */
   public static Document readFileToDocument(String filePath) throws DocumentException
   {     		   	   
		   SAXReader reader = new SAXReader();
		   Document doc = reader.read(new File(filePath));
		   
		return doc;
	
       
   }
     
   /**
    * 读取文件到字符串对象
    * @param filePath
    * @return javax.swing.text.Document
 * @throws IOException 
 * @throws DocumentException 
    * 
    */
   public static String readFileToString(String filePath) throws IOException 
   {    
       StringBuffer   buf;
       BufferedReader   breader;  
         
    	     breader   =   new   BufferedReader(new   FileReader(filePath));   
             buf   =   new   StringBuffer();   
             while(breader.ready())     
                   buf.append((char)breader.read());   
             breader.close();   
      
      
       return   buf.toString();   

   }
   /**
    * 新建一个简单的Element 对象
    * @param name
    * @param value
    * @return boolean
    * 
    */
   public static Element createElement(String name, String value) 
   {	Element element=DocumentHelper.createElement(name);
        element.setText(value);
        return element;  
   }
   /**
    * 新建一个简单的attribute 对象
    * @param name
    * @param value
    * @return boolean
    * 
    */
   public static Attribute createAttribute(Element owner,String name, String value) 
   {    return DocumentHelper.createAttribute(owner, name, value);
     
   }
   /**
    * 新建一个简单的Document 对象
    * @param name
    * @param value
    * @return boolean
    * 
    */
   public static Document createDocument() 
   {   return DocumentHelper.createDocument();
      
   }
   /**
    * 把Element 对象写入文件
    * @param Document
    * @param filePath - 文件路径
    * @return boolean
    * 
    */
   public static boolean WriteDocumentToFile(Document document, String filePath) 
   {	org.dom4j.io.XMLWriter xmlWriter =null;
	   try {	        
		  
			 xmlWriter = new org.dom4j.io.XMLWriter(
			new FileOutputStream(filePath));
			xmlWriter.write(document);
			
			return true;
		}
		catch (Exception e) {
			logger.error("save document error",e);			
		    return false; 
		}finally{
			try {
				xmlWriter.close();
			} catch (Exception e) {			
			}
		}
		
   }
   /**
    * 把Element 对象写入文件
    * @param Document
    * @param filePath - 文件路径
    * @return boolean
    * 
    */
   public static boolean WriteDocumentToFile(Document document, String filePath,String encode) 
   {	org.dom4j.io.XMLWriter xmlWriter =null;
        OutputStreamWriter osw = null;   
        FileOutputStream  fos=null;
	   try {	      
		   
		     fos = new FileOutputStream(filePath);   
           osw = new OutputStreamWriter(fos, encode);   
		  
			 xmlWriter = new org.dom4j.io.XMLWriter(osw);
			xmlWriter.write(document);
			
			return true;
		}
		catch (Exception e) {
			logger.error("save document error",e);			
		    return false; 
		}finally{
			if(xmlWriter!=null){
				try {				
					xmlWriter.close();
				} catch (Exception e) {			
				}
				
			}
			if(fos!=null){
				try {				
					fos.close();
				} catch (Exception e) {			
				}
				
			}
			if(osw!=null){
				try {				
					osw.close();
				} catch (Exception e) {			
				}
				
			}
		}
		
   }
   /**
    * 根据属性查找一个节点下的子节点
    * @param parentElement - 被查找的父节点
    * @param attribute - document的属性节点
    * @return javax.swing.text.Element
    * 
    */
   @SuppressWarnings("unchecked")
public List<Element> getElementByAttribute(Element parentElement, Attribute attribute) 
   {   
	   List<Element> nodeList=parentElement.elements();
	   List<Element> returnList=new ArrayList<Element>();
	   for (Element childNode : nodeList) {
		   if(childNode.attributeValue(attribute.getName()).equals(attribute.getValue())){
			   returnList.add(childNode);
		   }
	   }
    return null;
   }
   /**
    * 根据根据标签名查找子节点
    * @param parentElement - 被查找的父节点
    * @param String - Element的tagName
    * @return javax.swing.text.Element
    * 
    */ 
@SuppressWarnings("unchecked")
public List<Element> getElementByTagName(Element parentElement, String tagName){
	   List<Element> list=parentElement.elements(tagName);
	   return list;
}  
/**
 * 比较两个Element是否相等,内容一样的视为相等
 * @param parentElement - 被查找的父节点
 * @param element1 -Element
 * @param  element2 -Element
 * @return boolean  
 * 
 */ 
public boolean compare(Element element1, Element element2){
	   if(element1.asXML().equals(element2.asXML()))
	   {
		   return true;
	   }else{
		   return false;
	   }
	
}  

public static boolean WriteStringToFile(String str, String filePath,String encode) 
{	 OutputStreamWriter osw = null;   
      FileOutputStream  fos=null;
      BufferedWriter out=null;
         try {	      
	   
	     fos = new FileOutputStream(filePath);   
        osw = new OutputStreamWriter(fos, encode);   
	
      out = new BufferedWriter(osw);
     out.write(str);
    
	return true;
		}
		catch (Exception e) {
			logger.error("save request data failed！ ",e);			
		    return false; 
		}finally{
			if(out!=null){
				try {				
					out.close();
				} catch (Exception e) {			
				}
				
			}
			
			if(fos!=null){
				try {				
					fos.close();
				} catch (Exception e) {			
				}
				
			}
			if(osw!=null){
				try {				
					osw.close();
				} catch (Exception e) {			
				}
				
			}
			
			
			
		}
		
}

public static boolean WriteStringToFile(String str, String filePath) 
{	try {
	        
	 File myfile = new File(filePath);
     BufferedWriter out = new BufferedWriter(new FileWriter(myfile));
     out.write(str);
     out.close();
	return true;
		}
		catch (Exception e) {
			logger.error("save request data failed！ ",e);			
		    return false; 
		}
		
}

/**
 * 得到节点的text
 * 
 * @param element Document 节点对象
 * @param xpath 查询节点的路径 
 * @return String
 */
public static String getNodeText(Element element,String xpath){
	     Node node=element.selectSingleNode(xpath);
	    if(node==null){
	    	return null;
	    }else{
	    	return node.getText();
	    } 
}
/**
 * 得到节点
 * 
 * @param element Document 节点对象
 * @param xpath 查询节点的路径 
 * @return Node
 */
public static Element getSingleElement(Element element,String xpath){
	    Node node=element.selectSingleNode(xpath);
	    if(node!=null){
	    	return (Element)node;
	    }
	    return null;
	   
}

/**
 * 得到节点的List
 * 
 * @param element Document 节点对象
 * @param xpath 查询节点的路径 
 * @return String
 */
public static List<Element> getNodesList(Element element,String xpath){
	     List nodes=element.selectNodes(xpath);
	    if(nodes==null){
	    	return new ArrayList<Element>();
	    }else{
	    	return (List<Element>)nodes;
	    } 
}

public static void main(String[] args){
	
	Document doc=XMLUtil.parseStringToDocument("<?xml version=\"1.0\" encoding=\"GBK\"?><result><status>好的测试一下</status><data><dataset id=\"9501\"><row><id>admin</id><name>admin</name><password>admin</password><roleid>0</roleid><description>admin</description></row></dataset></data></result>");
	XMLUtil.WriteStringToFile("<?xml version=\"1.0\" encoding=\"utf-8\"?><result><status>好的测试一下</status><data><dataset id=\"9501\"><row><id>admin</id><name>admin</name><password>admin</password><roleid>0</roleid><description>admin</description></row></dataset></data></result>", "c://tesst.xml","utf-8");
	
	System.out.println("fdfd");
}
}
