package com.camelgames.slg.gmtools.service.activity;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.json.JSON;

import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.superkingserver.configs.Row;
import com.camelgames.superkingserver.configs.Sheet;
import com.camelgames.tools.JsonUtils;

import commontools.ExcelToXml;
import commontools.FileUtil;
import commontools.XMLUtil;

public class ResourceInterventionChecker implements ActivityChecker {
    /**
     * 检测标准：
     * 偏移为null或者0都抛错
     * 服务器组不允许有重叠部分出现
     * */
    @Override
    public void check(int groupId, ActivityInfo activity, Document document) throws Exception {
        Element root = document.getRootElement().element("map_rss_config");
        if(root==null){throw new Exception("请将index表的资源干预行的输出名称改为\"map_rss_config\"");}
        Sheet sheet = Sheet.create(root);
        List<Map<String, Integer>>list=new ArrayList<Map<String,Integer>>();
        Map<String, Integer>map=null;
        for (Row row : sheet.rows){
            map=new HashMap<String, Integer>();
            int group_id=row.getCellByName("group_id").getInt();
            int server_min=row.getCellByName("server_min").getInt();//最小服务器id
            int server_max=row.getCellByName("server_max").getInt();//最大服务器id
            map.put("server_min", server_min);
            map.put("server_max", server_max);
            list.add(map);
            String food_deviation=row.getCellByName("food_deviation").getString();//粮食偏移
            String wood_deviation=row.getCellByName("wood_deviation").getString();//木材偏移
            String stone_deviation=row.getCellByName("stone_deviation").getString();//石头偏移
            String iron_deviation=row.getCellByName("iron_deviation").getString();//铁矿偏移
            String gem_deviation=row.getCellByName("gem_deviation").getString();//钻石偏移

            if(food_deviation==null||wood_deviation==null||stone_deviation==null||iron_deviation==null||gem_deviation==null){
                throw new Exception("偏移出现null值");
            }
            if("0".equals(food_deviation.trim())||"0".equals(wood_deviation.trim())||"0".equals(stone_deviation.trim())||"0".equals(iron_deviation.trim())||"0".equals(gem_deviation.trim())){
                throw new Exception("偏移出现0值");
            } 
        }
        if(isOverlap(list)){throw new Exception("服务器id有重叠");}
    }
    /**
     * 检查服务器组之间是否出现重叠区,出现重叠返回true,否则返回false
     * */
    public boolean isOverlap(List<Map<String, Integer>> list){
        //按照server_min排序
        Collections.sort(list,new Comparator<Map<String, Integer>>(){
            @Override
            public int compare(Map<String, Integer> o1, Map<String, Integer> o2){
                int a=o1.get("server_min");
                int b=o2.get("server_min");
                return a-b;
            }
        });
       
        for (int i = 0; i < list.size()-1; i++) {
            int current=list.get(i).get("server_max");
            int next=list.get(i+1).get("server_min");
            if(current>=next){return true;}
        }
        return false;
    } 
    
    
    public static void main(String[] args) throws Exception {
        ResourceInterventionChecker checker=new ResourceInterventionChecker();
        byte[] data = FileUtil.getBytesFromFile(new File("E:\\local\\map_rss_config1.xlsx"));
        String xml = ExcelToXml.gen(data);
        Document document = XMLUtil.parseStringToDocument(xml);
        checker.check(0, null, document);
    }
}
