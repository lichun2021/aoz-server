package com.camelgames.doomsdayserver.payment.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.payment.ConstantConfig;
import com.camelgames.doomsdayserver.payment.bean.UserData;
import com.camelgames.doomsdayserver.payment.bean.VnUpayBuyItem;
import com.camelgames.doomsdayserver.payment.bean.VnUpayOrder;
import com.camelgames.doomsdayserver.payment.messagepack.messages.rpc.RPCVNGetPaymentItems;
import com.camelgames.doomsdayserver.payment.messagepack.messages.rpc.RPCVNUpayGetPaymentItems;
import com.camelgames.doomsdayserver.payment.messagepack.messages.rpc.RPCVnPayment;
import com.camelgames.doomsdayserver.payment.messagepack.messages.rpc.RPCVnUPayToGame;
import com.camelgames.doomsdayserver.payment.utils.ItemTools;
import com.camelgames.doomsdayserver.payment.utils.MD5Util;
import com.camelgames.messages.view.ViewVNPaymentConf;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class VNService {
    public static VNService instance;
    private static final String pay_source = "vnp";

    private Map<String, VnUpayBuyItem> upayProducts = Maps.newConcurrentMap();

    public VNService() {
        instance = this;

        //主要是强制调用ItemTools的初始化，然后看一下相关预先载入的道具名称
        System.out.println(ItemTools.instance);
    }

    JdbcDBTool dbTool;

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }


    public Map<String, Object> queryUserProducts(Map<String, Object> params) {
        com.camelgames.PaymentDelivery.requireExternal();
        Map<String, Object> result = new HashMap<>();
        result.put("traceId", params.get("traceId"));
        String merchant = (String) params.get("merchant");
        long playerId = Long.parseLong((String) params.get("playerId"));
        int timestamp = (Integer) params.get("timestamp");
        String country = (String) params.get("country");
        String sign = (String) params.get("sign");
        String localsign = MD5Util.md5Hex(merchant + playerId + country + timestamp + ConstantConfig.vn_payment_key);
        if (!StringUtils.equals(localsign, sign)) {
            result.put("msg", "verify sign error");
            result.put("code", 1);
            return result;
        }
        UserData userData = PaymentService.instance.getUserInfo(playerId);
        if (userData == null) {
            result.put("msg", "user is not exist");
            result.put("code", 1);
            return result;
        }
        RPCVNGetPaymentItems.Request request = new RPCVNGetPaymentItems.Request();
        request.userId = userData.id;
        try {
            RPCVNGetPaymentItems.Response response = ServerUtility.call(userData.serverHost + ":" + userData.httpPort, request, RPCVNGetPaymentItems.Response.class);
            if (response != null && response.success) {
                LoggerService.debug("camel_google_vn pay get product success, server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id);
                result.put("code", 0);
                result.put("data", parseProducts(response));
                LoggerService.debug("query result:" + JsonUtils.toString(result));
                return result;
            } else {
                LoggerService.error("camel_google_vn pay get product error, result error user=" + userData.id + " result:" + response.toString());

            }
        } catch (Exception e) {
            LoggerService.error("camel_google_vn pay get product error, user=" + userData.id, e);
        }
        result.put("code", 1);
        result.put("msg", "Unknown error");
        return result;
    }

    private List<Map<String, Object>> parseProducts(RPCVNGetPaymentItems.Response result) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        Double rate = getExchangeRate("VN");
        if (rate == null || rate < 20000) {
            LoggerService.error("get vn exchange rate ={} <{} return null products", rate, 20000);
            return dataList;
        }
        if (result.mojoPaymentConf != null) {
            for (ViewVNPaymentConf paymentConf : result.mojoPaymentConf) {
                paymentConf.name = "vàng(" + paymentConf.mojo + ")";
                dataList.add(toPaymentConfMap(paymentConf, rate, true));
            }
        }

        if (result.monthCardConf != null) {
            setVnName(result.monthCardConf);
            dataList.add(toPaymentConfMap(result.monthCardConf, rate, true));

        }
        if (result.fundConf != null) {
            setVnName(result.fundConf);
            dataList.add(toPaymentConfMap(result.fundConf, rate, true));
        }

        if (result.fadeCardConf != null) {
            for (ViewVNPaymentConf paymentConf : result.fadeCardConf) {
                setVnName(paymentConf);
                dataList.add(toPaymentConfMap(paymentConf, rate, true));
            }
        }
        if (result.weekCard != null) {
            for (ViewVNPaymentConf paymentConf : result.weekCard) {
                setVnName(paymentConf);
                dataList.add(toPaymentConfMap(paymentConf, rate, true));
            }
        }

        if (result.packagePaymentConf != null) {
            for (ViewVNPaymentConf paymentConf : result.packagePaymentConf) {
                dataList.add(toPaymentConfMap(paymentConf, rate, true));
            }
        }
        /*
        if (result.eventPackagePaymentConf != null) {
            for (ViewVNPaymentConf paymentConf : result.eventPackagePaymentConf) {
                dataList.add(toPaymentConfMap(paymentConf, rate));
            }
        }
        if (result.subscriptionConf != null) {
            for (ViewVNPaymentConf paymentConf : result.subscriptionConf) {
                dataList.add(toPaymentConfMap(paymentConf, rate));
            }
        }
        */
        return dataList;
    }

    private void setVnName(ViewVNPaymentConf conf) {
        String name = ItemTools.instance.getItemName(conf.gid);
        if (name != null) {
            conf.name = name;
        }
    }

    public Map<String, Object> toPaymentConfMap(ViewVNPaymentConf conf, double rate, boolean needPrice) {
        Map<String, Object> rmap = new HashMap<String, Object>();
        rmap.put("sku", String.valueOf(conf.gid));
        rmap.put("dollar_price", conf.price);
        double price = conf.price * rate;
        String priceStr = String.valueOf(((int) price) / 1000 * 1000);
        rmap.put("price", priceStr);
        String paymentName;
        if (StringUtils.isEmpty(conf.name)) {
            paymentName = rmap.get("price") + "VND";
        } else {
            paymentName = conf.name;
            if (needPrice) {
                paymentName += " " + rmap.get("price") + "VND";
            }
        }
        rmap.put("name", paymentName);
        rmap.put("icon", ConstantConfig.vn_icon_url + "/" + ItemTools.instance.getItemIconName(conf.gid));
        if (conf.rewards != null) {
            List<Map<String, Integer>> rewards = conf.rewards;
            List<Map<String, Object>> resList = new ArrayList<Map<String, Object>>();
            for (Map<String, Integer> m : rewards) {
                Map<String, Object> newMap = new HashMap<String, Object>();
                newMap.putAll(m);
                String name = ItemTools.instance.getItemName(m.get("id"), m.get("level"));
                newMap.put("name", name);
                newMap.put("icon", ConstantConfig.vn_icon_url + "/" + ItemTools.instance.getItemIconName(m.get("id")));
                resList.add(newMap);
            }
            rmap.put("rwd", resList);
        }

        return rmap;

    }

    public Map<String, Object> payment(Map<String, Object> params) {
        com.camelgames.PaymentDelivery.requireExternal();
        Map<String, Object> result = new HashMap<>();
        Double rate = getExchangeRate("VN");
        if (rate == null || rate < 20000) {
            LoggerService.error("payment error, get vn exchange rate ={} <{} payment={} ", rate, 20000, JsonUtils.toString(params));
            result.put("msg", "the rate error");
            result.put("code", 1);
            return result;
        }

        result.put("traceId", params.get("traceId"));
        String merchant = (String) params.get("merchant");
        long playerId = Long.parseLong((String) params.get("playerId"));
        int timestamp = (Integer) params.get("timestamp");
        Double vn_amount = Double.valueOf(String.valueOf(params.get("amount")));
        Double amount = 0d;
        if (params.containsKey("dollar_price")) {
            amount = (Double) Double.valueOf(String.valueOf(params.get("dollar_price")));
            if (Math.abs(vn_amount / rate - amount) > 0.5f) {
                LoggerService.error("payment error, the amount not match rate={} vn_amount={} Difference ={} payment={} ", rate, vn_amount, Math.abs(vn_amount / rate - amount), JsonUtils.toString(params));
                result.put("msg", "verify amount not match");
                result.put("code", 1);
                return result;
            }
        } else {
            amount = Double.valueOf(formatNumberToString(vn_amount / rate));

        }
        String currency = (String) params.get("currency");
        String paymentType = (String) params.get("paymentType");
        String orderId = (String) params.get("orderId");
        String sku = (String) params.get("sku");
        String sign = (String) params.get("sign");
        String localsign = MD5Util.md5Hex(merchant + orderId + String.valueOf(params.get("amount")) + currency + paymentType + timestamp + ConstantConfig.vn_payment_key);
        if (!StringUtils.equals(localsign, sign)) {
            result.put("msg", "verify sign error");
            result.put("code", 1);
            return result;
        }
        if (PaymentService.instance.checkPaymentOrderExist(orderId)) {
            result.put("msg", "the order is exist");
            result.put("code", 1);
            return result;
        }

        UserData userData = PaymentService.instance.getUserInfo(playerId);
        if (userData == null) {
            result.put("msg", "user is not exist");
            result.put("code", 1);
            return result;
        }
        RPCVnPayment.Request request = new RPCVnPayment.Request();
        request.userId = userData.id;
        request.amount = amount;
        request.vnAmount = vn_amount;
        request.currency = currency;
        request.paymentType = paymentType;
        request.orderId = orderId;
        request.gId = Integer.parseInt(sku);
        request.sign = sign;
        request.merchant = merchant;
        request.timestamp = timestamp;
        request.traceId = (String) params.get("traceId");
        request.source = pay_source;
        request.rate = rate;
        try {
            RPCVnPayment.Response response = ServerUtility.call(userData.serverHost + ":" + userData.httpPort, request, RPCVnPayment.Response.class);
            LoggerService.debug("camel_google_vn pay payment from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id + " result:"
                    + response);
            if (response != null && response.success) {
                if (response.status == 1 || response.status == 2) {
                    result.put("code", 0);
                    return result;
                } else {
                    LoggerService.debug("camel_google_vn pay payment errror, server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id);
                    result.put("msg", response.errorText);
                    result.put("code", 1);
                    return result;
                }
            }
        } catch (Exception e) {
            LoggerService.error("camel_google_vn pay payment error, user=" + userData.id, e);
        }
        result.put("code", 1);
        result.put("msg", "Unknown error");
        return result;
    }

    public void addpaymentLog(Map<String, Object> params, int status) {
        Double rate = getExchangeRate("VN");
        if (rate == null || rate < 20000) {
            LoggerService.error("payment error, get vn exchange rate ={} <{} payment={} ", rate, 20000, JsonUtils.toString(params));
            return;
        }
        String traceId = (String) params.get("traceId");
        String merchant = (String) params.get("merchant");
        long playerId = Long.parseLong((String) params.get("playerId"));
        int timestamp = (Integer) params.get("timestamp");
        Double vn_amount = Double.valueOf(String.valueOf(params.get("amount")));
        Double amount = 0d;
        if (params.containsKey("dollar_price")) {
            amount = (Double) Double.valueOf(String.valueOf(params.get("dollar_price")));
        } else {
            amount = Double.valueOf(formatNumberToString(vn_amount / rate));

        }
        String currency = (String) params.get("currency");
        String paymentType = (String) params.get("paymentType");
        String orderId = (String) params.get("orderId");
        long gid = Integer.parseInt((String) params.get("sku"));
        String sign = (String) params.get("sign");
        dbTool.getJdbcTemplate().update(
                "insert into  vn_payment_log (time,user_id,gid,order_id,amount,vn_amount,currency,payment_type,merchant,request_time,trace_id,status,sign) values (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                new Object[]{System.currentTimeMillis(), playerId, gid, orderId, amount, vn_amount, currency, paymentType, merchant, timestamp, traceId, status, sign});
    }

    private Double getExchangeRate(String countryCode) {
        Double rate = (Double) dbTool.getJdbcTemplate().query("select * from currency_exchange_rate where country=? order by id desc limit 1", new Object[]{countryCode}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getDouble("rate");
                } else {
                    return null;
                }
            }
        });
        return rate;

    }

    public static String formatNumberToString(Object obj) {
        DecimalFormat format = new DecimalFormat("######0.##");
        return format.format(obj);
    }


    //------------------------------------------------------------以下为越南upay支付渠道--------------------------------------------------------------------------


    public Map<String, Object> queryUpayProducts(Map<String, Object> params) {
        com.camelgames.PaymentDelivery.requireExternal();
        Map<String, Object> vnUpayProductMap = new HashMap<>();
        vnUpayProductMap.put("traceId", params.get("traceId"));
        String merchant = (String) params.get("merchant");

        if (merchant == null || "null".equalsIgnoreCase(merchant)) {
            merchant = "";
        }
        long playerId = Long.parseLong((String) params.get("playerId"));
        int timestamp = (Integer) params.get("timestamp");
        String country = (String) params.get("country");
        String sign = (String) params.get("sign");
        String signStr = merchant + playerId + country + timestamp + ConstantConfig.vn_upay_sec_key;
        String localsign = MD5Util.md5Hex(signStr);
        if (!StringUtils.equals(localsign, sign)) {
            vnUpayProductMap.put("msg", "verify sign error");
            vnUpayProductMap.put("code", 1);
            LoggerService.error("signStr = {}, our = {}, sign = {}", signStr, localsign, sign);
            return vnUpayProductMap;
        }
        UserData userData = PaymentService.instance.getUserInfo(playerId);
        if (userData == null) {
            vnUpayProductMap.put("msg", "user is not exist");
            vnUpayProductMap.put("code", 1);
            return vnUpayProductMap;
        }
        RPCVNUpayGetPaymentItems.Request request = new RPCVNUpayGetPaymentItems.Request();
        request.userId = userData.id;
        try {
            RPCVNUpayGetPaymentItems.Response response = ServerUtility.call(userData.serverHost + ":" + userData.httpPort, request,
                    RPCVNUpayGetPaymentItems.Response.class);
            if (response != null && response.success) {
                List<Map<String, Object>> menuMap = parseVnUpayProducts(response);
                vnUpayProductMap.put("code", 0);
                vnUpayProductMap.put("data", menuMap);
                LoggerService.debug("camel_vn_upay pay get product success, server:{},url:{}, serverHttpPort:{},userId:{},menuMapSize:{}",
                        userData.serverId, userData.serverHost, userData.httpPort, userData.id, menuMap.size());
                return vnUpayProductMap;
            } else {
                LoggerService.error("camel_vn_upay pay get product error, result error user=" + userData.id + " result:" + response.toString());
            }
        } catch (Exception e) {
            LoggerService.error("camel_vn_upay pay get product error pay server http call gameserver error, userId={}", userData.id, e);
        }
        vnUpayProductMap.put("code", 1);
        vnUpayProductMap.put("msg", "Unknown error");
        return vnUpayProductMap;
    }

    public Map<String, Object> upayPlaceOrder(Map<String, Object> params) {
        com.camelgames.PaymentDelivery.requireExternal();
        Map<String, Object> resultMap = new HashMap<>();
        Double rate = getExchangeRate("VN");
        if (rate == null || rate < 20000) {
            LoggerService.error("payment error, get vn exchange rate ={} <{} payment={} ", rate, 20000, JsonUtils.toString(params));
            resultMap.put("msg", "the rate error");
            resultMap.put("code", 1);
            return resultMap;
        }

        resultMap.put("traceId", params.get("traceId"));
        String merchant = (String) params.get("merchant");
        long playerId = Long.parseLong((String) params.get("playerId"));
        String payType = (String) params.get("payType");
        Integer sku = Integer.parseInt((String) params.get("sku"));
        String equipmentType = (String) params.get("equipmentType");
        int timestamp = (Integer) params.get("timestamp");
        String country = (String) params.get("country");
        String sign = (String) params.get("sign");
        if (merchant == null || "null".equalsIgnoreCase(merchant)) {
            merchant = "";
        }
        String signStr = merchant + playerId + country + timestamp + ConstantConfig.vn_upay_sec_key;
        String localsign = MD5Util.md5Hex(signStr);
        if (!StringUtils.equals(localsign, sign)) {
            LoggerService.error("placeOrder error,our = {},sign = {} ", localsign, sign);
            resultMap.put("msg", "place order the sign error");
            resultMap.put("code", 1);
            return resultMap;
        }

        VnUpayBuyItem buyItem = upayProducts.get(params.get("sku"));
        if (buyItem == null) {
            LoggerService.error("Product not exist, sku = {}, uid={}", sku, playerId);
            resultMap.put("msg", "memory cache Product not exist,plz refresh the menu first");
            resultMap.put("code", 1);
            return resultMap;
        }

        VnUpayOrder vnUpayOrder = new VnUpayOrder();
        vnUpayOrder.setVnAmount(buyItem.getPrice());
        vnUpayOrder.setAmount(buyItem.getDollarPrice());
        vnUpayOrder.setUserId(playerId);
        vnUpayOrder.setGid(sku);
        vnUpayOrder.setCreateTime(Time.nowLong());

        //下单时渠道
        vnUpayOrder.setPaymentChannel(payType);

        vnUpayOrder.setFeePointStr(vnUpayOrder.getGid() == 67174411 ? ConstantConfig.vn_upay_card_fee_point : ConstantConfig.vn_upay_banking_or_momo_fee_point);

        vnUpayOrder = dbTool.save(vnUpayOrder);

        if (StringUtils.equals(vnUpayOrder.getFeePointStr(), ConstantConfig.vn_upay_card_fee_point)) {
            resultMap.put("appGoodsKey", vnUpayOrder.getFeePointStr());
            resultMap.put("chKey", payType);
            resultMap.put("uid", playerId);
        } else {
            resultMap.put("issuerID", vnUpayOrder.getGid());
            resultMap.put("appGoodsKey", vnUpayOrder.getFeePointStr());
            resultMap.put("payType", payType);
            resultMap.put("userName", playerId);
            resultMap.put("txnAmount", vnUpayOrder.getVnAmount());
        }

        resultMap.put("appKey", ConstantConfig.vn_upay_app);
        resultMap.put("cpOrderId", vnUpayOrder.getId());
        resultMap.put("countryName", country);
        resultMap.put("equipmentType", equipmentType);

        return resultMap;
    }

    private List<Map<String, Object>> parseVnUpayProducts(RPCVNUpayGetPaymentItems.Response result) {
        List<Map<String, Object>> dataList = new ArrayList<>();
        Double rate = getExchangeRate("VN");
        if (rate == null || rate < 20000) {
            LoggerService.error("get vn exchange rate ={} <{} return null products", rate, 20000);
            return dataList;
        }
        if (result.mojoPaymentConf != null) {
            int mojoGid = result.mojoChargeGid;
            Map<String, Object> cardChargeMenu = addCardCharge(mojoGid, result.rate);
            dataList.add(cardChargeMenu);
            if (!upayProducts.containsKey(String.valueOf(mojoGid))) {
                upayProducts.put(String.valueOf(mojoGid), new VnUpayBuyItem(String.valueOf(mojoGid), 200000, 0));
            }
            for (ViewVNPaymentConf paymentConf : result.mojoPaymentConf) {
                paymentConf.name = "vàng(" + paymentConf.mojo + ")";
                Map<String, Object> menuObj = toVnUpayMenuMap(paymentConf, rate, true);
                dataList.add(menuObj);
                if (!upayProducts.containsKey(String.valueOf(paymentConf.gid))) {
                    upayProducts.put(String.valueOf(paymentConf.gid), new VnUpayBuyItem(String.valueOf(paymentConf.gid), Integer.parseInt(String.valueOf(menuObj.get(
                            "price"))), paymentConf.price));
                }
            }
        }

        if (result.monthCardConf != null) {
            setVnName(result.monthCardConf);
            if (StringUtils.isEmpty(result.monthCardConf.name)) {
                //针对名称不存在的支付项不在网站执行售卖,以下各部分均执行此类操作
                result.monthCardConf.name = "n" + result.monthCardConf.gid;
                LoggerService.error("monthCardConf Need translate : gid={}", result.monthCardConf.gid);
            } else {
                Map<String, Object> menuObj = toVnUpayMenuMap(result.monthCardConf, rate, true);
                dataList.add(menuObj);
                if (!upayProducts.containsKey(String.valueOf(result.monthCardConf.gid))) {
                    upayProducts.put(String.valueOf(result.monthCardConf.gid), new VnUpayBuyItem(String.valueOf(result.monthCardConf.gid), Integer.parseInt(String.valueOf(menuObj.get(
                            "price"))), result.monthCardConf.price));
                }
            }
        }
        if (result.fundConf != null) {
            setVnName(result.fundConf);
            if (StringUtils.isEmpty(result.fundConf.name)) {
                result.monthCardConf.name = "n" + result.fundConf.gid;
                LoggerService.error("fundConf Need translate : gid={}", result.monthCardConf.gid);
            } else {
                Map<String, Object> menuObj = toVnUpayMenuMap(result.fundConf, rate, true);
                dataList.add(menuObj);
                if (!upayProducts.containsKey(String.valueOf(result.fundConf.gid))) {
                    upayProducts.put(String.valueOf(result.fundConf.gid), new VnUpayBuyItem(String.valueOf(result.fundConf.gid), Integer.parseInt(String.valueOf(menuObj.get(
                            "price"))), result.fundConf.price));
                }
            }
        }

        if (result.fadeCardConf != null) {
            for (ViewVNPaymentConf paymentConf : result.fadeCardConf) {
                setVnName(paymentConf);

                if (StringUtils.isEmpty(paymentConf.name)) {
                    paymentConf.name = "n" + paymentConf.gid;
                    LoggerService.error("fadeCardConf Need translate : gid={}", paymentConf.gid);
                    // 名字不存在不再显示这个礼包了
                    continue;
                }
                Map<String, Object> menuObj = toVnUpayMenuMap(paymentConf, rate, true);
                dataList.add(menuObj);
                if (!upayProducts.containsKey(String.valueOf(paymentConf.gid))) {
                    upayProducts.put(String.valueOf(paymentConf.gid), new VnUpayBuyItem(String.valueOf(paymentConf.gid),
                            Integer.parseInt(String.valueOf(menuObj.get("price"))), paymentConf.price));
                }
            }
        }
        if (result.weekCard != null) {
            for (ViewVNPaymentConf paymentConf : result.weekCard) {
                setVnName(paymentConf);
                if (StringUtils.isEmpty(paymentConf.name)) {
                    paymentConf.name = "n" + paymentConf.gid;
                    LoggerService.error("weekCard paymentConf Need translate : gid={}", paymentConf.gid);
                    // 名字不存在运营要求不再显示这个礼包了
                    continue;
                }
                Map<String, Object> menuObj = toVnUpayMenuMap(paymentConf, rate, true);
                dataList.add(menuObj);
                if (!upayProducts.containsKey(String.valueOf(paymentConf.gid))) {
                    upayProducts.put(String.valueOf(paymentConf.gid), new VnUpayBuyItem(String.valueOf(paymentConf.gid),
                            Integer.parseInt(String.valueOf(menuObj.get("price"))), paymentConf.price));
                }
            }
        }

        if (result.packagePaymentConf != null) {
            for (ViewVNPaymentConf paymentConf : result.packagePaymentConf) {
                Map<String, Object> menuObj = toVnUpayMenuMap(paymentConf, rate, true);
                dataList.add(menuObj);
                if (!upayProducts.containsKey(String.valueOf(paymentConf.gid))) {
                    upayProducts.put(String.valueOf(paymentConf.gid), new VnUpayBuyItem(String.valueOf(paymentConf.gid),
                            Integer.parseInt(String.valueOf(menuObj.get("price"))), paymentConf.price));
                }
            }
        }

        return dataList;
    }

    public Map<String, Object> toVnUpayMenuMap(ViewVNPaymentConf conf, double rate, boolean needPrice) {
        Map<String, Object> rmap = new HashMap<String, Object>();

        rmap.put("sku", String.valueOf(conf.gid));
        int exchangePrice = (int) (10000 / conf.price);
        double price = conf.price * rate;
        String priceStr = String.valueOf(((int) price) / 1000 * 1000);
        String paymentName;
        rmap.put("price", priceStr);
        if (conf.gid == 67174411 || conf.gid == 67174413) {
            rmap.put("card_charge", "1");
            //rmap.put("exchange_rate", conf.price);
            paymentName = "10 000 VND = " + exchangePrice + " Vàng";
            rmap.put("price", "0");
        } else {
            rmap.put("card_charge", "0");
            if (StringUtils.isEmpty(conf.name)) {
                paymentName = rmap.get("price") + "VND";
            } else {
                paymentName = conf.name;
                //LoggerService.error("conf.gid={}, name = {}, ", conf.gid, conf.name);
                if (needPrice) {
                    paymentName += " " + rmap.get("price") + "VND";
                }
            }
        }

        rmap.put("name", paymentName);

        rmap.put("icon", ConstantConfig.vn_upay_icon_url + "/" + ItemTools.instance.getItemIconName(conf.gid));
        if (conf.rewards != null) {
            List<Map<String, Integer>> rewards = conf.rewards;
            List<Map<String, Object>> resList = new ArrayList<Map<String, Object>>();
            for (Map<String, Integer> m : rewards) {
                Map<String, Object> newMap = new HashMap<String, Object>();
                newMap.putAll(m);
                String name = ItemTools.instance.getItemName(m.get("id"), m.get("level"));
                newMap.put("name", name);
                newMap.put("icon", ConstantConfig.vn_upay_icon_url + "/" + ItemTools.instance.getItemIconName(m.get("id")));
                resList.add(newMap);
            }
            rmap.put("rwd", resList);
        }

        return rmap;
    }

    public Map<String, Object> addCardCharge(int mojoGid, double rate) {
        Map<String, Object> rmap = new HashMap<String, Object>();
        int exchangePrice = (int) (10000 / rate);

        rmap.put("sku", String.valueOf(mojoGid));
        String paymentName;
        rmap.put("card_charge", "1");
        paymentName = "10 000 VND = " + exchangePrice + " Vàng";
        rmap.put("price", "0");

        rmap.put("name", paymentName);

        rmap.put("icon", ConstantConfig.vn_upay_icon_url + "/" + ItemTools.instance.getItemIconName(mojoGid));
        List<Map<String, Object>> resList = Lists.newArrayList();
        rmap.put("rwd", resList);

        return rmap;
    }

    public boolean vnUpayPayment(Map<String, String> params) {
        com.camelgames.PaymentDelivery.requireExternal();
        String upayCallbackParams = JsonUtils.toString(params);
        LoggerService.debug("begin upay callback deal , upayCallBackParams={}", upayCallbackParams);
        String traceId = params.get("tradeId");
        int vnAmount = Integer.parseInt(String.valueOf(params.get("amount")));
        String placeOrderId = params.get("cpOrderId");
        String paymentChannel = params.get("uid");
        String area = params.get("area");

        paymentChannel += StringUtils.isNotEmpty(area) ? area : "";

        //检查下单信息中是不是有
        VnUpayOrder vnUpayOrder = getVnPayOrderById(placeOrderId);
        if (vnUpayOrder == null) {
            LoggerService.error("cp not found order,callback str:{}", upayCallbackParams);
            //设置参数用来保存
            vnUpayOrder.setOtherStatus("No found callback orderId :" + placeOrderId);
            dbTool.update(vnUpayOrder);
            return true;
        }

        //设置参数用来保存
        vnUpayOrder.setUpayCallbackParams(upayCallbackParams);

        //更新为真实的支付渠道
        if (!StringUtils.equals(paymentChannel, vnUpayOrder.getPaymentChannel())) {
            LoggerService.debug("vn upay update payChannel from {} to {}", vnUpayOrder.getPaymentChannel(), paymentChannel);
            vnUpayOrder.setPaymentChannel(paymentChannel);
        }

        // 保存日志用
        params.put("sku", String.valueOf(vnUpayOrder.getGid()));

        //检查是不是重复回调，重复回调的时候让回调方停止，还是返回回调成功
        if (vnUpayOrder.getStatus() == ConstantConfig.VnUPayOrderState.Callbacked.id()) {
            LoggerService.error("this vn order is exchanged:{}", placeOrderId);

            //设置参数用来保存
            vnUpayOrder.setOtherStatus("repeated callback,cpOrder id is " + vnUpayOrder.getId());
            vnUpayOrder.setCallbackTime(Time.nowLong());
            dbTool.update(vnUpayOrder);
            //已经兑换订单返回消费成功
            return true;
        }

        //检查是不是对方订单中的状态是成功支付的状态
        String result = params.get("result");
        if (!StringUtils.equals("200", result)) {
            LoggerService.error("callback params result is :{}", vnAmount, vnUpayOrder.getAmount() * 100);
            //设置参数用来保存
            vnUpayOrder.setOtherStatus("callback result is not 200, is " + result + ",cpOrderId is " + vnUpayOrder.getId());
            dbTool.update(vnUpayOrder);
            return true;
        }

        //针对定额支付的类型做下单金额的验证
        if (StringUtils.equals(ConstantConfig.vn_upay_banking_or_momo_fee_point, vnUpayOrder.getFeePointStr())) {
            if (vnUpayOrder.getVnAmount() * 100 != vnAmount) {
                LoggerService.error("vn amount is less than place order amount , vn_amount:{}, order amount:{}", vnAmount, vnUpayOrder.getAmount() * 100);
                //设置参数用来保存
                vnUpayOrder.setOtherStatus("bank/momo amout not correct,cpOrderId is " + vnUpayOrder.getId());
                dbTool.update(vnUpayOrder);
                return true;
            }
            //转换为越南盾
            vnAmount = vnAmount / 100;
        } else {
            Double rate = getExchangeRate("VN");
            if (rate == null) {
                rate = 22500D;
            }
            //转换为越南盾
            vnAmount = vnAmount / 100;
            Double dollarAmount = Double.valueOf(formatNumberToString(vnAmount / rate));
            vnUpayOrder.setAmount(dollarAmount.floatValue());
            vnUpayOrder.setVnAmount(vnAmount);
            dbTool.update(vnUpayOrder);
        }

        long playerId = vnUpayOrder.getUserId();

        //针对用户去对应的游戏服执行调用
        UserData userData = PaymentService.instance.getUserInfo(playerId);
        if (userData == null) {
            //设置参数用来保存
            vnUpayOrder.setOtherStatus("userData id is not correct");
            dbTool.update(vnUpayOrder);
            LoggerService.error("vn upay ， gameserver not found userData");
            return true;
        }


        RPCVnUPayToGame.Request request = new RPCVnUPayToGame.Request();
        request.userId = userData.id;
        request.amount = Double.valueOf(vnUpayOrder.getAmount());
        request.vnAmount = vnAmount;
        request.currency = "vnd";
        //记录充值记录用
        request.paymentType = paymentChannel;
        request.orderId = traceId;
        request.gId = vnUpayOrder.getGid();
        request.merchant = "upay";
        request.timestamp = Time.nowInt();
        request.traceId = "vnUpayPayment";
        //记录payment_order中的来源
        request.source = paymentChannel;
        try {
            RPCVnUPayToGame.Response response = ServerUtility.call(userData.serverHost + ":" + userData.httpPort, request, RPCVnUPayToGame.Response.class);
            LoggerService.debug("vn upay callback upay pay payment from server server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id + " result:"
                    + response);
            if (response != null && response.success) {
                if (response.status == 1 || response.status == 2) {
                    //更新本地订单为发奖完成

                    vnUpayOrder.setCallbackTime(Time.nowLong());
                    vnUpayOrder.setStatus(ConstantConfig.VnUPayOrderState.Callbacked.id());
                    dbTool.update(vnUpayOrder);
                    //记录日志
                    VNService.instance.addUpayPaymentLog(params, userData.id, 1);
                    return true;
                } else {
                    LoggerService.debug("vn upay callback upay pay payment errror, server=" + userData.serverId + ",url=" + userData.serverHost + ":" + userData.httpPort + " user=" + userData.id);
                    LoggerService.error("vn upay callback cp charge error:{}", response.errorText);
                    //设置参数用来保存
                    vnUpayOrder.setOtherStatus("gameserver exchange error");
                    dbTool.update(vnUpayOrder);

                    //记录日志
                    VNService.instance.addUpayPaymentLog(params, userData.id, 0);
                    return false;
                }
            }
        } catch (Exception e) {
            LoggerService.error("vn upay callback pay payment error, user=" + userData.id, e);
        }

        LoggerService.error("vn upay callback cp charge error : Unknown error");
        return false;
    }

    public VnUpayOrder getVnPayOrderById(String cpORderId) {

        String sql = "select * from " + VnUpayOrder.EntryTableName + " where id = ?";
        VnUpayOrder vnUpayOrder = (VnUpayOrder) dbTool.getJdbcTemplate().query(sql, new Object[]{cpORderId},
                new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            long id = rs.getLong("id");
                            long userId = rs.getInt("user_id");
                            int gid = rs.getInt("gid");
                            float amount = rs.getFloat("amount");
                            int vnAmount = rs.getInt("vn_amount");
                            long createTime = rs.getLong("create_time");
                            int status = rs.getInt("status");
                            String feePointStr = rs.getString("fee_point_str");
                            return new VnUpayOrder(id, userId, gid, amount, vnAmount, feePointStr, createTime, status);
                        }
                        return null;
                    }
                });
        return vnUpayOrder;
    }

    public void addUpayPaymentLog(Map<String, String> params, Long userId, int status) {
        Double rate = getExchangeRate("VN");
        if (rate == null || rate < 20000) {
            LoggerService.error("payment error, get vn exchange rate ={} <{} payment={} ", rate, 20000, JsonUtils.toString(params));
            return;
        }
        String traceId = params.get("tradeId");
        String merchant = "upay";
        long playerId = userId;
        String timestampStr = params.get("ts");
        Long timestamp = Long.valueOf(timestampStr);
        double timestampDouble = timestamp / 1000d;
        int timestampInt = (int) timestampDouble;
        Double vn_amount = Double.valueOf(String.valueOf(params.get("amount"))) / 100D;
        Double amount = 0d;
        if (params.containsKey("dollar_price")) {
            amount = Double.valueOf(String.valueOf(params.get("dollar_price")));
        } else {
            //此值可能略有偏差
            amount = Double.valueOf(formatNumberToString(vn_amount / rate));

        }
        String currency = "vnd";
        String paymentType = params.get("uid");
        String orderId = params.get("cpOrderId");
        long gid = Integer.parseInt(params.get("sku"));
        String sign = params.get("sign");
        dbTool.getJdbcTemplate().update(
                "insert into  vn_payment_log (time,user_id,gid,order_id,amount,vn_amount,currency,payment_type,merchant,request_time,trace_id,status,sign) values (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                new Object[]{System.currentTimeMillis(), playerId, gid, orderId, amount, vn_amount, currency, paymentType, merchant, timestampInt, traceId, status, sign});
    }


}
