package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.bean.FadeCardInfo;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.WeekCardInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenCustomActivity;
import com.camelgames.doomsdayserver.configs.FadeCardConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MojoPaymentConf;
import com.camelgames.doomsdayserver.configs.MonthCardConf;
import com.camelgames.doomsdayserver.configs.PackagePaymentConf;
import com.camelgames.doomsdayserver.configs.PaymentConf;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.ViewPackagePaymentItem;
import com.camelgames.doomsdayserver.configs.WeekCardConf;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCVNGetPaymentItems;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCVNUpayGetPaymentItems;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCVnPayment;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCVnUPayToGame;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreatePaymentOrder;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPay3PartyReceipt;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVnUpayCreatePaymentOrder;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.FadeCardService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OpenCustomActivityService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.WeekCardService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.internalrpc.RPCPaymentReceipt;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.messages.view.ViewReceiptResult;
import com.camelgames.messages.view.ViewVNPaymentConf;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RPCAnnotation
public class VNHandler {
    private static final String vn_payment_channel = "camel_vtc";

    @RPCMethodAnnotation(auth = false)
    public RPCVNGetPaymentItems.Response getVNUserIPaymentItems(RequestContext context, RPCVNGetPaymentItems.Request request) {
        com.camelgames.PaymentDelivery.requireExternal();
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        RPCVNGetPaymentItems.Response response = new RPCVNGetPaymentItems.Response();
        if (user != null && StringUtils.equalsIgnoreCase("VN", user.getCountryCode())) {

            MonthCardInfo monthCardInfo = PaymentService.instance.getMonthCardInfo(user.getId());
            if (monthCardInfo == null || monthCardInfo.getLeftDays() <= 0) {
                response.monthCardConf = parsePaymentConfToVnConf(PaymentConfManager.instance.getMonthCardConfByChannel(user.getLoginChannel()));
            }
            response.fadeCardConf = parsePaymentConfToVnConf(getFadeCardConfListByChannel(user));
            response.weekCard = parsePaymentConfToVnConf(getWeekCardConfListByChannel(user));
            response.mojoPaymentConf = parsePaymentConfToVnConf(getUserMojoPaymentConfs(user));
            /*
            OpenFundActivityService.instance.processLogin(user);
            UserOpenFundActivity fund = OpenFundActivityService.instance.findFund(user.getId());
            if (fund != null && fund.getGid() == 0) {
                response.fundConf = parsePaymentConfToVnConf(PaymentConfManager.instance.getFundConfByChannel(user.getLoginChannel()));
            }
            */
            response.packagePaymentConf = getParseUserPackagePaymentConf(user);
        }
        return response;
    }

    public List<PackagePaymentConf> getUserOpenCustomActivityConf(UserInfo user) {
        List<UserOpenCustomActivity> list = OpenCustomActivityService.instance.findCustoms(user.getId());
        for (UserOpenCustomActivity act : list) {
            if (!OpenCustomActivityService.instance.hasExistCustomPack(user.getId(), act.getPack())) {

            }
        }

        return null;
    }

    private List<ViewVNPaymentConf> getParseUserPackagePaymentConf(UserInfo user) {
        List<ViewVNPaymentConf> results = new ArrayList<ViewVNPaymentConf>();
        List<List<ViewPackagePaymentItem>> confLists = PaymentService.instance.getUserPackagePaymentConf(user, null);
        String oldLoginChannel = user.getLoginChannel();
        user.setLoginChannel(vn_payment_channel);
        List<List<ViewPackagePaymentItem>> vnList = PaymentService.instance.getUserPackagePaymentConf(user, null);
        vnList.addAll(confLists);
        user.setLoginChannel(oldLoginChannel);
        for (List<ViewPackagePaymentItem> confLs : vnList) {
            for (ViewPackagePaymentItem pconf : confLs) {
                ViewVNPaymentConf vnConfig = parsePaymentConfToVnConf(pconf.getConf());
                vnConfig.name = pconf.getText();
                results.add(vnConfig);
            }
        }
        return results;
    }

    //    private List<PackagePaymentConf> getUserEventPackagePaymentConf(UserInfo user) {
    //        List<PackagePaymentConf> results = new ArrayList<PackagePaymentConf>();
    //        List<List<ViewEventPackagePaymentItem>> confLists = PaymentService.instance.getUserEventPackagePaymentConf(user);
    //        for (List<ViewEventPackagePaymentItem> confLs : confLists) {
    //            for (ViewEventPackagePaymentItem pconf : confLs) {
    //                results.add(pconf.getConf());
    //            }
    //        }
    //        return results;
    //    }

    //    public List<SubscriptionConfig> getSubscriptionConfs(UserInfo user) {
    //        List<SubscriptionConfig> results = new ArrayList<SubscriptionConfig>();
    //        List<SubscriptionConfig> confs = PaymentConfManager.instance.getSubscriptionConf(user.getLoginChannel());
    //        for (SubscriptionConfig conf : confs) {
    //            if (SubscriptionService.instance.isCanBuySubscriptionGid(user, conf.getGid())) {
    //                results.add(conf);
    //            }
    //        }
    //        return results;
    //
    //    }

