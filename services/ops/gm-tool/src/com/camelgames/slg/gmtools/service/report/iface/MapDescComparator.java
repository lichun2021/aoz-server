package com.camelgames.slg.gmtools.service.report.iface;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.Map;

public class MapDescComparator implements Comparator<Map<String,String>> {
    private String keyName;
    private SimpleDateFormat format;
    private int type;//0表示数字,1表示日期字符串
    
    public MapDescComparator(String keyName,int type){
        this.keyName=keyName;
        this.type=type;
    }
    
    public MapDescComparator(String keyName,SimpleDateFormat format,int type){
        this.keyName=keyName;
        this.type=type;
        this.format=format;
    }
    
    @Override
    public int compare(Map<String,String> o1, Map<String,String> o2) {
        String v1=o1.get(keyName),v2=o2.get(keyName);
        boolean isDecimal=v1.contains(".")||v2.contains(".");
        if(type==0){
            if(isDecimal){
                double d1=Double.valueOf(v1.trim()),d2=Double.valueOf(v2.trim());
                return d1<d2?1:-1;
            }else{
                long l1=Long.valueOf(v1.trim()),l2=Long.valueOf(v2.trim());
                return l1<l2?1:-1;
            }
        }else if(type==1){
        	Date date1=null,date2=null;
            try {
                date1=format.parse(o1.get(keyName));
                date2=format.parse(o2.get(keyName));
            } catch (ParseException e) {
                e.printStackTrace();
            }
            return date1.getTime()<date2.getTime()?1:-1;
        }else{
        	return 0;
        }
    }
}
