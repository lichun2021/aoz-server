import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import java.util.*;
import java.io.*;
import java.lang.reflect.*;
import java.sql.Connection;
import java.sql.SQLException;
import javax.servlet.http.*;
import javax.sql.DataSource;
import org.springframework.jdbc.datasource.DelegatingDataSource;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import com.camelgames.doomsdayserver.*;
import com.camelgames.doomsdayserver.bean.*;
import com.camelgames.doomsdayserver.configs.*;
import com.camelgames.doomsdayserver.gameplay13885.*;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.*;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.impl.*;
import com.camelgames.doomsdayserver.service.*;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcClActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCycleActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.send.LoadActivityEvent;
import com.camelgames.doomsdayserver.supercycle.*;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.*;
import com.camelgames.doomsdayserver.supercycle.schedules.SuperCycleBatchOperationEvent;
import com.camelgames.doomsdayserver.servlet.*;
import com.camelgames.doomsdayserver.payment.servlet.*;
import com.camelgames.messages.internalrpc.*;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.rpc.RPCError;
import com.camelgames.tools.Time;
import com.camelgames.storage.mysql.JdbcDBTool;

public class StandaloneTest extends OpeningTest {
    static int n(String sql){return db.queryForInt(sql);}
    static int count(String table){return n("SELECT COUNT(*) FROM "+table);}
    static void fresh(long id){use(id);fixture();}
    static void run()throws Exception{
        System.setProperty("aoz.sandbox.pay","true");
        blocks();connections();links();funds();wars();
        System.clearProperty("aoz.sandbox.pay");
    }
    interface Action {void run()throws Exception;}
    static void reject(String label,Action action)throws Exception{
        try{action.run();throw new AssertionError(label);}
        catch(RPCError expected){assert expected.getCode()!=0;}
    }
    static void blocks()throws Exception{
        assert !com.camelgames.PaymentDelivery.external() && com.camelgames.PaymentDelivery.local();
        for(HttpServlet endpoint:new HttpServlet[]{new VNPaymentServlet(),new VNUPayShowServlet(),
                new VNUPayCallbackServlet(),new AppstoreSubReceiptCallBack(),new CamelPayServlet(),new DouyinPayServlet(),
                new AliPayCallback(),new WechatPayCallback(),new TaiqiPayCallback(),
                new com.camelgames.doomsdayserver.payment.rpc.HttpRPCHandler()}){
            for(String method:new String[]{"GET","POST","POST"}){
                StringWriter output=new StringWriter();int[] code={0};
                HttpServletRequest request=(HttpServletRequest)Proxy.newProxyInstance(StandaloneTest.class.getClassLoader(),
                    new Class[]{HttpServletRequest.class},(self,m,args)->{
                        if(m.getName().equals("getMethod"))return method;
                        if(m.getName().equals("getProtocol"))return "HTTP/1.1";
                        throw new AssertionError("unexpected request access "+m.getName());
                    });
                HttpServletResponse response=(HttpServletResponse)Proxy.newProxyInstance(StandaloneTest.class.getClassLoader(),
                    new Class[]{HttpServletResponse.class},(self,m,args)->{
                        if(m.getName().equals("setStatus"))code[0]=(Integer)args[0];
                        if(m.getName().equals("getWriter"))return new PrintWriter(output);
                        return null;
                    });
                endpoint.service(request,response);
                assert code[0]==503 && Arrays.asList("FAIL","failure","error","NOTIFICATION_SERVER_ERROR").contains(output.toString());
            }
            System.out.println("OK 503 before body GET/POST/replay "+endpoint.getClass().getSimpleName());
        }
        for(String source:new String[]{null,"","app_store","appgallery","amazon","onestore","google","cnalipay","wechatpay",
                    "wxpay","douyin_pay","taiqi","vnp","vn_upay","camel_pay","giftcard","payflame","unknown"}){
            for(String input:new String[]{null,"{}","{}"}){
                RPCPay3PartyReceipt.Request r=new RPCPay3PartyReceipt.Request();
                r.source=source;r.receipt=input;r.gameOrderId="wrong";
                reject("client",()->new PaymentHandler().pay3PartyReceipt(null,r));
                reject("service",()->pay.pay3PartyReceipt(null,source,input,null,null));
                reject("result",()->pay.processReceiptResult(null,source,null,null,null,null,null));
            }
            System.out.println("OK reject source "+source+" before lookup or validation");
        }
        int methods=0;
        for(Object target:new Object[]{new VNHandler(),new PaymentHandler(),handler}){
            for(Method method:target.getClass().getDeclaredMethods()){
                String name=method.getName();
                if(!Arrays.asList("getVNUserIPaymentItems","getVNUserUPaymentItems","vnpayment","vnUpayPayment",
                  "createVnUpayPaymentOrder","douyinPayReceipt","camelPayReceipt","payFrom3PartyReceipt",
                  "checkSubscriponInternal","iosLookupOrderInfo","addSuccessRecordInternal","RPCPaymentRefundFlameLog","paymentUserFlameLog").contains(name))continue;
                for(int k=0;k<=2;k++){
                    Object r=k==0?null:method.getParameterTypes()[1].newInstance();
                    if(r instanceof RPCPaymentReceipt.Request)((RPCPaymentReceipt.Request)r).paymentVersion=RPCPaymentReceipt.VERSION;
                    if(r instanceof RPCPaymentAddPaymentResult.Request)((RPCPaymentAddPaymentResult.Request)r).paymentVersion=RPCPaymentAddPaymentResult.VERSION;
                    try{method.invoke(target,null,r);throw new AssertionError("not blocked "+name);}
                    catch(InvocationTargetException e){if(!(e.getCause() instanceof RPCError))throw e;}
                }
                methods++;
                System.out.println("OK reject internal null/empty/repeat "+name);
            }
        }
        assert methods==13 : methods;
        RPCCreatePaymentOrder.Request r=new RPCCreatePaymentOrder.Request();r.gid=701;r.payType=1;
        reject("external order",()->new PaymentHandler().createPaymentOrder(null,r));
        reject("empty receipt RPC",()->new PaymentHandler().pay3PartyReceipt(null,null));
        assert !WeChatPayService.instance.isOpenWechatPay();
        reject("card",()->UserBindGiftcardService.instance.debit(null,null));
        reject("subscription",()->com.camelgames.doomsdayserver.payment.service.AppstoreNotificationService.notifyOrderRefundV1(null,null));
        reject("notification",()->com.camelgames.doomsdayserver.payment.service.AppstoreNotificationService.receiveNotificationV2(null));
        com.camelgames.doomsdayserver.payment.service.PaymentService p=com.camelgames.doomsdayserver.payment.service.PaymentService.instance;
        reject("google",()->p.paymentCheckoutV2(null,UID,null));
        reject("consume",()->p.consumePurchase(null));
        reject("merchant",()->p.camelpayToGameServer(null));
        reject("apple",()->p.paymentAppStore(null,UID,null,null));
        reject("onestore",()->p.manager3PartyReceipt("onestore",null,UID,false,0,null,null,null));
        assert count("payment_order")==0 && count("payment_record")==0 && count("doomsday_payment.success_record")==0;
        assert count("doomsday_activity.opening_gift_debit")==0 && count("opening_channel_receipt")==0;
        assert n("SELECT balance FROM doomsday_activity.user_bind_giftcard")==20 && balance()==10000;
        System.out.println("OK isolated before order/payment/debit/consume");
    }
    static class FailureSource extends DelegatingDataSource {
        String fault;
        int live;
        FailureSource(DataSource d){super(d);}
        @Override public Connection getConnection()throws SQLException{
            if("get".equals(fault))throw new SQLException("injected get");
            Connection c=super.getConnection();live++;
            return (Connection)Proxy.newProxyInstance(getClass().getClassLoader(),new Class[]{Connection.class},(obj,m,args)->{
                if("isolation".equals(fault)){
                    if(m.getName().equals("getTransactionIsolation"))return Connection.TRANSACTION_REPEATABLE_READ;
                    if(m.getName().equals("setTransactionIsolation"))throw new SQLException("injected isolation");
                }
                if(m.getName().equals("close"))live--;
                try{return m.invoke(c,args);}catch(InvocationTargetException e){throw e.getCause();}
            });
        }
        void check(Class<?> type)throws Exception{
            assert live==0 && !TransactionSynchronizationManager.hasResource(this);
            assert ((ThreadLocal)field(type,"localContext").get(null)).get()==null;
        }
    }
    static void connections()throws Exception{
        FailureSource game=new FailureSource(db.getDataSource());
        db.setDataSource(game);
        FailureSource payment=new FailureSource(remote.getJdbcTemplate().getDataSource());
        remote.getJdbcTemplate().setDataSource(payment);
        org.springframework.context.support.StaticApplicationContext app=new org.springframework.context.support.StaticApplicationContext();
        app.getBeanFactory().registerSingleton("dbTool",remote);
        new com.camelgames.tools.ApplicationBeanFactory().setApplicationContext(app);
        com.camelgames.doomsdayserver.payment.Bootstrap.started=true;
        com.camelgames.doomsdayserver.payment.rpc.RequestProcessor processor=new com.camelgames.doomsdayserver.payment.rpc.RequestProcessor();
        processor.init();
        Method register=processor.getClass().getDeclaredMethod("addRPCMethodFromHandler",Object.class);register.setAccessible(true);
        register.invoke(processor,handler);
        for(String kind:new String[]{"get","isolation"}){
            game.fault=kind;
            RequestContext broken=RequestContext.newInstance();
            try{broken.begin();pay.createOrder(UID,134219108);throw new AssertionError();}
            catch(RPCError expected){assert expected.getCode()!=0;}
            finally{broken.fail();broken.clear();}
            game.fault=null;game.check(RequestContext.class);
            assert tx(()->u.getId())==UID;game.check(RequestContext.class);
            for(boolean fail:new boolean[]{true,false}){
                payment.fault=fail?kind:null;
                com.camelgames.doomsdayserver.payment.rpc.RequestContext q=processor.generateRequest(new com.camelgames.messages.internalrpc.RPCCheckServerStatus.Request());
                BaseResponseMessage result=processor.processRequest(q);
                assert result.success!=fail;
                payment.check(q.getClass());
            }
            assert count("payment_order")==0 && count("doomsday_payment.success_record")==0;
            System.out.println("OK connections "+kind+" both servers open=0 bound=0 orders=0 same thread recovered");
        }
    }
    static void links()throws Exception{
        AcClActivityService svc=AcClActivityService.instance;
        for(int kind=0;kind<3;kind++){
            fresh(75000+kind);
            if(kind!=1)db.update("INSERT INTO user_accl_line_data(user_id,act_id,task_ids) VALUES("+UID+",9100027,'1,1,2,1')");
            if(kind!=0)db.update("INSERT INTO user_accl_task_act(user_id,act_id,start,end) VALUES("+UID+",9100027,UNIX_TIMESTAMP(),UNIX_TIMESTAMP()+600)");
            if(kind==2)db.update("INSERT INTO opening_link_binding SELECT id,user_id,act_id,start-1,start,end,'<bad/>' FROM user_accl_task_act WHERE user_id="+UID);
            int original=count("opening_link_binding WHERE user_id="+UID);
            assert tx(()->svc.getOrCreateUserConnectLineAct(UID,AcClActivityManager.instance.getCurrentConf()))==null;
            assert tx(()->svc.periodFor(UID))==null;
            deny("orphan "+kind,OpeningTest::star);
            tx(()->{svc.settleExpired(UID);return true;});
            assert count("opening_event_claim WHERE user_id="+UID)==0 && count("opening_link_binding WHERE user_id="+UID)==original;
            assert count("user_accl_line_data WHERE user_id="+UID)==(kind==1?0:1);
            assert count("user_accl_task_act WHERE user_id="+UID)==(kind==0?0:1);
        }
        fresh(75004);
        AcClActivityService reloadService=new AcClActivityService(){
            public com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClTaskAct
                    getOrCreateUserConnectLineAct(long uid,AcClActivityConf before){
                new LoadActivityEvent().exec();
                assert before!=AcClActivityManager.instance.getCurrentConf();
                return super.getOrCreateUserConnectLineAct(uid,before);
            }
        };
        reloadService.setStorageManager(storage);
        try{
            tx(()->{RewardService.getInstance().pay(u,GlobalType.stamina.id(),50);throw new IllegalStateException("abort");});
        }catch(IllegalStateException injected){assert "abort".equals(injected.getMessage());}
        assert n("SELECT stamina FROM user_info WHERE id="+UID)==100 && count("opening_link_binding WHERE user_id="+UID)==0;
        tx(()->{RewardService.getInstance().pay(u,GlobalType.stamina.id(),50);return true;});
        assert n("SELECT stamina FROM user_info WHERE id="+UID)==50;
        assert count("user_accl_task_act WHERE user_id="+UID+" AND tasks LIKE '%10010,1,50,%'")==1;
        assert count("opening_link_binding WHERE user_id="+UID)==1;
        AcClActivityConf before=tx(()->reloadService.periodFor(UID));
        db.update("UPDATE doomsday_activity.activity_server SET enable=0 WHERE activity_id=9100027");
        new LoadActivityEvent().exec();
        assert tx(()->reloadService.periodFor(UID))==null;
        db.update("UPDATE doomsday_activity.activity_server SET enable=1 WHERE activity_id=9100027");
        new LoadActivityEvent().exec();
        AcClActivityService normal=new AcClActivityService();
        normal.setStorageManager(storage);
        db.update("UPDATE doomsday_activity.activity SET begin_time=begin_time+1000 WHERE id=9100027");
        new LoadActivityEvent().exec();
        assert tx(()->normal.periodFor(UID))==null;
        assert tx(()->normal.getOrCreateUserConnectLineAct(UID,before))==null;
        assert count("opening_link_binding WHERE user_id="+UID)==1;
        System.out.println("OK changed 3035 period cannot inherit a stale task");
        db.update("UPDATE doomsday_activity.activity SET begin_time=begin_time-1000 WHERE id=9100027");
        new LoadActivityEvent().exec();
        use(70001);
        System.out.println("OK 3035 line-only/task-only/mismatch denied, new user 10010 reload cost=50 progress=50 once, rollback + withdrawal");
    }
    static void funds()throws Exception{
        fresh(75011);
        RPCCreatePaymentOrder.Request order=new RPCCreatePaymentOrder.Request();order.gid=134219108;
        String id=tx(()->new PaymentHandler().createPaymentOrder(ctx,order)).gameOrderId;
        RPCPay3PartyReceipt.Request purchase=new RPCPay3PartyReceipt.Request();
        purchase.gameOrderId=id;purchase.receipt=id;purchase.source="sandbox_test";
        deny("gift fund",()->pay.pay3PartyReceipt(u,"giftcard",id,id,null));
        assert count("doomsday_activity.opening_gift_debit")==0;
        assert tx(()->new PaymentHandler().pay3PartyReceipt(ctx,purchase)).status==1;
        assert count("doomsday_payment.success_record")==0;
        String where=" WHERE user_id="+UID;
        for(String change:new String[]{"package_activity=0","package_activity=NULL","type=0","source='wrong'","source_order_id='wrong'"}){
            db.update("UPDATE payment_record SET "+change+where);
            deny("1032 "+change,()->claimFund(4));
            db.update("UPDATE payment_record SET package_activity=9100028,type=3,source='sandbox_test',source_order_id=?"+where,
                       new Object[]{"sandbox_test_"+id});
        }
        db.update("INSERT INTO payment_record(user_id,gid,game_order_id,package_activity,type,source) VALUES(?,134219108,?,9100028,3,'wrong')",new Object[]{UID,id});
        deny("1032 conflicting receipt",()->claimFund(4));
        db.update("DELETE FROM payment_record WHERE source='wrong' AND user_id="+UID);
        assert count("opening_event_claim"+where)==0;
        db.update("UPDATE opening_fund_terms SET purchase_kind='store'"+where);
        deny("source/kind conflict",()->claimFund(4));
        db.update("UPDATE opening_fund_terms SET purchase_kind='local'"+where);
        tx(()->claimFund(4));
        db.update("UPDATE payment_order SET status=-3"+where);
        deny("legacy -3 held",()->claimFund(6));
        assert count("opening_event_claim"+where)==1 && count("user_open_fund_activity"+where+" AND levels='4'")==1;
        System.out.println("OK Scheme A no external, 1032 positive evidence, -3 prior tier retained");
        use(70001);
    }
    static void wars()throws Exception{
        new AllianceService(){public AllianceInfo getAllianceInfo(long id){return null;}};
        String cross="doomsday_cross_kingdom_war.";
        String live=new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("9100029.xml")),"UTF-8");
        String legacy=live.replace("<user_max_level>41","<user_max_level>40");
        String broken=live.replace("<rule_order>","<invalid>").replace("</rule_order>","</invalid>");
        long monday=Time.mondayOfCurrentWeek(Time.nowLong()), next=monday+Time.Week, previous=monday-Time.Week;
        db.update("INSERT INTO "+cross+"super_cycle_time VALUES(1,?,0)",new Object[]{next});
        for(int i=0;i<5;i++){
            long week=i==0?previous:monday-(i+1)*Time.Week;
            String xml=new String[]{legacy,live,broken,"<bad>",live}[i];
            db.update("INSERT INTO "+cross+"super_cycle_war(id,week_start_time,power_st,power_et,opening_activity_id,opening_config) VALUES(?,?,?,?,9100029,?)",
                    new Object[]{101+i,week,week,week+Time.Day,xml});
            if(i<4)db.update("INSERT INTO "+cross+"super_cycle_war_realm(war_id,server_id,total_reward) VALUES(?,1,1)",new Object[]{101+i});
        }
        Map<Long,SuperCycleWar> loaded=SuperCycleDbToolManager.instance.loadSpecifyWars(Arrays.asList(101L,102L,103L,104L,105L));
        assert loaded.get(101L).periodConfig()!=null && loaded.get(102L).periodConfig()!=null;
        assert loaded.get(103L).periodConfig()==null && loaded.get(104L).periodConfig()==null;
        SuperCycleService service=SuperCycleService.instance;
        service.loadInitData();
        tx(()->{new SuperCycleBatchOperationEvent().syncRankRewardMail();return true;});
        assert count(cross+"super_cycle_war_realm WHERE power_reward=1 AND war_id IN (101,102)")==2;
        assert count(cross+"super_cycle_war_realm WHERE power_reward=0 AND war_id IN (103,104)")==2;
        assert count(cross+"super_cycle_war_realm WHERE war_id=105")==0;
        SuperCycleActivityManager manager=SuperCycleActivityManager.instance;
        assert service.getPreWeekWar()==null && manager.getActivityExhibitionItems(UID).isEmpty();
        deny("860039 ordinary previous only",()->new SuperCycleHandler().querySuperCycleInfo(ctx,new RPCQuerySuperCycleInfo.Request()));
        System.out.println("OK historical 40 and 41 settled power stages, broken/missing/orphan quarantined, normal previous hidden");
        String act="doomsday_activity.";
        db.update("UPDATE "+act+"activity SET begin_time=?,end_time=? WHERE id=9100029",new Object[]{monday,next});
        db.update("UPDATE "+act+"activity_data SET xml_data=? WHERE activity_id=9100029",new Object[]{legacy});
        new LoadActivityEvent().exec();
        assert manager.getCurAct()==null;
        db.update("UPDATE "+act+"activity_data SET xml_data=? WHERE activity_id=9100029",new Object[]{live});
        String target=live.replace("最强指挥官","NEXT").replace("Strongest Commander","NEXT");
        db.update("INSERT INTO "+act+"activity(id,type,name,begin_time,end_time,status) VALUES(9199,1087,'future',?,?,1)",new Object[]{next,next+Time.Week});
        db.update("INSERT INTO "+act+"activity_data VALUES(9199,?,1,1)",new Object[]{target});
        db.update("INSERT INTO "+act+"activity_server VALUES(9199,9199,1,1)");
        db.update("INSERT INTO "+cross+"super_cycle_war(id,week_start_time,opening_activity_id,opening_config) VALUES(106,?,9199,?)",new Object[]{next,target});
        db.update("INSERT INTO "+cross+"super_cycle_war_realm(war_id,server_id) VALUES(106,1)");
        new LoadActivityEvent().exec();service.loadInitData();
        assert service.getCurrentWar()==null && service.getNextWar().getId()==106;
        List<ActivityExhibitionItem> hall=manager.getActivityExhibitionItems(UID);
        assert hall.size()==1 && hall.get(0).id==9199 && hall.get(0).startTime==next/1000 : "hall";
        RPCQuerySuperCycleInfo.Response detail=tx(()->new SuperCycleHandler().querySuperCycleInfo(ctx,new RPCQuerySuperCycleInfo.Request()));
        assert hall.get(0).title.equals(detail.title) && detail.title.contains("NEXT");
        db.update("UPDATE "+act+"activity_server SET enable=0 WHERE activity_id=9199");
        new LoadActivityEvent().exec();
        assert manager.getActivityExhibitionItems(UID).isEmpty();
        deny("860039 no fallback to A",()->new SuperCycleHandler().querySuperCycleInfo(ctx,new RPCQuerySuperCycleInfo.Request()));
        System.out.println("OK 1087 live A ending this week and preview B: 9199 NEXT in hall and details, withdrawn B rejected");
    }
    static class ProtocolTransport extends LocalPayment{
        boolean wrongResponse;
        int sends;
        @Override public <T extends BaseResponseMessage>T callPaymentServer(BaseRequestMessage body,Class<T> type){
            try{
                if(!(body instanceof RPCPaymentAddPaymentResult.Request))throw new AssertionError("external receipt");
                RPCPaymentAddPaymentResult.Request q=transport(body,RPCPaymentAddPaymentResult.Request.class);
                sends++;
                if(wrongResponse && !Boolean.TRUE.equals(q.probe)){
                    RPCPaymentAddPaymentResult.Response r=new RPCPaymentAddPaymentResult.Response();
                    r.success=true;r.paymentVersion=RPCPaymentAddPaymentResult.VERSION;r.status=RPCPaymentAddPaymentResult.READY;
                    return type.cast(r);
                }
                remote.beginTransaction();
                try{
                    RPCPaymentAddPaymentResult.Response r=handler.addSuccessRecordInternal(null,q);
                    remote.commitTransaction();
                    r.success=true;
                    return transport(r,type);
                }catch(Throwable t){remote.rollbackTransaction();throw t;}
            }catch(IOException e){throw new AssertionError(e);}
        }
    }
    static void protocol()throws Exception{
        assert com.camelgames.PaymentDelivery.external() && !com.camelgames.PaymentDelivery.local();
        ProtocolTransport transport=new ProtocolTransport();
        transport.setStorageManager(storage);
        RPCPaymentAddPaymentResult.Request q=new RPCPaymentAddPaymentResult.Request();
        q.paymentVersion=RPCPaymentAddPaymentResult.VERSION;
        assert handler.addSuccessRecordInternal(null,q).status==0;
        q.probe=true;assert handler.addSuccessRecordInternal(null,q).status==RPCPaymentAddPaymentResult.READY;
        q.paymentResult=new ViewPaymentResult();
        assert handler.addSuccessRecordInternal(null,q).status==0;
        q.probe=false;q.paymentResult=null;
        assert handler.addSuccessRecordInternal(null,q).status==0;
        String wrong=q.toString().replace("}",",\"pay_typo\":{}}");
        assert handler.addSuccessRecordInternal(null,new org.msgpack.util.json.JSONUnpacker(
            new ByteArrayInputStream(wrong.getBytes("UTF-8"))).read(RPCPaymentAddPaymentResult.Request.class)).status==0;
        RPCPaymentReceipt.Request verify=new RPCPaymentReceipt.Request();
        verify.source="google";verify.receipt="not-a-receipt";verify.uid=70004L;verify.probe=false;
        reject("missing version",()->handler.payFrom3PartyReceipt(null,verify));
        verify.paymentVersion=RPCPaymentReceipt.VERSION-1;
        reject("early version",()->handler.payFrom3PartyReceipt(null,verify));
        verify.paymentVersion=RPCPaymentReceipt.VERSION;verify.probe=true;
        reject("body on probe",()->handler.payFrom3PartyReceipt(null,verify));
        verify.source=null;verify.receipt=null;verify.uid=null;
        RPCPaymentReceipt.Response ready=handler.payFrom3PartyReceipt(null,verify);
        assert ready.probeStatus==RPCPaymentReceipt.READY && ready.result==null;
        // Use the committed Scheme A record as an internal protocol fixture. No channel callback is synthesized.
        PaymentOrder order=pay.findPaymentOrder((String)db.queryForObject("SELECT order_id FROM payment_order WHERE user_id=70004 AND status=3",String.class));
        assert order.getSource().equals("sandbox_test") && pay.confirmedLocally(order);
        ViewPaymentResult body=new ViewPaymentResult();
        body.userId=order.getUserId();body.gid=order.getGid();body.paymentChannel=order.getPaymentChannel();
        body.gameOrderId=order.getOrderId();body.sourceOrderId=order.getSourceOrderId();
        body.source=order.getSource();body.serverId=ConstantConfig.server_id;body.freeMojo=-1;
        body.purchaseKind="local";body.verifyFundOnly=true;
        String ledger="doomsday_payment.success_record";
        assert count(ledger)==0;
        reject("absent replay",()->transport.paymentServerLog(body));
        transport.wrongResponse=true;
        reject("probe response as business",()->transport.paymentServerLog(body));
        transport.wrongResponse=false;
        assert count(ledger)==0;
        body.verifyFundOnly=false;
        assert transport.paymentServerLog(body)==1 && count(ledger)==1;
        body.verifyFundOnly=true;
        assert transport.paymentServerLog(body)==1 && count(ledger)==1;
        assert com.camelgames.doomsdayserver.payment.service.PaymentService.instance.updateOrderRefundStatus(order.getOrderId())==1;
        reject("refund replay",()->transport.paymentServerLog(body));
        assert count(ledger)==1 && count(ledger+" WHERE refund=1")==1;
        System.out.println("OK isolated protocol: absent/wrong pay_rs denied, explicit probe=100, 202 before provider; 201 missing/verified/refunded rows=0/1/1");
    }
}
