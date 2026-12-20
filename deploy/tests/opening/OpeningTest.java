import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.ExpireNotificationActivityManager;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.ActCollectionService;
import com.camelgames.doomsdayserver.world.*;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperation;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.*;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.messages.view.ViewReceiptResult;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.storage.mysql.JdbcDBTool;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import org.dom4j.DocumentHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import com.camelgames.doomsdayserver.*;
import com.camelgames.doomsdayserver.GameEnums.*;
import com.camelgames.doomsdayserver.bean.*;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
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
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.Time;

/** Synthetic users. Real MySQL storage and inventory, no payment network or external grants. */
public class OpeningTest {
    static final long UID = 70001;
    static final UserInfo u = new UserInfo();
    static final GameStorageManager storage = new GameStorageManager();
    static final GameMysqlProvider provider = new GameMysqlProvider();
    static final FirstPurchaseKaidiService first = FirstPurchaseKaidiService.instance;
    static final SandboxPayment13885Service sandbox = new SandboxPayment13885Service() {
        @Override public void creditRechargeActivitiesOnPay(UserInfo user, int amount) {}
    };
    static JdbcTemplate db;
    static RequestContext ctx;
    static boolean fail, realBag;
    static int price, units;
    static Field field(Class<?> c,String name) throws Exception {
        Field f=c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
    static <T> T tx(Supplier<T> action) {
        ctx=RequestContext.newInstance();
        ctx.setCurrentUser(u);
        ctx.begin();
        try {
            T value=action.get();
            storage.commitTransaction();
            return value;
        } catch (Throwable ex) {
            storage.rollTransaction();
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
    static void rollback(Supplier<?> action) {
        int before=count();
        fail=true;
        try {
            tx(action);
            throw new AssertionError("expected reward failure");
        } catch (IllegalStateException ex) {
            assert "injected".equals(ex.getMessage());
        } finally { fail=false; }
        assert count()==before;
        System.out.println("reward failure rolled back, receipt rows="+before);
    }
    static int count() {return db.queryForInt("SELECT COUNT(*) FROM receipts");}
    static void init(String uuid) throws Exception {
        org.apache.log4j.BasicConfigurator.configure();
        org.apache.log4j.Logger.getRootLogger().setLevel(org.apache.log4j.Level.OFF);
        DriverManagerDataSource ds=new DriverManagerDataSource();
        ds.setDriverClassName("com.mysql.jdbc.Driver");
        ds.setUrl("jdbc:mysql://127.0.0.1:33917/doomsday_game1?socketFactory=LocalSocket&useSSL=false&useUnicode=true&characterEncoding=UTF-8");
        ds.setUsername("root");
        db=new JdbcTemplate(ds);
        if (!uuid.equals(db.queryForObject("SELECT @@server_uuid",String.class))) throw new AssertionError("instance");
        provider.setJdbcTemplate(db);
        provider.setDisableMemcache(true);
        storage.setMysqlStorageProvider(provider);
        storage.setOwnerDBId(UserInfo.class,UID,ConstantConfig.server_id);
        u.setId(UID);
        u.setLanguage(GameLanguage.zh_CN);
        u.setLoginChannel("camel_google");
        u.setCreateTime(Time.nowInt()-3600);
        u.setMojo(10000);
        WorldEntityManager world = new WorldEntityManager();
        storage.setWorldEntityManager(world);
        WorldUserManager wm = new WorldUserManager() {
            public WorldUser getUserRead(long id){WorldUser x=new WorldUser();x.setId(id);x.setCityLevel(10);return x;}
            public boolean isLocalUser(long id){return false;}
        };
        ((Map)field(WorldEntityManager.class,"processors").get(world)).put(WorldUser.class,wm);
        new ItemService().setStorageManager(storage);
        new OperateLogService(){public void logRes(long id,int gid){}};
        new ExpireNotificationActivityManager(){public void recordItem(long id,int gid,int count){}};
        new ActivityService(){public void recordAnniCakeTask(long id,TaskTypeEnum type,int count){}};
        new ActCollectionService(){
            public boolean checkBuildQueueBuied(long uid){return true;}
            public void recordProgress(long id,int type){}
        };
        new TextService(){public <T extends TransBasic> void create(T text){}};
        new MailService(){public void createRewardMail(MailBasic mail){
            db.update("INSERT INTO receipts(gid,qty) VALUES(-1,?)",new Object[]{mail.getReward().size()});
        }};
        ConfigManager config = new ConfigManager();
        field(ConfigManager.class,"instance").set(null,config);
        for(int gid : new int[]{67240179,67436554})config.getItemConfMap().put(gid,new ItemConf());
        new PaymentService(){@Override public void init() {}};
        new AccountService(){
            @Override public UserInfo getUserInfo(long id){return u;}
            @Override public void update(UserInfo user){
                db.update("UPDATE user_info SET stamina=? WHERE id=?",new Object[]{user.getStamina(),UID});
            }
        };
        new CityService(){@Override public int getCityLevel(long id){return 10;}};
        new RewardService(){
            @Override public void giveReward(UserInfo user,Reward r) {
                if (realBag && r.getId()==67240179) {
                    super.giveReward(user,r);
                    if(fail)throw new IllegalStateException("injected");
                    return;
                }
                db.update("INSERT INTO receipts(gid,qty) VALUES(?,?)",new Object[]{r.getId(),r.getCount()});
                if (fail) throw new IllegalStateException("injected");
            }
            @Override public void pay(UserInfo user,int gid,int qty){
                if(gid==GlobalType.stamina.id()){super.pay(user,gid,qty);return;}
                price=qty;
                assert db.update("UPDATE user_info SET mojo=mojo-? WHERE id=? AND mojo>=?",new Object[]{qty,UID,qty})==1;
            }
            @Override public void giveReward(UserInfo user,int gid,int qty,int lvl){
                units=qty;super.giveReward(user,gid,qty,lvl);
            }
        };
    }
    static ActivityBaseConf base(long id,ActivityType type) throws Exception {
        ActivityBaseConf a=new ActivityBaseConf();
        a.setId(id);
        a.setType(type);
        a.setXml(DocumentHelper.parseText(new String(Files.readAllBytes(Paths.get(id+".xml")),"UTF-8")));
        a.initBaseInfo();
        field(ActivityBaseConf.class,"beginTime").set(a,Time.nowInt()-86400);
        field(ActivityBaseConf.class,"endTime").set(a,Time.nowInt()+365*86400);
        field(ActivityBaseConf.class,"status").set(a,ActivityStatus.Valid);
        field(ActivityBaseConf.class,"enable").set(a,true);
        field(ActivityBaseConf.class,"visible").set(a,true);
        return a;
    }
    static Object take(int day) {
        RPCFirstPurchaseKaidi.TakeRequest r=new RPCFirstPurchaseKaidi.TakeRequest();
        r.day=day;
        assert r.getAction()==730201;
        return new FirstPurchaseKaidiHandler().takeFirstPurchaseRwd(ctx,r);
    }
    static int callback(String id) {return sandbox.tryFulfill13885SandboxOrder(u,id).status;}
    static void child(int day) throws Exception {
        db.update("INSERT INTO barrier(day_no) VALUES("+day+")");
        while(db.queryForInt("SELECT COUNT(*) FROM barrier WHERE day_no="+day)<2) Thread.sleep(10);
        try {
            tx(()->{
                Object result=take(day);
                try {Thread.sleep(250);} catch(InterruptedException e){throw new AssertionError(e);}
                return result;
            });
            System.out.println("committed day "+day);
        } catch(RPCError e) {
            assert e.getCode()==1002;
            System.out.println("duplicate day "+day+" code="+e.getCode());
            System.exit(10);
        }
    }
    static void kaidi(String uuid) throws Exception {
        RPCCreatePaymentOrder.Request req=new RPCCreatePaymentOrder.Request();
        req.gid=10001;
        req.currencyAmount="9000";
        req.displayCurrency="9000";
        System.clearProperty("aoz.sandbox.pay");
        assert first.buildKaiDiNewExhibitionItem(u)==null && first.buildFirstPurchasePaymentView(u)==null;
        db.execute("RENAME TABLE opening_event_order TO hidden_order");
        try {first.isComplete(UID);throw new AssertionError("query failure treated as completion");}
        catch(org.springframework.dao.DataAccessException expected){}
        finally {db.execute("RENAME TABLE hidden_order TO opening_event_order");}
        System.out.println("3100 disabled views and completion failure separated");
        deny("disabled",()->sandbox.createSandboxOrder(u,req));
        deny("disabled receipt",()->PaymentService.instance.pay3PartyReceipt(u,"sandbox_test",null,"invalid",null));
        System.setProperty("aoz.sandbox.pay","true");
        assert first.queryPanel(u).buyStatus==0;
        u.setLanguage(GameLanguage.en_US);
        assert first.buildKaiDiNewExhibitionItem(u).title.contains("Cattie");
        u.setLanguage(GameLanguage.zh_CN);
        assert first.getKaiDiNewActTips(UID).isEmpty();
        assert first.buildKaiDiNewExhibitionItem(u).type==3100;
        deny("unpaid",()->take(1));
        deny("bad day",()->take(4));
        assert db.queryForInt("SELECT COUNT(*) FROM user_first_purchase_kaidi")==0;
        db.update("INSERT INTO user_first_purchase_kaidi VALUES(70001,1,1,0,1)");
        deny("flag without order",()->take(1));
        db.update("DELETE FROM user_first_purchase_kaidi WHERE user_id=70001");
        String a=tx(()->sandbox.createSandboxOrder(u,req)).gameOrderId;
        String b=tx(()->sandbox.createSandboxOrder(u,req)).gameOrderId;
        assert db.queryForInt("SELECT COUNT(*) FROM payment_order WHERE ROUND(ammount,2)=0.99 AND payment_type=133")==2;
        db.update("UPDATE payment_order SET ammount=99 WHERE order_id=?",new Object[]{a});
        deny("wrong price",()->callback(a));
        db.update("UPDATE payment_order SET user_id=70002 WHERE order_id=?",new Object[]{a});
        deny("wrong owner",()->callback(a));
        db.update("UPDATE payment_order SET user_id=70001 WHERE order_id=?",new Object[]{a});
        db.update("UPDATE payment_order SET ammount=0.99 WHERE order_id=?",new Object[]{a});
        rollback(()->callback(a));
        assert db.queryForInt("SELECT SUM(status) FROM payment_order")==0 && first.queryPanel(u).buyStatus==0;
        assert tx(()->callback(a))==1 && tx(()->callback(a))==4 && count()==5;
        deny("other order",()->callback(b));
        assert count()==5;
        System.clearProperty("aoz.sandbox.pay");
        deny("sandbox entitlement disabled",()->take(2));
        assert first.queryPanel(u).buyStatus==0;
        System.setProperty("aoz.sandbox.pay","true");
        deny("day1 again",()->take(1));
        deny("day2 early",()->take(2));
        deny("day3 early",()->take(3));
        for(int day=2;day<=3;day++){
            long time=System.currentTimeMillis()-86400000L*(day-1)-2000;
            db.update("UPDATE user_first_purchase_kaidi SET buy_time=?",new Object[]{time/1000});
            db.update("UPDATE opening_event_order SET paid_at=? WHERE paid_at IS NOT NULL",new Object[]{time});
            int d=day;
            rollback(()->take(d));
            assert first.getKaiDiNewActTips(UID).equals(Arrays.asList(9100030L,1L));
            ProcessBuilder command=new ProcessBuilder("java","-ea","-Daoz.sandbox.pay=true","-cp",
                    System.getProperty("java.class.path"),"OpeningTest","child",uuid,String.valueOf(day)).inheritIO();
            Process p=command.start(),q=command.start();
            assert p.waitFor(20,TimeUnit.SECONDS) && q.waitFor(20,TimeUnit.SECONDS);
            assert (p.exitValue()==10 && q.exitValue()==0)||(p.exitValue()==0 && q.exitValue()==10);
            assert count()==day*5;
        }
        assert first.getKaiDiNewActTips(UID).isEmpty() && first.buildKaiDiNewExhibitionItem(u)==null;
        assert db.queryForInt("SELECT COUNT(*) FROM opening_event_order WHERE paid_at IS NOT NULL")==1;
        assert first.buildFirstPurchasePaymentView(u)==null;
        assert db.queryForInt("SELECT claimed_mask FROM user_first_purchase_kaidi")==7;
        System.out.println("3100 OK 15 reward rows, all claimed, hidden");
    }
    static Object claimFund(int level) {
        RPCRewardFund.Request r=new RPCRewardFund.Request();
        r.level=level;
        assert r.getAction()==80029;
        new ActivityHandler().rewardFund(ctx,r);
        return true;
    }
    static void fund() throws Exception {
        // No channel initialization. Only an in-memory synthetic product.
        sun.misc.Unsafe unsafe=(sun.misc.Unsafe)field(sun.misc.Unsafe.class,"theUnsafe").get(null);
        PaymentConfManager cfg=(PaymentConfManager)unsafe.allocateInstance(PaymentConfManager.class);
        PaymentConf product=new PaymentConf(){{gid=700;paymentChannel="camel_google";productId="test";price=2;}};
        for(String name:new String[]{"packagePaymentConfMap","mojoPaymentConfMap","newLotteryPaymentConfMap",
                "monthCardConfMap","fadeCardConfMap","fundChannelMap","fundConfMap"}) {
            Map<String,PaymentConf> m=new HashMap<>();
            if(name.equals("fundChannelMap"))m.put(product.getPaymentChannel(),product);
            if(name.equals("fundConfMap"))m.put(product.getConfKey(),product);
            field(PaymentConfManager.class,name).set(cfg,m);
        }
        PaymentConfManager.instance=cfg;
        OpenFundActivityManager manager=new OpenFundActivityManager();
        OpenFundActivityService service=new OpenFundActivityService();
        service.setStorageManager(storage);
        ActivityBaseConf conf=base(9100028,ActivityType.OpenFund);
        manager.addActivityConf(conf);
        failBegin();
        int now=Time.nowInt();
        for(int age:new int[]{604801,864000,-60}){
            u.setCreateTime(now-age);
            assert manager.getCurrentActItem(u)==null && !service.canBuy(u,700);
            deny("age "+age,()->PaymentService.instance.createOrder(UID,700));
        }
        u.setCreateTime(Time.nowInt()-604799);
        assert service.canBuy(u,700);
        u.setCreateTime(Time.nowInt()-3600);
        long end=manager.getCurrentActItem(u).endTime;
        assert end==manager.getCurrentActItem(u).endTime && end==u.getCreateTime()+604800;
        assert db.queryForInt("SELECT COUNT(*) FROM user_open_fund_activity")==0;
        assert !service.canBuy(u,701);
        deny("VN UPay disabled",()->PaymentService.instance.createVnUpayOrder(UID,700,"vn"));
        ActivityBaseConf overlap=base(9100028,ActivityType.OpenFund);
        overlap.setId(9188888L);
        manager.addActivityConf(overlap);
        assert manager.getCurrConf()==null && !service.canBuy(u,700);
        System.out.println("1032 overlapping periods blocked");
        ((List)field(OpenFundActivityManager.class,"activityList").get(manager)).remove(1);
        deny("80029 unpaid",()->claimFund(4));
        assert !tx(()->new ActivityHandler().queryFund(ctx,new RPCQueryFund.Request())).funds.stream().anyMatch(f->f.take!=0);
        assert db.queryForInt("SELECT COUNT(*) FROM user_open_fund_activity")==0;
        db.update("INSERT INTO user_open_fund_activity(user_id,activity_id,enter_time,gid,levels) VALUES(70001,9100028,?,0,'')",
                new Object[]{Time.nowLong()-721L*Time.Hour});
        assert manager.getCurrentActItem(u)==null && !service.canBuy(u,700);
        db.update("DELETE FROM user_open_fund_activity WHERE user_id=70001");
        System.out.println("1032 no implicit creation, stale 720h window closed");
        PaymentOrder older=tx(()->PaymentService.instance.createOrder(UID,700));
        PaymentOrder newer=tx(()->PaymentService.instance.createOrder(UID,700));
        receiptCases(older,newer,service);
        newer.setSource("fixture");newer.setSourceOrderId("synthetic");newer.setStatus(1);
        older.setStatus(1);
        PaymentService.instance.updatePaymentOrder(older);
        db.update("UPDATE opening_event_order SET activity_id=99 WHERE order_pk=?",new Object[]{older.getId()});
        deny("wrong period",()->service.settle(u,older));
        db.update("UPDATE opening_event_order SET activity_id=9100028 WHERE order_pk=?",new Object[]{older.getId()});
        tx(()->{
            service.reserveReceipt(newer,"fixture","synthetic");
            PaymentService.instance.updatePaymentOrder(newer);
            service.settle(u,newer);
            newer.setStatus(2);
            PaymentService.instance.updatePaymentOrder(newer);
            return true;
        });
        deny("late older callback",()->service.settle(u,older));
        newer.setStatus(1);
        deny("duplicate callback",()->service.settle(u,newer));
        db.update("UPDATE user_open_fund_activity SET gid=701 WHERE user_id=70001");
        deny("wrong gid",()->claimFund(4));
        db.update("UPDATE user_open_fund_activity SET gid=700 WHERE user_id=70001");
        db.update("UPDATE payment_order SET status=3,source='sandbox_test' WHERE id=?",new Object[]{newer.getId()});
        System.clearProperty("aoz.sandbox.pay");
        assert service.available(u)==null;
        System.out.println("1032 sandbox receipt isolated");
        db.update("UPDATE payment_order SET status=2,source='fixture' WHERE id=?",new Object[]{newer.getId()});
        System.setProperty("aoz.sandbox.pay","true");
        u.setCreateTime(Time.nowInt()-864000);
        assert manager.getCurrentActItem(u).endTime==conf.getEndTime() && !service.canBuy(u,700);
        rollback(()->claimFund(4));
        tx(()->claimFund(4));
        deny("fund duplicate",()->claimFund(4));
        field(ActivityBaseConf.class,"endTime").set(conf,Time.nowInt()-1);
        deny("expired fund",()->claimFund(6));
        assert service.getActTips(UID).isEmpty();
        System.out.println("1032 OK");
    }
    static Object star() {
        RPCAcTakeConnectStarRwd.Request r=new RPCAcTakeConnectStarRwd.Request();
        r.num=2;
        assert r.getAction()==730104;
        return new AcClLineHandler().takeStarRwd(ctx,r);
    }
    static void line() throws Exception {
        AcClActivityManager m=new AcClActivityManager();
        m.addActivityConf(base(9100027,ActivityType.ConnectLineForActCollections));
        new AcClActivityService().setStorageManager(storage);
        deny("missing period",OpeningTest::star);
        assert db.queryForInt("SELECT COUNT(*) FROM user_accl_task_act")==0;
        assert db.queryForInt("SELECT COUNT(*) FROM user_accl_line_data")==0;
        db.update("INSERT INTO user_accl_task_act(user_id,act_id,start,end) VALUES(70001,9100027,1,UNIX_TIMESTAMP()+600)");
        db.update("INSERT INTO user_accl_line_data(user_id,act_id,task_ids,star_num) VALUES(70001,9100027,'1,0,2,0',99)");
        deny("zero stars",OpeningTest::star);
        db.update("UPDATE user_accl_line_data SET task_ids='1,1,2,0'");
        deny("one short",OpeningTest::star);
        db.update("UPDATE user_accl_line_data SET task_ids='1,1,1,1'");
        deny("duplicate line",OpeningTest::star);
        db.update("UPDATE user_accl_line_data SET task_ids='1,1,2,1'");
        db.update("UPDATE user_accl_task_act SET end=UNIX_TIMESTAMP()-1");
        deny("expired stars",OpeningTest::star);
        db.update("UPDATE user_accl_task_act SET end=UNIX_TIMESTAMP()+600");
        rollback(OpeningTest::star);
        tx(OpeningTest::star);
        deny("duplicate star",OpeningTest::star);
        System.out.println("3035 OK");
    }
    static void configs(String params) throws Exception {
        HotSaleManager hot=hot();
        assert hot.getUserHotSaleItemViewList(u).get(7).count==1;
        SuperCycleActivityConf cycle=new SuperCycleActivityConf(base(9100029,ActivityType.SuperCycle));
        SuperCycleWar war=new SuperCycleWar();
        war.setCarnival1StartTime(1);
        for(SuperCycleType type:SuperCycleType.values())if(type.id()!=3 && type.id()<=6){
            assert cycle.getTaskConf(war,type,UID)!=null && !cycle.getPoints(war,type).isEmpty();
        }
        assert cycle.getMatchConfs().isEmpty();
        Map<Integer,Integer> rule=cycle.getRuleOrder(com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleGroup.CarnivalWar);
        assert new ArrayList<>(rule.keySet()).equals(Arrays.asList(1,2,4,5,6));
        assert rule.values().stream().mapToInt(Integer::intValue).sum()==7;
        System.out.println("1021 OK 15 units 9000; 1087 OK group 400 tasks 1/2/4/5/6");
        GlobalConf.instance.init(Sheet.create(new org.dom4j.io.SAXReader().read(new java.io.File(params)).getRootElement()));
        assert GlobalConf.instance.getAllianceBossJumpMinWave()==6;
        assert GlobalConf.instance.getAllianceBossCloseDays().equals(Arrays.asList(2,4));
        System.out.println("1011 OK 2/4 and 6");
    }
    static void receiptCases(PaymentOrder a,PaymentOrder b,OpenFundActivityService service)throws Exception{
        ViewReceiptResult proof=new ViewReceiptResult();
        proof.status=1;proof.itemId="test";proof.sourceOrderId="synthetic";proof.gameOrderId=b.getOrderId();
        PaymentService payments=PaymentService.instance;
        db.update("INSERT INTO payment_order(order_id,user_id,gid,payment_type,status,payment_channel) VALUES('same-pid-mojo',70001,701,0,0,'camel_google')");
        PaymentConf other=new PaymentConf(){{gid=701;paymentChannel="camel_google";productId="test";price=2;}};
        ((Map)field(PaymentConfManager.class,"mojoPaymentConfMap").get(PaymentConfManager.instance)).put(other.getConfKey(),other);
        assert tx(()->payments.verifiedOrder(u,proof,"same-pid-mojo"))==null;
        assert tx(()->payments.verifiedOrder(u,proof,a.getOrderId()))==null;
        assert tx(()->payments.verifiedOrder(u,proof,null)).getId()==b.getId();
        proof.status=4;
        assert tx(()->payments.verifiedOrder(u,proof,null))==null;
        proof.status=1;proof.gameOrderId=null;
        assert tx(()->payments.verifiedOrder(u,proof,b.getOrderId()))==null;
        proof.appAccountToken=b.getGameUUID();
        assert tx(()->payments.verifiedOrder(u,proof,null)).getId()==b.getId();
        proof.gameOrderId=a.getOrderId();
        assert tx(()->payments.verifiedOrder(u,proof,null))==null;
        proof.gameOrderId=b.getOrderId();proof.purchaseTime=b.getCreateTime()-1;
        assert tx(()->payments.verifiedOrder(u,proof,null))==null;
        proof.purchaseTime=b.getCreateTime();proof.itemId="wrong";
        assert tx(()->payments.verifiedOrder(u,proof,null))==null;
        proof.itemId="test";

        // Independent JDBC connection for the external, already-committed confirmation.
        DriverManagerDataSource remote=new DriverManagerDataSource();
        remote.setUrl(((DriverManagerDataSource)db.getDataSource()).getUrl());
        remote.setUsername("root");
        JdbcTemplate receiptDb=new JdbcTemplate(remote);
        receiptDb.execute("CREATE TABLE success_record(source_order_id varchar(40),game_order_id varchar(45),source varchar(45),user_id bigint,gid int,refund int)");
        JdbcDBTool tool=new JdbcDBTool();tool.setJdbcTemplate(receiptDb);
        com.camelgames.doomsdayserver.payment.service.PaymentService confirm=new com.camelgames.doomsdayserver.payment.service.PaymentService();
        confirm.setDbTool(tool);
        ViewPaymentResult result=new ViewPaymentResult();
        result.sourceOrderId="synthetic";result.gameOrderId=b.getOrderId();result.userId=UID;
        result.gid=700;result.source="fixture";result.verifyFundOnly=true;
        assert confirm.addPaymentSuccessRecordInternal(result)!=1;
        try{
            tx(()->{
                PaymentOrder order=payments.verifiedOrder(u,proof,null);
                service.reserveReceipt(order,"fixture","synthetic");
                order.setStatus(1);order.setSource("fixture");order.setSourceOrderId("synthetic");
                payments.updatePaymentOrder(order);service.settle(u,order);
                receiptDb.update("INSERT INTO success_record VALUES(?,?,?,?,?,0)",
                        new Object[]{result.sourceOrderId,result.gameOrderId,result.source,UID,700});
                throw new IllegalStateException("local rollback");
            });
            throw new AssertionError();
        }catch(IllegalStateException e){assert e.getMessage().equals("local rollback");}
        assert db.queryForInt("SELECT COUNT(*) FROM opening_fund_receipt")==0;
        assert payments.findPaymentOrder(b.getOrderId()).getStatus()==0;
        result.gameOrderId=a.getOrderId();
        assert confirm.addPaymentSuccessRecordInternal(result)!=1;
        result.gameOrderId=b.getOrderId();
        proof.status=2;
        assert confirm.addPaymentSuccessRecordInternal(result)==1;
        assert tx(()->payments.verifiedOrder(u,proof,null)).getId()==b.getId();
        System.out.println("1032 exact trusted ID/UUID, wrong, missing, reversed, rejected, independent confirmation recovery");
    }

    static HotSaleManager hot()throws Exception{
        HotSaleManager m=new HotSaleManager();
        ActivityBaseConf a=base(9100008,ActivityType.HotSale);
        ((Map)field(HotSaleManager.class,"activityConfs").get(m)).put(a.getId(),a);
        List items=(List)field(HotSaleManager.class,"itemList").get(m);
        for(Object o:a.getXml().getRootElement().element("shop").elements()){
            Row row=new Row((org.dom4j.Element)o);
            items.add(new HotSaleManager.HotSaleConf(a.getId(),a.getEndTime(),row));
            if(row.getInt("item_id")==8){
                org.dom4j.Element old=(org.dom4j.Element)((org.dom4j.Element)o).clone();
                old.element("item").setText("67436554,1,2");
                assert new HotSaleManager.HotSaleConf(9100008,a.getEndTime(),new Row(old)).getCount()==1;
                assert new HotSaleManager.HotSaleConf(9100009,a.getEndTime(),new Row(old)).getCount()==2;
            }
        }
        return m;
    }
    static void cycle()throws Exception{
        for(boolean carnival:new boolean[]{true,false}){
            SuperCycleBatchOperation op=new SuperCycleBatchOperation();
            if(carnival)op.setCarnival1Score(10);else op.setKillScore(10);
            SuperCycleWarRealm realm=new SuperCycleWarRealm();
            SuperCycleWarAlli alli=new SuperCycleWarAlli();
            SuperCycleWarUser user=new SuperCycleWarUser();
            realm.addBatchOperation(op);alli.addBatchOperation(op);user.addBatchOperation(op);
            assert realm.getTotalScore()==10 && alli.getTotalScore()==10 && user.getTotalScore()==10;
            assert (carnival ? realm.getCarnival1Score():realm.getKillScore())==10;
            assert (carnival ? alli.getCarnival1Score():alli.getKillScore())==10;
            assert (carnival ? user.getCarnival1Score():user.getKillScore())==10;
        }
        SuperCycleActivityManager m=new SuperCycleActivityManager();
        Supplier<Object> rpc=()->new SuperCycleHandler().querySuperCycleInfo(ctx,new RPCQuerySuperCycleInfo.Request());
        deny("860039 missing configuration",rpc);
        ActivityBaseConf a=base(9100029,ActivityType.SuperCycle);
        m.addActivityConf(a);
        deny("860039 missing time",rpc);
        SuperCycleWar w=new SuperCycleWar();w.setWeekStartTime(Time.nowLong());
        w.bindPeriod(m.getCurAct());
        SuperCycleTime time=new SuperCycleTime();time.setNextTime(Time.nowLong()+Time.Week);
        SuperCycleService.instance=new SuperCycleService(){
            public SuperCycleTime getCycleTime(){return time;}
            public SuperCycleWar getCurrentWar(){return w;}
            public SuperCycleWar getNextWar(){return null;}
        };
        deny("860039 missing stage",rpc);
        m.removeActivityConf(9100029);
        ActivityBaseConf next=base(9100029,ActivityType.SuperCycle);next.setId(9100999L);m.addActivityConf(next);
        assert w.periodConfig().getId()==9100029 && m.getCurAct().getId()==9100999;
        assert new SuperCycleWar().periodConfig()==null;
        DriverManagerDataSource warDs=new DriverManagerDataSource();
        warDs.setUrl(((DriverManagerDataSource)db.getDataSource()).getUrl().replace("doomsday_game1","doomsday_cross_kingdom_war"));
        warDs.setUsername("root");
        JdbcDBTool warDb=new JdbcDBTool();
        warDb.setJdbcTemplate(new JdbcTemplate(warDs));
        warDb.getJdbcTemplate().update("INSERT INTO super_cycle_war(id,week_start_time,opening_activity_id,opening_config) VALUES(91,?,?,?)",
                new Object[]{w.getWeekStartTime(),a.getId(),a.getXml().asXML()});
        SuperCycleWar loaded=warDb.queryList("SELECT * FROM super_cycle_war WHERE id=91",SuperCycleWar.class,new Object[]{}).get(0);
        assert loaded.periodConfig().getId()==9100029 && loaded.periodConfig().getBase().getTitle(GameLanguage.zh_CN).equals(a.getTitle(GameLanguage.zh_CN));
        for(String[] change:new String[][]{{"<count>1</count>","<count>0</count>"},
                {"<user_min_level>1","<user_min_level>3"},{"<match/>","<match><item/></match>"}}){
            ActivityBaseConf bad=base(9100029,ActivityType.SuperCycle);
            String xml=bad.getXml().asXML().replace(change[0],change[1]);
            bad.setXml(DocumentHelper.parseText(xml));
            try {new SuperCycleActivityConf(bad);throw new AssertionError(change[0]);}
            catch(RuntimeException expected){}
        }
        System.out.println("1087 bound original, invalid level/divisor/match rejected, both scores 10/10/10");
    }

    static void failBegin()throws Exception {
        GameStorageManager broken=new GameStorageManager(){
            public void beginTransaction(RequestContext ignored){throw new IllegalStateException("offline");}
            public void rollTransaction(){}
        };
        broken.setMysqlStorageProvider(provider);
        int orders=db.queryForInt("SELECT COUNT(*) FROM payment_order");
        try {
            RequestContext.newInstance().begin();
            PaymentService.instance.createOrder(UID,700);
            throw new AssertionError();
        } catch(IllegalStateException expected){assert expected.getMessage().contains("transaction");}
        finally{field(GameStorageManager.class,"instance").set(null,storage);}
        try{PaymentService.instance.createOrder(UID,700);throw new AssertionError();}
        catch(IllegalStateException expected){}
        assert db.queryForInt("SELECT COUNT(*) FROM payment_order")==orders;
        System.out.println("begin failure, no transaction and no orphan order");
    }

    static void initLine()throws Exception{
        new AcClActivityManager().addActivityConf(base(9100027,ActivityType.ConnectLineForActCollections));
        new AcClActivityService().setStorageManager(storage);
    }
    static int bag(int gid){
        return db.queryForInt("SELECT COALESCE(SUM(count),0) FROM item_info WHERE user_id=70001 AND level=0 AND gid="+gid);
    }
    static void worker(String job,int group)throws Exception{
        initLine();
        HotSaleManager hot=hot();
        realBag=true;
        db.update("INSERT INTO barrier(day_no) VALUES("+group+")");
        while(db.queryForInt("SELECT COUNT(*) FROM barrier WHERE day_no="+group)<2)Thread.sleep(10);
        try{
            tx(()->{
                if(job.equals("day"))take(2);
                else if(job.equals("line"))star();
                else if(job.equals("shop"))hot.buyHotSaleItem(u,9100008,8,15);
                else if(job.equals("expiry"))AcClActivityService.instance.settleExpired(UID);
                else throw new AssertionError();
                try { Thread.sleep(150); }catch(InterruptedException e){throw new AssertionError(e);}
                return true;
            });
        } catch(RPCError e) {
            if(!job.equals("shop") && group!=24)throw e;
            assert e.getCode()==1002;
            System.exit(10);
        }
    }
    static void race(String uuid,String a,String b,int group)throws Exception {
        Process[] procs=new Process[2];
        int i=0;
        for(String job:Arrays.asList(a,b)){
            procs[i++]=new ProcessBuilder("java","-ea","-Daoz.sandbox.pay=true","-cp",
                  System.getProperty("java.class.path"),"OpeningTest",job,uuid,String.valueOf(group)).inheritIO().start();
        }
        for(Process proc:procs)assert proc.waitFor(30,TimeUnit.SECONDS);
        int r=procs[0].exitValue(),s=procs[1].exitValue();
        System.out.println("race "+a+"/"+b+" rc="+r+","+s);
        assert group>=23?(r==0&&s==10||r==10&&s==0):(r==0&&s==0);
    }
    static void inventory(String uuid)throws Exception {
        realBag=true;
        for(int initial:new int[]{10,0}){
            db.update("DELETE FROM item_info");
            if(initial>0)db.update("INSERT INTO item_info(user_id,gid,level,count) VALUES(70001,67240179,0,10)");
            db.update("DELETE FROM opening_event_claim WHERE activity_id=9100027");
            db.update("UPDATE user_accl_line_data SET lvl_rwds='',task_ids='1,1,2,1'");
            db.update("UPDATE user_first_purchase_kaidi SET claimed_mask=1");
            rollback(()->take(2));
            rollback(OpeningTest::star);
            assert bag(67240179)==initial;
            race(uuid,"day","line",initial==10?21:22);
            assert db.queryForInt("SELECT COUNT(*) FROM item_info WHERE user_id=70001 AND gid=67240179 AND level=0")==1;
            System.out.println("item_info previous="+initial+" final="+bag(67240179)+" rows=1");
            assert bag(67240179)==initial+7;
        }
        race(uuid,"shop","shop",23);
        HotSaleManager sale=hot();
        assert sale.getUserHotSaleItemViewList(u).get(7).count==1;
        assert sale.getUserHotSaleItemViewList(u).get(7).maxCount==15;
        assert sale.getUserHotSaleItemViewList(u).get(7).boughtCount==15;
        assert db.queryForInt("SELECT mojo FROM user_info WHERE id=70001")==1000 && bag(67436554)==15;
        deny("1021 repeated",()->{sale.buyHotSaleItem(u,9100008,8,15);return true;});
        ActivityBaseConf active=(ActivityBaseConf)((Map)field(HotSaleManager.class,"activityConfs").get(sale)).get(9100008L);
        field(ActivityBaseConf.class,"endTime").set(active,Time.nowInt());
        deny("1021 expired",()->{sale.buyHotSaleItem(u,9100008,1,20);return true;});
        ((Map)field(HotSaleManager.class,"activityConfs").get(sale)).clear();
        deny("1021 removed",()->{sale.buyHotSaleItem(u,9100008,8,15);return true;});
        System.out.println("1021 SQL readback c=1 mc=15 bc=15 charge=9000 units=15");
    }

    static void deadlines(String uuid)throws Exception {
        AcClActivityService svc=AcClActivityService.instance;
        ActivityBaseConf a=base(9100027,ActivityType.ConnectLineForActCollections);
        int start=Time.nowInt()-600;
        List<Integer> tasks=new ArrayList<>();
        List<Integer> lines=new ArrayList<>();
        for(int i=1;i<=16;i++)tasks.addAll(Arrays.asList(10000+i,i==10||i==16?0:1,0));
        for(int i=1;i<=10;i++)lines.addAll(Arrays.asList(i,0));
        String progress=GameUtility.convertListToString(tasks);
        db.update("DELETE FROM opening_event_claim WHERE activity_id=9100027");
        db.update("UPDATE user_accl_line_data SET task_ids=?,star_num=0,lvl_rwds=''",new Object[]{GameUtility.convertListToString(lines)});
        db.update("UPDATE user_accl_task_act SET start=?,end=?,tasks=?,cur_stage=1,last_stage=1",
                new Object[]{start,Time.nowInt()+600,progress});
        db.update("INSERT INTO opening_link_period VALUES(?,?,?,?)",new Object[]{a.getId(),a.getBeginTime(),a.getEndTime(),a.getXml().asXML()});
        u.setStamina(100);
        try {
            tx(()->{RewardService.getInstance().pay(u,GlobalType.stamina.id(),50);throw new IllegalStateException("after stamina");});
            throw new AssertionError();
        } catch(IllegalStateException e){assert e.getMessage().equals("after stamina");}
        assert db.queryForInt("SELECT stamina FROM user_info")==100;
        assert progress.equals(db.queryForObject("SELECT tasks FROM user_accl_task_act",String.class));
        u.setStamina(100);
        tx(()->{RewardService.getInstance().pay(u,GlobalType.stamina.id(),50);return true;});
        assert db.queryForInt("SELECT stamina FROM user_info")==50;
        assert ((String)db.queryForObject("SELECT tasks FROM user_accl_task_act",String.class)).contains("10010,1,50");
        System.out.println("10010 stamina 50 real debit event and rollback OK");
        for(int delta:new int[]{-1,0,1}){
            db.update("UPDATE user_accl_task_act SET tasks=?",new Object[]{progress});
            db.update("UPDATE user_accl_line_data SET task_ids=?,star_num=0",new Object[]{GameUtility.convertListToString(lines)});
            while(System.currentTimeMillis()%1000>250)Thread.sleep(10);
            db.update("UPDATE user_accl_task_act SET end=?",new Object[]{Time.nowInt()+delta});
            tx(()->{svc.recordTaskProgress(UID,TaskTypeEnum.ACTIVE_GOLDEN_QUEUE.id(),2);return true;});
            boolean changed=!progress.equals(db.queryForObject("SELECT tasks FROM user_accl_task_act",String.class));
            int stars=db.queryForInt("SELECT star_num FROM user_accl_line_data");
            assert changed==(delta>0) && ((stars>0)==changed);
            System.out.println("10016 time-to-deadline="+delta+" changed="+changed+" stars="+stars);
        }
        db.update("UPDATE user_accl_task_act SET end=UNIX_TIMESTAMP()+120");
        db.update("UPDATE user_accl_line_data SET star_num=10,task_ids='1,1,2,1,3,1,4,1,5,1,6,1,7,1,8,1,9,1,10,1'");
        assert !tx(()->ActCollectionService.instance.checkAcClTips(UID,Time.nowInt())).isEmpty();
        db.update("UPDATE user_accl_task_act SET end=UNIX_TIMESTAMP()-1");
        deny("expired panel",()->new AcClLineHandler().queryConnectPanel(ctx,
                new com.camelgames.doomsdayserver.messagepack.messages.rpc.actcollectionfornewuser.RPCAcQueryConnectPanel.Request()));
        db.update("UPDATE user_accl_line_data SET task_ids='1,1,2,1',star_num=2");
        int n=count();
        race(uuid,"line","expiry",24);
        assert count()==n+1 && db.queryForInt("SELECT COUNT(*) FROM opening_event_claim WHERE activity_id=9100027")==1;
        tx(()->{svc.settleExpired(UID);return true;});
        assert count()==n+1;
        // An earlier period is no longer in the active manager. Its frozen two-star entitlement survives.
        db.update("INSERT INTO opening_link_period SELECT 9100011,begin_sec,end_sec,config_xml FROM opening_link_period WHERE activity_id=9100027");
        db.update("INSERT INTO user_accl_task_act(user_id,act_id,start,end,cur_stage) VALUES(70001,9100011,?,UNIX_TIMESTAMP()-10,1)",new Object[]{start});
        db.update("INSERT INTO user_accl_line_data(user_id,act_id,task_ids,star_num) VALUES(70001,9100011,'1,1,2,1',2)");
        tx(()->{svc.settleExpired(UID);return true;});
        tx(()->{svc.settleExpired(UID);return true;});
        assert count()==n+2 && db.queryForInt("SELECT COUNT(*) FROM opening_event_claim WHERE activity_id=9100011")==1;
        System.out.println("3035 manual vs mail, offline period and retry OK");
    }

    public static void main(String[] args) throws Exception {
        try {
            init(args[1]);
            if(args.length==3 && !args[0].equals("child"))worker(args[0],Integer.parseInt(args[2]));
            else if(args.length==3) child(Integer.parseInt(args[2]));
            else {
                db.execute("CREATE TABLE receipts(id INT PRIMARY KEY AUTO_INCREMENT,gid INT,qty INT) ENGINE=InnoDB");
                db.execute("CREATE TABLE barrier(day_no INT)");
                kaidi(args[1]);
                fund();
                line();
                configs(args[0]);
                cycle();
                inventory(args[1]);
                deadlines(args[1]);
            }
            System.exit(0);
        } catch(Throwable e) {
            for(Throwable t=e;t!=null;t=t.getCause()){
                System.err.println(t.getClass().getName());
                for(int i=0;i<Math.min(6,t.getStackTrace().length);i++) System.err.println(t.getStackTrace()[i]);
            }
            System.exit(1);
        }
    }
}
