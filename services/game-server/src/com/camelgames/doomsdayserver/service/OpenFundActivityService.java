package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.configs.PaymentConf;
import com.camelgames.doomsdayserver.gameplay13885.OpeningEventLedger;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.OpenFundActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenFundActivityConf.OpenFundActivityRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenFundActivity;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenFundActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class OpenFundActivityService {

    public static OpenFundActivityService instance;

    protected GameStorageManager storageManager;

    public OpenFundActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    private JdbcTemplate db() {
        return storageManager.getDbTool().getJdbcTemplate();
    }

    private static final RowMapper FUND = (rs, index) -> {
        UserOpenFundActivity fund = new UserOpenFundActivity();
        fund.processRow(rs);
        return fund;
    };

    public List<UserOpenFundActivity> findFunds(long userId) {
        return db().query("SELECT * FROM user_open_fund_activity WHERE user_id=?", new Object[]{userId}, FUND);
    }

    private UserOpenFundActivity current(long uid, OpenFundActivityConf act, boolean lock) {
        JdbcTemplate jdbc = lock ? OpeningEventLedger.transaction(uid) : db();
        List<UserOpenFundActivity> rows = jdbc.query(
                "SELECT * FROM user_open_fund_activity WHERE user_id=? AND activity_id=?" + (lock ? " FOR UPDATE" : ""),
                new Object[]{uid, act.getId()}, FUND);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Paid benefits survive withdrawal. Unpaid offers must still be in the live catalog. */
    public OpenFundActivityConf terms(long uid) {
        if (db().queryForInt("SELECT EXISTS(SELECT 1 FROM user_open_fund_activity WHERE user_id=? AND activity_id<=0"
                + " AND (gid>0 OR LENGTH(levels)>0)) OR EXISTS(SELECT 1 FROM payment_record"
                + " WHERE user_id=? AND type=3 AND COALESCE(package_activity,0)<=0)",new Object[]{uid,uid})!=0) return null;
        List<OpenFundActivityConf> paid = db().query(
                "SELECT t.* FROM opening_fund_terms t JOIN opening_event_order e ON t.order_pk=e.order_pk"
                + " AND e.activity_id=t.activity_id AND e.user_id=t.user_id AND e.paid_at IS NOT NULL"
                + " WHERE t.user_id=? AND t.begin_sec<=? AND t.end_sec>?",
                new Object[]{uid,Time.nowInt(),Time.nowInt()},(RowMapper)(rs,i)->{
                    long id=rs.getLong("activity_id");
                    int start=rs.getInt("begin_sec"),end=rs.getInt("end_sec");
                    String xml=rs.getString("config_xml");
                    try {
                        return new OpenFundActivityConf(com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf.snapshot(
                                id,com.camelgames.doomsdayserver.GameEnums.ActivityType.OpenFund,start,end,xml));
                    } catch (RuntimeException invalid) {
                        LoggerService.error("Invalid fund terms, review period {}",id);
                        return null;
                    }
                });
        if (paid.size()>1) return null;
        return paid.isEmpty() ? OpenFundActivityManager.instance.getCurrConf() : paid.get(0);
    }

    public static boolean matchesFundChannel(int gid, String order, String record) {
        if (order == null || order.isEmpty() || record == null || record.isEmpty()) return false;
        PaymentConfManager manager = PaymentConfManager.instance;
        PaymentConf product = manager.getFundConfByChannel(order);
        // getPaymentChannel falls back to Google for unknown channels. Never rely on that fallback as proof.
        if (product == null || product.getGid() != gid || !order.equals(product.getPaymentChannel())) return false;
        if (order.equals(record)) return true;
        return com.camelgames.ChannelUtil.isMaJiaChannel(order)
                && (com.camelgames.ChannelUtil.isMaJiaChannel(record) || com.camelgames.ChannelUtil.isCNGoogleClient(record))
                && order.equals(manager.getPaymentChannel(record));
    }

    public static String resolveRecordChannel(UserInfo user, PaymentOrder order) {
        if (user == null || order == null) return null;
        PaymentConf conf = PaymentConfManager.instance.getPaymentConf(order.getConfKey());
        if (conf == null) return null;
        String recordChannel = com.camelgames.ChannelUtil.isMaJiaChannel(order.getPaymentChannel())
                ? user.getLoginChannel() : conf.getPaymentChannel();
        return matchesFundChannel(order.getGid(), order.getPaymentChannel(), recordChannel) ? recordChannel : null;
    }

    private boolean purchased(UserOpenFundActivity fund, OpenFundActivityConf act) {
        if (fund == null || fund.getGid() <= 0 || !PaymentConfManager.instance.getFundGids().contains(fund.getGid())) {
            return false;
        }
        // Match the read-only audit. Never infer a period from a PID, a zero period or a lone order.
        // Historical GM (-3) orders stay unchanged for review, including all existing claim bits.
        if (act.getId()<=0 || fund.getActivityId()!=act.getId()) return false;
        List<java.util.Map<String,Object>> proofs=db().queryForList(
                "SELECT p.id,p.source,p.ammount,p.payment_channel AS order_channel,r.payment_channel AS record_channel"
                + " FROM payment_order p"
                + " JOIN opening_event_order e ON e.order_pk=p.id AND e.user_id=p.user_id AND e.gid=p.gid"
                + " JOIN opening_fund_terms t ON t.order_pk=p.id AND t.user_id=p.user_id AND t.activity_id=e.activity_id"
                + " JOIN opening_fund_receipt f ON f.order_pk=p.id AND BINARY f.source=BINARY p.source AND f.source_order=BINARY p.source_order_id"
                + " JOIN opening_channel_receipt h ON h.order_pk=p.id AND h.source=BINARY p.source AND h.source_order=BINARY p.source_order_id"
                + " JOIN payment_record r ON r.user_id=p.user_id AND r.gid=p.gid AND r.type=p.payment_type AND r.package_activity=e.activity_id"
                + " AND BINARY r.game_order_id=BINARY p.order_id AND BINARY r.source=BINARY p.source"
                + " AND BINARY r.source_order_id=BINARY p.source_order_id"
                + " WHERE p.user_id=? AND p.gid=? AND p.payment_type=? AND e.activity_id=? AND e.paid_at>0"
                + " AND t.begin_sec=? AND t.end_sec=? AND p.create_time>=1000*t.begin_sec AND p.create_time<1000*t.end_sec"
                + " AND LENGTH(TRIM(p.source_order_id))>0 AND LENGTH(TRIM(p.order_id))>0"
                + " AND (SELECT COUNT(*) FROM payment_order x WHERE x.order_id=p.order_id OR x.source_order_id=p.source_order_id)=1"
                + " AND (SELECT COUNT(*) FROM payment_record x WHERE x.game_order_id=p.order_id OR x.source_order_id=p.source_order_id)=1"
                + " AND (SELECT COUNT(*) FROM payment_record x WHERE x.user_id=p.user_id AND x.type=3"
                + " AND (COALESCE(x.package_activity,0)=0 OR x.package_activity=e.activity_id))=1"
                + " AND NOT EXISTS(SELECT 1 FROM payment_order x LEFT JOIN opening_event_order y ON y.order_pk=x.id"
                + " WHERE x.user_id=p.user_id AND x.payment_type=3 AND x.id<>p.id AND x.status<>0"
                + " AND (COALESCE(y.activity_id,0)=0 OR y.user_id<>x.user_id OR y.gid<>x.gid OR y.activity_id=e.activity_id))"
                + " AND ((p.status=3 AND BINARY p.source='giftcard' AND BINARY t.purchase_kind='gift')"
                + " OR (p.status=3 AND ? AND BINARY p.source='sandbox_test' AND BINARY t.purchase_kind='local')"
                + " OR (BINARY p.source IN ('google','app_store','onestore','amazon','appgallery','cnalipay','wechatpay','taiqi','douyin_pay','payflame')"
                + " AND ((p.status=2 AND BINARY t.purchase_kind='store') OR (p.status=3 AND ? AND BINARY t.purchase_kind='store-test'))))",
                new Object[]{fund.getUserId(),fund.getGid(),PaymentType.fund.id(),act.getId(),act.getBase().getBeginTime(),
                        act.getBase().getEndTime(),com.camelgames.PaymentDelivery.local(),com.camelgames.PaymentDelivery.local()});
        if (proofs.size()!=1) return false;
        java.util.Map<String,Object> proof=proofs.get(0);
        if (!matchesFundChannel(fund.getGid(), (String) proof.get("order_channel"), (String) proof.get("record_channel")))
            return false;
        if ("giftcard".equals(proof.get("source")) && storageManager.getActivityDBTool().getJdbcTemplate().queryForInt(
                "SELECT COUNT(*) FROM opening_gift_debit WHERE server_id=? AND order_pk=? AND user_id=?"
                + " AND amount=ROUND(?,2) AND amount>0 AND refunded=0",
                new Object[]{com.camelgames.doomsdayserver.configs.ConstantConfig.server_id,proof.get("id"),
                        fund.getUserId(),proof.get("ammount")})!=1) return false;
        List<Integer> claims=db().queryForList("SELECT tier FROM opening_event_claim WHERE user_id=? AND activity_id=? AND reward_kind='fund'",
                new Object[]{fund.getUserId(),act.getId()},Integer.class);
        return fund.getLevels().equals(new java.util.HashSet<Integer>(claims));
    }

    public UserOpenFundActivity findFund(long userId) {
        OpenFundActivityConf act = terms(userId);
        if (act == null) return null;
        UserOpenFundActivity fund = current(userId, act, false);
        return fund != null && (fund.getGid() == 0 || purchased(fund, act)) ? fund : null;
    }

    // An unpersisted preview is anchored to account creation, never to the current request.
    public UserOpenFundActivity available(UserInfo user) {
        OpenFundActivityConf act = terms(user.getId());
        if (act == null) return null;
        UserOpenFundActivity fund = current(user.getId(), act, false);
        if (fund != null && fund.getGid() > 0) return purchased(fund, act) ? fund : null;
        if (OpenFundActivityManager.instance.getActByCreateTime(user.getCreateTime()) == null) return null;
        if (fund == null) {
            fund = new UserOpenFundActivity();
            fund.setUserId(user.getId());
            fund.setActivityId(act.getId());
            fund.setEnterTime(Math.max(user.getCreateTime(), act.getBase().getBeginTime()) * 1000L);
        }
        return fund.getEnterTime() <= Time.nowLong() && Time.nowLong() < purchaseEnd(user, fund, act) ? fund : null;
    }

    public long purchaseEnd(UserInfo user, UserOpenFundActivity fund, OpenFundActivityConf act) {
        return Math.min(act.getBase().getEndTime()*1000L, Math.min(user.getCreateTime()*1000L + 7L*Time.Day,
                fund.getEnterTime() + act.getFinishHour()*Time.Hour));
    }

    public boolean canBuy(UserInfo user, int gid) {
        PaymentConf config = PaymentConfManager.instance.getFundConfByChannel(user.getLoginChannel());
        UserOpenFundActivity fund = available(user);
        return config != null && config.getGid() == gid && fund != null && fund.getGid() == 0;
    }

    public void bindOrder(UserInfo user, PaymentOrder order) {
        Assertion.isTrue(order.getUserId() == user.getId() && order.getPaymentType() == PaymentType.fund
                && canBuy(user, order.getGid()), RPCErrorType.ErrorDataError, "Fund unavailable");
        UserOpenFundActivity fund = available(user);
        Assertion.isTrue(fund!=null && fund.getGid()==0,RPCErrorType.ErrorDataError,"Fund changed");
        OpeningEventLedger.transaction(user.getId()).update(
                "INSERT INTO user_open_fund_activity(user_id,activity_id,enter_time,gid,levels) VALUES(?,?,?,0,'')"
                + " ON DUPLICATE KEY UPDATE id=id", new Object[]{user.getId(), fund.getActivityId(), fund.getEnterTime()});
        OpenFundActivityConf active=OpenFundActivityManager.instance.getCurrConf();
        Assertion.isTrue(active!=null && active.getId()==fund.getActivityId(),RPCErrorType.ErrorDataError,"Fund changed");
        OpeningEventLedger.bind(order, fund.getActivityId());
        db().update("INSERT INTO opening_fund_terms(order_pk,user_id,activity_id,begin_sec,end_sec,config_xml) VALUES(?,?,?,?,?,?)",
                new Object[]{order.getId(),user.getId(),active.getId(),active.getBase().getBeginTime(),
                        active.getBase().getEndTime(),active.getBase().getXml().asXML()});
    }

    public boolean matchesOrder(UserInfo user, PaymentOrder order) {
        return matchesOrder(user, order, resolveRecordChannel(user, order));
    }

    public boolean matchesOrder(UserInfo user, PaymentOrder order, String recordChannel) {
        OpenFundActivityConf act = OpenFundActivityManager.instance.getCurrConf();
        return act != null && user != null && order != null && user.getId() == order.getUserId()
                && (order.getStatus() == 0 || order.getStatus() == 1)
                && matchesFundChannel(order.getGid(), order.getPaymentChannel(), recordChannel)
                && db().queryForInt("SELECT COUNT(*) FROM opening_event_order WHERE order_pk=? AND user_id=?"
                + " AND gid=? AND activity_id=? AND paid_at IS NULL",
                new Object[]{order.getId(), user.getId(), order.getGid(), act.getId()}) == 1;
    }

    public void reserveReceipt(UserInfo user, PaymentOrder order, String source, String receipt, String kind, String recordChannel) {
        JdbcTemplate jdbc = OpeningEventLedger.transaction(order.getUserId());
        Assertion.isTrue(order.getPaymentType() == PaymentType.fund && source != null && !source.isEmpty()
                && receipt != null && !receipt.isEmpty(), RPCErrorType.ErrorDataError, "Missing receipt");
        Assertion.isTrue(matchesFundChannel(order.getGid(), order.getPaymentChannel(), recordChannel),
                RPCErrorType.ErrorDataError, "Invalid fund channel");
        OpenFundActivityConf live = OpenFundActivityManager.instance.getCurrConf();
        Assertion.isTrue(live != null, RPCErrorType.ErrorDataError, "Inactive fund");
        UserOpenFundActivity owned = current(user.getId(),live,true);
        boolean internal = "gift".equals(kind) || "local".equals(kind) || AOZCoinPayService.isAOZPay(source);
        Assertion.isTrue(user.getId()==order.getUserId() && owned!=null && owned.getGid()==0
                && order.getCreateTime()>=Math.max(owned.getEnterTime(),Math.max(user.getCreateTime(),live.getBase().getBeginTime())*1000L)
                && order.getCreateTime()<=Time.nowLong() && order.getCreateTime()<purchaseEnd(user,owned,live)
                && (!internal || Time.nowLong()<purchaseEnd(user,owned,live)),
                RPCErrorType.ErrorDataError,"Fund already paid or expired");
        int reserved=jdbc.update("UPDATE opening_fund_terms SET purchase_kind=? WHERE order_pk=? AND activity_id=?"
                + " AND user_id=? AND purchase_kind IS NULL AND begin_sec=? AND end_sec=? AND BINARY config_xml=BINARY ?",
                new Object[]{kind,order.getId(),live.getId(),order.getUserId(),live.getBase().getBeginTime(),
                        live.getBase().getEndTime(),live.getBase().getXml().asXML()});
        Assertion.isTrue(reserved==1 && live==OpenFundActivityManager.instance.getCurrConf(),
                RPCErrorType.ErrorDataError,"Unverified or changed period");
        jdbc.update("INSERT INTO opening_fund_receipt(source_order,source,order_pk) VALUES(?,?,?)",
                new Object[]{receipt, source, order.getId()});
    }

    // A verified callback may arrive after the purchase window, but cannot attach to another period.
    public long settle(UserInfo user, PaymentOrder order, String recordChannel) {
        long uid = user.getId();
        OpenFundActivityConf act = OpenFundActivityManager.instance.getCurrConf();
        Assertion.isTrue(act != null && order.getUserId() == uid && order.getPaymentType() == PaymentType.fund
                && order.getStatus() == 1 && PaymentConfManager.instance.getFundGids().contains(order.getGid())
                && matchesFundChannel(order.getGid(), order.getPaymentChannel(), recordChannel),
                RPCErrorType.ErrorDataError, "Invalid fund receipt");
        UserOpenFundActivity fund = current(uid, act, true);
        Assertion.isTrue(fund != null && fund.getGid() == 0 && order.getCreateTime() >= fund.getEnterTime()
                && order.getCreateTime() >= Math.max(user.getCreateTime(), act.getBase().getBeginTime()) * 1000L
                && order.getCreateTime() <= Time.nowLong() && order.getCreateTime() < purchaseEnd(user, fund, act),
                RPCErrorType.ErrorDataError, "Invalid fund period");
        int matches = db().queryForInt("SELECT COUNT(*) FROM payment_order p JOIN opening_fund_receipt r"
                + " ON r.order_pk=p.id AND BINARY r.source=BINARY p.source AND r.source_order=BINARY p.source_order_id"
                + " WHERE p.id=? AND p.user_id=? AND p.gid=?"
                + " AND BINARY order_id=BINARY ? AND payment_type=? AND create_time=? AND status=1",
                new Object[]{order.getId(), uid, order.getGid(), order.getOrderId(), PaymentType.fund.id(), order.getCreateTime()});
        Assertion.isTrue(matches == 1, RPCErrorType.ErrorDataError, "Unverified fund order");
        Assertion.isTrue(act==OpenFundActivityManager.instance.getCurrConf(), RPCErrorType.ErrorDataError, "Inactive fund");
        OpeningEventLedger.settle(order, act.getId(), Time.nowLong());
        int rows = db().update("UPDATE user_open_fund_activity SET gid=? WHERE id=? AND gid=0",
                new Object[]{order.getGid(), fund.getId()});
        Assertion.isTrue(rows == 1, RPCErrorType.ErrorDataError, "Fund already settled");
        return act.getId();
    }

    public UserOpenFundActivity claim(UserInfo user, Integer level) {
        long uid = user.getId();
        OpenFundActivityConf act = terms(uid);
        Assertion.isTrue(act != null && level != null, RPCErrorType.ErrorDataError, "Invalid fund request");
        UserOpenFundActivity fund = current(uid, act, true);
        Assertion.isTrue(purchased(fund, act) && !fund.getLevels().contains(level),
                RPCErrorType.ErrorDataError, "Fund unavailable or already claimed");
        for (OpenFundActivityRewardConf conf : act.getRulesList()) {
            if (conf.getLevel() != level) continue;
            Assertion.isTrue(CityService.instance.getCityLevel(uid) >= level, RPCErrorType.ErrorDataError, "City level");
            OpeningEventLedger.reserve(uid, act.getId(), "fund", level);
            fund.addCityLevel(level);
            db().update("UPDATE user_open_fund_activity SET levels=? WHERE id=?",
                    new Object[]{GameUtility.convertListToString(fund.getLevels()), fund.getId()});
            Assertion.isTrue(RewardService.getInstance().giveRewards(user, conf.getReward()),
                    RPCErrorType.ErrorDataError, "Fund reward failed");
            return fund;
        }
        throw RPCExceptions.error(RPCErrorType.ErrorDataError);
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        UserOpenFundActivity fund = OpenFundActivityService.instance.findFund(userId);
        if (fund == null || fund.getGid() == 0)
            return list;
        OpenFundActivityConf currentAct = terms(userId);
        if (currentAct == null)
            return list;

        long size = 0;
        int cityLevel = CityService.instance.getCityLevel(userId);
        for (OpenFundActivityRewardConf conf : currentAct.getRulesList()) {
            if (!fund.getLevels().contains(conf.getLevel()) && cityLevel >= conf.getLevel()) {
                size += 1;
            }
        }
        list.add(fund.getActivityId());
        list.add(size);
        return list;
    }

}