    public List<MojoPaymentConf> getUserMojoPaymentConfs(UserInfo user) {
        List<MojoPaymentConf> results = new ArrayList<MojoPaymentConf>();
        int paidMojo = PaymentService.instance.getMojoPaymentPaidMojo(user.getId());
        for (MojoPaymentConf conf : PaymentConfManager.instance.getMojoPaymentConfsByChannel(user.getLoginChannel())) {
            if (conf.getVisibleMojo() <= paidMojo) {
                if (conf.getDailyCount() > 0 && PaymentService.instance.getDailyPaidCount(user.getId(), conf.getGid(), Time.nowInt()) >= conf.getDailyCount()) {
                    continue;
                }
                results.add(conf);
            }
        }
        return results;

    }

    public List<FadeCardConf> getFadeCardConfListByChannel(UserInfo user) {
        List<FadeCardConf> fadeCardConfs = PaymentConfManager.instance.getFadeCardConfListByChannel(user.getLoginChannel());
        List<FadeCardConf> resultList = new ArrayList<FadeCardConf>();
        for (FadeCardConf conf : fadeCardConfs) {
            FadeCardInfo info = FadeCardService.instance.getFadeCardInfo(user.getId(), conf.getGid());
            if (info == null || info.getLeftDays() <= 0) {
                resultList.add(conf);
            }

        }
        return resultList;
    }

    public List<WeekCardConf> getWeekCardConfListByChannel(UserInfo user) {
        List<WeekCardConf> results = new ArrayList<WeekCardConf>();
        List<WeekCardConf> confs = PaymentConfManager.instance.getWeekCardConfListByChannel(user.getLoginChannel());
        for (WeekCardConf conf : confs) {
            WeekCardInfo info = WeekCardService.instance.getWeekCardInfo(user.getId(), conf.getGid());
            if (info == null || info.getLeftDays() <= GlobalConf.instance.getWeekCardLeftDay()) {
                results.add(conf);
            }
        }
        return results;
    }

    private ViewVNPaymentConf parsePaymentConfToVnConf(PaymentConf conf) {
        ViewVNPaymentConf vnConf = new ViewVNPaymentConf();
        vnConf.gid = conf.getGid();
        vnConf.icon = null;
        vnConf.price = conf.getPrice();
        vnConf.productId = conf.getProductId();
        vnConf.rmbPrice = conf.getRmbPrice();
        vnConf.paymentChannel = conf.getPaymentChannel();
        vnConf.type = conf.getType();

        List<Map<String, Integer>> rewards = new ArrayList<Map<String, Integer>>();
        if (conf instanceof WeekCardConf) {
            rewards.addAll(toJson(((WeekCardConf) conf).getRewards()));
            rewards.addAll(toJson(((WeekCardConf) conf).getExtraRewards()));
        } else if (conf instanceof PackagePaymentConf) {
            int mojo = ((PackagePaymentConf) conf).getMojo();
            if (mojo > 0) {
                Map<String, Integer> mojoReward = new HashMap<String, Integer>();
                mojoReward.put("id", GlobalType.freeMojo.getId());
                mojoReward.put("level", 0);
                mojoReward.put("count", mojo);
                rewards.add(mojoReward);
            }
            rewards.addAll(toJson(((PackagePaymentConf) conf).getRewards()));
            rewards.addAll(toJson(((PackagePaymentConf) conf).getAllianceRewards()));
            rewards.addAll(toJson(((PackagePaymentConf) conf).getAllianceRandomRewards()));
            //            rewards.addAll(toJson(((PackagePaymentConf) conf).getSubscriptionRewards()));
        } else if (conf instanceof FadeCardConf) {
            rewards.addAll(toJson(((FadeCardConf) conf).getRewards()));
        } else if (conf instanceof MojoPaymentConf) {
            vnConf.mojo = ((MojoPaymentConf) conf).getMojo();
            // rewards.addAll(toJson(((MojoPaymentConf)conf).getRewards()));
            //        } else if (conf instanceof SubscriptionConfig) {
            //            rewards.addAll(toJson(((SubscriptionConfig) conf).getRewards()));
        } else if (conf instanceof MonthCardConf) {
            rewards.addAll(toJson(((MonthCardConf) conf).getRewards()));
        }
        vnConf.rewards = rewards;
        return vnConf;
    }

    public static List<Map<String, Integer>> toJson(List<Reward> rewards) {
        List<Map<String, Integer>> list = new ArrayList<Map<String, Integer>>();
        if (rewards == null) {
            return list;
        }
        for (Reward r : rewards) {
            Map<String, Integer> m = new HashMap<String, Integer>();
            m.put("id", r.getId());
            m.put("count", r.getCount());
            m.put("level", r.getLevel());
            list.add(m);
        }
        return list;
    }

    private List<ViewVNPaymentConf> parsePaymentConfToVnConf(List<? extends PaymentConf> confs) {
        List<ViewVNPaymentConf> result = new ArrayList<ViewVNPaymentConf>();
        for (PaymentConf conf : confs) {
            result.add(parsePaymentConfToVnConf(conf));
        }
        return result;
    }

