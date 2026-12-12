package com.camelgames.doomsdayserver.bean.activity.dungeonexplorer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.user.UserActivityBasic;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerBuffConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerEffectType;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerItemConf;
import com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * @Title: UseDungeonExplorerActivity
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UseDungeonExplorerActivity.java
 * @Description: 用户的地牢探索活动数据
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-07-21
 */
@CacheAnnotation(prefix = "user_dungeon_explorer_")
public class UserDungeonExplorerActivity extends UserActivityBasic {
    private static final long serialVersionUID = -7120254335691776906L;

    public static final String EntryTableName = "user_dungeon_explorer_act";

    /**
     * 玩家参加活动时候的主堡的等级
     */
    private int mainCityLevel;

    /**
     * 当前玩家处于的地牢层数
     */
    private int layers;

    /**
     * 当前玩家历史最高的地牢层数
     */
    private int maxLayer;

    /**
     * 活动计次，用来记录上次的排行数据
     */
    private int period;

    /**
     * 零件个数，依赖此内容产生排行
     */
    private int partNum;

    /**
     * 当前地牢可用的地牢道具列表
     */
    private List<Reward> items = Lists.newArrayList();

    /**
     * 是否续命：默认为0：不能，1：可以续1次，2：为不能再续命
     */
    private int lifeExtension;

    /**
     * 参与地宫活动拾取的buffGid数据
     */
    private List<Reward> buffs = Lists.newArrayList();

    /**
     * 参与地牢当前层获得的效果数据，仅在当层生效：effectId-effectValue
     */
    private Map<Integer, Integer> curLayerBuffEffectMap = Maps.newHashMap();

    /**
     * 玩家能不能进下一层
     */
    private int canEnterNextLayer;

    /**
     * 全部开放状态标识
     */
    private int allOpenStatus = 0;

    /**
     * 使用黄金开启箱子的次数
     */
    private int useMojoOpenCellCount;

    /**
     * 更新part时间戳
     */
    private long updatePartNumTimeStamp;

    /**
     * 可扫荡状态:0,未执行,1,扫荡过
     */
    private int clearStatus;

    /**
     * 已经治疗的次数
     */
    private int cureTimes;

    /**
     * 战斗最终boss的次数
     */
    private int fightFinalBossTimes;

    /**
     * 是否处理了未用道具
     */
    private int isSendUnUsedItem;

    private int attackZombieMonsterScore;

    private int attackZombieMonsterScoreUpdateTimeInt;

    private int attackZombieMonsterMaxScore;

    private int attackZombieMonsterMaxScoreUpdateTimeInt;


