package com.camelgames.slg.gmtools.service.report;

import java.io.UnsupportedEncodingException;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.Element;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.bean.DataSourceImpl;
import com.camelgames.slg.gmtools.bean.GiftReport;
import com.camelgames.slg.gmtools.bean.Activity.ActivityAllInfo;
import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig.QueryServerType;
import com.camelgames.slg.gmtools.bean.configs.workingservers.AllianceWarServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.DbConnectConfig;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.WorkingGroup;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.ActivityService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.query.QueryData;
import com.camelgames.superkingserver.configs.Row;
import com.camelgames.superkingserver.configs.Sheet;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.TextTemplateWrapper;

import commontools.XMLUtil;

public class GiftReportService {
    public static GiftReportService instance;
    public static Set<Integer> validServerIds=new HashSet<Integer>();
    public static Set<Integer> activityServerIds=new HashSet<Integer>();
    public static Map<Integer, Long> serverOpenTime=new HashMap<Integer, Long>();
    public static ExecutorService pool=null;
    public static List<Map> resultList=null;
    public static boolean flag=false;
    private static TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
    private JdbcTemplate reportJdbcTemplate;
    static{
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
        pool = Executors.newFixedThreadPool(120);
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    public GiftReportService() { instance = this; }
    /**
     * 由程序调用
     * */
    public void sendResult(final String resourceId){
        new Thread(new Runnable(){
            @Override
            public void run() {
                getResult_new(resourceId);
            }
        }).start();
    }
    
    /**
     * 实时
     * */
    public String getResult_new(String resourceId){
        List<Map> result=null;
        try {
            result=giftIncomeAnalysisReport();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Map dataMap=new HashMap();
        dataMap.put("dataList", result);
        String html=templateWrapper.transform("report/giftReport.html", dataMap);
        if(resourceId!=null){
            new Thread(ReportDataBase.getInstance(Integer.valueOf(resourceId),html,new Date().getTime(),reportJdbcTemplate)).start();
        }
        return html;
    }
    
    
    public List<Map> getResult() throws Exception{
        if(resultList==null&&!flag){
            giftIncomeAnalysisReport();
        }
        return resultList;
    }
    public void clear(){
        resultList=null;
        flag=false;
    }
    
    
    
    public List<Map> giftIncomeAnalysisReport() throws Exception{
        flag=true;
        List<Map>result=new ArrayList<Map>();
        try{
            //获取所有服务器的开服时间
            getServerOpenTime();
            //获取所有游戏服的服务器id（不含被合服务器的id以及不在期限内的服务器）
            getAllGameServerIds();
            
            
            List<GiftReport> baseInfo=new ArrayList<GiftReport>();
            //获取时间区间内的所有礼包信息
            getGiftAndActivityRelation(baseInfo);
            //添加礼包在区间内的有效区间
            addTime(baseInfo);
            //精确赛选
            filter(baseInfo);
            //添加该礼包所覆盖的服务器id
            getGiftAndServerRelation(baseInfo);
            //添加该礼包的礼包收入，礼包第一层购买人数
            mergeBaseInfoAndGiftIncomeNew(baseInfo);
            //添加该礼包的非礼包收入
            sumUGiftIncomeGroupByGid(baseInfo);
            //付费汇总
            fillTotalIncomeNew(baseInfo);
            
            
            //活跃-周期内累计活跃查询
            fillNumOfPersons(baseInfo);
            //付费-周期内累计付费人数查询
            fillPayNumber(baseInfo);
            //礼包分GID-复购查询
            fillRepurchase(baseInfo);
            //转视图
            for (GiftReport giftReport : baseInfo){
                System.out.println("json:"+JsonUtils.toString(giftReport));
                result.add(giftReport.toMap());
            }
            resultList=result;
        }catch (Exception e) {
            flag=false;
            LoggerService.logError("", e);
        }
        return result;
    }
    //根据礼包生效时间做进一步筛选
    public void filter(List<GiftReport> baseInfo){
        
        
        
        
    }
    //获取所有服务器的开服时间
    public void getServerOpenTime() throws Exception{
        serverOpenTime.clear();
        JdbcTemplate template = CustomQueryGroupManager.instance.getActivityDbTemplate();
        template.query("select * from server_loop_open_time", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    serverOpenTime.put(rs.getInt("server_id"), rs.getLong("open_time"));
                }
                return null;
            }
        });
    }
    //付费-周期内累计付费人数查询
    public void fillPayNumber(List<GiftReport> baseInfo) throws InterruptedException{
        Set<String> set=new HashSet<String>();
        for (GiftReport giftReport : baseInfo) {
            set.addAll(giftReport.getEffectiveDuration());
        }
        Map<String, List<PayNumber>> dataMap=new HashMap<String, List<PayNumber>>();
        for (String dateStr : set) {
            dataMap.put(dateStr, new ArrayList<GiftReportService.PayNumber>());
            int threadNum=100;
            int length=activityServerIds.size();
            List<Callable<Object>> threadList=new ArrayList<Callable<Object>>();
            ArrayList<Integer> serverIdsList = new ArrayList<Integer>(activityServerIds);
            int tl = length % threadNum == 0 ? length / threadNum : (length/threadNum + 1);
            for (int i = 0; i < threadNum; i++) {
                int end = (i + 1) * tl;
                if(i * tl>length){break;}
                Callable<Object> thread=new CalculatePayNumberThread(serverIdsList, i * tl, end > length ? length : end,dataMap.get(dateStr),dateStr);
                threadList.add(thread);
            }
            pool.invokeAll(threadList);
        }
        Set<String> keys = dataMap.keySet();
        for (String key : keys) {
            List<PayNumber>data=dataMap.get(key);
            for (GiftReport giftReport : baseInfo) {
                if(giftReport.getEffectiveDuration().contains(key)){
                    for (PayNumber payNumber : data) {
                        if(giftReport.getServerIds()==null||payNumber==null){continue;}
                        if(giftReport.getServerIds().contains(Integer.valueOf(payNumber.getServerId()))){
                            giftReport.addPayNum(payNumber.getNum());
                        }
                    }
                }
            }
        }
    }
    //活跃-周期内累计活跃查询
    public void fillNumOfPersons(List<GiftReport> baseInfo) throws InterruptedException{
        Set<String> set=new HashSet<String>();
        for (GiftReport giftReport : baseInfo) {
            set.addAll(giftReport.getEffectiveDuration());
        }
        Map<String, List<ActivNumber>> dataMap=new HashMap<String, List<ActivNumber>>();
        for (String dateStr : set) {
            dataMap.put(dateStr, new ArrayList<GiftReportService.ActivNumber>());
            int threadNum=100;
            int length=activityServerIds.size();
            List<Callable<Object>> threadList=new ArrayList<Callable<Object>>();
            ArrayList<Integer> serverIdsList = new ArrayList<Integer>(activityServerIds);
            int tl = length % threadNum == 0 ? length / threadNum : (length/threadNum + 1);
            for (int i = 0; i < threadNum; i++) {
                int end = (i + 1) * tl;
                if(i * tl>length){break;}
                Callable<Object> thread=new CalculateActivNumberThread(serverIdsList, i * tl, end > length ? length : end,dataMap.get(dateStr),dateStr);
                threadList.add(thread);
            }
            pool.invokeAll(threadList);
        }
        Set<String> keys = dataMap.keySet();
        for (String key : keys) {
            List<ActivNumber>data=dataMap.get(key);
            for (GiftReport giftReport : baseInfo) {
                if(giftReport.getEffectiveDuration().contains(key)){
                    for (ActivNumber activNumber : data) {
                        if(giftReport.getServerIds()==null||activNumber==null){continue;}
                        if(giftReport.getServerIds().contains(Integer.valueOf(activNumber.getServerId()))){
                            giftReport.addActiveNum(activNumber.getNum());
                        }
                    }
                }
            }
        }
    }
    //活动有效区间获取
    public void addTime(List<GiftReport> baseInfo) throws ParseException{
        for (GiftReport giftReport : baseInfo) {
            DateHandle.calculateLastTuesday(giftReport);
            DateHandle.calculateMonday(giftReport);
            DateHandle.calculateEffectiveInterval(giftReport);
        }
    }
    //礼包分GID-复购查询
    public void fillRepurchase(List<GiftReport> baseInfo) throws Exception{
        List<Repurchase> data = DataHandle.getRepurchaseList();
        for (GiftReport giftReport : baseInfo) {
            for (Repurchase repurchase : data) {
                //if(giftReport.getGid()==repurchase.getGid()&&repurchase.packLevel==1){
                if(giftReport.getGid()==repurchase.getGid()){
                    giftReport.addNumOfRepurchase(repurchase.getNumOfRepurchase());
                    giftReport.addWeeklyAverageFee(repurchase.getWeeklyAverageFee());
                    giftReport.addHalfMonthlyAverageFee(repurchase.getHalfMonthlyAverageFee());
                    giftReport.addMonthlyAverageFee(repurchase.getMonthlyAverageFee());
                }
            }
        }
    }
    /**
     * 付费汇总-分渠道（支付渠道）
     * @throws Exception
     * */
    public void fillTotalIncomeNew(List<GiftReport> baseInfo) throws Exception{
        List<PayTotal> data = DataHandle.getPayTotalList();
        for (GiftReport giftReport : baseInfo) {
            for (PayTotal payTotal : data) {
                if(giftReport.getServerIds()==null||payTotal==null){continue;}
                if(giftReport.getServerIds().contains(Integer.valueOf(payTotal.getServerId()))){
                    giftReport.addTotalIncome(payTotal.getTotalRevenue());
                }
            }
        }
    }
    /**
     * 付费汇总-分渠道（支付渠道）
     * @throws Exception 
     * */
    public void fillTotalIncome(List<GiftReport> baseInfo) throws Exception{
        Set<String> set=new HashSet<String>();
        for (GiftReport giftReport : baseInfo) {
            set.addAll(giftReport.getEffectiveDuration());
        }
        List<String> dateList=new ArrayList<String>(set);
        Map<String, List<PayTotal>> dataMap=new HashMap<String, List<PayTotal>>();
        int threadNum=2;
        int length=dateList.size();
        List<Thread> threadList=new ArrayList<Thread>();
        int tl = length % threadNum == 0 ? length / threadNum : (length/threadNum + 1);
        for (int i = 0; i < threadNum; i++) {
            int end = (i + 1) * tl;
            if(i * tl>length){break;}
            Thread thread=new CalculatePayTotalThread(dateList, i * tl, end > length ? length : end,dataMap);
            threadList.add(thread);
            thread.start();
        }
        for (Thread thread : threadList){
            thread.join();
        }
        
        Set<String> keys = dataMap.keySet();
        for (String key : keys) {
            List<PayTotal>data=dataMap.get(key);
            for (GiftReport giftReport : baseInfo) {
                if(giftReport.getEffectiveDuration().contains(key)){
                    for (PayTotal payTotal : data) {
                        if(giftReport.getServerIds()==null||payTotal==null){continue;}
                        if(giftReport.getServerIds().contains(Integer.valueOf(payTotal.getServerId()))){
                            giftReport.addTotalIncome(payTotal.getTotalRevenue());
                        }
                    }
                }
            }
        }
    }
    //礼包-礼包销售情(月/周/基金/钻石)
    public void sumUGiftIncomeGroupByGidNew(List<GiftReport> baseInfo) throws Exception{
        List<NonGiftRevenue> data = DataHandle.getNonGiftRevenue();
        if(data==null){return;}
        for (NonGiftRevenue nonGiftRevenue : data) {
            for (GiftReport giftReport : baseInfo) {
                if(giftReport.getServerIds()==null){continue;}
                if(giftReport.getServerIds().contains(Integer.valueOf(nonGiftRevenue.getServerId()))){
                    giftReport.adduGiftIncome(nonGiftRevenue.getPayCount());
                }
            }
        }
    }
    
    /**
     * 获取所有服务器上的非礼包收入，并按照gid分组对收入求和
     * @throws Exception 
     * */
    public void sumUGiftIncomeGroupByGid(List<GiftReport> baseInfo) throws Exception{
        for (GiftReport giftReport : baseInfo) {
            List<NonGiftRevenue> data = DataHandle.getNonGiftRevenue(giftReport);
            System.out.println("incomegid="+giftReport.getGid()+":"+JsonUtils.toString(data));
            if(data==null){System.out.println("nullgid="+giftReport.getGid()+":"+JsonUtils.toString(giftReport.toMap()));continue;}
            for (NonGiftRevenue nonGiftRevenue : data) {
                if(nonGiftRevenue==null||giftReport.getServerIds()==null){continue;}
                giftReport.adduGiftIncome(nonGiftRevenue.getPayCount());
            }
        }
    }
    //尝试获取连接，直至成功
    public static Connection getConnection(DbConnectConfig dbConfig){
        Connection con=null;
        try {
            con=DriverManager.getConnection(dbConfig.getDbUrl(),dbConfig.getUser(), dbConfig.getPassword());
        } catch (SQLException e) {
            //e.printStackTrace();
            try {
                Thread.sleep(1000*3);
            } catch (InterruptedException e1){
                e1.printStackTrace();
            }
            return getConnection(dbConfig);
        }
        return con;
    }
    //关闭数据库连接
    public static void close(Connection con){
        try {
            if(con!=null&&!con.isClosed()){
                con.close();
                con=null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    /**
     * 获取活动关联的服务器id
     * @throws Exception
     * @throws DataAccessException
     * */
    public void getGiftAndServerRelation(List<GiftReport> list) throws DataAccessException, Exception{
        activityServerIds.clear();
        final Long maxTime=DateHandle.calculateMonday();
        for (final GiftReport giftReport : list) {
            CustomQueryGroupManager.instance.getActivityDbTemplate().query("SELECT server_id FROM activity.activity_server where activity_id=? and enable=1", new Object[]{giftReport.getActivityId()}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    
                    while(rs.next()){
                        if(giftReport.getServerIds()==null){
                            giftReport.setServerIds(new HashSet<Integer>());
                        }
                        Integer serverId=rs.getInt("server_id");
                        if(validServerIds.contains(serverId)){
                            if(serverOpenTime.get(serverId)!=null&&serverOpenTime.get(serverId)<maxTime){//排除不在期限内的服务器
                                giftReport.addServerId(serverId);
                                activityServerIds.add(serverId);
                            }
                        }
                    }
                    return null;
                }
            });
        }
    }
    
    /**
     * 获取所有游戏服的服务器id（不含被合服务器的id）
     * */
    public static void getAllGameServerIds(){
        validServerIds.clear();
        List<GameServer> servers = CustomQueryGroupManager.instance.getDefaultWorkingGroup().getGameServers();
        for (GameServer gameServer : servers) {
            //排除泰奇服
            int serverType=gameServer.getGameServerType();
            if(serverType==2||serverType==3||serverType==4){continue;}
            validServerIds.add(gameServer.getGameServerId());
        }
    }
    
    /**
     *礼包-礼包销售情况分服（新）
     * */
    public void mergeBaseInfoAndGiftIncome(List<GiftReport> baseInfo) throws Exception{
        int threadNum=10;
        int length=baseInfo.size();
        List<Callable<Object>> threadList=new ArrayList<Callable<Object>>();
        int tl = length % threadNum == 0 ? length / threadNum : (length/threadNum + 1);
        for (int i = 0; i < threadNum; i++) {
            int end = (i + 1) * tl;
            Callable<Object> thread=new CalculateIncomeThread(baseInfo, i * tl, end > length ? length : end);
            threadList.add(thread);            
        }
        pool.invokeAll(threadList);
    }
    public void mergeBaseInfoAndGiftIncomeNew(List<GiftReport> baseInfo) throws Exception{
        List<SaleState> data = DataHandle.getSaleStateList();
        for (SaleState saleState : data) {
            for (GiftReport giftReport : baseInfo) {
                if(giftReport.getGid()==saleState.getGid()){
                    giftReport.addGiftCome(saleState.getSumAmount());
                    switch (saleState.getPlevel()) {
                        case 1:
                            giftReport.addFirstNum(saleState.getPuCount());
                            break;
                        case 2:
                            giftReport.addSecondNum(saleState.getPuCount());
                            break;
                        case 3:
                            giftReport.addThirdNum(saleState.getPuCount());
                            break;
                        case 4:
                            giftReport.addFourthNum(saleState.getPuCount());
                            break;
                        case 5:
                            giftReport.addFifthNum(saleState.getPuCount());
                            break;
                        case 6:
                            giftReport.addSixthNum(saleState.getPuCount());
                            break;
                        case 7:
                            giftReport.addSeventhNum(saleState.getPuCount());
                            break;
                        case 8:
                            giftReport.addEighthNum(saleState.getPuCount());
                            break;
                        case 9:
                            giftReport.addNinthNum(saleState.getPuCount());
                            break;    
                        default:
                            break;
                    }
                    break;
                }
            }
        }
    }
    
    public List<ActivityAllInfo> getActivityItemValidActReaderDataNew(int workingGroupId, int[] types, long checkTime) throws Exception{
        final List<ActivityAllInfo> dataList = new ArrayList<ActivityAllInfo>();
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        String type_sql = "";
        for (int type : types) {
            if (type_sql.length() > 0) { type_sql = type_sql + " or "; }
            type_sql = type_sql + " type= " + type;
        }
        String sql = "select act.*,act_data.xml_data  from activity act, activity_data act_data where act.id=act_data.activity_id  and act.scrap=0 and (" + type_sql + ") and act.end_time>"+ checkTime;
        jdbcTemplate.query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    ActivityAllInfo info = new ActivityAllInfo();
                    ActivityInfo data = new ActivityInfo();
                    data.processRow(rs);
                    if(data.id==4627){
                        System.out.println("======>====>");
                    }
                    info.actInfo = data;
                    Blob b = rs.getBlob("xml_data");
                    if (b != null) {
                        String value = null;
                        try {
                            value = new String(b.getBytes(1, (int) b.length()), "utf-8");
                        } catch (UnsupportedEncodingException e) {
                            e.printStackTrace();
                        }
                        info.xmlData = value;
                    }
                    dataList.add(info);
                }
                return null;
            }
        });
        return dataList;
    }
    
    public List<ActivityAllInfo> getActivityItemValidActReaderData(int workingGroupId, int[] types, long checkTime) throws Exception{
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        String type_sql = "";
        for (int type : types) {
            if (type_sql.length() > 0) { type_sql = type_sql + " or "; }
            type_sql = type_sql + " type= " + type;
        }
        String sqlNum="select count(1) count  from activity act, activity_data act_data where act.id=act_data.activity_id  and act.scrap=0 and (" + type_sql + ") and act.end_time>"+ checkTime;
        int count=(Integer)jdbcTemplate.query(sqlNum, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()){
                    return rs.getInt("count");
                }
                return 0;
            }
        });
        List<ActivityAllInfo> dataList = new ArrayList<ActivityAllInfo>();
        List<Callable<Object>> threadList=new ArrayList<Callable<Object>>();
        int threadNum=5;
        int offset=80;//偏移量
        String sql = "select act.*,act_data.xml_data  from activity act, activity_data act_data where act.id=act_data.activity_id  and act.scrap=0 and (" + type_sql + ") and act.end_time>"+ checkTime+" order by act.id asc";
        long t=System.currentTimeMillis();
        for (int j = 0; j <threadNum; j++) {
            ReadActivityThead thread=new ReadActivityThead(dataList, j,count,threadNum,offset,sql);
            threadList.add(thread);
        }
        pool.invokeAll(threadList);
        System.out.println("查询耗费时间:"+(System.currentTimeMillis()-t));
        return dataList;
    }
    
    /**
     * 获取礼包与活动的关系
     * */
    public void getGiftAndActivityRelation(List<GiftReport> baseInfo) throws Exception{
        List<ActivityAllInfo> list=getActivityItemValidActReaderDataNew(1, new int[] { 1003 }, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("2017-06-22 00:00:00").getTime());
        //List<ActivityAllInfo> list = ActivityService.instance.getActivityItemValidActReaderData(1, new int[] { 1003 }, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("2017-06-22 00:00:00").getTime());
        
        Map<Integer, GiftReport> relation=new HashMap<Integer, GiftReport>();
        for (ActivityAllInfo oldActivityInfo : list){
            Document oldDocument = XMLUtil.parseStringToDocument(oldActivityInfo.xmlData);
            getPaymentConfList(oldActivityInfo, oldDocument,relation);
        }
        Collection<GiftReport> values = relation.values();
        Iterator<GiftReport> iterators = values.iterator();
        Map<Integer, GiftReport> result=new HashMap<Integer, GiftReport>();
        long beginTime=DateHandle.calculateLastTuesday();
        long endTime=DateHandle.calculateMonday();
        while(iterators.hasNext()){
            GiftReport item = iterators.next();
            long begin = item.getBeginTime();
            long end = item.getEndTime();
            //赛选规则：与区间有交集的活动
            if(end>beginTime){
                if(begin<endTime){
                    result.put(item.getGid(), item);
                }
            }
        }
        
        Collection<GiftReport> values1 = result.values();
        Iterator<GiftReport> items = values1.iterator();
        while(items.hasNext()){
            baseInfo.add(items.next());
        }
    }
    
    //获取上周2到本周1的时间区间，以日期字符串表示
    public Map<String, String> getDate(){
        Map<String, String>result=new HashMap<String, String>();
        Calendar beginStandard=Calendar.getInstance();
        Calendar endStandard=Calendar.getInstance();
        Calendar now=Calendar.getInstance();
        now.setTime(new Date());
        //判断当前处于一个星期的第几天(按照中国的习俗)
        int num=now.get(Calendar.DAY_OF_WEEK)-1;
        int offset=2-num;
        int offset2=8-num;
        beginStandard.add(Calendar.DAY_OF_WEEK, offset-7);
        endStandard.add(Calendar.DAY_OF_WEEK, offset2-7);
        result.put("begin", DateHandle.format2.format(beginStandard.getTime()));
        result.put("end", DateHandle.format2.format(endStandard.getTime()));
        return result;
    }
    //获取上周2到本周1的时间区间，以毫秒表示
    public Map<String, Long> getMillisecondDate() throws ParseException{
        Map<String, Long> result=new HashMap<String, Long>();
        Map<String, String> map = getDate();
        long begin = DateHandle.format1.parse(DateHandle.format.format(DateHandle.format2.parse(map.get("begin")))+" 00:00:00").getTime();
        long end = DateHandle.format1.parse(DateHandle.format.format(DateHandle.format2.parse(map.get("end")))+" 23:59:59").getTime();
        result.put("begin", begin);
        result.put("end", end);
        return result;
    }
    
    
    /**
     * 判断是否在日期区间内
     * @throws ParseException 
     * */
    public boolean isInPeriod(long begin,long end) throws ParseException{
        Calendar beginStandard=Calendar.getInstance();
        Calendar endStandard=Calendar.getInstance();
        Calendar now=Calendar.getInstance();
        now.setTime(new Date());
        //判断当前处于一个星期的第几天(按照中国的习俗)
        int num=now.get(Calendar.DAY_OF_WEEK)-1;
        int offset=2-num;
        int offset2=8-num;
        beginStandard.add(Calendar.DAY_OF_WEEK, offset-7);
        endStandard.add(Calendar.DAY_OF_WEEK, offset2-7);
        beginStandard.setTimeInMillis(DateHandle.format1.parse(DateHandle.format.format(new Date(beginStandard.getTimeInMillis()))+" 00:00:00").getTime());
        endStandard.setTimeInMillis(DateHandle.format1.parse(DateHandle.format.format(new Date(endStandard.getTimeInMillis()))+" 23:59:59").getTime());
        //礼包时间区间为上周二到本周一
        if(begin>=beginStandard.getTimeInMillis()&&begin<=endStandard.getTimeInMillis()&&end>=beginStandard.getTimeInMillis()&&end<=endStandard.getTimeInMillis()){return true;}
        //礼包开始时间早于上周二，结束时间大于本周一
        if(begin<=beginStandard.getTimeInMillis()&&end>=endStandard.getTimeInMillis()){return true;}
        return false;
    }
    
    /**
     * 获取所有活动信息
     * @throws Exception
     * */
    public List<Map> getAllGiftInfos() throws Exception{
        return ActivityService.instance.getAllActivityBrief(1);
    }
    
    public List<Map> wrap(int queryId,String serverIds,Map conditions) throws Exception{
        List<Map> temList=new ArrayList<Map>();
        Map map = CustomQueryService.instance.query(queryId,serverIds,conditions,false);
        List<String> column=(List<String>)map.get("column");
        List<List> data=(List<List>)map.get("data");
        for (List list : data) {
            Map item=new HashMap();
            for(int i=0;i<column.size();i++){
                item.put(column.get(i), list.get(i));
            }
            temList.add(item);
        }
        return temList;
    }
    /**
     * 礼包销售情况分服（新）
     * @throws Exception 
     * */
    public List<GiftReport> getGiftPaymentByServer(String begin,String end) throws Exception{
        List<GiftReport> result=new ArrayList<GiftReport>();
        Map<String, GiftReport>temMap=new HashMap<String, GiftReport>();
        Map conditions=new HashMap();
        conditions.put("@d1", begin);
        conditions.put("@d2", end);
        List<Map> temList=wrap(629, null, conditions);
        for (Map m : temList){
            String key=m.get("pgid").toString();
            String income=m.get("sum_amount").toString();
            int plevel=Integer.valueOf(m.get("plevel").toString());
            int pu_count=Integer.valueOf(m.get("pu_count").toString());
            if(!temMap.containsKey(key)){
                GiftReport giftReport=new GiftReport();
                giftReport.setGid(Integer.valueOf(key));
                temMap.put(key, giftReport);
            }else{
                temMap.get(key).addGiftCome(Double.valueOf(income));
                if(plevel==1){
                    temMap.get(key).addFirstNum(pu_count);
                }else if(plevel==2){
                    temMap.get(key).addSecondNum(pu_count);
                }else if(plevel==3){
                    temMap.get(key).addThirdNum(pu_count);
                }else if(plevel==4){
                    temMap.get(key).addFourthNum(pu_count);
                }else if(plevel==5){
                    temMap.get(key).addFifthNum(pu_count);
                }else if(plevel==6){
                    temMap.get(key).addSixthNum(pu_count);
                }else if(plevel==7){
                    temMap.get(key).addSeventhNum(pu_count);
                }else if(plevel==8){
                    temMap.get(key).addEighthNum(pu_count);
                }else if(plevel==9){
                    temMap.get(key).addNinthNum(pu_count);
                }
            }
        }
        Set<String> keys = temMap.keySet();
        for (String gid : keys) {
            result.add(temMap.get(gid));
        }
        //CreateDataService.write(1143, JSON.toJSONString(result));
        return result;
    }
    //拷贝自PaymentActivityChecker
    private void getPaymentConfList(ActivityAllInfo activityInfo, Document document,Map<Integer, GiftReport> relation) throws Exception {
        ActivityInfo actInfo=activityInfo.actInfo;
        Element packs = document.getRootElement().element("packs");
        Element loop = document.getRootElement().element("loop");
        Sheet packsSheet = null;
        Sheet loopSheet = null;
        try {
            packsSheet = Sheet.create(packs);
            if(loop!=null){loopSheet=Sheet.create(loop);}
        } catch (Exception e) {
            throw new Exception("parse packs error:" + e.getMessage(), e);
        }
        for (Row row : packsSheet.rows) {
            if (StringUtils.isEmpty(row.getCellByName("gid").getString())) { continue; }
            Integer gid=Integer.valueOf(row.getCellByName("gid").getString());
            if(relation.containsKey(gid)){
                relation.get(Integer.valueOf(gid)).addPlies(1);
                relation.get(Integer.valueOf(gid)).addTotalPrice(Double.valueOf(row.getCellByName("price").getString()));
                continue;
            }
            GiftReport report=new GiftReport();
            report.setRow(row);
            report.setActivityInfo(actInfo);
            report.setPlies(1);
            report.setType(0);//假设为普通活动
            relation.put(Integer.valueOf(row.getCellByName("gid").getString()), report);
        }
        //添加循环信息
        if(loopSheet!=null){
            for (Row row : loopSheet.rows) {
                if (StringUtils.isEmpty(row.getCellByName("gid").getString())) { continue; }
                Integer gid=Integer.valueOf(row.getCellByName("gid").getString());
                int type=1;//证明为循环活动
                int loopTime=0;
                int effectiveTime=0;
                int duration=0;
                try {
                    loopTime=Integer.valueOf(row.getCellByName("loopTime").getString());
                    effectiveTime=Integer.valueOf(row.getCellByName("startTime").getString());
                    duration=Integer.valueOf(row.getCellByName("time").getString());
                } catch (Exception e) {
                   System.out.println("==========活动id:"+relation.get(gid).getActivityId());
                }
                
                if(relation.containsKey(gid)){
                    relation.get(gid).setType(type);
                    relation.get(gid).setLoopTime(loopTime);
                    relation.get(gid).setEffectiveTime(effectiveTime);
                    relation.get(gid).setDuration(duration);
                }
            }
        }
    }

    //计算非礼包收入的线程
    static class CalculateUIncomeThread implements Callable<Object>{
        private List<Integer> data;//服务器id
        private int start;//截取子集的开始位置
        private int end;//截取子集的最后位置
        private List<NonGiftRevenue> result;//结果集
        private String dateStr;//日期范围
        public CalculateUIncomeThread(List<Integer> data,int start,int end,List<NonGiftRevenue> result,String dateStr){
            this.data=data;
            this.result=result;
            this.start=start;
            this.end=end;
            this.dateStr=dateStr;
        }
        @Override
        public Object call() throws Exception {
            List<Integer> subList = data.subList(start, end);//每个线程截取父集合的一部分数据作为数据源来运行
            for (Integer sid : subList) {
                try {
                    List<NonGiftRevenue> dataList = DataHandle.getNonGiftRevenue(sid,dateStr);
                    result.addAll(dataList);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return null;
        }
    }
    
    //计算礼包收入的线程
    static class CalculateIncomeThread implements Callable<Object>{
        private List<GiftReport> data;
        private int start;
        private int end;
        public CalculateIncomeThread(List<GiftReport> data,int start,int end){
            this.data=data;
            this.start=start;
            this.end=end;
        }
        @Override
        public Object call() throws Exception {
            List<GiftReport> subList = data.subList(start, end);
            for (GiftReport giftReport : subList) {
                try {
                    List<SaleState> dataList = DataHandle.getSaleStateList(giftReport);//已经过滤没有覆盖的服务器
                    for (SaleState saleState : dataList) {
                        if(giftReport.getGid()==saleState.getGid()){
                            giftReport.addGiftCome(saleState.getSumAmount());
                            if(saleState.getPlevel()==1){
                                giftReport.addFirstNum(saleState.getPuCount());
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return null;
        }
    }
    
    //计算付费汇总的线程
    static class CalculatePayTotalThread extends Thread{
        private List<String> data;//服务器id
        private int start;//截取子集的开始位置
        private int end;//截取子集的最后位置
        private Map<String,List<PayTotal>> result;//结果集
        public CalculatePayTotalThread(List<String> data,int start,int end,Map<String,List<PayTotal>> result){
            this.data=data;
            this.result=result;
            this.start=start;
            this.end=end;
        }
        @Override
        public void run(){
            List<String> subList = data.subList(start, end);//每个线程截取父集合的一部分数据作为数据源来运行
            for (String dateStr : subList) {
                try {
                    result.put(dateStr,DataHandle.getPayTotalList(dateStr));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
    //计算付费用户的线程
    static class CalculatePayNumberThread implements Callable<Object>{
        private List<Integer> data;//服务器id
        private int start;//截取子集的开始位置
        private int end;//截取子集的最后位置
        private List<PayNumber> result;//结果集
        private String dateStr;//日期范围
        public CalculatePayNumberThread(List<Integer> data,int start,int end,List<PayNumber> result,String dateStr){
            this.data=data;
            this.result=result;
            this.start=start;
            this.end=end;
            this.dateStr=dateStr;
        }
        @Override
        public Object call() throws Exception {
            List<Integer> subList = data.subList(start, end);//每个线程截取父集合的一部分数据作为数据源来运行
            for (Integer sid : subList) {
                try {
                    List<PayNumber> dataList =DataHandle.getPayNumberList(sid,dateStr);
                    result.addAll(dataList);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return null;
        }
        
    }
    
    //计算活跃用户的线程
    static class CalculateActivNumberThread implements Callable<Object>{
        private List<Integer> data;//服务器id
        private int start;//截取子集的开始位置
        private int end;//截取子集的最后位置
        private List<ActivNumber> result;//结果集
        private String dateStr;//日期范围
        public CalculateActivNumberThread(List<Integer> data,int start,int end,List<ActivNumber> result,String dateStr){
            this.data=data;
            this.result=result;
            this.start=start;
            this.end=end;
            this.dateStr=dateStr;
        }
        @Override
        public Object call() throws Exception {
            List<Integer> subList = data.subList(start, end);//每个线程截取父集合的一部分数据作为数据源来运行
            for (Integer sid : subList) {
                try {
                    List<ActivNumber> dataList = DataHandle.getActivNumberList(sid,dateStr);
                    result.addAll(dataList);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return null;
        }
    }
    
    //日期处理类
    static class DateHandle{
        public static SimpleDateFormat format1=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        public static SimpleDateFormat format=new SimpleDateFormat("yyyy-MM-dd");
        public static SimpleDateFormat format2=new SimpleDateFormat("yyMMdd");
        public static SimpleDateFormat format3=new SimpleDateFormat("yyMMdd HH:mm:ss");
        static{
            //设置日期格式化对象的默认时区
            format.setTimeZone(TimeZone.getTimeZone("GMT"));
            format1.setTimeZone(TimeZone.getTimeZone("GMT"));
            format2.setTimeZone(TimeZone.getTimeZone("GMT"));
            format3.setTimeZone(TimeZone.getTimeZone("GMT"));
        }
        
        //设置上周二的日期
        public static void calculateLastTuesday(GiftReport item) throws ParseException{
            item.setLastTuesday(calculateLastTuesday());
        }
        //计算上周二的日期
        public static long calculateLastTuesday() throws ParseException{
            Calendar beginStandard=Calendar.getInstance();
            Calendar now=Calendar.getInstance();
            now.setTime(new Date());
            //判断当前处于一个星期的第几天(按照中国的习俗)
            int num=now.get(Calendar.DAY_OF_WEEK)-1;
            int offset=2-num;
            beginStandard.add(Calendar.DAY_OF_WEEK, offset-7);
            return format1.parse(format.format(beginStandard.getTime())+" 00:00:01").getTime();
        }
        //计算上周二的日期字符串
        public static String calculateLastTuesdayStr() throws ParseException{
            return format2.format(new Date(calculateLastTuesday()));
        }
        
        //设置本周一的日期
        public static  void calculateMonday(GiftReport item) throws ParseException{
            item.setMonday(calculateMonday());
        }
        //计算本周一的日期
        public static long calculateMonday() throws ParseException{
            Calendar endStandard=Calendar.getInstance();
            Calendar now=Calendar.getInstance();
            now.setTime(new Date());
            int num=now.get(Calendar.DAY_OF_WEEK)-1;
            int offset=8-num;
            endStandard.add(Calendar.DAY_OF_WEEK, offset-7);
            return format1.parse(format.format(endStandard.getTime())+" 23:59:59").getTime();
        }
        //计算本周一的日期字符串
        public static String calculateMondayStr() throws ParseException{
            return format2.format(new Date(calculateMonday()));
        }
        
        //计算本周二的日期
        public static long calculateFebruary() throws ParseException{
           return calculateWeekDay(2);
        }
        //计算本周周几的日期
        public static long calculateWeekDay(int n) throws ParseException{
            Calendar endStandard=Calendar.getInstance();
            Calendar now=Calendar.getInstance();
            now.setTime(new Date());
            int num=now.get(Calendar.DAY_OF_WEEK)-1;
            int offset=7-num+n;
            endStandard.add(Calendar.DAY_OF_WEEK, offset-7);
            return endStandard.getTime().getTime();
        }
        //计算活动生效时间区间
        public static void calculateEffectiveInterval(GiftReport item) throws ParseException{
            long lastTuesday=item.getLastTuesday();//上周二
            long monday=item.getMonday();//本周一
            long beginTime=item.getBeginTime();//活动开始时间
            long endTime=item.getEndTime();//活动结束时间
            if(item.getType()==0){//普通活动
                calculateBasic(item);
            }else if(item.getType()==1){//循环活动
                //如果区间有交集的话
                if(beginTime<monday&&endTime>lastTuesday){
                    //计算上周二到本周一处于第几个周期内
                    long loopTime=item.getLoopTime()*60*60*1000;//每个周期的长度
                    long duration=item.getDuration()*60*60*1000;//
                    long effectiveTime=item.getEffectiveTime()*60*60*1000;//间隔时间
                    long total=endTime-beginTime;//2592000000l为30天的毫秒数
                    long loopNum=total%loopTime==0?total/loopTime:total/loopTime+1;//循环个数
                    List<String> during=new ArrayList<String>();
                    for(int i=1;i<=loopNum;i++){
                        long start=beginTime+(i-1)*loopTime+effectiveTime;
                        long end=start+duration;
                        if(end>endTime){end=endTime;}
                        String effectiveDurationStr=start+","+end;
                        during.add(effectiveDurationStr);
                    }
                    for (String string : during) {
                        String[] arr = string.split(",");
                        long begin=Long.valueOf(arr[0]);
                        long end=Long.valueOf(arr[1]);
                        item.setBeginTime(begin);
                        item.setEndTime(end);
                        calculateBasic(item);
                    }
                }
            }
        }
        
        public static void calculateBasic(GiftReport item){
            long interval=0;
            if(item.getEffectiveDuration()==null){
                item.setEffectiveDuration(new ArrayList<String>());
            }
            long lastTuesday=item.getLastTuesday();//上周二
            long monday=item.getMonday();//本周一
            long beginTime=item.getBeginTime();//活动开始时间
            long endTime=item.getEndTime();//活动结束时间
//            if(beginTime<monday&&endTime>lastTuesday){
//                if(beginTime<lastTuesday&&endTime<=monday){
//                    interval=endTime-lastTuesday;
//                    String effectiveDurationStr=format2.format(new Date(lastTuesday))+","+ format2.format(new Date(endTime));
//                    item.getEffectiveDuration().add(effectiveDurationStr);
//                }else if(beginTime>=lastTuesday&&endTime<=monday){
//                    interval=endTime-beginTime;
//                    String effectiveDurationStr=format2.format(new Date(beginTime))+","+ format2.format(new Date(endTime));
//                    item.getEffectiveDuration().add(effectiveDurationStr);
//                }else if(beginTime>=lastTuesday&&endTime>monday){
//                    interval=monday-beginTime;
//                    String effectiveDurationStr=format2.format(new Date(beginTime))+","+ format2.format(new Date(monday));
//                    item.getEffectiveDuration().add(effectiveDurationStr);
//                }else if(beginTime<lastTuesday&&endTime>monday){
//                    interval=monday-lastTuesday;
//                    String effectiveDurationStr=format2.format(new Date(lastTuesday))+","+ format2.format(new Date(monday));
//                    item.getEffectiveDuration().add(effectiveDurationStr);
//                }
//            }
            if(beginTime<lastTuesday&&endTime<monday&&endTime>lastTuesday){
                interval=endTime-lastTuesday;
                String effectiveDurationStr=format2.format(new Date(lastTuesday))+","+ format2.format(new Date(endTime));
                item.getEffectiveDuration().add(effectiveDurationStr);
            }else if(beginTime<lastTuesday&&endTime>monday){
                interval=monday-lastTuesday;
                String effectiveDurationStr=format2.format(new Date(lastTuesday))+","+ format2.format(new Date(monday));
                item.getEffectiveDuration().add(effectiveDurationStr);
            }else if(beginTime>=lastTuesday&&endTime<=monday){
                interval=endTime-beginTime;
                String effectiveDurationStr=format2.format(new Date(beginTime))+","+ format2.format(new Date(endTime));
                item.getEffectiveDuration().add(effectiveDurationStr);
            }else if(beginTime>lastTuesday&&endTime>monday&&beginTime<monday){
                interval=monday-beginTime;
                String effectiveDurationStr=format2.format(new Date(beginTime))+","+ format2.format(new Date(endTime));
                item.getEffectiveDuration().add(effectiveDurationStr);
            }
            item.addInterval(interval);
        }
    }
    //读取活动配置线程
    class ReadActivityThead implements Callable<Object>{
        private List<ActivityAllInfo> result;
        private String sql;
        private int index;
        private int count;
        private int threadNum;
        private int offset;
        public ReadActivityThead(List<ActivityAllInfo> list, int index, int count, int threadNum,int offset,String sql) {
            this.result=list;
            this.index=index;
            this.count=count;
            this.threadNum=threadNum;
            this.offset=offset;
            this.sql=sql;
        }
        @Override
        public Object call()throws Exception {
            try {
                int n=count/threadNum;//每个线程可以分配到的数量
                int re=count%threadNum;//余数
                int start=index*n;
                int end=(index+1)*n;
                if(index==threadNum-1){//即为最后一个线程,并将多余的查询分配给它
                   n+=re;
                }
                int n1=n%offset==0?n/offset:n/offset+1;//需要进行多少次查询
                //每次请求100条数据
                for (int i = 0; i < n1; i++) {
                    int startPosition=start+i*offset;
                    if(startPosition+offset>end){
                        offset=end-startPosition;
                    }
                    String sql=this.sql+" limit "+startPosition+","+offset;
                    System.out.println("====>sql:"+sql);
                    JdbcTemplate jdbcTemplate = getActivityJdbcTemplate();
                    jdbcTemplate.query(sql, new Object[] {}, new ResultSetExtractor() {
                        @Override
                        public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                            while (rs.next()) {
                                ActivityAllInfo info = new ActivityAllInfo();
                                ActivityInfo data = new ActivityInfo();
                                data.processRow(rs);
                                if(data.id==4627){
                                    System.out.println("======>====>");
                                }
                                info.actInfo = data;
                                Blob b = rs.getBlob("xml_data");
                                if (b != null) {
                                    String value = null;
                                    try {
                                        value = new String(b.getBytes(1, (int) b.length()), "utf-8");
                                    } catch (UnsupportedEncodingException e) {
                                        e.printStackTrace();
                                    }
                                    info.xmlData = value;
                                }
                                result.add(info);
                            }
                            return null;
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }
        
    }
    
    public JdbcTemplate getActivityJdbcTemplate(){
        JdbcTemplate jdbcTemplate =null;
        try {
            jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        } catch (Exception e) {
            try {
                Thread.sleep(1000*20);
            } catch (InterruptedException e1) {
                e1.printStackTrace();
            }
            return getActivityJdbcTemplate();
        }
        return jdbcTemplate;
    }
    
    /**
     * 负责从数据库获取数据
     * */
    private static class DataHandle{
        //礼包-礼包销售情况分服（新）(未经过筛选的)
        public static List<SaleState> getSaleStateList() throws Exception{
            Map conditions=new HashMap();
            conditions.put("@d1", DateHandle.calculateLastTuesdayStr());
            conditions.put("@d2", DateHandle.calculateMondayStr());
            List<Map> dataList=wrap(629, null, conditions);
            return Wrap.wrapSaleState(dataList);
        }
        
        //礼包-礼包销售情况分服（新）
        public static List<SaleState> getSaleStateList(GiftReport giftReport) throws Exception{
            List<String> duration = giftReport.getEffectiveDuration();
            List<Map> dataList=new ArrayList<Map>();
            for (String string : duration) {
                String [] arr=string.split(",");
                Map conditions=new HashMap();
                conditions.put("@d1", arr[0]);
                conditions.put("@d2", arr[0]);
                dataList.addAll(wrap(629, null, conditions));
            }
            Set<Integer> serverIds = giftReport.getServerIds();
            List<SaleState> result=new ArrayList<GiftReportService.SaleState>();
            if(serverIds==null){
                LoggerService.debug("活动id:"+giftReport.getActivityId());
                return result;
            }
            List<SaleState> temp = Wrap.wrapSaleState(dataList);
            for (SaleState saleState : temp) {
                if(serverIds.contains(Integer.valueOf(saleState.getServerId()))){
                    result.add(saleState);
                }
            }
            return result;
        }
        //礼包-礼包销售情(月/周/基金/钻石)
        public static List<NonGiftRevenue> getNonGiftRevenue() throws Exception{
            Map conditions=new HashMap();
            conditions.put("@@date1", DateHandle.calculateLastTuesdayStr());
            conditions.put("@@date2", DateHandle.calculateMondayStr());
            return Wrap.wrapNonGiftRevenue(Wrap.wrap(CustomQueryService.instance.query(630, StringUtils.join(validServerIds, ","), conditions, false)));
        }
        //礼包-礼包销售情(月/周/基金/钻石)
        public static List<NonGiftRevenue> getNonGiftRevenue(Integer sid,String dateStr) throws Exception{
            List<Map> dataList=new ArrayList<Map>();
            String [] arr=dateStr.split(",");
            Map conditions=new HashMap();
            conditions.put("@@date1", arr[0]);
            conditions.put("@@date2", arr[0]);
            dataList.addAll(wrap(630, String.valueOf(sid), conditions));
            List<NonGiftRevenue> temp = Wrap.wrapNonGiftRevenue(dataList);
            return temp;
        }
        //礼包-礼包销售情(月/周/基金/钻石)
        public static List<NonGiftRevenue> getNonGiftRevenue(GiftReport giftReport) throws Exception{
            if(giftReport.getEffectiveDuration()==null||giftReport.getServerIds()==null){return null;}
            List<String> dateStrs = giftReport.getEffectiveDuration();
            String serverIds=StringUtils.join(giftReport.getServerIds(), ",");
            System.out.println("gid="+giftReport.getGid()+"serverIds:"+serverIds);
            List<Map> dataList=new ArrayList<Map>();
            for (String dateStr : dateStrs) {
                String [] arr=dateStr.split(",");
                Map conditions=new HashMap();
                conditions.put("@@date1", arr[0]);
                conditions.put("@@date2", arr[1]);
                System.out.println("gid="+giftReport.getGid()+"conditions:"+JsonUtils.toString(conditions));
                List<Map> list = wrap(630, serverIds, conditions);
                System.out.println("gid="+giftReport.getGid()+"list:"+JsonUtils.toString(list));
                dataList.addAll(list);
            }
            List<NonGiftRevenue> temp = Wrap.wrapNonGiftRevenue(dataList);
            return temp;
        }
        //活跃-周期内累计活跃查询(被覆盖的服务器在有效时间内活跃的人数)
        public static List<ActivNumber> getActivNumberList(Integer sid,String dateStr) throws Exception{
            List<Map> dataList =new ArrayList<Map>();
            String[] arr = dateStr.split(",");
            Map conditions=new HashMap();
            conditions.put("@@date1", arr[0]);
            conditions.put("@@date2", arr[1]);
            dataList.addAll(wrap(659, String.valueOf(sid), conditions));
            return Wrap.wrapActivNumber(dataList);
        }
        
        //付费-周期内累计付费人数查询
        public static List<PayNumber> getPayNumberList(Integer sid,String dateStr) throws Exception{
            List<Map> dataList =new ArrayList<Map>();
            String[] arr = dateStr.split(",");
            Map conditions=new HashMap();
            conditions.put("@@date1", arr[0]);
            conditions.put("@@date2", arr[1]);
            dataList.addAll(wrap(10060, String.valueOf(sid), conditions));
            return Wrap.wrapPayNumber(dataList);
        }
        //礼包分gid复购查询
        public static List<Repurchase> getRepurchaseList() throws Exception{
            Map conditions=new HashMap();
            conditions.put("@@date1", DateHandle.format2.format(new Date(DateHandle.calculateFebruary())));
            return Wrap.wrapRepurchase(wrap(631, null, conditions));
        }
        //付费汇总-分服（即时）   (查每个时间区间内的所有服，然后分时间区来处理)
        public static List<PayTotal> getPayTotalList(String dateStr) throws Exception{
            String [] arr=dateStr.split(",");
            Map conditions=new HashMap();
            conditions.put("@@starttime", arr[0]);
            conditions.put("@@endtime", arr[1]);
            List<PayTotal> result = Wrap.wrapPayTotal(wrap(723, null, conditions));
            return result;
        }
        //付费汇总-分服（即时）
        public static List<PayTotal> getPayTotalList() throws Exception{
            Map conditions=new HashMap();
            conditions.put("@@starttime", DateHandle.calculateLastTuesdayStr());
            conditions.put("@@endtime", DateHandle.calculateMondayStr());
            return Wrap.wrapPayTotal(wrap(723, null, conditions));
        }
        
        //包装查询出来的数据
        public static List<Map> wrap(int queryId,String serverIds,Map conditions) throws Exception{
            Map map = CustomQueryService.instance.query(queryId, serverIds, conditions, false);
            return Wrap.wrap(map);
        }
        
        //包装查询出来的数据
        public static List<Map> wrap1(int queryId,String serverIds,Map conditions) throws Exception{
            List<Map> temList=new ArrayList<Map>();
            if(serverIds==null){
                Map map=query(queryId, -1, conditions);
                temList.addAll(Wrap.wrap(map));
            }else{
                String[]serverIdsStr=serverIds.split(",");
                List<Integer> serverIdsList=new ArrayList<Integer>();
                for(String idStr:serverIdsStr)serverIdsList.add(Integer.valueOf(idStr));
                if(serverIdsList.size()<10000){
                    for (Integer sid : serverIdsList) {
                        temList.addAll(Wrap.wrap(query(queryId,sid,conditions)));
                    }
                }else{//暂时不做
                    
                }
            }   
            return temList;
        }
        public static Map dispath(int queryId,int sid,Map conditions) throws Exception{
            QueryServerType serverType = CustomQueryConfigManager.instance.getQueryServerTypeById(queryId);
            if (serverType == QueryServerType.gameserver || serverType == QueryServerType.log) {
                return startServerBatchQuery(queryId,serverType,sid,conditions);
            } else if (serverType == QueryServerType.allianceWar || serverType == QueryServerType.allianceWarLog) {
                //return startAllianceWarBatchQuery(serverType);
                return null;
            } else if (serverType == QueryServerType.raceLog || serverType == QueryServerType.race) {
                //return startChampionServerBatchQuery(serverType);
                return null;
            } else if (serverType == QueryServerType.kingdomwar || serverType == QueryServerType.kingdomwarLog) {
                //return startKingdomServerBatchQuery(serverType);
                return null;
            } else {
                return startSingleQuery(queryId,serverType,conditions);
            }
        }
        
        private static Map startServerBatchQuery(int queryId,QueryServerType serverType,int serverId,Map conditions) throws Exception{
            Map result=new HashMap();
            DbConnectConfig dbConnectConfig = CustomQueryServiceNew.getJdbcTemplate(serverType, serverId);
            JdbcTemplate template=new JdbcTemplate(new DataSourceImpl(getConnection(dbConnectConfig)));
            String sql = CustomQueryConfigManager.instance.getQuerySql(serverId, template, queryId, conditions);
            sql = sql.replaceAll("@@server_id;", String.valueOf(serverId));
            result.put("dbConfig", dbConnectConfig);
            result.put("sql", sql);
            return result;
        }
        
        private static Map startSingleQuery(int queryId,QueryServerType serverType,Map conditions) throws Exception{
            Map result=new HashMap();
            DbConnectConfig dbConnectConfig = CustomQueryServiceNew.getJdbcTemplate(serverType, 0);
            JdbcTemplate template=new JdbcTemplate(new DataSourceImpl(getConnection(dbConnectConfig)));
            String sql = CustomQueryConfigManager.instance.getQuerySql(-1, template, queryId, conditions);
            result.put("dbConfig", dbConnectConfig);
            result.put("sql", sql);
            return result;
        }
        
        
        
        public static Map query(int queryId,int sid,Map conditions) throws Exception{
            Map params = dispath(queryId,sid,conditions);
            if(params==null||params.size()<1){throw new Exception("查询参数获取失败");}
            DbConnectConfig dbConfig=(DbConnectConfig)(params.get("dbConfig"));
            String sql=params.get("sql").toString();
            Connection con=getConnection(dbConfig);
            LoggerService.debug("query queryId=" + queryId + " add query task server=" + sid);
            List<String> colNames = new ArrayList<String>();
            List<List<String>> dataSet = new ArrayList<List<String>>();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs =null;
            try {
                rs = ps.executeQuery();
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("=======>sql:"+sql);
            }
            
            ResultSetMetaData metaData = rs.getMetaData();
            int colLen = metaData.getColumnCount();
            for (int i = 1; i <= colLen; i++) {
                colNames.add(metaData.getColumnLabel(i));
            }
            while (rs.next()) {
                List<String> row = new ArrayList<String>();
                for (int i = 1; i <= colLen; i++) {
                    row.add(rs.getString(i) == null ? "" : rs.getString(i));
                }
                dataSet.add(row);
            }
            close(con);
            QueryData rData = new QueryData();
            rData.colNames = colNames;
            rData.dataSet = dataSet;
            return rData.getMapData();
        }
    }
    //包装类，负责将map包装为bean
    static class Wrap{
        public static List<Repurchase> wrapRepurchase(List<Map> list){
            List<Repurchase>result=new ArrayList<GiftReportService.Repurchase>();
            for (Map map : list) {
                Repurchase repurchase=new Repurchase();
                if(map==null||map.get("gid")==null){continue;}
                repurchase.setGid(Integer.valueOf(map.get("gid").toString()));
//                Object level=map.get("pack_level");
//                repurchase.setPackLevel(Integer.valueOf((level==null||level.toString().trim().length()<1)?"0":level.toString().trim()));
                Object n14=map.get("14日内重复购买人数");
                repurchase.setNumOfRepurchase(Integer.valueOf((n14==null||n14.toString().trim().length()<1)?"0":n14.toString().trim()));
                Object week=map.get("购买此礼包人周平均付费");
                repurchase.setWeeklyAverageFee(Double.valueOf((week==null||week.toString().trim().length()<1)?"0":week.toString().trim()));
                Object harf=map.get("购买此礼包人半月平均付费");
                repurchase.setHalfMonthlyAverageFee(Double.valueOf((harf==null||harf.toString().trim().length()<1)?"0":harf.toString().trim()));
                Object month=map.get("购买此礼包人月平均付费");
                repurchase.setMonthlyAverageFee(Double.valueOf((month==null||month.toString().trim().length()<1)?"0":month.toString().trim()));
                result.add(repurchase);
            }
            return result;
        }
        public static List<ActivNumber>wrapActivNumber(List<Map> list){
            List<ActivNumber> result=new ArrayList<GiftReportService.ActivNumber>();
            for (Map map : list) {
                ActivNumber activNumber=new ActivNumber();
                activNumber.setServerId(Integer.valueOf(map.get("server_id").toString()));
                activNumber.setNum(Integer.valueOf(map.get("active_user_count").toString()));
                result.add(activNumber);
            }
            return result;
        }
        public static List<PayNumber>wrapPayNumber(List<Map> list){
            List<PayNumber> result=new ArrayList<GiftReportService.PayNumber>();
            for (Map map : list) {
                PayNumber payNumber=new PayNumber();
                payNumber.setServerId(Integer.valueOf(map.get("server_id").toString()));
                payNumber.setNum(Integer.valueOf(map.get("pay_user_count").toString()));
                result.add(payNumber);
            }
            return result;
        }
        public static List<PayTotal>wrapPayTotal(List<Map>list){
            List<PayTotal>result=new ArrayList<GiftReportService.PayTotal>();
            for (Map map : list) {
                PayTotal payTotal=new PayTotal();
                payTotal.setServerId(Integer.valueOf(map.get("server_id").toString()));
                payTotal.setTotalRevenue(Double.valueOf(map.get("sum(amount)").toString()));
                result.add(payTotal);
            }
            return result;
        }        
        public static List<SaleState> wrapSaleState(List<Map> list){
            List<SaleState> result=new ArrayList<GiftReportService.SaleState>();
            for (Map map : list) {
                SaleState saleState=new SaleState();
                saleState.setServerId(Integer.valueOf(map.get("server_id").toString()));
                saleState.setGid(Integer.valueOf(map.get("pgid").toString()));
                saleState.setPlevel(Integer.valueOf(map.get("plevel").toString()));
                saleState.setType(Double.valueOf(map.get("type").toString()));
                saleState.setPuCount(Integer.valueOf(map.get("pu_count").toString()));
                saleState.setSumAmount(Double.valueOf(map.get("sum_amount").toString()));
                saleState.setpDate(map.get("pdate").toString());
                result.add(saleState);
            }
            return result;
        }
        public static List<NonGiftRevenue> wrapNonGiftRevenue(List<Map> list){
            List<NonGiftRevenue> result=new ArrayList<GiftReportService.NonGiftRevenue>();
            for (Map map : list) {
                NonGiftRevenue nonGiftRevenue=new NonGiftRevenue();
                nonGiftRevenue.setServerId(Integer.valueOf(map.get("server_id").toString()));
                nonGiftRevenue.setDate(map.get("date_time").toString());
                nonGiftRevenue.setGid(Integer.valueOf(map.get("gid").toString()));
                nonGiftRevenue.setPayCount(Double.valueOf(map.get("pay_count").toString()));
                nonGiftRevenue.setPayPersons(Integer.valueOf(map.get("pay_user_distinct").toString()));
                result.add(nonGiftRevenue);
            }
            return result;
        }
        public static List<Map> wrap(Map map){
            List<Map> temList=new ArrayList<Map>();
            if(map==null||map.size()<1)return temList;
            List<String> column=(List<String>)map.get("column");
            List<List> data=(List<List>)map.get("data");
            for (List list : data) {
                Map item=new HashMap();
                for(int i=0;i<column.size();i++){
                    item.put(column.get(i), list.get(i));
                }
                temList.add(item);
            }
            
            return temList;
        }
    }
 
    //改编现有的CustomQueryService类
    public static class CustomQueryServiceNew{
        public static DbConnectConfig getJdbcTemplate(QueryServerType serverType, int serverId) throws Exception{
            switch (serverType) {
            case report:
                return null;
            case gameserver:
                return new CustomQueryGroupManagerNew().getGameServerDataDbTemplate(serverId);
            case log:
                return new CustomQueryGroupManagerNew().getGameServerLogDbTemplate(serverId);
            case payment:
                return new CustomQueryGroupManagerNew().getPaymentServerDbTemplate();
            case activity:
                return new CustomQueryGroupManagerNew().getActivityDbTemplate();
            case allianceWar:
                return new CustomQueryGroupManagerNew().getAlliancewarDbTemplate(serverId);
            case allianceWarLog:
                return new CustomQueryGroupManagerNew().getAlliancewarLogDbTemplate(serverId);
            case sso:
                return new CustomQueryGroupManagerNew().getSsoDbTemplate();
//            case kingdomwar:
//                return CustomQueryGroupManager.instance.getKingdomServerDbTemplate(serverId);
//            case kingdomwarLog:
//                return CustomQueryGroupManager.instance.getKingdomLogDbTemplate(serverId);
//            case race:
//                return CustomQueryGroupManager.instance.getChampionServerDbTemplate(serverId);
//            case raceLog:
//                return CustomQueryGroupManager.instance.getChampionLogDbTemplate(serverId);
//            case legendwar:
//                return CustomQueryGroupManager.instance.getLegendwarDbTemplate(serverId);
//            case legendwarLog:
//                return CustomQueryGroupManager.instance.getLegendwarLogDbTemplate(serverId);
            default:
                return null;
            }
        }
    }
    //改编CustomQueryGroupManager类
    static class CustomQueryGroupManagerNew{
        public WorkingGroup getDefaultWorkingGroup(){
            return CustomQueryGroupManager.instance.getDefaultWorkingGroup();
        }
        public GameServer getGameServer(int serverId){
            for (GameServer gameServer : getDefaultWorkingGroup().getGameServers()) {
                if (gameServer.getGameServerId() == serverId) {
                    return gameServer;
                }
            }
            return null;
        }
        public AllianceWarServer getAllianceWarServer(int id){
            return CustomQueryGroupManager.instance.getAllianceWarServer(id);
        }
        public DbConnectConfig getGameServerDataDbTemplate(int serverId){
            GameServer gameServer = getGameServer(serverId);
            if(gameServer == null){
                return null;
            }
            return gameServer.getDataDbConfig();
        };
        public DbConnectConfig getGameServerLogDbTemplate(int serverId){
            GameServer gameServer = getGameServer(serverId);
            if(gameServer == null){
                return null;
            }
            return gameServer.getLogDbConfig();
        }
        public DbConnectConfig getPaymentServerDbTemplate(){
            return getDefaultWorkingGroup().getPaymentServer().getDataDbConfig();
        }
        public DbConnectConfig getActivityDbTemplate(){
            return getDefaultWorkingGroup().getActivityServer().getDataDbConfig();
        }
        public DbConnectConfig getAlliancewarDbTemplate(int id) throws Exception{
            AllianceWarServer alliancewarServer = getAllianceWarServer(id);
            if(alliancewarServer==null){throw new Exception("该巅峰服务器不存在");}
            return alliancewarServer.getDataDbConfig();
        }
        public DbConnectConfig getAlliancewarLogDbTemplate(int id) throws Exception{
            AllianceWarServer alliancewarServer = getAllianceWarServer(id);
            if(alliancewarServer==null){throw new Exception("该巅峰服务器不存在");}
            return alliancewarServer.getLogDbConfig();
        }
        public DbConnectConfig getSsoDbTemplate(){
            return getDefaultWorkingGroup().getSsoServer().getDataDbConfig();
        }
    }
    
    //礼包分gid复购查询的bean
    private static class Repurchase{
        private int gid;
        private int packLevel;
        private int numOfRepurchase;//14日复购人数
        private double weeklyAverageFee;//购买此礼包人周平均付费
        private double halfMonthlyAverageFee;//购买此礼包人半月平均付费
        private double monthlyAverageFee;//购买此礼包人月平均付费
        
        public int getGid() {
            return gid;
        }
        public void setGid(int gid) {
            this.gid = gid;
        }
        public int getPackLevel() {
            return packLevel;
        }
        public void setPackLevel(int packLevel) {
            this.packLevel = packLevel;
        }
        public int getNumOfRepurchase() {
            return numOfRepurchase;
        }
        public void setNumOfRepurchase(int numOfRepurchase) {
            this.numOfRepurchase = numOfRepurchase;
        }
        public double getWeeklyAverageFee() {
            return weeklyAverageFee;
        }
        public void setWeeklyAverageFee(double weeklyAverageFee) {
            this.weeklyAverageFee = weeklyAverageFee;
        }
        public double getHalfMonthlyAverageFee() {
            return halfMonthlyAverageFee;
        }
        public void setHalfMonthlyAverageFee(double halfMonthlyAverageFee) {
            this.halfMonthlyAverageFee = halfMonthlyAverageFee;
        }
        public double getMonthlyAverageFee() {
            return monthlyAverageFee;
        }
        public void setMonthlyAverageFee(double monthlyAverageFee) {
            this.monthlyAverageFee = monthlyAverageFee;
        }
    }
    //活跃-周期内累计活跃查询的bean
    private static class ActivNumber{
        private int serverId;//服务器编号
        private int num;//活跃人数
        public int getServerId() {
            return serverId;
        }
        public void setServerId(int serverId) {
            this.serverId = serverId;
        }
        public int getNum() {
            return num;
        }
        public void setNum(int num) {
            this.num = num;
        }
    }
    //付费-周期内累计付费人数查询
    private static class PayNumber{
        private int serverId;//服务器id
        private int num;//付费人数
        public int getServerId() {
            return serverId;
        }
        public void setServerId(int serverId) {
            this.serverId = serverId;
        }
        public int getNum() {
            return num;
        }
        public void setNum(int num) {
            this.num = num;
        }
    }
    //付费汇总-分渠道（支付渠道）
    private static class PayTotal{
        private int serverId;//服务器id
        private double totalRevenue;//单服务器中收入
        public int getServerId() {
            return serverId;
        }
        public void setServerId(int serverId) {
            this.serverId = serverId;
        }
        public double getTotalRevenue() {
            return totalRevenue;
        }
        public void setTotalRevenue(double totalRevenue) {
            this.totalRevenue = totalRevenue;
        }
    }
    //礼包-礼包销售情的bean
    private static class SaleState{
        private int serverId;//服务器id
        private int gid;//礼包gid
        private int plevel;//
        private double type;//
        private int puCount;//
        private double sumAmount;//
        private String pDate;//
        public int getServerId() {
            return serverId;
        }
        public void setServerId(int serverId) {
            this.serverId = serverId;
        }
        public int getGid() {
            return gid;
        }
        public void setGid(int gid) {
            this.gid = gid;
        }
        public int getPlevel() {
            return plevel;
        }
        public void setPlevel(int plevel) {
            this.plevel = plevel;
        }
        public double getType() {
            return type;
        }
        public void setType(double type) {
            this.type = type;
        }
        public int getPuCount() {
            return puCount;
        }
        public void setPuCount(int puCount) {
            this.puCount = puCount;
        }
        public double getSumAmount() {
            return sumAmount;
        }
        public void setSumAmount(double sumAmount) {
            this.sumAmount = sumAmount;
        }
        public String getpDate() {
            return pDate;
        }
        public void setpDate(String pDate) {
            this.pDate = pDate;
        }
    }
    //礼包-礼包销售情(月/周/基金/钻石)的bean
    private static class NonGiftRevenue{
        private int serverId;//服务器id
        private String date;//日期
        private int gid;//礼包gid
        private double payCount;//付费
        private int payPersons;//付费人数
        public int getServerId() {
            return serverId;
        }
        public void setServerId(int serverId) {
            this.serverId = serverId;
        }
        public String getDate() {
            return date;
        }
        public void setDate(String date) {
            this.date = date;
        }
        public int getGid() {
            return gid;
        }
        public void setGid(int gid) {
            this.gid = gid;
        }
        public double getPayCount() {
            return payCount;
        }
        public void setPayCount(double payCount) {
            this.payCount = payCount;
        }
        public int getPayPersons() {
            return payPersons;
        }
        public void setPayPersons(int payPersons) {
            this.payPersons = payPersons;
        }
    }
    
    public Map<Integer, GiftReport> getGidActivityMap() throws Exception{
        List<ActivityAllInfo> list=getActivityItemValidActReaderData(1, new int[] { 1003 }, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("2017-06-22 00:00:00").getTime());
        Map<Integer, GiftReport> relation=new HashMap<Integer, GiftReport>();
        for (ActivityAllInfo oldActivityInfo : list){
            Document oldDocument = XMLUtil.parseStringToDocument(oldActivityInfo.xmlData);
            getPaymentConfList(oldActivityInfo, oldDocument,relation);
        }
        return relation;
    }
    
    public void setReportJdbcTemplate(JdbcTemplate reportJdbcTemplate) {
        this.reportJdbcTemplate = reportJdbcTemplate;
    }
    public static void main(String[] args) throws ParseException {
//        String json="{\"uGiftIncome\":\"332368.7265481949\",\"gChannel\":\"camel_google,camel_ios,camel_cn_ios,camel_jk_ios,camel_amazon,camel_zh_ios,camel_cn_google,camel_taiqi,camel_zh2_ios\",\"gName\":\"强化战力礼包 \",\"gid\":\"134222601\",\"eighthNum\":\"0\",\"totalPrice\":\"284.94\",\"effectiveTime\":\"0\",\"plies\":\"6\",\"fifthNum\":\"73\",\"ninthNum\":\"0\",\"type\":\"1\",\"giftIncome\":\"43725.02918052673\",\"serverIds\":[],\"endTimeString\":null,\"firstNum\":\"2129\",\"activeNum\":\"831615\",\"duration\":\"48\",\"activityId\":\"4205\",\"payNum\":\"30700\",\"price\":\"4.99\",\"weeklyAverageFee\":\"648.8137969172617\",\"beginTime\":\"1622678400000\",\"effectiveDuration\":[180705,180707],\"lastTuesday\":\"1530547201000\",\"monthlyAverageFee\":\"2904.1877666459095\",\"serverIdsList\":[1],\"loopTime\":\"168\",\"monday\":\"1531151999000\",\"numOfRepurchase\":\"986\",\"seventhNum\":\"0\",\"halfMonthlyAverageFee\":\"1417.9039081615138\",\"packLevel\":\"0\",\"thirdNum\":\"296\",\"totalIncome\":\"2320796.1667511463\",\"beginTimeString\":null,\"secondNum\":\"816\",\"fourthNum\":\"120\",\"name\":\"20180308礼包_强化战力 新服\",\"interval\":\"172800000\",\"endTime\":\"1622851200000\",\"sixthNum\":\"57\"}";
//        GiftReport giftReport = JSON.parseObject(json, GiftReport.class);
//        Map map = giftReport.toMap();
//        System.out.println(map.toString());
        System.out.println(DateHandle.calculateMondayStr());
    }
}