    /**
     * status:0失败，1成功，2重复购买
     **/
    @RPCMethodAnnotation(internal = true)
    public RPCVnPayment.Response vnpayment(RequestContext context, RPCVnPayment.Request request) {
        com.camelgames.PaymentDelivery.requireExternal();
        com.camelgames.Assertion.isFalse(PaymentConfManager.instance.getFundGids().contains(request.gId),
                com.camelgames.rpc.RPCErrorType.ErrorDataError, "Fund unavailable on VN/UPay");
        RPCVnPayment.Response paymentResponse = new RPCVnPayment.Response();
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        if (!StringUtils.equalsIgnoreCase("VN", user.getCountryCode())) {
            LoggerService.payError("camel_google_vn pay record error the user country={} user_id {}  sourceOrder {}", user.getCountryCode(), user.getId(), request.orderId);
            PaymentService.instance.addVNpaymentLog(request, 2);
            paymentResponse.status = 0;
            paymentResponse.errorText = "country not match";
            return paymentResponse;
        }
        context.setCurrentUser(user);
        String requestStr = JsonUtils.toString(request.toString());
        if (PaymentService.instance.isPaymentExist(request.source, request.orderId)) {
            LoggerService.payError("camel_google_vn pay record is exist user_id {}  sourceOrder {}", user.getId(), request.orderId);
            PaymentService.instance.addVNpaymentLog(request, 2);
            paymentResponse.status = 2;
            return paymentResponse;
        }

        String confKey = PaymentService.instance.getUserPaymentConfKey(user.getId(), request.gId);
        PaymentConf checkConf = PaymentConfManager.instance.getPaymentConf(confKey);
        String oldLoginChannel = null;
        if (checkConf == null) {
            oldLoginChannel = user.getLoginChannel();
            user.setLoginChannel(vn_payment_channel);
            AccountService.instance.update(user);
        }

        RPCCreatePaymentOrder.Request createOrderequest = new RPCCreatePaymentOrder.Request();
        createOrderequest.gid = request.gId;
        RPCCreatePaymentOrder.Response createOrderResponse = new PaymentHandler().createPaymentOrder(context, createOrderequest);
        String gameOrderId = createOrderResponse.gameOrderId;
        PaymentOrder order = PaymentService.instance.findPaymentOrder(gameOrderId);
        order.setSource(request.source);
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        double vnPrice = conf.getPrice() * request.rate;
        if ((int) request.vnAmount != ((int) vnPrice) / 1000 * 1000) {
            LoggerService.payError("camel_google_vn pay error the amount not match user_id {}  sourceOrder {} order_amount={} pay_amount={} gid = {} vnAmount={} rate={}", user.getId(),
                    request.orderId, order.getAmmount(), request.amount, request.gId, request.vnAmount, request.rate);
            PaymentService.instance.addVNpaymentLog(request, -1);
            paymentResponse.status = 0;
            paymentResponse.errorText = "amount not match";
            return paymentResponse;
        }
        if (order.getPaymentType() == PaymentType.pack) {
            PackagePaymentConf packageConf = ((PackagePaymentConf) conf);
            /*
            if (packageConf.isEventPack()) {
                UserEventPackageActivity eventPack = UserEventPackageService.instance.findEventPack(user.getId(), packageConf.getActivityId(), conf.getGid() / 10);
                if (eventPack.getBuyLvls().contains(packageConf.getSubIndex())) {
                    LoggerService.payError("camel_google_vn pay error duplication payment request user {}, source {}, receipt {}", order.getUserId(), request.source, requestStr);
                    paymentResponse.status = 0;
                    paymentResponse.errorText = "Repeat purchase";
                    PaymentService.instance.addVNpaymentLog(request, 0);
                    return paymentResponse;
                }
            } else */
            if (PaymentService.instance.getPackagePaidCount(order.getUserId(), packageConf) > 0) {
                LoggerService.payError("camel_google_vn pay error duplication payment package count request user {}, source {}, receipt {}", user.getId(), request.source, requestStr);
                PaymentService.instance.addVNpaymentLog(request, 0);
                paymentResponse.status = 0;
                paymentResponse.errorText = "Repeat purchase";
                return paymentResponse;
            }

        }
        RPCPaymentReceipt.Response receiptResult = new RPCPaymentReceipt.Response();
        receiptResult.result = new ViewReceiptResult();
        if (request.sandBox) {
            receiptResult.result.status = 3;
        } else {
            receiptResult.result.status = 1;
        }
        receiptResult.result.sourceOrderId = request.orderId;
        receiptResult.result.itemId = conf.getProductId();
        receiptResult.result.gameOrderId = gameOrderId;

        RPCPay3PartyReceipt.Response response = vnprocessReceiptResult(user, request.source, requestStr, receiptResult, gameOrderId);

        PaymentService.instance.addVNpaymentLog(request, response.status);
        // The receipt handler persisted the final state. Never write back the stale creation snapshot.
        if (oldLoginChannel != null) {
            user.setLoginChannel(oldLoginChannel);
            AccountService.instance.update(user);
        }

        LoggerService.debug("camel_google_vn pay finished, status{}  data = {}", response.status, requestStr);
        if (response.status == 1) {
            paymentResponse.status = 1;
            return paymentResponse;
        } else {
            paymentResponse.status = 0;
            paymentResponse.errorText = response.errorText;
            return paymentResponse;
        }
    }

