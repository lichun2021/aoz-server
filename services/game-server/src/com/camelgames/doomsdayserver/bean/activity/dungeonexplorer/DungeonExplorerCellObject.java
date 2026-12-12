package com.camelgames.doomsdayserver.bean.activity.dungeonexplorer;

import com.camelgames.GameEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerBuffConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerItemConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewBuffData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.google.common.collect.Lists;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName DungeonExplorerCellObject
 * @BelongPackage com.camelgames.doomsdayserver.bean.activity.dungeonexplorer
 * @Description: 单元格子物体
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/21
 * @Version V1.1.0
 */
public class DungeonExplorerCellObject implements Serializable {

    public enum CellsAllOpenStatus {
        No(0),
        Yes(1),
        ;
        private final int value;

        CellsAllOpenStatus(int i) {
            this.value = i;
        }

        public int getValue() {
            return value;
        }
    }

    public enum CanEnterNextStatus {
        Cannot(0),
        Can(1),
        ;
        private final int value;

        CanEnterNextStatus(int i) {
            this.value = i;
        }

        public int getValue() {
            return value;
        }
    }

    public enum CellState {
        Normal((byte) 0),
        Opened((byte) 1),
        Complete((byte) 2),
        ;
        private final byte value;

        CellState(byte i) {
            this.value = i;
        }

        public byte getValue() {
            return value;
        }

        public static CellState getStateByValue(byte value) {
            for (CellState valueCellState : CellState.values()) {
                if (valueCellState.getValue() == value) {
                    return valueCellState;
                }

            }
            return null;
        }
    }

    public enum RefreshBuffType implements GameEnum {
        PACKAGES(1), // 礼包里的随机buff
        DICE_1(2), // gid: 302120968, 302120972
        DICE_2(3), // gid: 302120973
        ;
        private final int id;

        RefreshBuffType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public enum CellType {
        //空格子，此类格子在open时会直接置成完成
        None(-1),
        //拾取类, itemConf
        //拾取类,精密零件，掉落精密零件，受拾取的buff，当前层效果，玩家成长难度系数影响
        PickPart(1),
        //拾取类,医疗能量
        PickMedicalEnergy(2),
        //拾取类,地牢专有道具，对应下面10001~10004
        PickItem(3),

        //拾取类,buff,战力强化
        PickBuff(4),
        //拾取类，补给箱，稀有补给箱
        PickSupplyBox(5),
        //拾取类，旧箱子
        PickOldBox(6),
        //拾取类,杀死小怪对应打开类型
        PickWhenKillSmallBoss(7),

        //拾取类,地牢专有道具，制导炸弹
        PickBomb(10001),
        //拾取类,地牢专有道具，兴奋剂
        PickDope(10002),
        //拾取类,地牢专有道具，补给箱钥匙
        PickRareSupplyBoxKey(10003),
        //拾取类,地牢专有道具，急救包，使用后战斗效果不产生伤兵，当前实现是如果携带此道具不执行伤兵运算逻辑，按照客户端战斗引擎战斗结果只执行奖励结算
        PickAidBox(10004),
        //拾取类
        PickBossBomb(10005),

        // 怪物类，monsterConf，所有的怪物均会在打败后掉落精密零件，受拾取的buff，当前层效果，玩家成长难度系数影响
        // Boss,打败后会设置当前层级可以通往下一层，同时将当前地格变为PickBuff，同时执行随机出现的buffList数据
        Boss(20001),
        // 怪物，无额外奖励
        Monster(20002),
        //建筑怪，打败后会掉落效果数值，此数值仅在当层生效
        Building(20003),
        //第十九层终极怪物
        FinalBigBoss(20004),
        //第十九层怪物
        FinalSmallBoss(20005),
        //只允许丧尸兵攻击的怪物
        ZombieOnlyAllowZombieSoldierAttack(20006),

        // 商店类物品, shopConfs，随机出现的地牢转用道具黄金购买，会根据配置产生1/n个折扣商品
        Shop(30001),

        // 泰坦商店类物品, shopConfs，随机出现的地牢转用道具黄金购买，会根据配置产生1/n个折扣商品
        TitanShop(30002),

        //楼梯，会随机分布到地格周围用来占格，为探索开始位置，并向下一层位置
        FloorKey(40001),
        ;


        private final int type;

        CellType(int type) {
            this.type = type;
        }

        public int getType() {
            return type;
        }

        public static CellType getCellTypeByTwoOriginalValue(int value, int subType) {
            if (value == CellType.PickItem.getType()) {
                value = 10000 + subType;
            }
            for (CellType ct : CellType.values()) {
                if (value == ct.getType()) {
                    return ct;
                }
            }
            LoggerService.error("cell type value:" + value + ",subtype:" + subType);
            throw new IllegalArgumentException("No this cell type value:" + value + ",subtype:" + subType);
        }

        public static CellType getTypeByRealValue(int value) {
            for (CellType ct : CellType.values()) {
                if (value == ct.getType()) {
                    return ct;
                }
            }
            LoggerService.error("cell type value:" + value);
            throw new IllegalArgumentException("No this cell type value:" + value);
        }

    }

