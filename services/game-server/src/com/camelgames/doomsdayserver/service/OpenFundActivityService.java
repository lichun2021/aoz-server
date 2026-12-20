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
        List<OpenFundActivityConf> paid = db().query(
                "SELECT t.* FROM opening_fund_terms t JOIN opening_event_order e ON t.order_pk=e.order_pk"
                + " AND e.activity_id=t.activity_id AND e.user_id=t.user_id AND e.paid_at IS NOT NULL"
                + " WHERE t.user_id=? AND t.begin_sec<=? AND t.end_sec>?",
                new Object[]{uid,Time.nowInt(),Time.nowInt()},(RowMapper)(rs,i)->new OpenFundActivityConf(
                    com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf.snapshot(rs.getLong("activity_id"),
                    com.camelgames.doomsdayserver.GameEnums.ActivityType.OpenFund,rs.getInt("begin_sec"),
                    rs.getInt("end_sec"),rs.getString("config_xml"))));
        if (paid.size()>1) return null;
        return paid.isEmpty() ? OpenFundActivityManager.instance.getCurrConf() : paid.get(0);
    }

    private boolean purchased(UserOpenFundActivity fund, OpenFundActivityConf act) {
        if (fund == null || fund.getGid() <= 0 || !PaymentConfManager.instance.getFundGids().contains(fund.getGid())) {
            return false;
        }
        // Legacy grants need both the persisted fund and a verified order in this period.
        return db().queryForInt("SELECT COUNT(*) FROM payment_order p LEFT JOIN opening_event_order e ON e.order_pk=p.id"
                + " LEFT JOIN opening_fund_terms t ON t.order_pk=p.id LEFT JOIN opening_fund_receipt r ON r.order_pk=p.id"
                + " WHERE p.user_id=? AND p.gid=? AND p.payment_type=? AND p.create_time>=? AND p.create_time<?"
                + " AND LENGTH(TRIM(p.source_order_id))>0 AND LENGTH(TRIM(p.source))>0"
                + " AND ((p.status=2 AND p.source NOT IN ('sandbox_test','giftcard') AND (t.order_pk IS NULL OR t.purchase_kind='store'))"
                + " OR (p.status=-3 AND t.purchase_kind='gm')"
                + " OR (p.status=3 AND p.source='giftcard' AND (t.order_pk IS NULL OR t.purchase_kind='gift'))"
                + " OR (p.status=3 AND ? AND ((p.source='sandbox_test' AND (t.order_pk IS NULL OR t.purchase_kind='local'))"
                + " OR (p.source NOT IN ('giftcard','sandbox_test') AND t.purchase_kind='store-test'))))"
                + " AND ((e.activity_id=? AND e.user_id=p.user_id AND e.gid=p.gid AND e.paid_at IS NOT NULL"
                + " AND (t.order_pk IS NULL OR (t.user_id=p.user_id AND t.activity_id=e.activity_id AND r.source_order=BINARY p.source_order_id AND BINARY r.source=BINARY p.source)))"
                + " OR (e.order_pk IS NULL AND EXISTS(SELECT 1 FROM payment_record r WHERE r.user_id=p.user_id"
                + " AND r.gid=p.gid AND BINARY r.game_order_id=BINARY p.order_id AND (COALESCE(r.package_activity,0)=0 OR r.package_activity=?))))",
                new Object[]{fund.getUserId(), fund.getGid(), PaymentType.fund.id(),act.getBase().getBeginTime()*1000L,
                        act.getBase().getEndTime()*1000L,com.camelgames.doomsdayserver.gameplay13885.SandboxPayment13885Service.isEnabled(),
                        act.getId(), act.getId()}) == 1;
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
        OpenFundActivityConf act = OpenFundActivityManager.instance.getCurrConf();
        return act != null && user.getId() == order.getUserId() && (order.getStatus() == 0 || order.getStatus() == 1)
                && db().queryForInt("SELECT COUNT(*) FROM opening_event_order WHERE order_pk=? AND user_id=?"
                + " AND gid=? AND activity_id=? AND paid_at IS NULL",
                new Object[]{order.getId(), user.getId(), order.getGid(), act.getId()}) == 1;
    }

    public void reserveReceipt(UserInfo user, PaymentOrder order, String source, String receipt, String kind) {
        JdbcTemplate jdbc = OpeningEventLedger.transaction(order.getUserId());
        Assertion.isTrue(order.getPaymentType() == PaymentType.fund && source != null && !source.isEmpty()
                && receipt != null && !receipt.isEmpty(), RPCErrorType.ErrorDataError, "Missing receipt");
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
    public long settle(UserInfo user, PaymentOrder order) {
        long uid = user.getId();
        OpenFundActivityConf act = OpenFundActivityManager.instance.getCurrConf();
        Assertion.isTrue(act != null && order.getUserId() == uid && order.getPaymentType() == PaymentType.fund
                && order.getStatus() == 1 && PaymentConfManager.instance.getFundGids().contains(order.getGid()),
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
