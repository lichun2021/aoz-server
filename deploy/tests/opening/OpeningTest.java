import java.lang.reflect.*;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import java.nio.file.*;
import java.util.*;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.cycle.send.LoadActivityEvent;
import com.camelgames.doomsdayserver.schedule.*;
import com.camelgames.doomsdayserver.supercycle.*;
import com.camelgames.doomsdayserver.supercycle.schedules.*;
import com.camelgames.messages.internalrpc.*;
import com.camelgames.doomsdayserver.servlet.*;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser.RPCAcTakeConnectTaskRwd;
import java.io.*;
import java.security.*;
import javax.servlet.http.*;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.ExpireNotificationActivityManager;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.world.*;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.*;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.storage.mysql.JdbcDBTool;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import com.camelgames.doomsdayserver.*;
import com.camelgames.doomsdayserver.GameEnums.*;
import com.camelgames.doomsdayserver.bean.*;
import com.camelgames.doomsdayserver.bean.activity.common.*;
import com.camelgames.doomsdayserver.configs.*;
import com.camelgames.doomsdayserver.gameplay13885.*;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.*;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser.*;
import com.camelgames.doomsdayserver.rpc.*;
import com.camelgames.doomsdayserver.rpc.impl.*;
import com.camelgames.doomsdayserver.rpc.impl.actcollectionfornewuser.AcClLineHandler;
import com.camelgames.doomsdayserver.service.*;
import com.camelgames.doomsdayserver.service.activity.common.*;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcClActivityManager;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.Time;

/** Synthetic users. Real MySQL storage and inventory, no payment network or external grants. */
public class OpeningTest {
    static long UID = 70001;
    static UserInfo u = new UserInfo();
    static final GameStorageManager storage = new GameStorageManager();
    static final GameMysqlProvider provider = new GameMysqlProvider();
    static final FirstPurchaseKaidiService first = FirstPurchaseKaidiService.instance;
    static final SandboxPayment13885Service sandbox = new SandboxPayment13885Service() {
        @Override public void creditRechargeActivitiesOnPay(UserInfo user, int amount) {}
    };
    static JdbcTemplate db;
    static RequestContext ctx;
    static boolean fail;

