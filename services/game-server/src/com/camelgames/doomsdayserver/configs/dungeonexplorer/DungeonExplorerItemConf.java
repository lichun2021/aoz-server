package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

/**
 * @ClassName DungeonExplorerItemConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.dungeonexplorer
 * @Description: 地牢探索的拾取道具配置类
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/29
 * @Version V1.1.0
 */
public class DungeonExplorerItemConf extends MessageBase {

    public static int partGid = 302120962;
    public static int partLevel = 0;

    public enum DungeonItemType {
        //拾取类
        Part(1),
        Energy(2),
        DungeonItem(3),
        PowerStrengh(4),
        SupplyBox(5),
        OldBox(6),
        ;
        private int type;

        private DungeonItemType(int type) {
            this.type = type;
        }

        public int getType() {
            return type;
        }
    }

    public enum DungeonItemSubType {
        //拾取类
        Bomb(1),
        Hope(2),
        SupplyBoxKey(3),
        Aid(4),
        ;
        private int type;

        private DungeonItemSubType(int type) {
            this.type = type;
        }

        public int getType() {
            return type;
        }
    }

    public enum DungeonBoxItemType {
        GameItem(1),
        ActivityItem(2);

        private int type;

        private DungeonBoxItemType(int type) {
            this.type = type;
        }

        public int getType() {
            return type;
        }
    }

    public enum ReportType {
        Normal(1),
        Bomb(2),
        Hand(3),
        Clearout(4),
        FinalBossDamage(5),
        ;

        private int type;

        private ReportType(int type) {
            this.type = type;
        }

        public int getType() {
            return type;
        }

    }

    public static long transferItemIdByLevel(int gid, int level) {
        return gid * 10000L + level;
    }

    private int gid;
    private int level;
    private int type;
    private int subType;
    private String iconId;
    private List<Integer> effectValue;
    private List<Integer> effectValue1 = Lists.newArrayList();
    private List<Reward> pickWhenKilledSmallBossRewards = Lists.newArrayList();

    private List<DungeonNumWeight> boxNumWeights;
    private List<DungeonIdWeight> boxIdWeights;

    private List<DungeonIdWeight> enhanceWeights1 = Lists.newArrayList();
    private List<DungeonIdWeight> enhanceWeights2 = Lists.newArrayList();
    private List<DungeonIdWeight> enhanceWeights3 = Lists.newArrayList();
    private List<DungeonIdWeight> enhanceWeights4 = Lists.newArrayList();
    private List<DungeonIdWeight> enhanceWeights5 = Lists.newArrayList();
    private List<DungeonIdWeight> enhanceWeights6 = Lists.newArrayList();
    private List<DungeonIdWeight> enhanceWeights7 = Lists.newArrayList();
    private List<DungeonIdWeight> enhanceWeights8 = Lists.newArrayList();

    private List<DungeonIdWeight> enhanceWeights11 = Lists.newArrayList();
    private List<DungeonIdWeight> enhanceWeights12 = Lists.newArrayList();
    private List<Integer> monsterType;
    private List<Integer> mojos;
    private long transferGid;


    private RandomElementFactory<DungeonNumWeight> numRandomFac;
    private RandomElementFactory<DungeonIdWeight> idRandomFac;


    private RandomElementFactory<DungeonIdWeight> enhanceRandomFac1 = new RandomElementFactory<>();
    private RandomElementFactory<DungeonIdWeight> enhanceRandomFac2 = new RandomElementFactory<>();
    private RandomElementFactory<DungeonIdWeight> enhanceRandomFac3 = new RandomElementFactory<>();
    private RandomElementFactory<DungeonIdWeight> enhanceRandomFac4 = new RandomElementFactory<>();
    private RandomElementFactory<DungeonIdWeight> enhanceRandomFac5 = new RandomElementFactory<>();
    private RandomElementFactory<DungeonIdWeight> enhanceRandomFac6 = new RandomElementFactory<>();
    private RandomElementFactory<DungeonIdWeight> enhanceRandomFac7 = new RandomElementFactory<>();
    private RandomElementFactory<DungeonIdWeight> enhanceRandomFac8 = new RandomElementFactory<>();

    private RandomElementFactory<DungeonIdWeight> enhanceRandomFac11 = new RandomElementFactory<>();
    private RandomElementFactory<DungeonIdWeight> enhanceRandomFac12 = new RandomElementFactory<>();