    public enum PayDetailEnum {
        BuyNone(0),
        BuyYes(1),
        UseYes(2),
        AllNone(-1),
        ;
        private final int state;

        PayDetailEnum(int i) {
            this.state = i;
        }

        public int getValue() {
            return state;
        }

    }


    private static final long serialVersionUID = 4874233898337151126L;
    private int id;
    private int iconId;
    private int type;
    private int gid;
    private int level;
    private int count;
    private int refreshBuffCount;
    private String otherInfos = "";
    private String addOns = "0";
    private byte state;
    private long bossDamagePop = 0;


    public DungeonExplorerCellObject() {
    }

    public DungeonExplorerCellObject(int id, int iconId, int type, int gid, int level, int count, String otherInfos, byte state) {
        this(id, iconId, type, gid, level, count, 0, otherInfos, state);
    }

    public DungeonExplorerCellObject(int id, int iconId, int type, int gid, int level, int count, int refreshBuffCount, String otherInfos, byte state) {
        this.id = id;
        this.iconId = iconId;
        this.type = type;
        this.gid = gid;
        this.level = level;
        this.count = count;
        this.refreshBuffCount = refreshBuffCount;
        this.otherInfos = otherInfos;
        this.state = state;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }


    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public byte getState() {
        return state;
    }

    public void setState(byte state) {
        this.state = state;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getIconId() {
        return iconId;
    }

    public void setIconId(int iconId) {
        this.iconId = iconId;
    }

    public int getRefreshBuffCount() {
        return refreshBuffCount;
    }

    public void addRefreshBuffCount(int count) {
        this.refreshBuffCount += count;
    }

    public String getOtherInfos() {
        return otherInfos;
    }

    public void setOtherInfos(String otherInfos) {
        this.otherInfos = otherInfos;
    }

    public List<DungeonExplorerShopItemData> getShopItems() {
        List<DungeonExplorerShopItemData> shopItems = Lists.newArrayList();
        if (this.getType() == CellType.Shop.getType() || this.getType() == CellType.TitanShop.getType()) {
            if (!StringUtil.isNullOrTrimEmpty(otherInfos)) {
                List<Double> shopItemParams = GameUtility.convertStringToListByDelimiter(otherInfos, ";", Double.class);
                int size = shopItemParams.size();
                for (int i = 0; i < size; i += 7) {
                    DungeonExplorerShopItemData data = new DungeonExplorerShopItemData();
                    data.setGid(shopItemParams.get(i).intValue());
                    data.setDiscount(shopItemParams.get(i + 1).intValue());
                    data.setBuyNum(shopItemParams.get(i + 2).intValue());
                    data.setLevel(shopItemParams.get(i + 3).intValue());
                    data.setCount(shopItemParams.get(i + 4).intValue());
                    data.setEachPrice(shopItemParams.get(i + 5));
                    data.setActualEachNum(shopItemParams.get(i+6).intValue());

                    shopItems.add(data);
                }
            }
        }
        return shopItems;
    }

    public static String genShopItemStr(List<DungeonExplorerShopItemData> shopItemDatas) {
        List<String> allShopItems = Lists.newArrayList();
        for (DungeonExplorerShopItemData data : shopItemDatas) {
            allShopItems.add(data.toString());
        }

        return String.join(";", allShopItems);
    }

    public List<ViewBuffData> getBuffDatas() {
        List<ViewBuffData> viewBuffDataList = Lists.newArrayList();
        // 可以解析出来带有buff数据的格子类型
        boolean haveBuffCellTypeStatus = this.getType() == CellType.PickBuff.getType() || this.getType() == CellType.Monster.getType()
                || this.getType() == CellType.Boss.getType() || this.getType() == CellType.Building.getType() || this.type == CellType.FinalSmallBoss.getType();
        if (!StringUtil.isNullOrTrimEmpty(otherInfos) && haveBuffCellTypeStatus) {
            List<Integer> buffs = GameUtility.convertStringToListByDelimiter(otherInfos, ";", Integer.class);
            int size = buffs.size();
            for (int index = 0; index < size; index += 2) {
                ViewBuffData viewBuffData = new ViewBuffData();
                viewBuffData.gid = buffs.get(index);
                viewBuffData.level = buffs.get(index + 1);

                Long transferBuffId = DungeonExplorerItemConf.transferItemIdByLevel(viewBuffData.gid, viewBuffData.level);
                DungeonExplorerBuffConf buffConf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferBuffId);
                viewBuffData.num = 1;

                viewBuffData.weight = buffConf.getWeight();
                viewBuffData.showType = buffConf.getType();
                viewBuffData.effect = buffConf.getEffectShow();
                viewBuffData.icon = buffConf.getIcon();


                viewBuffDataList.add(viewBuffData);
            }
        }
        return viewBuffDataList;
    }

    public String getAddOns() {
        return addOns;
    }

    public void setAddOns(String addOns) {
        this.addOns = addOns;
    }

    public long getBossDamagePop() {
        return bossDamagePop;
    }

    public void setBossDamagePop(long bossDamagePop) {
        this.bossDamagePop = bossDamagePop;
    }
}
