package com.camelgames.slg.gmtools.service.report;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TimeZone;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadFactory;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;
import com.alibaba.fastjson.JSON;
import com.camelgames.slg.gmtools.bean.report.MailRecipient;

import com.camelgames.slg.gmtools.service.ReportStatService;
import com.camelgames.slg.gmtools.thread.ScheduleCallEvent;
import com.camelgames.slg.gmtools.thread.ScheduleEventManager;
import com.camelgames.tools.LoggerService;

import commontools.DateUtil;
import commontools.UcloudMailSender;

public abstract class ReportService {
	static private Map<String,ReportService> childs=new ConcurrentHashMap<String,ReportService>();//存放子类实例，以便于定时清除缓存
	static private Map<String,ReportService> repeatedRequest=new ConcurrentHashMap<String,ReportService>();
	static private boolean is_done_timer=false;//定时清理缓存是否已经开启
	protected String projectId;//项目标志
	protected boolean isDone=false;//当天是否正在或者已经运行过
	protected boolean clearCache=false;//是否清理缓存
	protected Map<String,Object> dataMap;//缓存数据
	
	static {
		if(!is_done_timer){
			startTimer();
			is_done_timer=true;
		}
	}
	
	/**
	 * 生成日报内容
	 * @param resourceId	日报类型
	 * @param projectId		项目标志
	 * */
	protected abstract String handleHtml(String resourceId) throws Exception;
	
	/**
	 * 生成日报数据模型
	 * @param	projectId	项目标志
	 * @param	clearCache	是否清除缓存数据后再运行
	 * */
	protected abstract Map<String,Object> handle(String projectId,boolean clearCache) throws Exception;
	
	/**
	 * 生成日报内容
	 * @param resourceId	日报类型
	 * @param projectId		项目标志
	 * */
	public final String handleHtml(String resourceId,String projectId)throws Exception{
		this.projectId=projectId;
		return handleHtml(resourceId);
	}
	
	/**日报接口*/
	public final void handleAuto(final String resourceId,final String projectId) throws Exception{
		final ReportService _this=this;
		childs.put(this.getClass().getName(), this);
		final String requestKey=_this.getClass().getName();
		synchronized(this){
			if(repeatedRequest.containsKey(requestKey)){
				LoggerService.info("find repeated request,lost");
				return;
			}else{
				repeatedRequest.put(requestKey, _this);
			}
		}
		ScheduleEventManager.instance.exeuteCallEvent(new ScheduleCallEvent(){
            @Override
            public Object exec() {
                long startTime=System.currentTimeMillis();
                try{
                    LoggerService.info("report projectId:{} resourceId:{},class is {} is started....", projectId,resourceId,_this.getClass().getName());
                    _this.projectId=projectId;
                    String content = handleHtml(resourceId);
                    if(resourceId!=null) saveHistoryReport(resourceId,content);
                    sendMail(StringUtils.isEmpty(resourceId)?"-1":resourceId,content);
                    LoggerService.info("report projectId:{} resourceId:{} is end time is {},class is {}", projectId,resourceId,System.currentTimeMillis()-startTime,_this.getClass().getName());
                }catch(Exception e){
                    e.printStackTrace();
                    LoggerService.error("report projectId:{} resourceId:{},class is {}  failed {}",projectId,resourceId,_this.getClass().getName(),e.getMessage());
                }finally{
                    repeatedRequest.remove(requestKey);
                    LoggerService.info("report projectId:{} resourceId:{} is end time is {},class is {}", projectId,resourceId,System.currentTimeMillis()-startTime,_this.getClass().getName());
                }
                return 1;
            }

            @Override
            public String getName() {
                return null;
            }
		});
	}
	
