package com.camelgames.doomsdayserver.service;

import com.camelgames.ChannelUtil;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.*;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginPaymentConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitPaymentConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginPaymentConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreatePaymentOrder;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenCustomActivityManager;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.github.wxpay.sdk.WXPay;
import com.github.wxpay.sdk.WXPayConfig;
import com.github.wxpay.sdk.WXPayConstants.SignType;
import com.github.wxpay.sdk.WXPayUtil;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;

import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

public class WeChatPayService {

    public static WeChatPayService instance = new WeChatPayService();

    private WechatPayConf wxConf = null;
    private WXPay wxpay = null;

    private WechatNewPayConf newWxConf = null;
    private WXPay newWxPay = null;

    private WechatYuyiPayConf yuyiWxConf = null;
    private WXPay yuyiWxPay = null;


    private WechatDYPayConf dyWxConf = null;
    private WXPay dyWxPay = null;

    private static final String newWxPayVersion = "1.2.143";

    private boolean openWechatPay = false;

    private WeChatPayService() {
        if (!com.camelgames.PaymentDelivery.external()) return;
        wxConf = new WechatPayConf();
        wxpay = new WXPay(wxConf, SignType.MD5);

        newWxConf = new WechatNewPayConf();
        newWxPay = new WXPay(newWxConf, SignType.MD5);

        yuyiWxConf = new WechatYuyiPayConf();
        yuyiWxPay = new WXPay(yuyiWxConf, SignType.MD5);


        dyWxConf = new WechatDYPayConf();
        dyWxPay = new WXPay(dyWxConf, SignType.MD5);

    }

    public void onBootstrap() {
        if (!com.camelgames.PaymentDelivery.external()) return;
        checkWechatPay();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                checkWechatPay();
            }

