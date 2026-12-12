package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "OperateValleyWarLog_")
public class OperateValleyWarLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_valley_war_log";

    protected long allianceId;
    protected long activityId;
    protected int actStatus; // 阶段
    protected int score; // 个人积分 杀敌
    protected int allianceScore; // 获得联盟积分
    protected int donateCoin; // 捐献获得点卷
    protected int paymentCoin; // 充值获得点卷
    protected int inspireCoin; // 鼓舞消耗点卷
    protected int itemBuyCoin; // 购买道具消耗点卷
    protected int shopRefreshCoin; // 刷新商店消耗点卷
    protected int attackItem; // 消耗攻击道具
    protected int defendItem; // 消耗防守道具
    protected int composeItem; // 合成道具
    protected int defendItemScore; // 防守道具个人积分
    protected int inspireScore; // 充能个人积分
    protected int spyScore; // 侦察个人积分
    protected int attackItemScore; // 进攻使用道具个人积分
    protected int attackBreakItemScore; // 进攻破除道具个人积分
    protected int killScore;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        allianceId = rs.getLong("alliance_id");
        activityId = rs.getLong("activity_id");
        actStatus = rs.getInt("act_status");
        score = rs.getInt("score");
        allianceScore = rs.getInt("alliance_score");
        donateCoin = rs.getInt("donate_coin");
        paymentCoin = rs.getInt("payment_coin");
        inspireCoin = rs.getInt("inspire_coin");
        itemBuyCoin = rs.getInt("item_buy_coin");
        shopRefreshCoin = rs.getInt("shop_refresh_coin");
        attackItem = rs.getInt("attack_item");
        defendItem = rs.getInt("defend_item");
        composeItem = rs.getInt("compose_item");
        defendItemScore = rs.getInt("defend_item_score");
        inspireScore = rs.getInt("inspire_score");
        spyScore = rs.getInt("spy_score");
        attackItemScore = rs.getInt("attack_item_score");
        attackBreakItemScore = rs.getInt("attack_break_item_score");
        killScore = rs.getInt("kill_score");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "alliance_id",
                "activity_id", "act_status", "score", "alliance_score", "donate_coin", "payment_coin", "inspire_coin",
                "item_buy_coin", "shop_refresh_coin", "attack_item", "defend_item", "compose_item", "defend_item_score",
                "inspire_score", "spy_score", "attack_item_score", "attack_break_item_score", "kill_score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, cityLevel, allianceId, activityId, actStatus, score,
                allianceScore, donateCoin, paymentCoin, inspireCoin, itemBuyCoin, shopRefreshCoin, attackItem,
                defendItem, composeItem, defendItemScore, inspireScore, spyScore, attackItemScore,
                attackBreakItemScore, killScore };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getActStatus() {
        return actStatus;
    }

    public void setActStatus(int actStatus) {
        this.actStatus = actStatus;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getAllianceScore() {
        return allianceScore;
    }

    public void setAllianceScore(int allianceScore) {
        this.allianceScore = allianceScore;
    }

    public int getDonateCoin() {
        return donateCoin;
    }

    public void setDonateCoin(int donateCoin) {
        this.donateCoin = donateCoin;
    }

    public int getPaymentCoin() {
        return paymentCoin;
    }

    public void setPaymentCoin(int paymentCoin) {
        this.paymentCoin = paymentCoin;
    }

    public int getInspireCoin() {
        return inspireCoin;
    }

    public void setInspireCoin(int inspireCoin) {
        this.inspireCoin = inspireCoin;
    }

    public int getItemBuyCoin() {
        return itemBuyCoin;
    }

    public void setItemBuyCoin(int itemBuyCoin) {
        this.itemBuyCoin = itemBuyCoin;
    }

    public int getShopRefreshCoin() {
        return shopRefreshCoin;
    }

    public void setShopRefreshCoin(int shopRefreshCoin) {
        this.shopRefreshCoin = shopRefreshCoin;
    }

    public int getAttackItem() {
        return attackItem;
    }

    public void setAttackItem(int attackItem) {
        this.attackItem = attackItem;
    }

    public int getDefendItem() {
        return defendItem;
    }

    public void setDefendItem(int defendItem) {
        this.defendItem = defendItem;
    }

    public int getComposeItem() {
        return composeItem;
    }

    public void setComposeItem(int composeItem) {
        this.composeItem = composeItem;
    }

    public int getDefendItemScore() {
        return defendItemScore;
    }

    public void setDefendItemScore(int defendItemScore) {
        this.defendItemScore = defendItemScore;
    }

    public int getInspireScore() {
        return inspireScore;
    }

    public void setInspireScore(int inspireScore) {
        this.inspireScore = inspireScore;
    }

    public int getSpyScore() {
        return spyScore;
    }

    public void setSpyScore(int spyScore) {
        this.spyScore = spyScore;
    }

    public int getAttackItemScore() {
        return attackItemScore;
    }

    public void setAttackItemScore(int attackItemScore) {
        this.attackItemScore = attackItemScore;
    }

    public int getAttackBreakItemScore() {
        return attackBreakItemScore;
    }

    public void setAttackBreakItemScore(int attackBreakItemScore) {
        this.attackBreakItemScore = attackBreakItemScore;
    }

    public int getKillScore() {
        return killScore;
    }

    public void setKillScore(int killScore) {
        this.killScore = killScore;
    }

}
