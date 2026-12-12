package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "OperateTkWarLog_")
public class OperateTkWarLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_tk_war_log";

    protected long allianceId;
    protected long activityId;
    protected int actStatus; // 阶段
    protected int score; // 个人积分 1.翻格子；2.使用道具;3.增幅;4.侦查;5.开骰子;6.刷新骰子;7.杀敌;8.踩雷
    protected int allianceScore; // 获得联盟积分
    protected int huntTreasureCoin; // 探宝购买获得点卷
    protected int paymentCoin; // 充值获得点卷
    protected int inspireCoin; // 鼓舞消耗点卷
    protected int itemBuyCoin; // 购买道具消耗点卷
    protected int shopRefreshCoin; // 刷新商店消耗点卷
    protected int attackItem; // 消耗攻击道具
    protected int defendItem; // 消耗防守道具
    protected int composeItem; // 合成道具
    protected int defendItemScore; // 防守道具个人积分
    protected int inspireScore; // 充能个人积分  3.增幅;
    protected int spyScore; // 侦察个人积分 4.侦查;
    protected int attackItemScore; // 进攻使用道具个人积分 2.使用道具;
    protected int attackBreakItemScore; // 进攻破除道具个人积分
    protected int killScore;// 个人积分 7.杀敌;
    protected int buyLuckyCoin;//购买幸运点券数量
    protected int refreshLuckyCoin;//刷新幸运点券数量
    protected int buyGoldCoin;//购买黄金点券数量
    protected int refreshGoldCoin;//刷新黄金点券数量
    protected int breakNum;//破坏次数
    protected int beBreakNum;//联盟被破坏次数
    protected int turnNodeScore;//翻格子获得荣耀积分值 1.翻格子；8.踩雷
    protected int openDiceScore;//5.开骰子;
    protected int refreshDiceScore;//6.刷新骰子;
    protected int inspireNum;//充能总次数
    protected int hurtTreasureGetStampsNum;//通过探宝活动的点券数量



    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        allianceId = rs.getLong("alliance_id");
        activityId = rs.getLong("activity_id");
        actStatus = rs.getInt("act_status");
        score = rs.getInt("score");
        allianceScore = rs.getInt("alliance_score");
        huntTreasureCoin = rs.getInt("hunt_treasure_coin");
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
        buyLuckyCoin = rs.getInt("buy_lucky_coin");
        refreshLuckyCoin = rs.getInt("refresh_lucky_coin");
        buyGoldCoin = rs.getInt("buy_gold_coin");
        refreshGoldCoin = rs.getInt("refresh_gold_coin");
        breakNum = rs.getInt("break_num");
        beBreakNum = rs.getInt("be_break_num");
        turnNodeScore = rs.getInt("turn_node_score");
        openDiceScore = rs.getInt("open_dice_score");
        refreshDiceScore = rs.getInt("refresh_dice_score");
        inspireNum = rs.getInt("inspire_num");
        hurtTreasureGetStampsNum = rs.getInt("hunt_treasure_get_stams_num");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "alliance_id",
                "activity_id", "act_status", "score", "alliance_score", "hunt_treasure_coin", "payment_coin", "inspire_coin",
                "item_buy_coin", "shop_refresh_coin", "attack_item", "defend_item", "compose_item", "defend_item_score",
                "inspire_score", "spy_score", "attack_item_score", "attack_break_item_score", "kill_score","buy_lucky_coin", "refresh_lucky_coin", "buy_gold_coin", "refresh_gold_coin",
                "break_num", "be_break_num", "turn_node_score", "open_dice_score", "refresh_dice_score", "inspire_num","hunt_treasure_get_stams_num"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, cityLevel, allianceId, activityId, actStatus, score,
                allianceScore, huntTreasureCoin, paymentCoin, inspireCoin, itemBuyCoin, shopRefreshCoin, attackItem,
                defendItem, composeItem, defendItemScore, inspireScore, spyScore, attackItemScore,
                attackBreakItemScore, killScore, buyLuckyCoin, refreshLuckyCoin, buyGoldCoin,refreshGoldCoin, breakNum, beBreakNum,
                turnNodeScore, openDiceScore, refreshDiceScore, inspireNum, hurtTreasureGetStampsNum};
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

    public int getHuntTreasureCoin() {
        return huntTreasureCoin;
    }

    public void setHuntTreasureCoin(int huntTreasureCoin) {
        this.huntTreasureCoin = huntTreasureCoin;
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

    public int getBuyLuckyCoin() {
        return buyLuckyCoin;
    }

    public void setBuyLuckyCoin(int buyLuckyCoin) {
        this.buyLuckyCoin = buyLuckyCoin;
    }

    public int getRefreshLuckyCoin() {
        return refreshLuckyCoin;
    }

    public void setRefreshLuckyCoin(int refreshLuckyCoin) {
        this.refreshLuckyCoin = refreshLuckyCoin;
    }

    public int getBuyGoldCoin() {
        return buyGoldCoin;
    }

    public void setBuyGoldCoin(int buyGoldCoin) {
        this.buyGoldCoin = buyGoldCoin;
    }

    public int getRefreshGoldCoin() {
        return refreshGoldCoin;
    }

    public void setRefreshGoldCoin(int refreshGoldCoin) {
        this.refreshGoldCoin = refreshGoldCoin;
    }

    public int getBreakNum() {
        return breakNum;
    }

    public void setBreakNum(int breakNum) {
        this.breakNum = breakNum;
    }

    public int getBeBreakNum() {
        return beBreakNum;
    }

    public void setBeBreakNum(int beBreakNum) {
        this.beBreakNum = beBreakNum;
    }

    public int getTurnNodeScore() {
        return turnNodeScore;
    }

    public void setTurnNodeScore(int turnNodeScore) {
        this.turnNodeScore = turnNodeScore;
    }

    public int getOpenDiceScore() {
        return openDiceScore;
    }

    public void setOpenDiceScore(int openDiceScore) {
        this.openDiceScore = openDiceScore;
    }

    public int getRefreshDiceScore() {
        return refreshDiceScore;
    }

    public void setRefreshDiceScore(int refreshDiceScore) {
        this.refreshDiceScore = refreshDiceScore;
    }

    public int getInspireNum() {
        return inspireNum;
    }

    public void setInspireNum(int inspireNum) {
        this.inspireNum = inspireNum;
    }

    public int getHurtTreasureGetStampsNum() {
        return hurtTreasureGetStampsNum;
    }

    public void setHurtTreasureGetStampsNum(int hurtTreasureGetStampsNum) {
        this.hurtTreasureGetStampsNum = hurtTreasureGetStampsNum;
    }
}