            @Override
            public String getId() {
                return WeChatPayService.class.getSimpleName();
            }
        }, Time.Minute, Time.Second * 5);
    }

    private void checkWechatPay() {
        int count = GameStorageManager.getInstance().getActivityDBTool().getJdbcTemplate().queryForInt("select count(1) from server_wechat_pay where server_id=" + ConstantConfig.server_id);
        this.openWechatPay = count == 1;
    }

    public boolean isOpenWechatPay() {
        return com.camelgames.PaymentDelivery.external() && openWechatPay;
    }

    public WechatPayConf getOldWxConf() {
        return wxConf;
    }

    public WechatNewPayConf getNewWxConf() {
        return newWxConf;
    }

    public WechatYuyiPayConf getYuyiWxConf() {
        return yuyiWxConf;
    }

    public WechatDYPayConf getDyWxConf() {
        return dyWxConf;
    }



    public WXPayConfig getWxConf(String clientVersion, String channel) {
        if (!Strings.isNullOrEmpty(channel) && channel.equalsIgnoreCase(ChannelUtil.camel_google_yuyitt)) {
            return yuyiWxConf;
        }
        if (!Strings.isNullOrEmpty(channel) && channel.equalsIgnoreCase(ChannelUtil.camel_google_cn_tiktok)) {
            return dyWxConf;
        }
        return ServerUtility.compare(clientVersion, newWxPayVersion) >= 0 ? newWxConf : wxConf;
    }

    public WXPay getWxpay(String clientVersion, String channel) {
        if (!Strings.isNullOrEmpty(channel) && channel.equalsIgnoreCase(ChannelUtil.camel_google_yuyitt)) {
            return yuyiWxPay;
        }
        if (!Strings.isNullOrEmpty(channel) && channel.equalsIgnoreCase(ChannelUtil.camel_google_cn_tiktok)) {
            return dyWxPay;
        }
        return ServerUtility.compare(clientVersion, newWxPayVersion) >= 0 ? newWxPay : wxpay;
    }


    /**
     * 生成预支付订单，获取prepayId
     */
    public void getWechatPaySignData(PaymentOrder order, RPCCreatePaymentOrder.Response resp) {
        com.camelgames.PaymentDelivery.requireExternal();
        try {
            LoggerService.debug("wechat , enter 1");
            UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

            String body = getBody(order);
            String notifyUrl = "http://" + GSService.instance.getServerInfo(ConstantConfig.server_id).getHttpUrl() + "/wechatpay_notify";
            String outTradeNo = order.getOrderId();
            String ip = AccountExtService.instance.getUserIp(user.getId());
            String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

            LoggerService.debug("wechat , enter 2; params, body={}, notifyUrl={},outTradeNo={}, userIp ={}, timestamp={} ", body, notifyUrl, outTradeNo, ip, timestamp);

            PaymentService.instance.updatePaymentOrder(order);

            WXPay choosedWxPay = getWxpay(user.getClientVersion(), user.getLoginChannel());
            WXPayConfig choosedWxPayConfig = getWxConf(user.getClientVersion(), user.getLoginChannel());

            Map<String, String> reqMap = Maps.newTreeMap();
            reqMap.put("appid", choosedWxPayConfig.getAppID());
            reqMap.put("mch_id", choosedWxPayConfig.getMchID());
            reqMap.put("body", body);
            reqMap.put("notify_url", notifyUrl);
            reqMap.put("out_trade_no", outTradeNo);
            reqMap.put("spbill_create_ip", ip);
            reqMap.put("time_start", timestamp);

            reqMap.put("total_fee", String.valueOf(getWeChatPayPrice(order)));
            reqMap.put("trade_type", "APP");
            reqMap.put("sign_type", "MD5");

            LoggerService.debug("wechat_pay_order trade:  {}", JsonUtils.toString(reqMap));

            Map<String, String> respMap = choosedWxPay.unifiedOrder(reqMap);

            LoggerService.debug("wechat_pay_order backData: {}", JsonUtils.toString(respMap));

            String nonceStr = reqMap.get("nonce_str");
            String prepayid = respMap!=null ? respMap.containsKey("prepay_id") ? respMap.get("prepay_id") : "" : "";
            boolean succ = !Strings.isNullOrEmpty(prepayid);
            if (respMap != null && respMap.size() > 0) {
                LoggerService.debug("wechat , enter 3; params, nonceStr={}, ,prepayid={}, succ ={}", nonceStr, prepayid, succ);
            } else {
                LoggerService.debug("wechat , enter 3; return error");
            }

            if (succ) {
                LoggerService.debug("wechat_pay_order user {} succ PaymentOrder {} orderId {} getPrepayId req:{} response : {}", order.getUserId(), order.getId(), order.getOrderId(), JsonUtils
                        .toString(reqMap), JsonUtils.toString(respMap));
            } else {
                LoggerService.error("wechat_pay_order user {} fail PaymentOrder {} orderId {} getPrepayId req:{} response : {}", order.getUserId(), order.getId(), order.getOrderId(), JsonUtils
                        .toString(reqMap), JsonUtils.toString(respMap));
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }

            Map<String, String> clientMap = Maps.newTreeMap();
            clientMap.put("appid", choosedWxPayConfig.getAppID());
            clientMap.put("partnerid", choosedWxPayConfig.getMchID());
            clientMap.put("prepayid", prepayid);
            clientMap.put("package", "Sign=WXPay");
            clientMap.put("noncestr", nonceStr);
            clientMap.put("timestamp", timestamp);
            clientMap.put("sign", WXPayUtil.generateSignature(clientMap, choosedWxPayConfig.getKey(), SignType.MD5));

            resp.wechatPartnerId = clientMap.get("partnerid");
            resp.wechatPrepayId = clientMap.get("prepayid");
            resp.wechatNonceStr = clientMap.get("noncestr");
            resp.wechatTimeStamp = clientMap.get("timestamp");
            resp.wechatSign = clientMap.get("sign");

            LoggerService.debug("wechat , enter 4; params, wechatPartnerId={}, wechatPrepayId={},wechatNonceStr={}, wechatTimeStamp ={}, wechatSign={} ",
                    resp.wechatPartnerId, resp.wechatPrepayId,
                    resp.wechatNonceStr, resp.wechatTimeStamp,
                    resp.wechatSign);
        } catch (RPCError e1) {
            LoggerService.error("wechat_pay_order user {} PaymentOrder {} orderId {} getPrepayId rpcerror {}", order.getUserId(), order.getId(), order.getOrderId(), e1);
            throw e1;
        } catch (Exception exp) {
            LoggerService.error("wechat_pay_order user {} PaymentOrder {} orderId {} getPrepayId,expMessage:{}   ", order.getUserId(), order.getId(), order.getOrderId(), exp.getMessage(), exp);
        }
    }

    private String getBody(PaymentOrder order) {
        String body = null;
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        UserInfo user = AccountService.instance.getUserInfo(order.getUserId());

        if (conf instanceof PackagePaymentConf) {
            int groupId = order.getGid() / 10;
            PackagePaymentConf.PackagePaymentConfGroup confGroup = PaymentConfManager.instance.getPackagePaymentConfsByChannel(conf.getPaymentChannel()).get(groupId);
            String packageText = PaymentConfManager.instance.getText(confGroup.getActivityId(), ((PackagePaymentConf) conf).getTextId(), user.getLanguage());
            body = String.format(GameUtility.getTextResource("wechatpay_body1"), packageText);
        }
        if (conf instanceof MojoPaymentConf) {
            boolean firstPay = !PaymentService.instance.hasPaidMojo(user.getId(), order.getGid());
            int mojo = ((MojoPaymentConf) conf).getMojo();
            if (firstPay) {
                mojo += ((MojoPaymentConf) conf).getFirstTimeMojo();
            }
            body = String.format(GameUtility.getTextResource("wechatpay_body2"), mojo);
        }
        if (conf instanceof MonthCardConf) {
            body = GameUtility.getTextResource("wechatpay_body3");
        }

        if (PaymentConfManager.instance.getFundGids().contains(conf.getGid())) {
            body = GameUtility.getTextResource("wechatpay_body4");
        }

        if (OpenCustomActivityManager.instance.getCustomGids().contains(conf.getGid())) {
            body = GameUtility.getTextResource("wechatpay_body5");
        }
        if (conf instanceof WeekCardConf) {
            body = GameUtility.getTextResource("wechatpay_body6");
        }
        if (conf instanceof BattlePassCardConf) {
            body = GameUtility.getTextResource("wechatpay_body7");
        }
        if (conf instanceof NewBattlePassCardConf) {
            body = GameUtility.getTextResource("wechatpay_body8");
        }
        if (conf instanceof HandOfMidasConf) {
            body = GameUtility.getTextResource("wechatpay_body9");
        }
        if (conf instanceof NewLotteryTicketPaymentConf) {
            boolean firstPay = !PaymentService.instance.hasPaidMojo(order.getUserId(), order.getGid());
            int ticket = ((NewLotteryTicketPaymentConf) conf).getTicket();
            if (firstPay) {
                ticket += ((NewLotteryTicketPaymentConf) conf).getFirstTimeTicket();
            }
            body = String.format(GameUtility.getTextResource("wechatpay_body10"), ticket);
        }

        if (conf instanceof AllianceBountyPaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body11");
        }

        if (conf instanceof TitanActivePaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body12");
        }
        if (conf instanceof AOZCoinPaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body13");
        }
        if (conf instanceof UraniumCardConf) {
            body = GameUtility.getTextResource("wechatpay_body14");
        }
        if (conf instanceof CumuLoginPaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body15");
        }
        if (conf instanceof BigHitPaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body16");
        }
        if (conf instanceof ValleyWarPaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body17");
        }
        if (conf instanceof GroupPurchasingAlliancePaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body18");
        } 
        if (conf instanceof GroupPurchasingServerPaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body18");
        }
        if (conf instanceof TkHuntTreasurePaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body20");
        }
        if (conf instanceof ValleyWarPaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body21");
        }
        if (conf instanceof AcCumuLoginPaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body22");
        }
        if (conf instanceof ConstructPayConf) {
            body = GameUtility.getTextResource("wechatpay_body23");
        }
        if (conf instanceof CatchFishPayConf) {
            body = GameUtility.getTextResource("wechatpay_body24");
        }
        if (conf instanceof CatchFishFoodPayConf) {
            body = GameUtility.getTextResource("wechatpay_body25");
        }
        if (conf instanceof STWarHospitalPayConf) {
            body = GameUtility.getTextResource("wechatpay_body26");
        }
        if (conf instanceof FourthAnniversaryBpPayConf) {
            body = GameUtility.getTextResource("wechatpay_body27");
        }
        if (conf instanceof MonopolyPayConf) {
            body = GameUtility.getTextResource("wechatpay_body28");
        }
        if (conf instanceof AOZCoinExPaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body29");
        }
        if (conf instanceof MainCityBPPayConf) {
            body = GameUtility.getTextResource("wechatpay_body30");
        }
        if (conf instanceof CollectHeroPayConf) {
            body = GameUtility.getTextResource("wechatpay_body31");
        }
        if (conf instanceof RoyalWarPayConf) {
            body = GameUtility.getTextResource("wechatpay_body32");
        }
        if (conf instanceof InCityWarPayConf) {
            body = GameUtility.getTextResource("wechatpay_body33");
        }
        if (conf instanceof LuckyDrawPayConf) {
            body = GameUtility.getTextResource("wechatpay_body34");
        }
        if (conf instanceof UnrivaledTalentPayConf) {
            body = GameUtility.getTextResource("wechatpay_body35");
        }
        if (conf instanceof TrialPaymentConf) {
            body = GameUtility.getTextResource("wechatpay_body36");
        }
        if (conf instanceof UraniumWishCardPayConf) {
            body = GameUtility.getTextResource("wechatpay_body37");
        }
        if (conf instanceof HeroLotteryPayConf) {
            body = GameUtility.getTextResource("wechatpay_body38");
        }
        if (conf instanceof FifthAnniversaryGiveFlowerPayConf) {
            body = GameUtility.getTextResource("wechatpay_body39");
        }
        if (conf instanceof SignBattlePassPayConf) {
            body = GameUtility.getTextResource("wechatpay_body40");
        }
        if (conf instanceof SurvivalWarPayConf) {
            body = GameUtility.getTextResource("wechatpay_body41");
        }
        if (conf instanceof UnrivaledMonthlyPayConf) {
            body = GameUtility.getTextResource("wechatpay_body42");
        }
        if (body == null) {
            body = "礼包";
        }
        return body;
    }

    public Map<String, String> processResponseXml(HttpServletRequest pRequest) throws Exception {
        String inputLine;
        String result = "";
        while ((inputLine = pRequest.getReader().readLine()) != null) {
            result += inputLine;
        }
        pRequest.getReader().close();
        try {
            return this.wxpay.processResponseXml(result);
        } catch (Exception e) {

        }
        try {
            return this.newWxPay.processResponseXml(result);
        } catch (Exception e) {

        }
        try {
            return this.yuyiWxPay.processResponseXml(result);
        } catch (Exception e) {

        }
        return null;
    }

    public Map<String, String> processResponseXml(String result) throws Exception {
        return this.wxpay.processResponseXml(result);
    }

    public int getWeChatPayPrice(PaymentOrder order) {
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        return (int) (conf.getRmbPrice() * 100);
    }

    /**
     * 测试微信支付本地方法,需要手动修改WechatNewPayConf更正配置的内容
     *  如下面的格式:
     *  public class WechatNewPayConf implements WXPayConfig {
     *
     *     @Override
     *     public String getAppID() {
     *         return "wxe44affe41b41c3c4";//ConfigManager.getInstance().getCnWxPayConfMap().get("new").getWxPayAppid();
     *     }
     *
     *     @Override
     *     public InputStream getCertStream() {
     *         return null;
     *     }
     *
     *     @Override
     *     public int getHttpConnectTimeoutMs() {
     *         return 3000;//ConfigManager.getInstance().getCnWxPayConfMap().get("new").getHttpConnectTimeoutMs();
     *     }
     *
     *     @Override
     *     public int getHttpReadTimeoutMs() {
     *         return 3000;//ConfigManager.getInstance().getCnWxPayConfMap().get("new").getHttpReadTimeoutMs();
     *     }
     *
     *     @Override
     *     public String getKey() {
     *         return "6rGfg8G05M36RJG02M6UFH23FPQ356G1";//ConfigManager.getInstance().getCnWxPayConfMap().get("new").getWxPayKey();
     *     }
     *
     *     @Override
     *     public String getMchID() {
     *         return "1608743070";//ConfigManager.getInstance().getCnWxPayConfMap().get("new").getWxPayMchId();
     *     }
     * }
     * @param args
     * @throws Exception
     */
    public static void main(String[] args) throws Exception{
//        XMLConfigLoader.loadCnWxpayConfMap();
        WechatYuyiPayConf choosedWxPayConfig = new WechatYuyiPayConf();
//        WechatNewPayConf choosedWxPayConfig = new WechatNewPayConf();
        WXPay newWxPay = new WXPay(choosedWxPayConfig, SignType.MD5);

        String timestamp = "20230808101314";
        Map<String, String> reqMap = Maps.newTreeMap();
        reqMap.put("appid", choosedWxPayConfig.getAppID());
        reqMap.put("mch_id", choosedWxPayConfig.getMchID());
        reqMap.put("body", "钻石150");
        reqMap.put("notify_url", "http:\\/\\/34.211.143.174:9721\\/wechatpay_notify");
        reqMap.put("out_trade_no", "95112223_134220221_722_w9");
        reqMap.put("spbill_create_ip", "106.37.199.194");
        reqMap.put("time_start", timestamp);

        reqMap.put("total_fee", "600");
        reqMap.put("trade_type", "APP");
        reqMap.put("sign_type", "MD5");



        System.out.println("微信请求支付服务器with appId:" + reqMap.get("appid") + " , mch_id:" + reqMap.get("mch_id"));
        Map<String, String> respMap = newWxPay.unifiedOrder(reqMap);

        reqMap.forEach((k,v)->System.out.println("微信请求参数,KEY:" + k + " --> VALUE:" + v));
        respMap.forEach((k,v)->System.out.println("微信反馈参数,KEY:" + k + " --> VALUE:" + v));

        String prepayId = "";
        if (respMap != null) {
            prepayId = respMap.containsKey("prepay_id") ? respMap.get("prepay_id") : "";
        }
        boolean succ = !Strings.isNullOrEmpty(prepayId);
        String nonceStr = reqMap.get("nonce_str");
        if (respMap != null && respMap.size() > 0) {
            System.out.println("微信返回值有参数时, nonceStr=" + nonceStr + ",prepayid=" + prepayId + ", succ =" + succ);
        } else {
            System.out.println("微信没有成功返回数值, error");
        }

        if (succ) {
            System.out.println("微信返回数据里面有客户端用来支付的prepayId,表示 SUCCESS,timeNow - " + LocalDateTime.now());
        } else {
            System.out.println("微信没有返回prepayId,进入失败业务,timeNow : " + LocalDateTime.now());
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        Map<String, String> clientMap = Maps.newTreeMap();
        clientMap.put("appid", choosedWxPayConfig.getAppID());
        clientMap.put("partnerid", choosedWxPayConfig.getMchID());
        clientMap.put("prepayid", prepayId);
        clientMap.put("package", "Sign=WXPay");
        clientMap.put("noncestr", nonceStr);
        clientMap.put("timestamp", timestamp);
        clientMap.put("sign", WXPayUtil.generateSignature(clientMap, choosedWxPayConfig.getKey(), SignType.MD5));

        clientMap.forEach((k,v)-> System.out.println("返回给客户端的封装的KEY:" + k + "-VALUE:" + v));



    }
}