    /**
     * status:0失败，1成功，2重复购买
     **/
    public RPCPay3PartyReceipt.Response vnprocessReceiptResult(UserInfo user, String source, String receipt, RPCPaymentReceipt.Response receiptResult,
            String gameOrderId) {
        com.camelgames.PaymentDelivery.requireExternal();
        Map<GlobalType, Integer> aozCoinMap = user.getAOZCoinMap();
        RPCPay3PartyReceipt.Response response = new RPCPay3PartyReceipt.Response();// 0失败，1成功
        String sourceOrderId = receiptResult.result.sourceOrderId;
        String productId = receiptResult.result.itemId;
        boolean sandbox = receiptResult.result.status == 3;
        // 重复订单请求返回成功
        // if (PaymentService.instance.isPaymentExist(source, sourceOrderId)) {
        // LoggerService.payError("user_id {} payment request productId {}
        // sourceOrder {} record is exist ", user.getId(), response.productId,
        // sourceOrderId);
        // response.status = 1;
        // response.productId = productId;
        // return response;
        // }
        PaymentOrder order = PaymentService.instance.verifiedOrder(user,receiptResult.result,gameOrderId);
        com.camelgames.Assertion.isTrue(order != null && order.getPaymentType() != PaymentType.fund,
                com.camelgames.rpc.RPCErrorType.ErrorDataError, "Fund unavailable on VN/UPay");
        PaymentService.instance.reserveChannel(order,source,sourceOrderId);

        if (order.getPaymentType() == PaymentType.pack) {

            PackagePaymentConf conf = PaymentConfManager.instance.getPackagePaymentConf(order.getConfKey());
            /*
            if (conf.isEventPack()) {
                UserEventPackageActivity eventPack = UserEventPackageService.instance.findEventPack(user.getId(), conf.getActivityId(), conf.getGid() / 10);
                // 已经购买返回失败
                if (eventPack.getBuyLvls().contains(conf.getSubIndex())) {
                    LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);
                    response.status = 0;
                    response.productId = productId;
                    response.errorText = "Repeat purchases error";
                    order.setStatus(4);
                    order.setSourceOrderId(sourceOrderId);
                    PaymentService.instance.updatePaymentOrder(order);
                    return response;
                }
                // 已经购买返回失败
            } else
            */
            if (PaymentService.instance.getPackagePaidCount(order.getUserId(), conf) > 0) {
                LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);
                response.status = 0;
                response.productId = productId;
                response.errorText = "Repeat purchases error";
                order.setStatus(4);
                order.setSourceOrderId(sourceOrderId);
                PaymentService.instance.updatePaymentOrder(order);
                return response;
            }

        }
        order.setSource(source);

        response.gid = order.getGid();

        order.setStatus(1);
        order.setSourceOrderId(sourceOrderId);
        PaymentService.instance.updatePaymentOrder(order);

        // 不能购买订阅项返回失败
        //        if (order.isSubscription() && !SubscriptionService.instance.isCanBuySubscriptionGid(user, order.getGid())) {
        //            LoggerService.payError("3rd receipt error, current subscrioin is valid!userid {}, sourceOrderId {}, receipt {}, gid {}", user.getId(), sourceOrderId, receipt, order.getGid());
        //            response.status = 0;
        //            response.productId = productId;
        //            response.errorText = "Can't buy the payment item";
        //            return response;
        //        }

        ViewPaymentResult paymentResult = PaymentService.instance.paySuccess(order/*, receipt*/, aozCoinMap, null);
        PaymentRecord record = PaymentService.instance.getPaymentRecordByGameOrderId(gameOrderId);
        if (record != null) {
            record.setPaymentChannel(vn_payment_channel);
            PaymentService.instance.updatePaymentRecord(record);
        }
        paymentResult.paymentChannel = vn_payment_channel;
        paymentResult.source = source;