	/**
	 * 日报接口
	 * @param	resourceId	资源id
	 * @param	projectId	项目标志
	 * @param	clearCache	是否清楚缓存
	 * */
	public final void handleAuto(final String resourceId,final String projectId,final boolean clearCache) throws Exception{
		final ReportService _this=this;
		final String requestKey=_this.getClass().getName();
		synchronized(this){
			if(repeatedRequest.containsKey(requestKey)){
				LoggerService.info("find repeated request,lost");
				return;
			}else{
				repeatedRequest.put(requestKey, _this);
			}
		}
		childs.put(this.getClass().getName(), _this);
		ScheduleEventManager.instance.exeuteCallEvent(new ScheduleCallEvent(){
            @Override
            public Object exec() {
                long startTime=System.currentTimeMillis();
                try{
                    LoggerService.info("report projectId:{} resourceId:{},class is {} is started....", projectId,resourceId,_this.getClass().getName());
                    _this.clearCache=clearCache;_this.projectId=projectId;
                    String content =handleHtml(resourceId);
                    if(resourceId!=null)saveHistoryReport(resourceId,content);
                    sendMail(StringUtils.isEmpty(resourceId)?"-1":resourceId,content);
                }catch(Exception e){
                    e.printStackTrace();
                    LoggerService.error("report projectId:{} resourceId:{},class is {}  failed {}",projectId,resourceId,_this.getClass().getName(),e.getMessage());
                }finally{
                    _this.clearCache=false;
                    repeatedRequest.remove(requestKey);
                    LoggerService.info("report projectId:{} resourceId:{} is end time is {},class is {}", projectId,resourceId,System.currentTimeMillis()-startTime,_this.getClass().getName());
                }
                return null;
            }

            @Override
            public String getName() {
                
                return null;
            }
		});
	}
	
	/**
	 * 开启一个清理缓存的定时器
	 * */
	static private void startTimer(){
		String yyMMdd=DateUtil.getInstance().format("yyMMdd",TimeZone.getTimeZone("GMT+8:00"),new Date());
		Date startDate=DateUtil.getInstance().parse("yyMMdd HH:mm:ss",TimeZone.getTimeZone("GMT+8:00"),yyMMdd+" 23:59:59");
		new Timer().scheduleAtFixedRate(new TimerTask(){
			@Override
			public void run() {
				Iterator<Entry<String, ReportService>> iters = childs.entrySet().iterator();
				while(iters.hasNext()){
					ReportService _this=iters.next().getValue();
					_this.isDone=false;
					_this.dataMap=null;
					LoggerService.info("{} cache is cleared automatically", _this.getClass().getName());
				}
			}
		}, startDate, 86400000);
		LoggerService.info("clear task is running....");
	}
	
	static class ReportThreadFactory implements ThreadFactory{
		static long threadCount=0;
		@Override
		public Thread newThread(Runnable r) {
			Thread t=new Thread(r);
			t.setName("report-task-thread-"+threadCount);
			threadCount++;
			LoggerService.info("open task thread {}", t.getName());
			return t;
		}
	}
	
	public String getProjectId() {
		return projectId;
	}
	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}
	
	/**获取线程状况*/
	public static Map<String,Object> getInfos(){
		Map<String,Object> map=new HashMap<String,Object>();
		map.put("childs", childs);
		map.put("ThreadSize",ReportThreadFactory.threadCount);
		return map;
	}
	
	/**保存历史日报*/
	public void saveHistoryReport(final String resourceId,final String content){
	    ScheduleEventManager.instance.exeuteCallEvent(new ScheduleCallEvent(){
            @Override
            public Object exec() {
                ReportStatService.instance.getReportSystemJdbcTemplate().update(
                        "insert into history_report(resourceid,content,createtime) values(?,?,?)", 
                        new Object[]{resourceId,content,new Date().getTime()});
                return null;
            }
            @Override
            public String getName() {
                return null;
            }
	    });
	}
	
	protected abstract String getTitle();
	
	/**
     * 发送邮件
     * @param resourceId    日报id
     * @param content       邮件内容
     * */
    protected void sendMail(String resourceId,String content){
        MailRecipient recipient = (MailRecipient)ReportStatService.instance.getReportSystemJdbcTemplate().query("select * from mail_recipients where resource_id=?",new Object[]{Integer.valueOf(resourceId).intValue()},new ResultSetExtractor(){
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                return MailRecipient.parseSingle(rs);
            }
        });
        if(recipient==null||StringUtils.isEmpty(recipient.getRecipient())){
            LoggerService.debug("send mail failed , resourcId is {}, reciver is {}", resourceId,JSON.toJSONString(recipient));
            return;
        }
        LoggerService.debug("send mail,resourcId is {}, reciver is {}", resourceId,JSON.toJSONString(recipient));
        UcloudMailSender.getInstance().sendMail(
                recipient.getRecipient().split(";"),
                StringUtils.isEmpty(recipient.getCc())?null:recipient.getCc().split(";"), 
                getTitle(),content, "http");
    };
    
    /**清除缓存*/
    public static void clear(){
        Iterator<Entry<String, ReportService>> iters = childs.entrySet().iterator();
        while(iters.hasNext()){
            ReportService _this=iters.next().getValue();
            _this.isDone=false;
            _this.dataMap=null;
            LoggerService.info("{} cache is cleared manually", _this.getClass().getName());
        }
    }
}