    static Field field(Class<?> c,String name) throws Exception {
        Field f=c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
    static <T> T tx(Supplier<T> action) {
        ctx=RequestContext.newInstance();
        ctx.begin();
        u=storage.getCross(UserInfo.class,UID);
        ctx.setCurrentUser(u);
        try {
            T value=action.get();
            ctx.end();
            return value;
        } catch (Throwable ex) {
            ctx.fail();
            if (ex instanceof RuntimeException) throw (RuntimeException)ex;
            throw new AssertionError(ex);
        } finally {ctx.clear();}
    }
    static void deny(String name,Supplier<?> action) {
        try {
            tx(action);
            throw new AssertionError("accepted "+name);
        } catch (RPCError e) {
            assert e.getCode()!=0;
            System.out.println("reject "+name+" code="+e.getCode());
        }
    }
    static void init(String uuid) throws Exception {
        org.apache.log4j.BasicConfigurator.configure();
        org.apache.log4j.Logger.getRootLogger().setLevel(org.apache.log4j.Level.OFF);
        DriverManagerDataSource ds=new PipeDS();
        ds.setDriverClassName("com.mysql.jdbc.Driver");
        ds.setUrl(url("doomsday_game1"));
        ds.setUsername("root");
        db=new JdbcTemplate(ds);
        if (!uuid.equals(db.queryForObject("SELECT @@server_uuid",String.class))) throw new AssertionError("instance");
        ConstantConfig.server_id=1;
        provider.setJdbcTemplate(db);
        provider.setDisableMemcache(true);
        storage.setMysqlStorageProvider(provider);
        storage.setOwnerDBId(UserInfo.class,UID,ConstantConfig.server_id);
        u.setId(UID);
        u.setLanguage(GameLanguage.zh_CN);
        u.setLoginChannel("camel_google");
        u.setCreateTime(Time.nowInt()-3600);

        WorldEntityManager world = new WorldEntityManager();
        storage.setWorldEntityManager(world);
        WorldUserManager wm = new WorldUserManager() {
            public WorldUser getUserRead(long id){WorldUser x=new WorldUser();x.setId(id);x.setCityLevel(10);x.setLanguage(GameLanguage.zh_CN);return x;}
            public boolean isLocalUser(long id){return false;}
        };
        ((Map)field(WorldEntityManager.class,"processors").get(world)).put(WorldUser.class,wm);
        ((Map)field(WorldEntityManager.class,"processors").get(world)).put(MapNode.class,new MapNodeManager(){public void lockNode(long ignored){}});
        new ViewService(){public void fillResponseMessage(ResponseMessage response){}};
        new WorldMessageManager(){public void send(long id,ResponseMessage response){}};
        new ItemService().setStorageManager(storage);
        new OperateLogService(){public void logRes(long id,int gid){}};
        new ExpireNotificationActivityManager(){public void recordItem(long id,int gid,int count){}};
        new ActivityService(){public void recordAnniCakeTask(long id,TaskTypeEnum type,int count){}};
        ActCollectionService.instance=new ActCollectionService(){
            public com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserActCollectionData queryUserActByUid(long uid){return null;}
            public boolean checkBuildQueueBuied(long uid){return true;}
            public void recordProgress(long id,int type){}
        };
        new TextService(){public <T extends TransBasic> void create(T text){}};
        new MailService(){public void createRewardMail(MailBasic mail){
            db.update("INSERT INTO receipts(gid,qty) VALUES(-1,?)",new Object[]{mail.getReward().size()});
        }};
        ConfigManager config = new ConfigManager();
        field(ConfigManager.class,"instance").set(null,config);
        for(int gid : new int[]{67240179,67436554,67240022,67240110,67240178,67174413,67698789,67240177,67240036})config.getItemConfMap().put(gid,new ItemConf());
        new CityService(){@Override public int getCityLevel(long id){return 40;}};
        new RewardService(){
            @Override protected void recordMojoSpend(int amount,UserInfo user,boolean inActivity) {}
        };
    }
    static Object take(int day) {
        RPCFirstPurchaseKaidi.TakeRequest r=new RPCFirstPurchaseKaidi.TakeRequest();
        r.day=day;
        assert r.getAction()==730201;
        return new FirstPurchaseKaidiHandler().takeFirstPurchaseRwd(ctx,r);
    }
    static int callback(String id) {return sandbox.tryFulfill13885SandboxOrder(u,id).status;}
    static Object claimFund(int level) {
        RPCRewardFund.Request r=new RPCRewardFund.Request();
        r.level=level;
        assert r.getAction()==80029;
        new ActivityHandler().rewardFund(ctx,r);
        return true;
    }
    static Object star() {
        RPCAcTakeConnectStarRwd.Request r=new RPCAcTakeConnectStarRwd.Request();
        r.num=2;
        assert r.getAction()==730104;
        return new AcClLineHandler().takeStarRwd(ctx,r);
    }
    static int bag(int gid){
        return db.queryForInt("SELECT COALESCE(SUM(count),0) FROM item_info WHERE user_id=70001 AND level=0 AND gid="+gid);
    }

    static String url(String database) throws Exception {
        String pipe=System.getenv("OPENING_PIPE");
        if(File.separatorChar=='/' && new File("test.sock").getCanonicalPath().equals(pipe))
            return "jdbc:mysql://127.0.0.1:33917/"+database+"?socketFactory=LocalSocket&useSSL=false&useUnicode=true&characterEncoding=UTF-8";
        if(!pipe.matches("opening_[0-9a-f]+")) throw new IllegalArgumentException("pipe");
        return "jdbc:mysql://localhost/"+database+"?socketFactory=com.mysql.jdbc.NamedPipeSocketFactory&namedPipePath="
            +java.net.URLEncoder.encode("\\\\.\\pipe\\"+pipe,"UTF-8")+"&useSSL=false&useUnicode=true&characterEncoding=UTF-8";
    }
    static JdbcDBTool tool(String database)throws Exception{
        DriverManagerDataSource ds=new PipeDS();
        ds.setUrl(url(database));ds.setUsername("root");
        JdbcDBTool t=new JdbcDBTool();
        t.setJdbcTemplate(new JdbcTemplate(ds));return t;
    }
    static HotSaleManager hot;
    static void managers() throws Exception{
        storage.setActivityDBTool(tool("doomsday_activity"));
        storage.setCrossKingdomWarDbTool(tool("doomsday_cross_kingdom_war"));
        storage.setReadCrossKingdomWarDbTool(storage.getCrossKingdomWarDbTool());
        new SystemConfigService(){
            public void setServerLoopOpenTime(){}
            public void setServerLoopCloseTime(){}
            public int getSuperCycleFinishViewDay(){return 7;}
            public boolean isLogDBOperation(){return false;}
        };
        new ScheduleEventManager(){
            public void submit(ScheduleEvent e){}
            public boolean hasFuture(String key){return false;}
        };
        new AccountService(){
            public UserInfo getUserInfo(long id){return storage.getCross(UserInfo.class,id);}
            public void update(UserInfo x){storage.update(x);}
        }.setStorageManager(storage);
        new AccountExtService(){
            public <T extends com.camelgames.storage.EntryObject>T findById(Class<T> type,long id){return type.cast(findUserInfoExt(id));}
            public UserInfoExt findUserInfoExt(long id){UserInfoExt ext=new UserInfoExt();ext.setCurrentDeviceId("test-device");return ext;}
            public String getUserIp(long id){return "";}
            public <T extends com.camelgames.storage.EntryObject> void update(T t){}
        };
        new AcClActivityService().setStorageManager(storage);
        new OpenFundActivityService().setStorageManager(storage);
        ActivityConfManager m=new ActivityConfManager();
        hot=new HotSaleManager();hot.setStorageManager(storage);
        m.setManagerList(Arrays.asList(hot,new AcClActivityManager(),new SuperCycleActivityManager(),new OpenFundActivityManager()));
        m.init();
        m.loadAllActivity();
    }
    static void state(boolean live){
        assert (hot.getConf(9100008,8)!=null)==live : "hot";
        assert (OpenFundActivityManager.instance.getCurrConf()!=null)==live : "fund";
        assert (SuperCycleActivityManager.instance.getCurAct()!=null)==live : "cycle";
        assert (AcClActivityManager.instance.getCurrentConf()!=null)==live : "line";
    }
    static Object buy(int item){
        hot.buyHotSaleItem(u,9100008,item,item==1?20:15);
        return true;
    }
    static void reload(){
        state(true);
        for(String spec:new String[]{"activity_server.enable","activity_data.enable","activity.visible","activity.status"}){
            String[] pair=spec.split("\\.");
            String sql="UPDATE doomsday_activity."+pair[0]+" SET "+pair[1]+"=? WHERE "
                +(pair[0].equals("activity")?"id":"activity_id")+" IN(9100008,9100027,9100028,9100029)";
            assert db.update(sql,new Object[]{0})>=4;
            new LoadActivityEvent().exec();state(false);
            deny(spec,()->buy(8));
            db.update(sql,new Object[]{1});
            new LoadActivityEvent().exec();state(true);
        }
        System.out.println("LoadActivityEvent live/off/live x4, blocked direct purchases");
    }
    static void lineInit(){
        AcClActivityService svc=AcClActivityService.instance;
        assert tx(()->svc.getOrCreateUserConnectLineAct(UID,AcClActivityManager.instance.getCurrentConf()))!=null;
        assert db.queryForInt("SELECT COUNT(*) FROM opening_link_binding WHERE user_id=70001")==1;
        assert db.queryForInt("SELECT COUNT(*) FROM opening_link_binding WHERE user_id=70001 AND config_xml LIKE '%67240179,1,2</reward>%'")==1;
        db.update("UPDATE user_accl_line_data SET task_ids='1,1,2,1' WHERE user_id=70001");
        db.update("UPDATE doomsday_activity.activity_data SET xml_data=REPLACE(xml_data,'67240179,1,2</reward>','67240179,1,99</reward>') WHERE activity_id=9100027");
        new LoadActivityEvent().exec();
        assert AcClActivityManager.instance.getCurrentConf().getBase().getXml().asXML().contains("67240179,1,99</reward>");
        assert tx(()->svc.periodFor(UID).getBase().getXml().asXML()).contains("67240179,1,2</reward>");
    }
    static Object task(){
        RPCAcTakeConnectTaskRwd.Request r=new RPCAcTakeConnectTaskRwd.Request();
        r.taskIds=Arrays.asList(10001);
        assert r.getAction()==730103;
        return new AcClLineHandler().takeTaskRwd(ctx,r);
    }
    static void worker(String job,int group)throws Exception{
        db.update("INSERT INTO barrier(day_no) VALUES("+group+")");
        long until=System.nanoTime()+TimeUnit.SECONDS.toNanos(20);
        while(db.queryForInt("SELECT COUNT(*) FROM barrier WHERE day_no="+group)<2){
            if(System.nanoTime()>until) throw new AssertionError("barrier");
            Thread.sleep(10);
        }
        if(job.startsWith("stress")){
            for(int i=0;i<12;i++){
                use(70100+i);
                if(job.equals("stress-task"))tx(OpeningTest::task);else tx(OpeningTest::star);
            }
            return;
        }
        try{
            tx(()->{
                if(job.equals("star"))return star();
                if(job.equals("task"))return task();
                if(job.equals("star5")){
                    RPCAcTakeConnectStarRwd.Request r=new RPCAcTakeConnectStarRwd.Request();r.num=5;
                    return new AcClLineHandler().takeStarRwd(ctx,r);
                }
                if(job.equals("mail")){AcClActivityService.instance.settleExpired(UID);return true;}
                return buy(Integer.parseInt(job));
            });
            System.out.println("committed "+job);
        }catch(RPCError e){
            System.out.println("denied "+job+" code="+e.getCode());
            if(group==1 || job.equals("mail"))throw e;
            System.exit(2);
        }
    }
    static int pair(int group,String... jobs)throws Exception{
        List<Process> children=new ArrayList<>();
        for(String name:jobs)children.add(new ProcessBuilder("java","-ea","-Dfile.encoding=UTF-8","-cp",
            System.getProperty("java.class.path"),"OpeningTest",name,System.getenv("OPENING_UUID"),""+group)
            .inheritIO().start());
        int ok=0;
        for(Process child:children){
            assert child.waitFor(45,TimeUnit.SECONDS);
            assert child.exitValue()==0 || child.exitValue()==2;
            if(child.exitValue()==0)ok++;
        }
        return ok;
    }
    static int balance(){
        return db.queryForInt("SELECT mojo+free_mojo FROM user_info WHERE id=70001");
    }
    static void race()throws Exception{
        lineInit();
        int old=bag(67240179);
        assert pair(1,"star","task")==2;
        assert bag(67240179)==old+2 : bag(67240179);
        deny("repeat 730104",OpeningTest::star);
        System.out.println("A to B version retained +2, 730103 and 730104");
        System.out.println("post star balance "+balance());
        db.update("UPDATE user_info SET mojo=6000,free_mojo=4000 WHERE id=70001");
        assert balance()==10000;
        try{tx(()->{buy(8);throw new IllegalStateException("inject");});}
        catch(IllegalStateException ex){assert ex.getMessage().equals("inject");}
        assert balance()==10000 && db.queryForInt("SELECT COUNT(*) FROM user_hotsale")==0 && bag(67436554)==0;
        assert pair(2,"1","8")==1;
        assert db.queryForInt("SELECT COUNT(*) FROM user_hotsale")==1;
        int item=db.queryForInt("SELECT item_id FROM user_hotsale");
        assert balance()==(item==1?0:1000) && db.queryForInt("SELECT free_mojo FROM user_info WHERE id=70001")==0;
        assert bag(67240179)==old+2+(item==1?20:0) && bag(67436554)==(item==8?15:0);
        db.update("UPDATE user_accl_line_data SET task_ids='1,1,2,1,3,1,4,1,5,1' WHERE user_id=70001");
        db.update("UPDATE user_accl_task_act SET end=UNIX_TIMESTAMP() WHERE user_id=70001");
        assert pair(3,"star5","mail")==1;
        assert db.queryForInt("SELECT COUNT(*) FROM receipts WHERE gid=-1")==1;
        assert db.queryForInt("SELECT COUNT(*) FROM opening_event_claim WHERE user_id=70001 AND reward_kind='star'")==2;
        System.out.println("OK 3035 expired manual and mail exactly one");
        System.out.println("1021 real wallet race 6000+4000, item="+item+" remaining="+balance()+" inventory verified");
    }
    public static void main(String[] args){
        try{
            System.setSecurityManager(new SecurityManager(){
                public void checkPermission(java.security.Permission p){}
                public void checkConnect(String host,int port){throw new AssertionError("Network attempt");}
                public void checkConnect(String host,int port,Object context){checkConnect(host,port);}
                public void checkListen(int port){throw new AssertionError("Listening disabled");}
            });
            init(args[1]);managers();
            if(args.length>2)worker(args[0],Integer.parseInt(args[2]));
            else if(args[0].equals("protocol")) {products();StandaloneTest.protocol();}
            else {
                products();reload();StandaloneTest.run();localFund();kaidi();race();stress();
            }
            System.exit(0);
        }catch(Throwable e){e.printStackTrace();System.exit(1);}
    }

    static class PipeDS extends DriverManagerDataSource {
        protected java.sql.Connection getConnectionFromDriver(Properties props)throws java.sql.SQLException{
            for(int n=0;;n++){
                if (fail){fail=false;throw new java.sql.SQLException("injected failure");}
                try{return super.getConnectionFromDriver(props);}
                catch(java.sql.SQLException e){
                    Throwable root=e;
                    while(root.getCause()!=null)root=root.getCause();
                    if(n>=45 || !(root instanceof FileNotFoundException))throw e;
                    java.util.concurrent.locks.LockSupport.parkNanos(10000000);
                }
            }
        }
    }


    static <T> T transport(Object message,Class<T> type)throws IOException{
        byte[] bytes=message.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return new org.msgpack.util.json.JSONUnpacker(new ByteArrayInputStream(bytes)).read(type);
    }
    static final com.camelgames.doomsdayserver.payment.rpc.impl.PaymentHandler handler=
            new com.camelgames.doomsdayserver.payment.rpc.impl.PaymentHandler();
    static class LocalPayment extends PaymentService{
        public void init(){}
        protected void publishFund(PaymentOrder o, PaymentRecord r){}
        protected void publishMojo(UserInfo u,MojoPaymentConf c,PaymentRecord r){}
        protected void publishPayment(PaymentOrder o, PaymentType t,ViewPaymentResult v){}
        public <T extends BaseResponseMessage>T callPaymentServer(BaseRequestMessage req,Class<T> type){
            throw new AssertionError("standalone must never call payment service");
        }
    }
    static LocalPayment pay;
    static JdbcDBTool remote;
    static void products() throws Exception{
        sun.misc.Unsafe unsafe=(sun.misc.Unsafe)field(sun.misc.Unsafe.class,"theUnsafe").get(null);
        PaymentConfManager cfg=(PaymentConfManager)unsafe.allocateInstance(PaymentConfManager.class);
        for(Field f:PaymentConfManager.class.getDeclaredFields()){
            if(Modifier.isStatic(f.getModifiers()))continue;
            f.setAccessible(true);
            if(f.getType()==Map.class)f.set(cfg,new HashMap<>());
            if(f.getType()==Set.class)f.set(cfg,new HashSet<>());
        }
        PaymentConf fund=new PaymentConf(){{gid=134219108;paymentChannel="camel_google";productId="com.camelgames.aoz.pack10";price=9.99f;type=3;}};
        MojoPaymentConf mojo=new MojoPaymentConf(){{gid=701;paymentChannel="camel_google";productId="test";price=2;rmbPrice=6;type=0;}};
        field(MojoPaymentConf.class,"mojo").set(mojo,500);
        field(MojoPaymentConf.class,"firstTimeMojo").set(mojo,5);
        ((Map)field(PaymentConfManager.class,"mojoPaymentConfMap").get(cfg)).put(mojo.getConfKey(),mojo);
        ((Map)field(PaymentConfManager.class,"fundChannelMap").get(cfg)).put(fund.getPaymentChannel(),fund);
        ((Map)field(PaymentConfManager.class,"fundConfMap").get(cfg)).put(fund.getConfKey(),fund);
        PaymentConfManager.instance=cfg;
        pay=new LocalPayment();pay.setStorageManager(storage);
        new UserBindGiftcardService().setStorageManager(storage);
        new com.camelgames.doomsdayserver.payment.service.PaymentService().setDbTool(remote=tool("doomsday_payment"));
        new GSService();
        new OpenCustomActivityManager();
    }
    static void kaidi(){
        RPCCreatePaymentOrder.Request req=new RPCCreatePaymentOrder.Request();
        req.gid=10001;req.currencyAmount="9000";req.displayCurrency="9000";
        System.clearProperty("aoz.sandbox.pay");
        assert tx(()->first.buildFirstPurchasePaymentView(u))==null;
        System.setProperty("aoz.sandbox.pay","true");
        String id=tx(()->new PaymentHandler().createPaymentOrder(ctx,req)).gameOrderId;
        RPCPay3PartyReceipt.Request payment=new RPCPay3PartyReceipt.Request();
        payment.gameOrderId=id;payment.source=SandboxPayment13885Service.SANDBOX_SOURCE;
        assert tx(()->new PaymentHandler().pay3PartyReceipt(ctx,payment)).status==1;
        System.clearProperty("aoz.sandbox.pay");
        assert tx(()->first.buildKaiDiNewExhibitionItem(u))!=null;
        assert tx(()->first.buildFirstPurchasePaymentView(u))!=null;
        db.execute("RENAME TABLE opening_event_order TO missing_order");
        try {first.isComplete(UID);throw new AssertionError();}
        catch(org.springframework.dao.DataAccessException expected){System.out.println("OK query failure separated from settled");}
        finally {db.execute("RENAME TABLE missing_order TO opening_event_order");}
        assert tx(()->first.queryPanel(u)).buyStatus==1;
        System.out.println("OK 3100 sandbox off before purchase hidden and after day one visible");
    }


    static void cross()throws Exception{
        com.camelgames.crosskingdomwarserver.supercycle.SuperCycleWarLoadActEvent event=
            new com.camelgames.crosskingdomwarserver.supercycle.SuperCycleWarLoadActEvent();
        JdbcDBTool activity=storage.getActivityDBTool();
        JdbcTemplate d=activity.getJdbcTemplate();
        long start=Time.mondayOfCurrentWeek(Time.nowLong())+Time.Week;
        d.update("INSERT INTO activity(id,type,name,begin_time,end_time,visible,status) VALUES(9299,1087,'alt',?,?,1,1)",
                 new Object[]{start,start+Time.Week});
        d.update("INSERT INTO activity_server VALUES(9299,9299,1,1)");
        d.update("INSERT INTO activity_data VALUES(9299,'<bad>',1,1)");
        List<SuperCycleActivityConf> valid=event.candidates(activity,start);
        assert valid.size()==1 && valid.get(0).getId()==9100029;
        assert event.eligibleServers(activity,9100029,start).isEmpty();
        d.update("UPDATE activity_data SET enable=0 WHERE activity_id=9299");
        assert event.eligibleServers(activity,9100029,start).contains(1);
        d.update("UPDATE activity_data SET enable=1 WHERE activity_id=9299");
        d.update("UPDATE activity SET visible=0 WHERE id=9299");
        assert event.eligibleServers(activity,9100029,start).contains(1);
        d.update("UPDATE activity SET visible=1,end_time=begin_time+1 WHERE id=9299");
        assert event.eligibleServers(activity,9100029,start).contains(1);
        System.out.println("OK cross exclusion visibility, data enable, target week");
    }
    static void use(long uid){
        UID=uid;
        storage.setOwnerDBId(UserInfo.class,UID,ConstantConfig.server_id);
    }
    static void fixture(){
            db.update("INSERT INTO user_info(id,name,language,stamina,mojo,free_mojo,create_time,server_id,login_channel,register_channel,device_id,device_model) "
                     +"VALUES(?,CONCAT('fixture',?),1,100,6000,4000,UNIX_TIMESTAMP()-3600,1,'camel_google','camel_google','test-device','test-model')",new Object[]{UID,UID});
    }
    static void localFund(){
        use(70004);fixture();
        System.setProperty("aoz.sandbox.pay","true");
        String id=tx(()->pay.createOrder(UID,134219108)).getOrderId();
        System.clearProperty("aoz.sandbox.pay");
        deny("local sandbox off",()->pay.pay3PartyReceipt(u,"sandbox_test",id,id,null));
        System.setProperty("aoz.sandbox.pay","true");
        assert tx(()->pay.pay3PartyReceipt(u,"sandbox_test",id,id,null)).status==1;
        System.clearProperty("aoz.sandbox.pay");
        deny("local claim off",()->claimFund(4));
        System.setProperty("aoz.sandbox.pay","true");
        tx(()->claimFund(4));
        System.clearProperty("aoz.sandbox.pay");
        System.out.println("OK 1032 local flag and claim gate");
        use(70001);
    }
    static void stress()throws Exception{
        AcClActivityService svc=AcClActivityService.instance;
        use(70005);fixture();
        db.update("INSERT INTO user_accl_task_act(user_id,act_id,start,end) VALUES(70005,9100027,UNIX_TIMESTAMP()-3,UNIX_TIMESTAMP()+600)");
        assert tx(()->svc.periodFor(UID))==null;
        deny("unbound legacy task",OpeningTest::task);
        for(int i=0;i<12;i++){
            use(70100+i);fixture();
            tx(()->svc.getOrCreateUserConnectLineAct(UID,AcClActivityManager.instance.getCurrentConf()));
            db.update("UPDATE user_accl_line_data SET task_ids='1,1,2,1' WHERE user_id="+UID);
        }
        use(70001);
        assert pair(5,"stress-task","stress-star")==2;
        assert db.queryForInt("SELECT COUNT(*) FROM opening_event_claim WHERE user_id BETWEEN 70100 AND 70111")==24;
        assert db.queryForInt("SELECT COUNT(*) FROM item_info WHERE user_id BETWEEN 70100 AND 70111 AND gid=67240179 AND count=99")==12;
        System.out.println("OK 730103/730104 twelve B users 24 claims, no deadlocks, unbound isolated");
    }
}