    public UserDungeonExplorerActivity() {
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[]{"main_city_level", "layers","max_layer", "items", "buffs", "cur_buffs", "part_num", "period", "can_enter_next_layer", "all_open_status",
                "life_extension", "clear_status", "use_mojo_cnt", "update_part_num_timestamp", "cure_times", "fight_final_boss_times", "is_send_un_used_item", "attack_zombie_monster_score", "attack_zombie_monster_max_score",
                "attack_zombie_monster_score_update_time_int", "attack_zombie_monster_max_score_update_time_int"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[]{mainCityLevel, layers, maxLayer,  RewardUtil.convertListToStr(items), RewardUtil.convertListToStr(buffs),
                GameUtility.parseTypeCountMapToString(curLayerBuffEffectMap), partNum, period, canEnterNextLayer, allOpenStatus,
                lifeExtension, clearStatus, useMojoOpenCellCount, updatePartNumTimeStamp, cureTimes, fightFinalBossTimes, isSendUnUsedItem, attackZombieMonsterScore, attackZombieMonsterMaxScore,
                attackZombieMonsterScoreUpdateTimeInt, attackZombieMonsterMaxScoreUpdateTimeInt};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.mainCityLevel = rs.getInt("main_city_level");
        this.layers = rs.getInt("layers");
        this.maxLayer = rs.getInt("max_layer");
        this.items = RewardUtil.from(rs.getString("items"));
        this.buffs = RewardUtil.from(rs.getString("buffs"));
        this.curLayerBuffEffectMap = GameUtility.parseTypeCountStringToMap(rs.getString("cur_buffs"));
        this.partNum = rs.getInt("part_num");
        this.period = rs.getInt("period");
        this.lifeExtension = rs.getInt("life_extension");
        this.canEnterNextLayer = rs.getInt("can_enter_next_layer");
        this.allOpenStatus = rs.getInt("all_open_status");
        this.useMojoOpenCellCount = rs.getInt("use_mojo_cnt");
        this.updatePartNumTimeStamp = rs.getLong("update_part_num_timestamp");
        this.clearStatus = rs.getInt("clear_status");
        this.fightFinalBossTimes = rs.getInt("fight_final_boss_times");
        this.cureTimes = rs.getInt("cure_times");
        this.isSendUnUsedItem = rs.getInt("is_send_un_used_item");
        this.attackZombieMonsterScore = rs.getInt("attack_zombie_monster_score");
        this.attackZombieMonsterMaxScore = rs.getInt("attack_zombie_monster_max_score");
        this.attackZombieMonsterScoreUpdateTimeInt = rs.getInt("attack_zombie_monster_score_update_time_int");
        this.attackZombieMonsterMaxScoreUpdateTimeInt = rs.getInt("attack_zombie_monster_max_score_update_time_int");
    }

    /**
     * 获取地牢减伤buff带来的效果的运算
     *
     * @return 运算完的叠加累乘数据（1-effectValue1/base_percent_value)(1-effectValue2/base_percent_value)
     */
    public double getWoundDecreaseBuffEffectValue(int effectId) {
        double rate = 1.0D;
        for (Reward buff : this.buffs) {
            /*LoggerService.debug("get wound dec effect 1:Dungeon Explorer cal buff:wounded rate add,uid:{},WoundDecrease buff :{}", userId, buff.toString());*/
            for (int cnt = 0; cnt < buff.getCount(); cnt++) {
                long transferBuffGid = DungeonExplorerItemConf.transferItemIdByLevel(buff.getId(), buff.getLevel());
                DungeonExplorerBuffConf buffConf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferBuffGid);
                int size = buffConf.getEffectGidAndValues().size();
                for (int i = 0; i < size; i += 2) {
                    int effectGid = buffConf.getEffectGidAndValues().get(i);
                    if (effectGid == effectId) {
                        /*LoggerService.debug("get wound dec effect 2, user buff effect:Dungeon Explorer cal buff:wounded rate add - user buff uid:{},{}-{}",
                                userId,
                                buffConf.getEffectGidAndValues().get(i),
                                buffConf.getEffectGidAndValues().get(i + 1));*/
                        rate = rate * (1.0 - buffConf.getEffectGidAndValues().get(i + 1) / ConstantConfig.base_percent_value);
                    } /*else {
                        LoggerService.debug("get wound dec effect 2 user buffect effect:Dungeon Explorer cal buff:wounded rate not added- user buff uid:{}," +
                                        "{}-{}",
                                userId,
                                buffConf.getEffectGidAndValues().get(i),
                                buffConf.getEffectGidAndValues().get(i + 1));
                    }*/
                }
            }
        }
        for (Map.Entry<Integer, Integer> buffVales : this.curLayerBuffEffectMap.entrySet()) {
            if (effectId == buffVales.getKey()) {
                rate = rate * (1.0 - buffVales.getValue() / ConstantConfig.base_percent_value);
                /*LoggerService.debug("get wound dec effect 3 cur layer effect:Dungeon Explorer cal buff:wounded rate add - curLayer effect: uid:{},{}-{}",
                        userId,
                        buffVales.getKey(),
                        buffVales.getValue());*/
            } /*else {
                LoggerService.debug("get wound dec effect 3 cur layer effect:Dungeon Explorer cal buff:wounded rate not added - curLayer effect: uid:{},{}-{}",
                        userId,
                        buffVales.getKey(),
                        buffVales.getValue());
            }*/
        }
        /*LoggerService.debug("get wound dec effect 4 final :Dungeon Explorer cal buff::wounded rate add: uid:{},After add cur layer buffectId  {} final cal " +
                "result value is {} ", userId, effectId, rate);*/
        return rate;
    }

    public double getPickPartBuffEffectRate(int targetEffect, List<Reward> userBuffs) {
        double rate = 1.0d;
        for (Map.Entry<Integer, Integer> conf : GlobalConf.instance.getPartBuffRateMaxMap().entrySet()) {
            int sum = DungeonExplorerService.instance.sum(userBuffs, conf.getKey(), targetEffect);
            if (sum <= 0) {
                continue;
            }
            rate = rate + Math.min(sum, conf.getValue()) / ConstantConfig.base_percent_value;
        }
        return rate;
    }
    /**
     * 获取地牢累加带来的概率比率
     *
     * @return
     */
    public double getBuffEffectRate(int targetEffect) {
        double rate = 1.0D;
        for (Reward buff : this.buffs) {
            /*LoggerService.debug("get add effect 1: Dungeon Explorer cal buff:uid :{}, buff :{}", userId, buff.toString());*/
            long transferBuffGid = DungeonExplorerItemConf.transferItemIdByLevel(buff.getId(), buff.getLevel());
            DungeonExplorerBuffConf buffConf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferBuffGid);
            int size = buffConf.getEffectGidAndValues().size();
            for (int i = 0; i < size; i += 2) {
                int buffect = buffConf.getEffectGidAndValues().get(i);
                if (buffect == targetEffect) {
                    /*LoggerService.debug("get add effect 2, user buff effect: Dungeon Explorer cal buff:uid:{}, ADDED EffectId :{}, effectValue:{}", userId,
                            buffConf.getEffectGidAndValues().get(i),
                            buffConf.getEffectGidAndValues().get(i + 1));*/
                    //按照重复个数做累加
                    rate = rate + (buffConf.getEffectGidAndValues().get(i + 1) / ConstantConfig.base_percent_value * buff.getCount());
                } /*else {
                    LoggerService.debug("get add effect 2,user buff effect: Dungeon Explorer cal buff:uid:{},NOT ADDED EffectId :{}, effectValue:{}", userId,
                            buffConf.getEffectGidAndValues().get(i),
                            buffConf.getEffectGidAndValues().get(i + 1));
                }*/
            }
        }