    public void init(Row row) {
        this.gid = row.getInt("gid");
        this.level = ConfUtil.getDataLevel(row.getInt("level"));

        this.transferGid = transferItemIdByLevel(gid, level);
        this.type = row.getInt("type");
        if (type == DungeonExplorerCellObject.CellType.PickPart.getType()) {
            partGid = this.gid;
            partLevel = this.level;
        }
        this.subType = row.getInt("subType");
        iconId = row.getString("icon");

        if (type < 4 || type == 7) {
            this.effectValue = GameUtility.convertStringToList(row.getString("effectValue"), Integer.class);
            this.effectValue1 = GameUtility.convertStringToList(row.getString("effectValue1"), Integer.class);

        } else {
            this.boxNumWeights = ConfUtil.parseNumWeights(row.getString("effectValue"));
            this.boxIdWeights = ConfUtil.parseIdWeights(row.getString("effectValue1"));


            numRandomFac = new RandomElementFactory<>();
            for (DungeonNumWeight numWeight : this.boxNumWeights) {
                if (numWeight.getWeight() > 0) {
                    numRandomFac.add(numWeight, numWeight.getWeight());
                }
            }

            idRandomFac = new RandomElementFactory<>();
            if (type == DungeonExplorerCellObject.CellType.PickBuff.getType()) {
                DungeonIdWeight idWeight = null;
                for (DungeonExplorerBuffConf buffConf : ConfigManager.getInstance().getDungeonExplorerBuffConfMap().values()) {
                    if (buffConf.getEnhance1() > 0) {
                        idWeight = new DungeonIdWeight(buffConf.getGid(), buffConf.getLevel(), buffConf.getEnhance1());
                        if (idWeight.getWeight() > 0) {
                            enhanceWeights1.add(idWeight);
                            enhanceRandomFac1.add(idWeight, idWeight.getWeight());
                        }
                    }
                    if (buffConf.getEnhance2() > 0) {
                        idWeight = new DungeonIdWeight(buffConf.getGid(), buffConf.getLevel(), buffConf.getEnhance2());
                        if (idWeight.getWeight() > 0) {
                            enhanceWeights2.add(idWeight);
                            enhanceRandomFac2.add(idWeight, idWeight.getWeight());
                        }
                    }
                    if (buffConf.getEnhance3() > 0) {
                        idWeight = new DungeonIdWeight(buffConf.getGid(), buffConf.getLevel(), buffConf.getEnhance3());
                        if (idWeight.getWeight() > 0) {
                            enhanceWeights3.add(idWeight);
                            enhanceRandomFac3.add(idWeight, idWeight.getWeight());
                        }
                    }
                    if (buffConf.getEnhance4() > 0) {
                        idWeight = new DungeonIdWeight(buffConf.getGid(), buffConf.getLevel(), buffConf.getEnhance4());
                        if (idWeight.getWeight() > 0) {
                            enhanceWeights4.add(idWeight);
                            enhanceRandomFac4.add(idWeight, idWeight.getWeight());
                        }
                    }
                    if (buffConf.getEnhance5() > 0) {
                        idWeight = new DungeonIdWeight(buffConf.getGid(), buffConf.getLevel(), buffConf.getEnhance5());
                        if (idWeight.getWeight() > 0) {
                            enhanceWeights5.add(idWeight);
                            enhanceRandomFac5.add(idWeight, idWeight.getWeight());
                        }
                    }
                    if (buffConf.getEnhance6() > 0) {
                        idWeight = new DungeonIdWeight(buffConf.getGid(), buffConf.getLevel(), buffConf.getEnhance6());
                        if (idWeight.getWeight() > 0) {
                            enhanceWeights6.add(idWeight);
                            enhanceRandomFac6.add(idWeight, idWeight.getWeight());
                        }
                    }
                    if (buffConf.getEnhance7() > 0) {
                        idWeight = new DungeonIdWeight(buffConf.getGid(), buffConf.getLevel(), buffConf.getEnhance7());
                        if (idWeight.getWeight() > 0) {
                            enhanceWeights7.add(idWeight);
                            enhanceRandomFac7.add(idWeight, idWeight.getWeight());
                        }
                    }
                    if (buffConf.getEnhance8() > 0) {
                        idWeight = new DungeonIdWeight(buffConf.getGid(), buffConf.getLevel(), buffConf.getEnhance8());
                        if (idWeight.getWeight() > 0) {
                            enhanceWeights8.add(idWeight);
                            enhanceRandomFac8.add(idWeight, idWeight.getWeight());
                        }
                    }

                    if (buffConf.getEnhance11() > 0) {
                        idWeight = new DungeonIdWeight(buffConf.getGid(), buffConf.getLevel(), buffConf.getEnhance11());
                        if (idWeight.getWeight() > 0) {
                            enhanceWeights11.add(idWeight);
                            enhanceRandomFac11.add(idWeight, idWeight.getWeight());
                        }
                    }
                    if (buffConf.getEnhance12() > 0) {
                        idWeight = new DungeonIdWeight(buffConf.getGid(), buffConf.getLevel(), buffConf.getEnhance12());
                        if (idWeight.getWeight() > 0) {
                            enhanceWeights12.add(idWeight);
                            enhanceRandomFac12.add(idWeight, idWeight.getWeight());
                        }
                    }


                }
            } else {
                for (DungeonIdWeight idWeight : this.boxIdWeights) {
                    if (idWeight.getWeight() > 0) {
                        idRandomFac.add(idWeight, idWeight.getWeight());
                    }
                }
            }

            this.boxNumWeights = Collections.unmodifiableList(boxNumWeights);
            this.boxIdWeights = Collections.unmodifiableList(boxIdWeights);
        }
        this.monsterType = GameUtility.convertStringToList(row.getString("monsterType"), Integer.class);
        this.mojos = GameUtility.convertStringToList(row.getString("gold"), Integer.class);

        if (this.type == DungeonExplorerCellObject.CellType.PickWhenKillSmallBoss.getType() && this.effectValue1.size() >= 3) {
            int size = this.effectValue1.size();
            for (int i = 0; i < size; i += 3) {
                pickWhenKilledSmallBossRewards.add(new Reward(this.effectValue1.get(i), ConfUtil.getDataLevel(this.effectValue1.get(i + 1)),
                        this.effectValue1.get(i + 2)));
            }
        }

    }


