 package commontools;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import com.camelgames.slg.gmtools.log.LoggerService;

public class DateUtil {
	static private DateUtil instance=new DateUtil();
	static private Map<String,SimpleDateFormat> formatMap=new HashMap<String,SimpleDateFormat>();
    
    private DateUtil(){}
    /**
     * 获取DateUtil实例
     * */
    public static DateUtil getInstance(){
    	return instance;
    }
    /**
     * create a format
     * */
    private SimpleDateFormat createFormat(String pattern,TimeZone zone){
    	SimpleDateFormat format=new SimpleDateFormat(pattern);
    	if(zone!=null)format.setTimeZone(zone);
    	return format;
    }
    /**
     * get a format
     * */
    public SimpleDateFormat getFormat(String pattern,TimeZone zone){
    	String key=getKey(pattern,zone==null?"":zone.getID());
    	SimpleDateFormat format = formatMap.get(key);
    	if(format==null) {
    		format=createFormat(pattern,zone);
    		formatMap.put(key, format);
    	}
    	return format;
    }
    
    public SimpleDateFormat getLocaleFormat(String pattern,Locale locale){
        return new SimpleDateFormat(pattern,locale);
    }
    
    /**
     * get a key
     * */
    private String getKey(String pattern,String zone){
    	return pattern+zone;
    }
    /**
     * format a date
     * */
    public String format(String pattern,TimeZone zone,Date date){
    	return date==null?null:getFormat(pattern,zone).format(date);
    }
    /**
     * format a date
     * */
    public String format(String pattern,TimeZone zone,Long date){
    	return date==null?null:getFormat(pattern,zone).format(new Date(date));
    }
    /**
     * parse a date string
     * */
    public Date parse(String pattern,TimeZone zone,String dateStr){
    	Date date=null;
    	try {
    		date=getFormat(pattern,zone).parse(dateStr);
		} catch (ParseException e) {
			LoggerService.logError("parse date string failed", e);
		}
		return date;
    }
    /**
     * 获取n天前或者后的日期
     * */
    public String getlastDate(String pattern,TimeZone zone,int n){
    	Calendar cal=zone==null?Calendar.getInstance():Calendar.getInstance(zone); 
    	cal.setTimeInMillis(new Date().getTime());
    	cal.add(Calendar.DAY_OF_MONTH, n);
    	return format(pattern,zone,cal.getTime());
    }
    
    /**
     * 获取n天前或者后的日期
     * */
    public String getlastDate(String pattern,Locale locale,int n){
        Calendar cal=Calendar.getInstance();
        cal.setTimeInMillis(new Date().getTime());
        cal.add(Calendar.DAY_OF_MONTH, n);
        return getLocaleFormat(pattern,locale).format(new Date(cal.getTimeInMillis()));
    }
    
    /**
     * 计算时间间隔,返回值格式为xxx天xxx小时xxx分钟xxx秒
     * */
    public String calTimeInterval(long start,long end){
        long between=(end-start)/1000;
        long day=between/(24*3600);
        long remainder=between%(24*3600);
        long hour=remainder/3600;
        remainder=remainder%(60*60);
        long minute=remainder/60;
        long second=remainder%60;
        return ""+day+"天"+hour+"小时"+minute+"分"+second+"秒";
    }
    /**
     * 计算时间间隔，返回值格式为xxx天xxx小时xxx分钟xxx秒
     * */
    public String calTimeInterval(Date start,Date end){
        return calTimeInterval(start.getTime(),end.getTime());
    }
    
    public static void main(String[]args){
    	//DateUtil.getInstance().format("yyyy-MM-dd HH:mm:ss", TimeZone.getTimeZone("GMT+0:00"), new Date());
    	
    	
    	//System.out.println(str);
    }
}