        for (Map.Entry<Integer, Integer> buffVales : this.curLayerBuffEffectMap.entrySet()) {
            if (buffVales.getKey() == targetEffect) {
                rate = rate + buffVales.getValue() / ConstantConfig.base_percent_value;
                /*LoggerService.debug("get add effect 3 cur layer effect: Dungeon Explorer cal buff:uid:{}, ADDED EffectId :{}, effectValue:{}", userId,
                        buffVales.getKey(),
                        buffVales.getValue());*/
            } /*else {
                LoggerService.debug("get add effect 3 cur layer effect: Dungeon Explorer cal buff:uid:{}, NOT ADDED EffectId :{}, effectValue:{}", userId,
                        buffVales.getKey(),
                        buffVales.getValue());
            }*/
        }
        /*LoggerService.debug("get add effect 4 final :Dungeon Explorer cal buff::uid:{}, After add cur layer buffectId  {} final cal result value is {} ",
                userId,
                targetEffect, rate);*/

        return rate;
    }

    /**
     * 获取稀有宝箱的钥匙物品Reward对象
     *
     * @return
     */
    public Reward getRareSupplyBoxKey() {
        Reward key = null;
        for (Reward item : this.getItems()) {
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(item.getId(), item.getLevel());
            DungeonExplorerItemConf dungeonExplorerItemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
            if (DungeonExplorerCellObject.CellType.PickRareSupplyBoxKey == DungeonExplorerCellObject.CellType.getCellTypeByTwoOriginalValue(dungeonExplorerItemConf.getType(), dungeonExplorerItemConf.getSubType())) {
                key = item;
                break;
            }
        }
        return key;
    }

    /**
     * 扣除地牢道具使用
     *
     * @param item
     */
    public void decreaseItem(Reward item) {
        Iterator<Reward> it = this.getItems().iterator();
        Reward remainItem = null;
        while (it.hasNext()) {
            Reward everyone = it.next();
            if (item.getId() == everyone.getId() && item.getLevel() == everyone.getLevel()) {
                everyone = new Reward(everyone.getId(), everyone.getLevel(), everyone.getCount() - item.getCount());
                it.remove();
                remainItem = everyone;
            }
        }
        this.items.add(remainItem);
    }

    public Reward getUserItemByIdLv(int gid, int level) {
        for (Reward userItem : this.getItems()) {
            if (userItem.getId() == gid && userItem.getLevel() == level) {
                return userItem;
            }
        }
        return new Reward(gid, level, 0);
    }


    public int getMainCityLevel() {
        return mainCityLevel;
    }

    public void setMainCityLevel(int mainCityLevel) {
        this.mainCityLevel = mainCityLevel;
    }

    public int getLayers() {
        return layers;
    }

    public void setLayers(int layers) {
        this.layers = layers;
        if (this.mainCityLevel != 1) {
            DungeonExplorerService.instance.addLog(this.userId, this.layers, this.partNum, this.mainCityLevel);
        }
    }

    public int getPeriod() {
        return period;
    }

    public void setPeriod(int period) {
        this.period = period;
    }

    public int getPartNum() {
        return partNum;
    }

    public void setPartNum(int partNum) {
        this.partNum = partNum;
        this.updatePartNumTimeStamp = System.currentTimeMillis();
        if (this.mainCityLevel != 1) {
            DungeonExplorerService.instance.addLog(this.userId, this.layers, this.partNum, this.mainCityLevel);
        }
    }


    public int getLifeExtension() {
        return lifeExtension;
    }

    public void setLifeExtension(int lifeExtension) {
        this.lifeExtension = lifeExtension;
    }

    public List<Reward> getItems() {
        return items;
    }

    public void setItems(List<Reward> items) {
        this.items = items;
    }

    public List<Reward> getBuffs() {
        return buffs;
    }

    public void setBuffs(List<Reward> buffs) {
        this.buffs = buffs;
    }

    public Map<Integer, Integer> getCurLayerBuffEffectMap() {
        return curLayerBuffEffectMap;
    }

    public void setCurLayerBuffEffectMap(Map<Integer, Integer> curLayerBuffEffectMap) {
        this.curLayerBuffEffectMap = curLayerBuffEffectMap;
    }

    public int getUseMojoOpenCellCount() {
        return useMojoOpenCellCount;
    }

    public void setUseMojoOpenCellCount(int useMojoOpenCellCount) {
        this.useMojoOpenCellCount = useMojoOpenCellCount;
    }

    public int getCanEnterNextLayer() {
        return canEnterNextLayer;
    }

    public void setCanEnterNextLayer(int canEnterNextLayer) {
        this.canEnterNextLayer = canEnterNextLayer;
    }

    public int getAllOpenStatus() {
        return allOpenStatus;
    }

    public void setAllOpenStatus(int allOpenStatus) {
        this.allOpenStatus = allOpenStatus;
    }

    public long getUpdatePartNumTimeStamp() {
        return updatePartNumTimeStamp;
    }

    public void setUpdatePartNumTimeStamp(long updatePartNumTimeStamp) {
        this.updatePartNumTimeStamp = updatePartNumTimeStamp;
    }

    public String getBuffString() {
        int buffSize = buffs.size();
        StringBuilder sb = new StringBuilder();
        sb.append("Dungeon Explorer cal buff: show userBuffList :uid:").append(userId).append(",buffDatas:");
        for (int i = 0; i < buffSize; i++) {
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(buffs.get(i).getId(), buffs.get(i).getLevel());
            DungeonExplorerBuffConf conf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferGid);
            sb.append(conf.toString());
        }
        return sb.toString();
    }

    public String getCurLayerBuffString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Dungeon Explorer cal buff: when kill moster picked show curlayereffects :uid:").append(userId).append(";");
        for (Map.Entry<Integer, Integer> effectEntry : curLayerBuffEffectMap.entrySet()) {
            sb.append(effectEntry.getKey()).append("-").append(effectEntry.getValue()).append(";");
        }
        return sb.toString();
    }

    public int getClearStatus() {
        return clearStatus;
    }

    public void setClearStatus(int clearStatus) {
        this.clearStatus = clearStatus;
    }

    public int getCureTimes() {
        return cureTimes;
    }

    public void setCureTimes(int cureTimes) {
        this.cureTimes = cureTimes;
    }

    public int getFightFinalBossTimes() {
        return fightFinalBossTimes;
    }

    public void setFightFinalBossTimes(int fightFinalBossTimes) {
        this.fightFinalBossTimes = fightFinalBossTimes;
    }

    public int getIsSendUnUsedItem() {
        return isSendUnUsedItem;
    }

    public void setIsSendUnUsedItem(int isSendUnUsedItem) {
        this.isSendUnUsedItem = isSendUnUsedItem;
    }

    public int getAttackZombieMonsterScore() {
        return attackZombieMonsterScore;
    }

    public void setAttackZombieMonsterScore(int attackZombieMonsterScore) {
        this.attackZombieMonsterScore = attackZombieMonsterScore;
    }

    public int getAttackZombieMonsterMaxScore() {
        return attackZombieMonsterMaxScore;
    }

    public void setAttackZombieMonsterMaxScore(int attackZombieMonsterMaxScore) {
        this.attackZombieMonsterMaxScore = attackZombieMonsterMaxScore;
    }

    public int getAttackZombieMonsterScoreUpdateTimeInt() {
        return attackZombieMonsterScoreUpdateTimeInt;
    }

    public void setAttackZombieMonsterScoreUpdateTimeInt(int attackZombieMonsterScoreUpdateTimeInt) {
        this.attackZombieMonsterScoreUpdateTimeInt = attackZombieMonsterScoreUpdateTimeInt;
    }

    public int getAttackZombieMonsterMaxScoreUpdateTimeInt() {
        return attackZombieMonsterMaxScoreUpdateTimeInt;
    }

    public void setAttackZombieMonsterMaxScoreUpdateTimeInt(int attackZombieMonsterMaxScoreUpdateTimeInt) {
        this.attackZombieMonsterMaxScoreUpdateTimeInt = attackZombieMonsterMaxScoreUpdateTimeInt;
    }

    public int getMaxLayer() {
        return maxLayer;
    }

    public void setMaxLayer(int maxLayer) {
        this.maxLayer = maxLayer;
    }
}