        if (sandbox) {
            paymentResult.freeMojo = -1;// 标记为沙盒充值
        }
        paymentResult.source=order.getSource();
        int newStatus = PaymentService.instance.paymentServerLog(paymentResult);
        // 支付服返回错误，失败
        if (newStatus != 1) {
            LoggerService.payError("3rd receipt, payment server logerror!userid {}, sourceOrderId {}, receipt {}, gid {}", user.getId(), sourceOrderId, receipt, order.getGid());
            response.status = 0;
            response.productId = productId;
            response.errorText = "Payment server error";
            return response;
        }
        response.status = 1;
        response.firstPay = PaymentService.instance.isFirstPay(user.getId());
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        if (user.isRMBClient()) {
            response.price = conf.getRmbPrice();
        } else {
            response.price = conf.getPrice();
        }
        response.payType = PaymentConfManager.instance.getPaymentType(order.getConfKey());
        response.mojo = paymentResult.mojo + paymentResult.freeMojo;
        response.productId = conf.getProductId();
        response.rewards = paymentResult.rewards;
        response.newRewards = RewardUtil.fromList(paymentResult.rewards);
        response.gameOrderId = order.getOrderId();
        if (sandbox) {
            order.setStatus(3);
        } else {
            order.setStatus(2);
        }
        PaymentService.instance.updatePaymentOrder(order);
        return response;
    }

    //----------------------------------------------------------以下为越南upay支付相关----------------------------------------------------------------------------

    /**
     * status:0失败，1成功，2重复购买
     *
     * @param context
     * @param requestFromPayServer
     * @return
     */
    @RPCMethodAnnotation(internal = true)
    public RPCVnUPayToGame.Response vnUpayPayment(RequestContext context, RPCVnUPayToGame.Request requestFromPayServer) {
        com.camelgames.PaymentDelivery.requireExternal();
        com.camelgames.Assertion.isFalse(PaymentConfManager.instance.getFundGids().contains(requestFromPayServer.gId),
                com.camelgames.rpc.RPCErrorType.ErrorDataError, "Fund unavailable on VN/UPay");
        RPCVnUPayToGame.Response responseToPayServer = new RPCVnUPayToGame.Response();
        UserInfo user = AccountService.instance.getUserInfo(requestFromPayServer.userId);
        if (!StringUtils.equalsIgnoreCase("VN", user.getCountryCode())) {
            LoggerService.payError("vn upay pay record error the user country={} user_id {}  sourceOrder {}", user.getCountryCode(), user.getId(),
                    requestFromPayServer.orderId);
            PaymentService.instance.addVNUPayPaymentLog(requestFromPayServer, 2);
            responseToPayServer.status = 0;
            responseToPayServer.errorText = "vn upay country not match";
            return responseToPayServer;
        }
        context.setCurrentUser(user);
        String requestStr = JsonUtils.toString(requestFromPayServer.toString());
        //越南upay卡充操作
        if (requestFromPayServer.gId == GlobalType.mojo.id()) {
            return getVnUpayCardChargeResponse(requestFromPayServer, responseToPayServer, user, requestStr);
            //越南其他礼包购买操作
        } else {
            return getVnUpayPackageChargeResponse(context, requestFromPayServer, responseToPayServer, user, requestStr);
        }
    }

    private RPCVnUPayToGame.Response getVnUpayPackageChargeResponse(RequestContext context, RPCVnUPayToGame.Request requestFromPayServer, RPCVnUPayToGame.Response responseToPayServer, UserInfo user, String requestStr) {
        LoggerService.debug("vn upay gid:{} and uid:{}", requestFromPayServer.gId, user.getId());
        String confKey = PaymentService.instance.getUserPaymentConfKey(user.getId(), requestFromPayServer.gId);
        PaymentConf checkConf = PaymentConfManager.instance.getPaymentConf(confKey);
        String oldLoginChannel = null;
        if (checkConf == null) {
            oldLoginChannel = user.getLoginChannel();
            user.setLoginChannel(requestFromPayServer.source);
            AccountService.instance.update(user);
        }


        RPCVnUpayCreatePaymentOrder.Request createOrderequest = new RPCVnUpayCreatePaymentOrder.Request();
        createOrderequest.gid = requestFromPayServer.gId;
        Double amountDouble = requestFromPayServer.vnAmount;
        createOrderequest.amount = amountDouble.floatValue();
        createOrderequest.upayOrderId = requestFromPayServer.orderId;
        RPCVnUpayCreatePaymentOrder.Response createOrderResponse = new PaymentHandler().createVnUpayPaymentOrder(context, createOrderequest);
        String gameOrderId = createOrderResponse.gameOrderId;
        PaymentOrder order = PaymentService.instance.findPaymentOrder(gameOrderId);
        order.setSource(requestFromPayServer.source);
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());

        if (order.getPaymentType() == PaymentType.pack) {
            PackagePaymentConf packageConf = ((PackagePaymentConf) conf);
            if (PaymentService.instance.getPackagePaidCount(order.getUserId(), packageConf) > 0) {
                LoggerService.payError("camel_vn_upay pay error duplication payment package count request user {}, source {}, receipt {}", user.getId(),
                        requestFromPayServer.source, requestStr);
                PaymentService.instance.addVNUPayPaymentLog(requestFromPayServer, 0);
                responseToPayServer.status = 0;
                responseToPayServer.errorText = "Repeat purchase";
                return responseToPayServer;
            }

        }
        RPCPaymentReceipt.Response receiptResult = new RPCPaymentReceipt.Response();
        receiptResult.result = new ViewReceiptResult();
        if (requestFromPayServer.sandBox) {
            receiptResult.result.status = 3;
        } else {
            receiptResult.result.status = 1;
        }
        receiptResult.result.sourceOrderId = requestFromPayServer.orderId;
        receiptResult.result.itemId = conf.getProductId();
        receiptResult.result.gameOrderId = gameOrderId;

        RPCPay3PartyReceipt.Response response = vnUpayProcessReceiptResult(user, requestFromPayServer.source, requestStr, receiptResult, gameOrderId);

        PaymentService.instance.addVNUPayPaymentLog(requestFromPayServer, response.status);
        if (oldLoginChannel != null) {
            user.setLoginChannel(oldLoginChannel);
            AccountService.instance.update(user);
        }

        LoggerService.debug("camel_vn_upay package buy finished, status{}  data = {}", response.status, requestStr);
        if (response.status == 1) {
            responseToPayServer.status = 1;
            return responseToPayServer;
        } else {
            responseToPayServer.status = 0;
            responseToPayServer.errorText = response.errorText;
            return responseToPayServer;
        }
    }

    private RPCVnUPayToGame.Response getVnUpayCardChargeResponse(RPCVnUPayToGame.Request requestFromPayServer, RPCVnUPayToGame.Response responseToPayServer, UserInfo user, String requestStr) {
        //组装本地消息执行下单到游戏服务器
        RPCVnUpayCreatePaymentOrder.Request createOrderToGameServer = new RPCVnUpayCreatePaymentOrder.Request();
        createOrderToGameServer.gid = requestFromPayServer.gId;
        Double amountDouble = requestFromPayServer.amount;
        createOrderToGameServer.amount = amountDouble.floatValue();
        createOrderToGameServer.upayOrderId = requestFromPayServer.orderId;

        RPCVnUpayCreatePaymentOrder.Response createOrderFromGameServerResponse = createMojoChargeOrderToGs(user, createOrderToGameServer);


        String gameOrderId = createOrderFromGameServerResponse.gameOrderId;
        PaymentOrder order = PaymentService.instance.findPaymentOrder(gameOrderId);

        //组装本地消息向游戏服执行兑换黄金逻辑
        RPCPaymentReceipt.Response buildVnUpayReceiptResult = new RPCPaymentReceipt.Response();
        buildVnUpayReceiptResult.result = new ViewReceiptResult();
        if (requestFromPayServer.sandBox) {
            buildVnUpayReceiptResult.result.status = 3;
        } else {
            buildVnUpayReceiptResult.result.status = 1;
        }
        buildVnUpayReceiptResult.result.sourceOrderId = requestFromPayServer.orderId;
        buildVnUpayReceiptResult.result.itemId = String.valueOf(order.getGid());
        buildVnUpayReceiptResult.result.gameOrderId=order.getOrderId();

        //执行兑换黄金
        Double vnAmountDoubleValue = requestFromPayServer.vnAmount;
        RPCPay3PartyReceipt.Response responseFromGSExchangeMojo = vnUpayProcessCardChagreReceiptResult(user, requestFromPayServer.source,
                vnAmountDoubleValue.intValue(), requestStr, buildVnUpayReceiptResult, order);

        PaymentService.instance.addVNUPayPaymentLog(requestFromPayServer, responseFromGSExchangeMojo.status);

        LoggerService.debug("camel_vn_upay card charge finished, status{}  data = {}", responseFromGSExchangeMojo.status, requestStr);
        if (responseFromGSExchangeMojo.status == 1) {
            responseToPayServer.status = 1;
            return responseToPayServer;
        } else {
            responseToPayServer.status = 0;
            responseToPayServer.errorText = responseFromGSExchangeMojo.errorText;
            return responseToPayServer;
        }
    }

    private RPCVnUpayCreatePaymentOrder.Response createMojoChargeOrderToGs(UserInfo user, RPCVnUpayCreatePaymentOrder.Request request) {
        if (isCreatedOrder(user, request.gid, 5)) {
            throw RPCExceptions.error(RPCErrorType.ErrorFrequentPay);
        }

        PaymentOrder order = PaymentService.instance.createVnUpayMojoChargeOrder(user.getId(), request.gid, request.amount, request.upayOrderId);

        RPCVnUpayCreatePaymentOrder.Response response = new RPCVnUpayCreatePaymentOrder.Response();
        response.gameOrderId = order.getOrderId();
        return response;
    }

    /**
     * 本方法为paymentHandler中的第二份代码,一般不需要更改,若前面方法发生较大变动时最好同步本方法
     *
     * @param user
     * @param gid
     * @param seconds
     * @return
     */
    private boolean isCreatedOrder(UserInfo user, int gid, int seconds) {
        if (user.isTaiqiClient()) {
            String confKey = PaymentService.instance.getUserPaymentConfKey(user.getId(), gid);
            PaymentType type = PaymentConfManager.instance.getPaymentType(confKey);
            if (type == PaymentType.pack) {
                int count = PaymentService.instance.getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_order where gid =? and user_id =? and create_time >?",
                        new Object[]{gid, user.getId(), Time.nowLong() - 10 * Time.Minute});
                seconds = seconds + Math.max(count - 1, 0) * 300;

            }
        }
        boolean created = PaymentService.instance.getDbTool().getJdbcTemplate().queryForInt("select count(1) from payment_order where gid =? and user_id =? and create_time >?",
                new Object[]{gid, user.getId(), Time.nowLong() - seconds * Time.Second}) > 0;
        return created;

    }

    /**
     * status:0失败，1成功，2重复购买
     *
     * @param user
     * @param source
     * @param receipt
     * @param receiptResult
     * @param gameOrderId
     * @return
     */
    public RPCPay3PartyReceipt.Response vnUpayProcessReceiptResult(UserInfo user, String source, String receipt, RPCPaymentReceipt.Response receiptResult,
                                                                   String gameOrderId) {
        com.camelgames.PaymentDelivery.requireExternal();
        // 0失败，1成功
        Map<GlobalType, Integer> aozCoinMap = user.getAOZCoinMap();
        RPCPay3PartyReceipt.Response responseFromGsCharge = new RPCPay3PartyReceipt.Response();
        String sourceOrderId = receiptResult.result.sourceOrderId;
        String productId = receiptResult.result.itemId;
        boolean sandbox = receiptResult.result.status == 3;
        PaymentOrder order = PaymentService.instance.verifiedOrder(user,receiptResult.result,gameOrderId);
        com.camelgames.Assertion.isTrue(order != null && order.getPaymentType() != PaymentType.fund,
                com.camelgames.rpc.RPCErrorType.ErrorDataError, "Fund unavailable on VN/UPay");
        PaymentService.instance.reserveChannel(order,source,sourceOrderId);

        if (order.getPaymentType() == PaymentType.pack) {
            PackagePaymentConf conf = PaymentConfManager.instance.getPackagePaymentConf(order.getConfKey());
            if (PaymentService.instance.getPackagePaidCount(order.getUserId(), conf) > 0) {
                LoggerService.payError("order {} user_id {} duplication payment request user {}, source {}, receipt {}", gameOrderId, order.getUserId(), user.getId(), source, receipt);
                responseFromGsCharge.status = 0;
                responseFromGsCharge.productId = productId;
                responseFromGsCharge.errorText = "Repeat purchases error";
                order.setStatus(4);
                order.setSourceOrderId(sourceOrderId);
                PaymentService.instance.updatePaymentOrder(order);
                return responseFromGsCharge;
            }

        }
        order.setSource(source);

        responseFromGsCharge.gid = order.getGid();

        order.setStatus(1);
        order.setSourceOrderId(sourceOrderId);
        PaymentService.instance.updatePaymentOrder(order);

        ViewPaymentResult paymentResult = PaymentService.instance.paySuccess(order/*, receipt*/, aozCoinMap, null);
        PaymentRecord record = PaymentService.instance.getPaymentRecordByGameOrderId(gameOrderId);
        if (record != null) {
            record.setPaymentChannel("vn_upay");
            PaymentService.instance.updatePaymentRecord(record);
        }
        paymentResult.paymentChannel = "vn_upay";
        paymentResult.source = source;

        if (sandbox) {
            paymentResult.freeMojo = -1;// 标记为沙盒充值
        }
        paymentResult.source=order.getSource();
        int newStatus = PaymentService.instance.paymentServerLog(paymentResult);
        // 支付服返回错误，失败
        if (newStatus != 1) {
            LoggerService.payError("3rd receipt, payment server logerror!userid {}, sourceOrderId {}, receipt {}, gid {}", user.getId(), sourceOrderId, receipt, order.getGid());
            responseFromGsCharge.status = 0;
            responseFromGsCharge.productId = productId;
            responseFromGsCharge.errorText = "synchronize payment log to Payment server error";
            return responseFromGsCharge;
        }
        responseFromGsCharge.status = 1;
        responseFromGsCharge.firstPay = PaymentService.instance.isFirstPay(user.getId());
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        if (user.isRMBClient()) {
            responseFromGsCharge.price = conf.getRmbPrice();
        } else {
            responseFromGsCharge.price = conf.getPrice();
        }
        responseFromGsCharge.payType = PaymentConfManager.instance.getPaymentType(order.getConfKey());
        responseFromGsCharge.mojo = paymentResult.mojo + paymentResult.freeMojo;
        responseFromGsCharge.productId = conf.getProductId();
        responseFromGsCharge.rewards = paymentResult.rewards;
        responseFromGsCharge.newRewards = RewardUtil.fromList(paymentResult.rewards);
        responseFromGsCharge.gameOrderId = order.getOrderId();
        order.setStatus(sandbox ? 3 : 2);
        order.setPaymentChannel("upay");
        PaymentService.instance.updatePaymentOrder(order);
        return responseFromGsCharge;
    }

    public RPCPay3PartyReceipt.Response vnUpayProcessCardChagreReceiptResult(UserInfo user, String source, int vnAmount, String receipt,
                                                                             RPCPaymentReceipt.Response receiptResult,
                                                                             PaymentOrder order) {
        com.camelgames.PaymentDelivery.requireExternal();
        RPCPay3PartyReceipt.Response responseOfExchargeMojo = new RPCPay3PartyReceipt.Response();// 0失败，1成功
        String productId = receiptResult.result.itemId;
        boolean sandbox = receiptResult.result.status == 3;

        order.setSource(source);
        com.camelgames.Assertion.isTrue(order.getPaymentType()==PaymentType.vn_upay_mojo
                && order.getUserId()==user.getId() && order.getOrderId().equals(receiptResult.result.gameOrderId)
                && String.valueOf(order.getGid()).equals(productId)
                && order.getSourceOrderId().equals(receiptResult.result.sourceOrderId),
                com.camelgames.rpc.RPCErrorType.ErrorDataError,"Invalid card receipt");
        PaymentService.instance.reserveChannel(order,source,order.getSourceOrderId());
        responseOfExchargeMojo.gid = order.getGid();
        order.setStatus(1);
        PaymentService.instance.updatePaymentOrder(order);

        ViewPaymentResult paymentResultInGS = PaymentService.instance.payVnCardChargeSuccess(order, vnAmount);
        paymentResultInGS.paymentChannel = order.getPaymentChannel();
        paymentResultInGS.source = source;

        paymentResultInGS.currencyAmount = order.getAmmount();

        if (sandbox) paymentResultInGS.freeMojo=-1;
        int newStatus = PaymentService.instance.paymentServerLog(paymentResultInGS);
        // 支付服返回错误，失败
        if (newStatus != 1) {
            LoggerService.payError("vn upay receipt, payment server logerror!userid {},  receipt {}, gid {}", user.getId(), receipt,
                    order.getGid());
            responseOfExchargeMojo.status = 0;
            responseOfExchargeMojo.productId = productId;
            responseOfExchargeMojo.errorText = "vn upay - Payment server error";
            return responseOfExchargeMojo;
        }
        responseOfExchargeMojo.status = 1;
        responseOfExchargeMojo.firstPay = PaymentService.instance.isFirstPay(user.getId());

        responseOfExchargeMojo.payType = PaymentType.vn_upay_mojo;
        responseOfExchargeMojo.mojo = paymentResultInGS.mojo + paymentResultInGS.freeMojo;
        responseOfExchargeMojo.rewards = paymentResultInGS.rewards;
        responseOfExchargeMojo.newRewards = RewardUtil.fromList(paymentResultInGS.rewards);
        responseOfExchargeMojo.gameOrderId = order.getOrderId();
        if (sandbox) {
            order.setStatus(3);
        } else {
            order.setStatus(2);
        }
        PaymentService.instance.updatePaymentOrder(order);
        return responseOfExchargeMojo;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCVNUpayGetPaymentItems.Response getVNUserUPaymentItems(RequestContext context, RPCVNUpayGetPaymentItems.Request request) {
        com.camelgames.PaymentDelivery.requireExternal();
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        RPCVNUpayGetPaymentItems.Response response = new RPCVNUpayGetPaymentItems.Response();
        if (user != null && StringUtils.equalsIgnoreCase("VN", user.getCountryCode())) {
            MonthCardInfo monthCardInfo = PaymentService.instance.getMonthCardInfo(user.getId());
            if (monthCardInfo == null || monthCardInfo.getLeftDays() <= 0) {
                response.monthCardConf = parsePaymentConfToVnConf(PaymentConfManager.instance.getMonthCardConfByChannel(user.getLoginChannel()));
            }
            response.fadeCardConf = parsePaymentConfToVnConf(getFadeCardConfListByChannel(user));
            response.weekCard = parsePaymentConfToVnConf(getWeekCardConfListByChannel(user));
            response.mojoPaymentConf = parsePaymentConfToVnUpayConf(getUserMojoPaymentConfs(user));
            response.packagePaymentConf = getParseUserPackagePaymentConf(user);
            response.rate = GlobalConf.instance.getVnUPayExcahangeRate();
            response.mojoChargeGid = GlobalType.mojo.id();
        }
        return response;
    }

    private List<ViewVNPaymentConf> parsePaymentConfToVnUpayConf(List<? extends PaymentConf> confs) {
        List<ViewVNPaymentConf> result = new ArrayList<ViewVNPaymentConf>();
        for (PaymentConf conf : confs) {
            result.add(parsePaymentConfToVnUpayConf(conf));
        }
        return result;
    }

    private ViewVNPaymentConf parsePaymentConfToVnUpayConf(PaymentConf conf) {
        ViewVNPaymentConf vnConf = new ViewVNPaymentConf();
        vnConf.gid = conf.getGid();
        vnConf.icon = null;
        if (conf.getPrice() <= 0) {
            vnConf.price = GlobalConf.instance.getVnUPayExcahangeRate();
        } else {
            vnConf.price = conf.getPrice();
        }
        vnConf.productId = conf.getProductId();
        vnConf.rmbPrice = conf.getRmbPrice();
        vnConf.paymentChannel = conf.getPaymentChannel();
        vnConf.type = conf.getType();

        List<Map<String, Integer>> rewards = new ArrayList<Map<String, Integer>>();
        if (conf instanceof WeekCardConf) {
            rewards.addAll(toJson(((WeekCardConf) conf).getRewards()));
            rewards.addAll(toJson(((WeekCardConf) conf).getExtraRewards()));
        } else if (conf instanceof PackagePaymentConf) {
            int mojo = ((PackagePaymentConf) conf).getMojo();
            if (mojo > 0) {
                Map<String, Integer> mojoReward = new HashMap<String, Integer>();
                mojoReward.put("id", GlobalType.freeMojo.getId());
                mojoReward.put("level", 0);
                mojoReward.put("count", mojo);
                rewards.add(mojoReward);
            }
            rewards.addAll(toJson(((PackagePaymentConf) conf).getRewards()));
            rewards.addAll(toJson(((PackagePaymentConf) conf).getAllianceRewards()));
            rewards.addAll(toJson(((PackagePaymentConf) conf).getAllianceRandomRewards()));
            //            rewards.addAll(toJson(((PackagePaymentConf) conf).getSubscriptionRewards()));
        } else if (conf instanceof FadeCardConf) {
            rewards.addAll(toJson(((FadeCardConf) conf).getRewards()));
        } else if (conf instanceof MojoPaymentConf) {
            vnConf.mojo = ((MojoPaymentConf) conf).getMojo();
        } else if (conf instanceof MonthCardConf) {
            rewards.addAll(toJson(((MonthCardConf) conf).getRewards()));
        }
        vnConf.rewards = rewards;
        return vnConf;
    }

}