    @MessageField(name = "gid", comments = "道具ID")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "lv", comments = "道具等级，策划填写几就是几")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "ty", comments = "道具类型")
    public int getType() {
        return type;
    }

    @MessageField(name = "st", comments = "道具子类型")
    public int getSubType() {
        return subType;
    }

    @MessageField(name = "i", comments = "特殊图标名")
    public String getIconId() {
        return iconId;
    }

    @MessageField(name = "ev", comments = "效果值")
    public List<Integer> getEffectValue() {
        return effectValue;
    }

    @MessageField(name = "ev1", comments = "效果值1")
    public List<Integer> getEffectValue1() {
        return effectValue1;
    }


    @MessageField(name = "mt", comments = "可生效的怪物类型")
    public List<Integer> getMonsterType() {
        return monsterType;
    }

    @MessageField(name = "ms", comments = "单价")
    public List<Integer> getMojos() {
        return mojos;
    }

    public List<DungeonNumWeight> getBoxNumWeights() {
        return boxNumWeights;
    }

    public List<DungeonIdWeight> getBoxIdWeights() {
        return boxIdWeights;
    }

    public RandomElementFactory<DungeonNumWeight> getNumRandomFac() {
        return numRandomFac;
    }

    public RandomElementFactory<DungeonIdWeight> getIdRandomFac() {
        return idRandomFac;
    }

    public long getTransferGid() {
        return transferGid;
    }

    public List<DungeonIdWeight> getEnhanceWeights1() {
        return enhanceWeights1;
    }

    public List<DungeonIdWeight> getEnhanceWeights2() {
        return enhanceWeights2;
    }

    public List<DungeonIdWeight> getEnhanceWeights3() {
        return enhanceWeights3;
    }

    public List<DungeonIdWeight> getEnhanceWeights4() {
        return enhanceWeights4;
    }

    public List<DungeonIdWeight> getEnhanceWeights5() {
        return enhanceWeights5;
    }

    public List<DungeonIdWeight> getEnhanceWeights6() {
        return enhanceWeights6;
    }

    public List<DungeonIdWeight> getEnhanceWeights7() {
        return enhanceWeights7;
    }

    public List<DungeonIdWeight> getEnhanceWeights8() {
        return enhanceWeights8;
    }

    public RandomElementFactory<DungeonIdWeight> getEnhanceRandomFac1() {
        return enhanceRandomFac1;
    }

    public RandomElementFactory<DungeonIdWeight> getEnhanceRandomFac2() {
        return enhanceRandomFac2;
    }

    public RandomElementFactory<DungeonIdWeight> getEnhanceRandomFac3() {
        return enhanceRandomFac3;
    }

    public RandomElementFactory<DungeonIdWeight> getEnhanceRandomFac4() {
        return enhanceRandomFac4;
    }

    public RandomElementFactory<DungeonIdWeight> getEnhanceRandomFac5() {
        return enhanceRandomFac5;
    }

    public RandomElementFactory<DungeonIdWeight> getEnhanceRandomFac6() {
        return enhanceRandomFac6;
    }

    public RandomElementFactory<DungeonIdWeight> getEnhanceRandomFac7() {
        return enhanceRandomFac7;
    }

    public RandomElementFactory<DungeonIdWeight> getEnhanceRandomFac8() {
        return enhanceRandomFac8;
    }

    public List<DungeonIdWeight> getEnhanceWeights11() {
        return enhanceWeights11;
    }

    public List<DungeonIdWeight> getEnhanceWeights12() {
        return enhanceWeights12;
    }

    public RandomElementFactory<DungeonIdWeight> getEnhanceRandomFac11() {
        return enhanceRandomFac11;
    }

    public RandomElementFactory<DungeonIdWeight> getEnhanceRandomFac12() {
        return enhanceRandomFac12;
    }

    public List<Reward> getPickWhenKilledSmallBossRewards() {
        return pickWhenKilledSmallBossRewards;
    }
}
