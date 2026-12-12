import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;


public class ItemToResource {

    public static void main(String[] args){
        String dir = "E:\\work_data\\svn\\ares\\数据配置文档\\线上服务器配置\\svnupdate";
        try{
           String[][] items = new String[][]{{"67174413","钻石","0"},{"67174409","粮食","0"},{"67174403","木材","0"},{"67174405","石头","0"},{"67174407","铁","0"},{"67174417","城墙血","0"},{"67174423","体力","0"},{"67174421","战斗力","0"},{"67240116","联盟贡献","0"},{"67174424","玩家经验","0"},{"67240116","联盟荣誉","0"},{"67240127","联盟积分","0"},{"67174428","军衔经验","0"},{"67174429","守护之力","0"},{"67174426","幸运币","0"},{"67174427","水晶币","0"},
                   {"68026370","灭迹巨炮","6"},
                   {"68026371","力场装甲","6"},
                   {"68026372","热熔火炮","6"},
                   {"68026373","重力大炮","6"},
                   {"68026374","反引核心","6"},
                   {"68026375","电磁轨炮","6"},
                   {"68026376","偏转立场","6"},
                   {"68026377","空间护盾","6"},
                   {"68026379","电浆发射器","6"},
                   {"68026380","黑洞核心","6"},
                   {"68026382","动能装甲","6"},
                   {"68026383","热熔枪","6"},
                   {"68026384","遥感弹药","6"},
                   {"68026385","钛金装甲","6"},
                   {"68026386","幻影装甲","6"},
                   {"68026388","人造黑洞","6"},
                   {"68026390","离子发生器","6"},
                   {"68026391","爆破弹矢","6"},
                   {"68026392","强光弹药","6"},
                   {"68026393","震颤弹药","6"},
                   {"68026394","动力骨架","6"},
                   {"68026395","狂血药剂","6"},
                   {"68026396","扩容模块","6"},
                   {"68026397","动能转换器","6"},
                   {"68026398","热熔护盾","6"},
                   {"68026399","统领模组","6"},
                   {"67502182","胡萝卜","3"}};
           
           
            Document newDoc = DocumentHelper.createDocument();
           Element newRootElement = DocumentHelper.createElement("root");
           newDoc.add(newRootElement);       
        for(String[] ss : items){
            Element item=newRootElement.addElement("item");
            Element gidElement = item.addElement("gid");
            gidElement.addText(ss[0]);
            Element nameElement = item.addElement("name");
            nameElement.addText(ss[1]);
            Element typeElement = item.addElement("type");
            typeElement.addText(ss[2]);
            Element levelElement = item.addElement("level");
         
            levelElement.addText("0");
            
        }
        Document doc = readFileToDocument(dir+"/item.xml");
        Element rootElement = doc.getRootElement();
        List<Element> list = rootElement.elements();
        for(Element source:list){
            Element item=newRootElement.addElement("item");
            Element gidElement = item.addElement("gid");
            gidElement.addText(source.element("gid").getText());
            Element nameElement = item.addElement("name");
            nameElement.addText(source.element("name").getText());
            Element typeElement = item.addElement("type");
            typeElement.addText(source.element("type").getText());
            Element levelElement = item.addElement("level");
            int level = Integer.parseInt(source.element("level").getText());
            levelElement.addText(String.valueOf(level));
            
        }
        WriteDocumentToFile(newDoc,dir+"/resource_config.xml");
        
        }catch(Exception e){
            
        e.printStackTrace();
        }
        
    }
    
   
    public static Document readFileToDocument(String filePath) throws DocumentException
    {                   
            SAXReader reader = new SAXReader();
            Document doc = reader.read(new File(filePath));
            
         return doc;
     
        
    }
    
    public static boolean WriteDocumentToFile(Document document, String filePath) 
    {    org.dom4j.io.XMLWriter xmlWriter =null;
        try {            
           
              xmlWriter = new org.dom4j.io.XMLWriter(
             new FileOutputStream(filePath));
             xmlWriter.write(document);
             
             return true;
         }
         catch (Exception e) {
           e.printStackTrace();
             return false; 
         }finally{
             try {
                 xmlWriter.close();
             } catch (Exception e) {         
             }
         }
         
    }
 
}
