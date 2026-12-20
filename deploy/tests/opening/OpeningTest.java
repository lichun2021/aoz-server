import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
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

/** Synthetic users. Real game transactions; no payment network, mail or inventory. */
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
    static boolean fail;
    static int price, units;
    static Field field(Class<?> c,String name) throws Exception {
        Field f=c.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }
    static <T> T tx(Supplier<T> action) {
        provider.beginTransaction(ctx);
        try {
            T value=action.get();
            provider.commitTransaction();
            return value;
        } catch (Throwable ex) {
            provider.rollTransaction();
            if (ex instanceof RuntimeException) throw (RuntimeException)ex;
            throw new AssertionError(ex);
        }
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
        ds.setUrl("jdbc:mysql://127.0.0.1:33917/doomsday_game1?useSSL=false&useUnicode=true&characterEncoding=UTF-8");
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
        ctx=RequestContext.newInstance();
        ctx.setCurrentUser(u);
        ((ThreadLocal<RequestContext>)field(RequestContext.class,"localContext").get(null)).set(ctx);
        new PaymentService(){@Override public void init() {}};
        new AccountService(){@Override public UserInfo getUserInfo(long id){return u;}};
        new CityService(){@Override public int getCityLevel(long id){return 10;}};
        new RewardService(){
            @Override public void giveReward(UserInfo user,Reward r) {
                db.update("INSERT INTO receipts(gid,qty) VALUES(?,?)",new Object[]{r.getId(),r.getCount()});
                if (fail) throw new IllegalStateException("injected");
            }
            @Override public void pay(UserInfo user,int gid,int qty){price=qty;}
            @Override public void giveReward(UserInfo user,int gid,int qty,int lvl){units=qty;}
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
        deny("80029 unpaid",()->claimFund(4));
        assert !new ActivityHandler().queryFund(ctx,new RPCQueryFund.Request()).funds.stream().anyMatch(f->f.take!=0);
        assert db.queryForInt("SELECT COUNT(*) FROM user_open_fund_activity")==0;
        db.update("INSERT INTO user_open_fund_activity(user_id,activity_id,enter_time,gid,levels) VALUES(70001,9100028,?,0,'')",
                new Object[]{Time.nowLong()-721L*Time.Hour});
        assert manager.getCurrentActItem(u)==null && !service.canBuy(u,700);
        db.update("DELETE FROM user_open_fund_activity WHERE user_id=70001");
        System.out.println("1032 no implicit creation, stale 720h window closed");
        PaymentOrder older=tx(()->PaymentService.instance.createOrder(UID,700));
        PaymentOrder newer=tx(()->PaymentService.instance.createOrder(UID,700));
        newer.setStatus(1);
        older.setStatus(1);
        PaymentService.instance.updatePaymentOrder(older);
        db.update("UPDATE opening_event_order SET activity_id=99 WHERE order_pk=?",new Object[]{older.getId()});
        deny("wrong period",()->service.settle(u,older));
        db.update("UPDATE opening_event_order SET activity_id=9100028 WHERE order_pk=?",new Object[]{older.getId()});
        tx(()->{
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
        HotSaleManager hot=new HotSaleManager(){
            public int getHotSaleBoughtCount(UserInfo u,long a,int i){return 0;}
            public void setHotSaleBoughtCount(UserInfo u,long a,int i,int n){}
        };
        ActivityBaseConf sale=base(9100008,ActivityType.HotSale);
        List items=(List)field(HotSaleManager.class,"itemList").get(hot);
        for(Object el:sale.getXml().getRootElement().element("shop").elements())
            items.add(new HotSaleManager.HotSaleConf(9100008,Integer.MAX_VALUE,new Row((org.dom4j.Element)el)));
        hot.buyHotSaleItem(u,9100008,8,15);
        assert hot.getUserHotSaleItemViewList(u).get(7).count==1 && price==9000 && units==15;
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
    public static void main(String[] args) throws Exception {
        try {
            init(args[1]);
            if(args.length==3) child(Integer.parseInt(args[2]));
            else {
                db.execute("CREATE TABLE receipts(id INT PRIMARY KEY AUTO_INCREMENT,gid INT,qty INT) ENGINE=InnoDB");
                db.execute("CREATE TABLE barrier(day_no INT)");
                kaidi(args[1]);
                fund();
                line();
                configs(args[0]);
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
