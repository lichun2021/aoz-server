package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Shops.CommExchangeBuyPayload;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Shops.CommExchangePanelPayload;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Shops.ViewCommExchangeItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Shops.ViewMysteryShopItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Shops.ViewMysteryStageReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Shops.ViewStoredValueItem;
import com.camelgames.doomsdayserver.service.AllianceRedPackageService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.newminigame.UnrivaledMonthlyActivityService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 3 Batch 4 Shops, StoredValue, RedPacket & CommonWindow Service.
 *
 * Modules covered:
 *   1. 3072 MysteryShop (930330-930333) -> doomsday_game1.user_mystery_shop
 *   2. 3108 CommExchange (970618-970619) -> doomsday_game1.user_comm_exchange
 *   3. 1059 StoredValue / NewServerRecharge (830011-830012) -> doomsday_game1.user_stored_value
 *   4. 3088 RedPacket + 3099 CommonWindow + 3056 CommonPopPanel +
 *      1096 ExpeditionPrepare + 3059 UnchartedMonthlyAct -> status & doomsday_game1.user_batch4_pop_log
 *
 * FastJSON Safety Contract:
 *   - Every pack*() and *Status() helper returns plain LinkedHashMap / ArrayList / primitives.
 *   - ZERO raw MessageBase or Reward objects are ever placed in HTTP JSON maps.
 */
public class Batch4ShopService {

    // Official Activity Type IDs (verified in official-apk/extracted/lua/utils/globaltype.txt)
    public static final int ACT_TYPE_STORED_VALUE = 1059;
    public static final int ACT_TYPE_EXPEDITION_PREPARE = 1096;
    public static final int ACT_TYPE_COMMON_POP_PANEL = 3056;
    public static final int ACT_TYPE_UNCHARTED_MONTHLY = 3059;
    public static final int ACT_TYPE_MYSTERY_SHOP = 3072;
    public static final int ACT_TYPE_RED_PACKET = 3088;
    public static final int ACT_TYPE_COMMON_WINDOW = 3099;
    public static final int ACT_TYPE_COMM_EXCHANGE = 3108;

    // Validated GIDs from services/game-server/conf/item.xml & GlobalType.java
    // NOTE: item.xml <level> is 1-based and converted via ConfUtil.getDataLevel(lv) = max(0, lv - 1).
    public static final int GID_MOJO = GlobalType.mojo.id();                  // 67174411 金币
    public static final int GID_FREE_MOJO = GlobalType.freeMojo.id();         // 67174413 绑定金币
    public static final int ITEM_MYSTERY_CRYSTAL = 67502362;                  // 神秘水晶 (xml lv=1 -> data lv=0)
    public static final int ITEM_COMM_EXCHANGE_SCORE = 67502366;              // 弹珠机积分 (xml lv=0 -> data lv=0)
    public static final int ITEM_SENIOR_RECRUIT = 67240179;                   // 高级招募令 (lv=0)
    public static final int ITEM_NORMAL_RECRUIT = 67240178;                   // 普通招募令 (lv=0)
    public static final int ITEM_GOLD_BOX = 67240220;                         // 黄金魔盒 (lv=0)
    public static final int ITEM_LUCKY_BOX = 67240195;                        // 幸运宝箱 (lv=0)
    public static final int ITEM_RES_BOX = 67240142;                          // 资源宝箱 (lv=0..3 -> 1~4级)
    public static final int ITEM_COMMON_SPEED = 67240022;                     // 通用加速 (0=5m,1=1h,2=2h,3=8h)
    public static final int ITEM_BUILD_SPEED = 67240036;                      // 建筑加速 (0=5m,1=1h,2=2h,3=8h)
    public static final int ITEM_HEAL_SPEED = 67240050;                       // 治疗加速 (0=5m,1=1h,2=2h,3=8h)
    public static final int ITEM_RECRUIT_SPEED = 67240064;                    // 招募加速 (0=5m,1=1h,2=2h,3=8h)
    public static final int ITEM_TECH_SPEED = 67240078;                       // 科技加速 (0=5m,1=1h,2=2h,3=8h)
    public static final int ITEM_HERO_EXP = 67240177;                         // 英雄经验 (0=500,1=1000,2=3000)
    public static final int ITEM_SHARD_KAIDI = 67698789;                      // 凯蒂碎片 (lv=0)
    public static final int ITEM_SHARD_MEDICI = 67698711;                     // F·美第奇碎片 (lv=0)
    public static final int ITEM_SHARD_TIFA = 67698728;                       // ZT·蒂法碎片 (lv=0)
    public static final int ITEM_SHARD_SOLDIER_KING = 67698730;               // 兵王碎片 (lv=0)
    public static final int ITEM_SHARD_IAN = 67698774;                        // 依恩碎片 (lv=0)
    public static final int ITEM_SHARD_JACK = 67698775;                       // 熊猫杰克碎片 (lv=0)
    public static final int ITEM_ALLIANCE_REDPACKET = 67240152;               // 联盟红包 (item.xml verified)
    public static final int ITEM_PRESIDENT_REDPACKET = 67240230;              // 总统红包 (item.xml verified)

    private static final int MAX_BUY_QUANTITY = 999;
    private static final int CRYSTAL_TO_SPEND_POINTS = 100;
    private static final long COMM_EXCHANGE_DURATION_SEC = 30L * 86400L;

    public static final Batch4ShopService instance = new Batch4ShopService();

    // ==================== Static Catalog Definitions ====================

    public static class MysteryCatalogItem {
        public int id;
        public String name;
        public int rarity; // 1=rare(highGrid), 0=normal(normalGrid)
        public int maxBuy;
        public Reward cost;
        public Reward item;

        public MysteryCatalogItem(int id, String name, int rarity, int maxBuy, Reward cost, Reward item) {
            this.id = id;
            this.name = name;
            this.rarity = rarity;
            this.maxBuy = maxBuy;
            this.cost = cost;
            this.item = item;
        }
    }

    public static class MysteryStageDef {
        public int bitIndex;
        public int stageId; // milestone threshold score (s_id)
        public List<Reward> rewards;
        public List<Reward> shine;

        public MysteryStageDef(int bitIndex, int stageId, List<Reward> rewards, List<Reward> shine) {
            this.bitIndex = bitIndex;
            this.stageId = stageId;
            this.rewards = rewards;
            this.shine = shine;
        }
    }

    public static class CommExchangeCatalogItem {
        public int configId;
        public String name;
        public int limitBuy; // 0 = unlimited
        public boolean isNew;
        public Reward price;
        public Reward reward;

        public CommExchangeCatalogItem(int configId, String name, int limitBuy, boolean isNew, Reward price, Reward reward) {
            this.configId = configId;
            this.name = name;
            this.limitBuy = limitBuy;
            this.isNew = isNew;
            this.price = price;
            this.reward = reward;
        }
    }

    public static class StoredValueTierDef {
        public int order; // 1..5
        public int totalMoney;
        public boolean showSkill;
        public String skillText;
        public List<Reward> rewards;
        public List<Reward> showReward;

        public StoredValueTierDef(int order, int totalMoney, boolean showSkill, String skillText,
                List<Reward> rewards, List<Reward> showReward) {
            this.order = order;
            this.totalMoney = totalMoney;
            this.showSkill = showSkill;
            this.skillText = skillText;
            this.rewards = rewards;
            this.showReward = showReward;
        }
    }

    private final List<MysteryCatalogItem> mysteryCatalog = new ArrayList<MysteryCatalogItem>();
    private final Map<Integer, MysteryCatalogItem> mysteryCatalogById = new LinkedHashMap<Integer, MysteryCatalogItem>();
    private final List<MysteryStageDef> mysteryStages = new ArrayList<MysteryStageDef>();

    private final List<CommExchangeCatalogItem> commExchangeCatalog = new ArrayList<CommExchangeCatalogItem>();
    private final Map<Integer, CommExchangeCatalogItem> commExchangeById = new LinkedHashMap<Integer, CommExchangeCatalogItem>();

    private final List<StoredValueTierDef> storedValueTiers = new ArrayList<StoredValueTierDef>();
    private final Map<Integer, StoredValueTierDef> storedValueTierByOrder = new LinkedHashMap<Integer, StoredValueTierDef>();

    private Batch4ShopService() {
        initMysteryShopCatalog();
        initCommExchangeCatalog();
        initStoredValueTiers();
    }

    private void initMysteryShopCatalog() {
        mysteryCatalog.clear();
        mysteryCatalogById.clear();
        mysteryStages.clear();

        // 2 Rare items (rarity=1 -> highGrid) + 8 Normal items (rarity=0 -> normalGrid)
        List<MysteryCatalogItem> items = Arrays.asList(
                new MysteryCatalogItem(1001, "F·美第奇碎片 x10", 1, 5,
                        new Reward(ITEM_MYSTERY_CRYSTAL, 0, 10), new Reward(ITEM_SHARD_MEDICI, 0, 10)),
                new MysteryCatalogItem(1002, "ZT·蒂法碎片 x10", 1, 5,
                        new Reward(GID_MOJO, 0, 300), new Reward(ITEM_SHARD_TIFA, 0, 10)),
                new MysteryCatalogItem(1003, "高级招募令 x2", 0, 10,
                        new Reward(GID_MOJO, 0, 100), new Reward(ITEM_SENIOR_RECRUIT, 0, 2)),
                new MysteryCatalogItem(1004, "通用加速(1小时) x3", 0, 20,
                        new Reward(GID_MOJO, 0, 60), new Reward(ITEM_COMMON_SPEED, 1, 3)),
                new MysteryCatalogItem(1005, "建筑加速(1小时) x3", 0, 20,
                        new Reward(GID_MOJO, 0, 50), new Reward(ITEM_BUILD_SPEED, 1, 3)),
                new MysteryCatalogItem(1006, "招募加速(1小时) x3", 0, 20,
                        new Reward(GID_MOJO, 0, 50), new Reward(ITEM_RECRUIT_SPEED, 1, 3)),
                new MysteryCatalogItem(1007, "科技加速(2小时) x2", 0, 15,
                        new Reward(GID_MOJO, 0, 80), new Reward(ITEM_TECH_SPEED, 2, 2)),
                new MysteryCatalogItem(1008, "黄金魔盒 x2", 0, 10,
                        new Reward(GID_MOJO, 0, 120), new Reward(ITEM_GOLD_BOX, 0, 2)),
                new MysteryCatalogItem(1009, "熊猫杰克碎片 x5", 0, 10,
                        new Reward(ITEM_MYSTERY_CRYSTAL, 0, 5), new Reward(ITEM_SHARD_JACK, 0, 5)),
                new MysteryCatalogItem(1010, "英雄经验3000 x3", 0, 20,
                        new Reward(GID_MOJO, 0, 40), new Reward(ITEM_HERO_EXP, 2, 3))
        );
        for (MysteryCatalogItem it : items) {
            mysteryCatalog.add(it);
            mysteryCatalogById.put(Integer.valueOf(it.id), it);
        }

        // 6 Milestone Stage Rewards (s_id thresholds: 100, 300, 800, 1500, 3000, 6000)
        mysteryStages.add(new MysteryStageDef(0, 100,
                Arrays.asList(
                        new Reward(ITEM_MYSTERY_CRYSTAL, 0, 5),
                        new Reward(ITEM_SENIOR_RECRUIT, 0, 2),
                        new Reward(ITEM_COMMON_SPEED, 1, 2)),
                Collections.singletonList(new Reward(ITEM_MYSTERY_CRYSTAL, 0, 5))));
        mysteryStages.add(new MysteryStageDef(1, 300,
                Arrays.asList(
                        new Reward(ITEM_MYSTERY_CRYSTAL, 0, 10),
                        new Reward(ITEM_SHARD_MEDICI, 0, 5),
                        new Reward(ITEM_GOLD_BOX, 0, 2)),
                Collections.singletonList(new Reward(ITEM_SHARD_MEDICI, 0, 5))));
        mysteryStages.add(new MysteryStageDef(2, 800,
                Arrays.asList(
                        new Reward(ITEM_MYSTERY_CRYSTAL, 0, 15),
                        new Reward(ITEM_SHARD_TIFA, 0, 10),
                        new Reward(ITEM_COMMON_SPEED, 2, 3)),
                Collections.singletonList(new Reward(ITEM_SHARD_TIFA, 0, 10))));
        mysteryStages.add(new MysteryStageDef(3, 1500,
                Arrays.asList(
                        new Reward(ITEM_MYSTERY_CRYSTAL, 0, 20),
                        new Reward(ITEM_SHARD_SOLDIER_KING, 0, 15),
                        new Reward(ITEM_LUCKY_BOX, 0, 5)),
                Collections.singletonList(new Reward(ITEM_SHARD_SOLDIER_KING, 0, 15))));
        mysteryStages.add(new MysteryStageDef(4, 3000,
                Arrays.asList(
                        new Reward(ITEM_MYSTERY_CRYSTAL, 0, 30),
                        new Reward(ITEM_SHARD_MEDICI, 0, 20),
                        new Reward(ITEM_COMMON_SPEED, 3, 2)),
                Collections.singletonList(new Reward(ITEM_SHARD_MEDICI, 0, 20))));
        mysteryStages.add(new MysteryStageDef(5, 6000,
                Arrays.asList(
                        new Reward(ITEM_MYSTERY_CRYSTAL, 0, 50),
                        new Reward(ITEM_SHARD_KAIDI, 0, 30),
                        new Reward(ITEM_GOLD_BOX, 0, 10)),
                Collections.singletonList(new Reward(ITEM_SHARD_KAIDI, 0, 30))));
    }

    private void initCommExchangeCatalog() {
        commExchangeCatalog.clear();
        commExchangeById.clear();

        List<CommExchangeCatalogItem> items = Arrays.asList(
                new CommExchangeCatalogItem(310801, "高级招募令 x2", 10, true,
                        new Reward(GID_MOJO, 0, 80), new Reward(ITEM_SENIOR_RECRUIT, 0, 2)),
                new CommExchangeCatalogItem(310802, "通用加速(1小时) x2", 20, false,
                        new Reward(GID_MOJO, 0, 50), new Reward(ITEM_COMMON_SPEED, 1, 2)),
                new CommExchangeCatalogItem(310803, "建筑加速(1小时) x2", 20, false,
                        new Reward(GID_MOJO, 0, 40), new Reward(ITEM_BUILD_SPEED, 1, 2)),
                new CommExchangeCatalogItem(310804, "招募加速(1小时) x2", 20, false,
                        new Reward(GID_MOJO, 0, 40), new Reward(ITEM_RECRUIT_SPEED, 1, 2)),
                new CommExchangeCatalogItem(310805, "黄金魔盒 x2", 15, true,
                        new Reward(GID_MOJO, 0, 100), new Reward(ITEM_GOLD_BOX, 0, 2)),
                new CommExchangeCatalogItem(310806, "兵王碎片 x5", 10, true,
                        new Reward(GID_MOJO, 0, 150), new Reward(ITEM_SHARD_SOLDIER_KING, 0, 5)),
                new CommExchangeCatalogItem(310807, "依恩碎片 x5", 10, false,
                        new Reward(GID_MOJO, 0, 150), new Reward(ITEM_SHARD_IAN, 0, 5)),
                new CommExchangeCatalogItem(310808, "资源宝箱3级 x5", 0, false,
                        new Reward(GID_MOJO, 0, 30), new Reward(ITEM_RES_BOX, 2, 5))
        );
        for (CommExchangeCatalogItem it : items) {
            commExchangeCatalog.add(it);
            commExchangeById.put(Integer.valueOf(it.configId), it);
        }
    }

    private void initStoredValueTiers() {
        storedValueTiers.clear();
        storedValueTierByOrder.clear();

        // Exactly 5 tiers matching official DD_MB_StoredValue.txt (InitialSpines loop 1..5)
        List<StoredValueTierDef> tiers = Arrays.asList(
                new StoredValueTierDef(1, 60, true, "S级副官凯蒂专属技能",
                        Arrays.asList(
                                new Reward(ITEM_SHARD_KAIDI, 0, 10),
                                new Reward(ITEM_SENIOR_RECRUIT, 0, 3),
                                new Reward(ITEM_COMMON_SPEED, 1, 2),
                                new Reward(GID_FREE_MOJO, 0, 100)),
                        Collections.singletonList(new Reward(ITEM_SHARD_KAIDI, 0, 10))),
                new StoredValueTierDef(2, 300, false, "累计储值300金币超值礼",
                        Arrays.asList(
                                new Reward(ITEM_SHARD_KAIDI, 0, 20),
                                new Reward(ITEM_SENIOR_RECRUIT, 0, 5),
                                new Reward(ITEM_BUILD_SPEED, 1, 3),
                                new Reward(GID_FREE_MOJO, 0, 200)),
                        Collections.singletonList(new Reward(ITEM_SHARD_KAIDI, 0, 20))),
                new StoredValueTierDef(3, 1000, false, "累计储值1000金币豪礼",
                        Arrays.asList(
                                new Reward(ITEM_SHARD_TIFA, 0, 20),
                                new Reward(ITEM_GOLD_BOX, 0, 3),
                                new Reward(ITEM_TECH_SPEED, 2, 3),
                                new Reward(GID_FREE_MOJO, 0, 500)),
                        Collections.singletonList(new Reward(ITEM_SHARD_TIFA, 0, 20))),
                new StoredValueTierDef(4, 3000, false, "累计储值3000金币尊享礼",
                        Arrays.asList(
                                new Reward(ITEM_SHARD_MEDICI, 0, 30),
                                new Reward(ITEM_SENIOR_RECRUIT, 0, 10),
                                new Reward(ITEM_COMMON_SPEED, 3, 2),
                                new Reward(GID_FREE_MOJO, 0, 1000)),
                        Collections.singletonList(new Reward(ITEM_SHARD_MEDICI, 0, 30))),
                new StoredValueTierDef(5, 6000, false, "累计储值6000金币至尊礼",
                        Arrays.asList(
                                new Reward(ITEM_SHARD_KAIDI, 0, 50),
                                new Reward(ITEM_GOLD_BOX, 0, 10),
                                new Reward(ITEM_COMMON_SPEED, 3, 5),
                                new Reward(GID_FREE_MOJO, 0, 2000)),
                        Collections.singletonList(new Reward(ITEM_SHARD_KAIDI, 0, 50)))
        );
        for (StoredValueTierDef t : tiers) {
            storedValueTiers.add(t);
            storedValueTierByOrder.put(Integer.valueOf(t.order), t);
        }
    }

    // ==================== Infrastructure Helpers ====================

    private JdbcTemplate jdbc() {
        JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
        if (tpl == null) {
            throw new IllegalStateException("Spring bean 'jdbcTemplate' is not initialized");
        }
        return tpl;
    }

    private Object lockFor(long userId) {
        return Batch2GameplayService.instance.lockFor(userId);
    }

    private static long nowSec() {
        return System.currentTimeMillis() / 1000L;
    }

    private static boolean isBitSet(int mask, int bitIdx) {
        return bitIdx >= 0 && bitIdx < 31 && ((mask & (1 << bitIdx)) != 0);
    }

    private static Map<Integer, Integer> parseIntIntJson(String json) {
        Map<Integer, Integer> out = new LinkedHashMap<Integer, Integer>();
        if (json == null || json.trim().isEmpty()) {
            return out;
        }
        try {
            JSONObject obj = JSON.parseObject(json);
            if (obj != null) {
                for (Map.Entry<String, Object> e : obj.entrySet()) {
                    try {
                        int k = Integer.parseInt(e.getKey());
                        int v = (e.getValue() instanceof Number)
                                ? ((Number) e.getValue()).intValue()
                                : Integer.parseInt(String.valueOf(e.getValue()));
                        if (v > 0) {
                            out.put(Integer.valueOf(k), Integer.valueOf(v));
                        }
                    } catch (Exception ignored) {
                        // ignore malformed entry
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore corrupt json
        }
        return out;
    }

    private static String toIntIntJson(Map<Integer, Integer> map) {
        if (map == null || map.isEmpty()) {
            return "{}";
        }
        Map<String, Integer> strMap = new LinkedHashMap<String, Integer>();
        for (Map.Entry<Integer, Integer> e : map.entrySet()) {
            if (e.getKey() != null && e.getValue() != null && e.getValue().intValue() > 0) {
                strMap.put(String.valueOf(e.getKey()), e.getValue());
            }
        }
        return JSON.toJSONString(strMap);
    }

    private int getOwnedItemCount(long userId, int itemGid) {
        if (ItemService.instance == null || itemGid <= 0) {
            return 0;
        }
        try {
            List<ItemInfo> items = ItemService.instance.getItems(userId, itemGid);
            if (items == null || items.isEmpty()) {
                return 0;
            }
            int total = 0;
            for (ItemInfo item : items) {
                if (item != null && item.getCount() > 0 && !item.isExpireTime()) {
                    total += item.getCount();
                }
            }
            return total;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Deducts Mojo (67174411) or bag item currency atomically via RewardService.
     * Returns null on success, or an error message if funds/items are insufficient.
     */
    private String checkAndPayCurrency(UserInfo user, Reward unitCost, int quantity) {
        if (unitCost == null || unitCost.getCount() <= 0 || quantity <= 0) {
            return null;
        }
        long totalLong = (long) unitCost.getCount() * (long) quantity;
        if (totalLong <= 0L || totalLong > Integer.MAX_VALUE) {
            return "购买数量超出上限";
        }
        int totalCost = (int) totalLong;
        int costGid = unitCost.getId();

        if (costGid == GID_MOJO || costGid == GID_FREE_MOJO) {
            if (user.getMojoAndFreeMojo() < totalCost) {
                return "金币不足，需要 " + totalCost + "，当前 " + user.getMojoAndFreeMojo();
            }
            RewardService.getInstance().pay(user, GID_MOJO, totalCost);
            return null;
        }

        int owned = getOwnedItemCount(user.getId(), costGid);
        if (owned < totalCost) {
            return itemDisplayName(costGid, unitCost.getLevel()) + "不足，需要 " + totalCost + "，当前 " + owned;
        }
        List<ItemInfo> items = ItemService.instance.getItems(user.getId(), costGid);
        int remain = totalCost;
        if (items != null) {
            for (ItemInfo item : items) {
                if (remain <= 0) {
                    break;
                }
                if (item == null || item.getCount() <= 0 || item.isExpireTime()) {
                    continue;
                }
                int take = Math.min(remain, item.getCount());
                RewardService.getInstance().pay(user, costGid, take, item.getLevel());
                remain -= take;
            }
        }
        if (remain > 0) {
            return "扣除道具失败，剩余未扣 " + remain;
        }
        return null;
    }

    public String itemDisplayName(int gid, int level) {
        if (gid == GID_MOJO) return "金币";
        if (gid == GID_FREE_MOJO) return "绑定金币";
        if (gid == ITEM_MYSTERY_CRYSTAL) return "神秘水晶";
        if (gid == ITEM_COMM_EXCHANGE_SCORE) return "兑换积分";
        if (gid == ITEM_SENIOR_RECRUIT) return "高级招募令";
        if (gid == ITEM_NORMAL_RECRUIT) return "普通招募令";
        if (gid == ITEM_GOLD_BOX) return "黄金魔盒";
        if (gid == ITEM_LUCKY_BOX) return "幸运宝箱";
        if (gid == ITEM_RES_BOX) return "资源宝箱" + (level + 1) + "级";
        if (gid == ITEM_COMMON_SPEED) return "通用加速(Lv" + (level + 1) + ")";
        if (gid == ITEM_BUILD_SPEED) return "建筑加速(Lv" + (level + 1) + ")";
        if (gid == ITEM_HEAL_SPEED) return "治疗加速(Lv" + (level + 1) + ")";
        if (gid == ITEM_RECRUIT_SPEED) return "招募加速(Lv" + (level + 1) + ")";
        if (gid == ITEM_TECH_SPEED) return "科技加速(Lv" + (level + 1) + ")";
        if (gid == ITEM_HERO_EXP) return "英雄经验(Lv" + (level + 1) + ")";
        if (gid == ITEM_SHARD_KAIDI) return "凯蒂碎片";
        if (gid == ITEM_SHARD_MEDICI) return "F·美第奇碎片";
        if (gid == ITEM_SHARD_TIFA) return "ZT·蒂法碎片";
        if (gid == ITEM_SHARD_SOLDIER_KING) return "兵王碎片";
        if (gid == ITEM_SHARD_IAN) return "依恩碎片";
        if (gid == ITEM_SHARD_JACK) return "熊猫杰克碎片";
        if (gid == ITEM_ALLIANCE_REDPACKET) return "联盟红包";
        if (gid == ITEM_PRESIDENT_REDPACKET) return "总统红包";
        return "道具#" + gid;
    }

    // ==================== Result Models ====================

    public static class MysteryShopState {
        public long userId;
        public Map<Integer, Integer> boughtCounts = new LinkedHashMap<Integer, Integer>();
        public int totalSpend;
        public int stageClaimedMask;
        public long refreshAt;
    }

    public static class MysteryShopResult {
        public boolean ok = true;
        public String message = "OK";
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public int totalSpend;
        public int stageClaimedMask;
        public long refreshAt;
        public int crystalBalance;
        public List<ViewMysteryShopItem> items = new ArrayList<ViewMysteryShopItem>();
        public List<ViewMysteryStageReward> stageRewards = new ArrayList<ViewMysteryStageReward>();
        public ViewMysteryShopItem updatedItem;
        public ViewMysteryStageReward updatedStage;
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    public static class CommExchangeState {
        public long userId;
        public Map<Integer, Integer> exchangeCounts = new LinkedHashMap<Integer, Integer>();
        public long updatedAt;
    }

    public static class CommExchangeResult {
        public boolean ok = true;
        public String message = "OK";
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public long drawEndTime;
        public long endTime;
        public List<ViewCommExchangeItem> shopItems = new ArrayList<ViewCommExchangeItem>();
        public List<Integer> limits = new ArrayList<Integer>();
        public Map<Integer, Integer> boughtMap = new LinkedHashMap<Integer, Integer>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    public static class StoredValueState {
        public long userId;
        public int rechargedGold;
        public int claimedOrdersMask;
    }

    public static class StoredValueResult {
        public boolean ok = true;
        public String message = "OK";
        public RPCErrorType errorType = RPCErrorType.ErrorDataError;
        public int rechargedGold;
        public int claimedOrdersMask;
        public List<ViewStoredValueItem> tiers = new ArrayList<ViewStoredValueItem>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
    }

    // ==================== 1. MysteryShop (3072) DB & Logic ====================

    private MysteryShopState loadOrCreateMysteryShop(long userId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT bought_counts_json, total_spend, stage_claimed_mask, refresh_at " +
                "FROM user_mystery_shop WHERE user_id = ?",
                new Object[] { userId });
        MysteryShopState st = new MysteryShopState();
        st.userId = userId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.boughtCounts = parseIntIntJson((String) r.get("bought_counts_json"));
            st.totalSpend = r.get("total_spend") instanceof Number ? ((Number) r.get("total_spend")).intValue() : 0;
            st.stageClaimedMask = r.get("stage_claimed_mask") instanceof Number ? ((Number) r.get("stage_claimed_mask")).intValue() : 0;
            st.refreshAt = r.get("refresh_at") instanceof Number ? ((Number) r.get("refresh_at")).longValue() : 0L;
        } else {
            long now = nowSec();
            st.refreshAt = now;
            jdbc().update(
                    "INSERT INTO user_mystery_shop (user_id, bought_counts_json, total_spend, stage_claimed_mask, refresh_at, updated_at) " +
                    "VALUES (?, '{}', 0, 0, ?, ?) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, now, now });
        }
        return st;
    }

    private void saveMysteryShop(MysteryShopState st) {
        long now = nowSec();
        if (st.refreshAt <= 0L) {
            st.refreshAt = now;
        }
        jdbc().update(
                "INSERT INTO user_mystery_shop (user_id, bought_counts_json, total_spend, stage_claimed_mask, refresh_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE bought_counts_json = VALUES(bought_counts_json), " +
                "total_spend = VALUES(total_spend), stage_claimed_mask = VALUES(stage_claimed_mask), " +
                "refresh_at = VALUES(refresh_at), updated_at = VALUES(updated_at)",
                new Object[] {
                        st.userId, toIntIntJson(st.boughtCounts), st.totalSpend,
                        st.stageClaimedMask, st.refreshAt, now
                });
    }

    private ViewMysteryShopItem buildMysteryShopItemView(MysteryCatalogItem def, int buyTimes) {
        ViewMysteryShopItem v = new ViewMysteryShopItem();
        v.id = Integer.valueOf(def.id);
        v.rarity = Integer.valueOf(def.rarity);
        v.maxBuy = Integer.valueOf(def.maxBuy);
        v.buyTimes = Integer.valueOf(buyTimes);
        v.cost = def.cost.clone();
        v.item = def.item.clone();
        return v;
    }

    private ViewMysteryStageReward buildMysteryStageView(MysteryStageDef def, int totalSpend, int claimedMask, boolean isNew) {
        ViewMysteryStageReward v = new ViewMysteryStageReward();
        boolean claimed = isBitSet(claimedMask, def.bitIndex);
        boolean unlocked = totalSpend >= def.stageId;
        int state = claimed ? 2 : (unlocked ? 1 : 0);
        v.stageId = Integer.valueOf(def.stageId);
        v.score = Integer.valueOf(def.stageId);
        v.state = Integer.valueOf(state);
        v.claimedCount = Integer.valueOf(claimed ? 1 : 0);
        v.isNew = Boolean.valueOf(isNew && state == 1);
        v.rewards = cloneRewards(def.rewards);
        v.shine = cloneRewards(def.shine); // MUST be non-null for Lua `#self.data.shine > 0`
        return v;
    }

    private MysteryShopResult populateMysteryResult(UserInfo user, MysteryShopState st, MysteryShopResult res) {
        res.totalSpend = st.totalSpend;
        res.stageClaimedMask = st.stageClaimedMask;
        res.refreshAt = st.refreshAt;
        res.crystalBalance = getOwnedItemCount(user.getId(), ITEM_MYSTERY_CRYSTAL);
        res.items = new ArrayList<ViewMysteryShopItem>(mysteryCatalog.size());
        for (MysteryCatalogItem def : mysteryCatalog) {
            int bought = st.boughtCounts.containsKey(def.id) ? st.boughtCounts.get(def.id).intValue() : 0;
            res.items.add(buildMysteryShopItemView(def, bought));
        }
        res.stageRewards = new ArrayList<ViewMysteryStageReward>(mysteryStages.size());
        boolean markedFirstClaimable = false;
        for (MysteryStageDef sd : mysteryStages) {
            boolean claimed = isBitSet(st.stageClaimedMask, sd.bitIndex);
            boolean claimable = !claimed && st.totalSpend >= sd.stageId;
            boolean isNew = false;
            if (claimable && !markedFirstClaimable) {
                isNew = true;
                markedFirstClaimable = true;
            }
            res.stageRewards.add(buildMysteryStageView(sd, st.totalSpend, st.stageClaimedMask, isNew));
        }
        return res;
    }

    public MysteryShopResult queryMysteryShop(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            MysteryShopState st = loadOrCreateMysteryShop(user.getId());
            return populateMysteryResult(user, st, new MysteryShopResult());
        }
    }

    public MysteryShopResult buyMysteryShop(UserInfo user, int itemId, int count) {
        synchronized (lockFor(user.getId())) {
            MysteryShopState st = loadOrCreateMysteryShop(user.getId());
            MysteryShopResult res = new MysteryShopResult();
            if (count <= 0 || count > MAX_BUY_QUANTITY) {
                res.ok = false;
                res.message = "非法购买数量: " + count;
                return populateMysteryResult(user, st, res);
            }
            MysteryCatalogItem def = mysteryCatalogById.get(Integer.valueOf(itemId));
            if (def == null) {
                res.ok = false;
                res.message = "神秘商店商品不存在: id=" + itemId;
                return populateMysteryResult(user, st, res);
            }
            int alreadyBought = st.boughtCounts.containsKey(def.id) ? st.boughtCounts.get(def.id).intValue() : 0;
            if (def.maxBuy > 0 && alreadyBought + count > def.maxBuy) {
                res.ok = false;
                res.message = "超出限购次数: 已购 " + alreadyBought + "/" + def.maxBuy;
                return populateMysteryResult(user, st, res);
            }

            // D2 transaction order: validate & pay BEFORE granting rewards & mutating DB
            String payErr = checkAndPayCurrency(user, def.cost, count);
            if (payErr != null) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorNoMoreSource;
                res.message = payErr;
                return populateMysteryResult(user, st, res);
            }

            long grantCountLong = (long) def.item.getCount() * (long) count;
            int grantCount = (int) Math.min(Integer.MAX_VALUE, grantCountLong);
            Reward granted = new Reward(def.item.getId(), def.item.getLevel(), grantCount);
            RewardService.getInstance().giveRewards(user, Collections.singletonList(granted));

            int newBought = alreadyBought + count;
            st.boughtCounts.put(Integer.valueOf(def.id), Integer.valueOf(newBought));
            long spendDeltaLong = (def.cost.getId() == ITEM_MYSTERY_CRYSTAL)
                    ? (long) def.cost.getCount() * (long) count * (long) CRYSTAL_TO_SPEND_POINTS
                    : (long) def.cost.getCount() * (long) count;
            st.totalSpend = (int) Math.min(Integer.MAX_VALUE, (long) st.totalSpend + spendDeltaLong);
            saveMysteryShop(st);

            res.updatedItem = buildMysteryShopItemView(def, newBought);
            res.grantedRewards = Collections.singletonList(granted);
            LoggerService.info("[Batch4Shop] MysteryShopBuy uid={} id={} c={} bought={} totalSpend={}",
                    user.getId(), def.id, count, newBought, st.totalSpend);
            return populateMysteryResult(user, st, res);
        }
    }

    public MysteryShopResult claimMysteryStageReward(UserInfo user, int stageIdOrIndex) {
        synchronized (lockFor(user.getId())) {
            MysteryShopState st = loadOrCreateMysteryShop(user.getId());
            MysteryShopResult res = new MysteryShopResult();

            MysteryStageDef target = null;
            for (MysteryStageDef sd : mysteryStages) {
                if (sd.stageId == stageIdOrIndex) {
                    target = sd;
                    break;
                }
            }
            // Friendly 1-based stage index fallback for HTTP smoke tests (e.g. id=1..6)
            if (target == null && stageIdOrIndex >= 1 && stageIdOrIndex <= mysteryStages.size()) {
                target = mysteryStages.get(stageIdOrIndex - 1);
            }
            if (target == null) {
                res.ok = false;
                res.message = "神秘商店阶段档位不存在: id=" + stageIdOrIndex;
                return populateMysteryResult(user, st, res);
            }
            if (isBitSet(st.stageClaimedMask, target.bitIndex)) {
                res.ok = false;
                res.message = "该阶段奖励已领取: stage=" + target.stageId;
                return populateMysteryResult(user, st, res);
            }
            if (st.totalSpend < target.stageId) {
                res.ok = false;
                res.message = "累计消费/积分不足: 当前 " + st.totalSpend + "，需要 " + target.stageId;
                return populateMysteryResult(user, st, res);
            }

            List<Reward> granted = cloneRewards(target.rewards);
            RewardService.getInstance().giveRewards(user, granted);

            st.stageClaimedMask |= (1 << target.bitIndex);
            saveMysteryShop(st);

            res.updatedStage = buildMysteryStageView(target, st.totalSpend, st.stageClaimedMask, false);
            res.grantedRewards = granted;
            LoggerService.info("[Batch4Shop] MysteryShopStageReward uid={} stageId={} mask={}",
                    user.getId(), target.stageId, st.stageClaimedMask);
            return populateMysteryResult(user, st, res);
        }
    }

    public MysteryShopResult addMysteryShopSpend(UserInfo user, int spendDelta) {
        synchronized (lockFor(user.getId())) {
            MysteryShopState st = loadOrCreateMysteryShop(user.getId());
            MysteryShopResult res = new MysteryShopResult();
            if (spendDelta <= 0) {
                res.ok = false;
                res.message = "spendDelta 必须大于 0";
                return populateMysteryResult(user, st, res);
            }
            st.totalSpend = (int) Math.min(Integer.MAX_VALUE, (long) st.totalSpend + (long) spendDelta);
            saveMysteryShop(st);
            LoggerService.info("[Batch4Shop] MysteryShopAddSpend uid={} delta={} totalSpend={}",
                    user.getId(), spendDelta, st.totalSpend);
            return populateMysteryResult(user, st, res);
        }
    }

    // ==================== 2. CommExchange (3108) DB & Logic ====================

    private CommExchangeState loadOrCreateCommExchange(long userId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT exchange_counts_json, updated_at FROM user_comm_exchange WHERE user_id = ?",
                new Object[] { userId });
        CommExchangeState st = new CommExchangeState();
        st.userId = userId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.exchangeCounts = parseIntIntJson((String) r.get("exchange_counts_json"));
            st.updatedAt = r.get("updated_at") instanceof Number ? ((Number) r.get("updated_at")).longValue() : 0L;
        } else {
            long now = nowSec();
            st.updatedAt = now;
            jdbc().update(
                    "INSERT INTO user_comm_exchange (user_id, exchange_counts_json, updated_at) " +
                    "VALUES (?, '{}', ?) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, now });
        }
        return st;
    }

    private void saveCommExchange(CommExchangeState st) {
        long now = nowSec();
        st.updatedAt = now;
        jdbc().update(
                "INSERT INTO user_comm_exchange (user_id, exchange_counts_json, updated_at) " +
                "VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE exchange_counts_json = VALUES(exchange_counts_json), updated_at = VALUES(updated_at)",
                new Object[] { st.userId, toIntIntJson(st.exchangeCounts), now });
    }

    private List<Integer> buildFlatLimits(Map<Integer, Integer> exchangeCounts) {
        List<Integer> flat = new ArrayList<Integer>();
        for (CommExchangeCatalogItem def : commExchangeCatalog) {
            int bought = exchangeCounts.containsKey(def.configId) ? exchangeCounts.get(def.configId).intValue() : 0;
            if (bought > 0) {
                flat.add(Integer.valueOf(def.configId));
                flat.add(Integer.valueOf(bought));
            }
        }
        return flat;
    }

    private CommExchangeResult populateCommExchangeResult(CommExchangeState st, CommExchangeResult res) {
        long now = nowSec();
        res.drawEndTime = now + COMM_EXCHANGE_DURATION_SEC;
        res.endTime = res.drawEndTime + 86400L;
        res.shopItems = new ArrayList<ViewCommExchangeItem>(commExchangeCatalog.size());
        res.boughtMap = new LinkedHashMap<Integer, Integer>();
        for (CommExchangeCatalogItem def : commExchangeCatalog) {
            ViewCommExchangeItem v = new ViewCommExchangeItem();
            v.configId = Integer.valueOf(def.configId);
            v.limitBuy = Integer.valueOf(def.limitBuy);
            v.isNew = Boolean.valueOf(def.isNew);
            v.price = Collections.singletonList(def.price.clone());
            v.rewards = Collections.singletonList(def.reward.clone());
            res.shopItems.add(v);
            int bought = st.exchangeCounts.containsKey(def.configId) ? st.exchangeCounts.get(def.configId).intValue() : 0;
            res.boughtMap.put(Integer.valueOf(def.configId), Integer.valueOf(bought));
        }
        res.limits = buildFlatLimits(st.exchangeCounts);
        return res;
    }

    public CommExchangeResult queryCommExchange(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            CommExchangeState st = loadOrCreateCommExchange(user.getId());
            return populateCommExchangeResult(st, new CommExchangeResult());
        }
    }

    public CommExchangeResult buyCommExchange(UserInfo user, int configId, int num) {
        synchronized (lockFor(user.getId())) {
            CommExchangeState st = loadOrCreateCommExchange(user.getId());
            CommExchangeResult res = new CommExchangeResult();
            if (num <= 0 || num > MAX_BUY_QUANTITY) {
                res.ok = false;
                res.message = "非法兑换数量: " + num;
                return populateCommExchangeResult(st, res);
            }
            CommExchangeCatalogItem def = commExchangeById.get(Integer.valueOf(configId));
            if (def == null) {
                res.ok = false;
                res.message = "通用兑换商品不存在: id=" + configId;
                return populateCommExchangeResult(st, res);
            }
            int alreadyBought = st.exchangeCounts.containsKey(def.configId)
                    ? st.exchangeCounts.get(def.configId).intValue() : 0;
            if (def.limitBuy > 0 && alreadyBought + num > def.limitBuy) {
                res.ok = false;
                res.message = "超出兑换限购次数: 已兑 " + alreadyBought + "/" + def.limitBuy;
                return populateCommExchangeResult(st, res);
            }

            String payErr = checkAndPayCurrency(user, def.price, num);
            if (payErr != null) {
                res.ok = false;
                res.errorType = RPCErrorType.ErrorNoMoreSource;
                res.message = payErr;
                return populateCommExchangeResult(st, res);
            }

            long grantCountLong = (long) def.reward.getCount() * (long) num;
            int grantCount = (int) Math.min(Integer.MAX_VALUE, grantCountLong);
            Reward granted = new Reward(def.reward.getId(), def.reward.getLevel(), grantCount);
            RewardService.getInstance().giveRewards(user, Collections.singletonList(granted));

            int newBought = alreadyBought + num;
            st.exchangeCounts.put(Integer.valueOf(def.configId), Integer.valueOf(newBought));
            saveCommExchange(st);

            res.grantedRewards = Collections.singletonList(granted);
            LoggerService.info("[Batch4Shop] CommExchangeBuy uid={} id={} num={} bought={}",
                    user.getId(), def.configId, num, newBought);
            return populateCommExchangeResult(st, res);
        }
    }

    public CommExchangePanelPayload toCommExchangePanelPayload(CommExchangeResult res) {
        CommExchangePanelPayload payload = new CommExchangePanelPayload();
        payload.shopItems = res.shopItems;
        payload.limits = res.limits;
        payload.drawEndTime = Long.valueOf(res.drawEndTime);
        payload.endTime = Long.valueOf(res.endTime);
        return payload;
    }

    public CommExchangeBuyPayload toCommExchangeBuyPayload(CommExchangeResult res) {
        CommExchangeBuyPayload payload = new CommExchangeBuyPayload();
        payload.rewards = res.grantedRewards;
        payload.limits = res.limits;
        return payload;
    }

    // ==================== 3. StoredValue / NewServerRecharge (1059) DB & Logic ====================

    private StoredValueState loadOrCreateStoredValue(long userId) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT recharged_gold, claimed_orders_mask FROM user_stored_value WHERE user_id = ?",
                new Object[] { userId });
        StoredValueState st = new StoredValueState();
        st.userId = userId;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.rechargedGold = r.get("recharged_gold") instanceof Number ? ((Number) r.get("recharged_gold")).intValue() : 0;
            st.claimedOrdersMask = r.get("claimed_orders_mask") instanceof Number ? ((Number) r.get("claimed_orders_mask")).intValue() : 0;
        } else {
            long now = nowSec();
            jdbc().update(
                    "INSERT INTO user_stored_value (user_id, recharged_gold, claimed_orders_mask, updated_at) " +
                    "VALUES (?, 0, 0, ?) ON DUPLICATE KEY UPDATE user_id = user_id",
                    new Object[] { userId, now });
        }
        return st;
    }

    private void saveStoredValue(StoredValueState st) {
        long now = nowSec();
        jdbc().update(
                "INSERT INTO user_stored_value (user_id, recharged_gold, claimed_orders_mask, updated_at) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE recharged_gold = VALUES(recharged_gold), " +
                "claimed_orders_mask = VALUES(claimed_orders_mask), updated_at = VALUES(updated_at)",
                new Object[] { st.userId, st.rechargedGold, st.claimedOrdersMask, now });
    }

    private StoredValueResult populateStoredValueResult(StoredValueState st, StoredValueResult res) {
        res.rechargedGold = st.rechargedGold;
        res.claimedOrdersMask = st.claimedOrdersMask;
        res.tiers = new ArrayList<ViewStoredValueItem>(storedValueTiers.size());
        for (StoredValueTierDef def : storedValueTiers) {
            ViewStoredValueItem v = new ViewStoredValueItem();
            boolean claimed = isBitSet(st.claimedOrdersMask, def.order - 1);
            int need = Math.max(0, def.totalMoney - st.rechargedGold);
            int status = claimed ? 2 : (need == 0 ? 1 : 0);
            v.order = Integer.valueOf(def.order);
            v.totalMoney = Integer.valueOf(def.totalMoney);
            v.needMoney = Integer.valueOf(need);
            v.status = Integer.valueOf(status);
            v.showSkill = Boolean.valueOf(def.showSkill);
            v.skillText = def.skillText;
            v.rewards = cloneRewards(def.rewards);
            v.showReward = cloneRewards(def.showReward);
            res.tiers.add(v);
        }
        return res;
    }

    public StoredValueResult queryStoredValue(UserInfo user) {
        synchronized (lockFor(user.getId())) {
            StoredValueState st = loadOrCreateStoredValue(user.getId());
            return populateStoredValueResult(st, new StoredValueResult());
        }
    }

    public StoredValueResult addStoredValueRecharge(UserInfo user, int goldDelta) {
        synchronized (lockFor(user.getId())) {
            StoredValueState st = loadOrCreateStoredValue(user.getId());
            StoredValueResult res = new StoredValueResult();
            if (goldDelta <= 0) {
                res.ok = false;
                res.message = "gold 必须大于 0";
                return populateStoredValueResult(st, res);
            }
            st.rechargedGold = (int) Math.min(Integer.MAX_VALUE, (long) st.rechargedGold + (long) goldDelta);
            saveStoredValue(st);
            LoggerService.info("[Batch4Shop] StoredValueAddRecharge uid={} delta={} total={}",
                    user.getId(), goldDelta, st.rechargedGold);
            return populateStoredValueResult(st, res);
        }
    }

    public StoredValueResult claimStoredValue(UserInfo user, int order) {
        synchronized (lockFor(user.getId())) {
            StoredValueState st = loadOrCreateStoredValue(user.getId());
            StoredValueResult res = new StoredValueResult();
            StoredValueTierDef def = storedValueTierByOrder.get(Integer.valueOf(order));
            if (def == null) {
                res.ok = false;
                res.message = "储值有礼档位不存在: o=" + order;
                return populateStoredValueResult(st, res);
            }
            int bitIdx = def.order - 1;
            if (isBitSet(st.claimedOrdersMask, bitIdx)) {
                res.ok = false;
                res.message = "该储值档位奖励已领取: o=" + order;
                return populateStoredValueResult(st, res);
            }
            if (st.rechargedGold < def.totalMoney) {
                res.ok = false;
                res.message = "累计储值不足: 当前 " + st.rechargedGold + "，需要 " + def.totalMoney;
                return populateStoredValueResult(st, res);
            }

            List<Reward> granted = cloneRewards(def.rewards);
            RewardService.getInstance().giveRewards(user, granted);

            st.claimedOrdersMask |= (1 << bitIdx);
            saveStoredValue(st);

            res.grantedRewards = granted;
            LoggerService.info("[Batch4Shop] ClaimNewServerRecharge uid={} order={} mask={}",
                    user.getId(), order, st.claimedOrdersMask);
            return populateStoredValueResult(st, res);
        }
    }

    // ==================== 4. RedPacket (3088), CommonWindow (3099), CommonPopPanel (3056),
    //                        ExpeditionPrepare (1096), UnchartedMonthlyAct (3059) ====================

    public Map<String, Object> queryRedPacketStatus(UserInfo user) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("activityType", ACT_TYPE_RED_PACKET);
        out.put("hasAlliance", user.hasAlliance());
        out.put("allianceId", user.getAllianceId());
        out.put("serviceReady", AllianceRedPackageService.instance != null);
        out.put("ownedAllianceRedPackets", getOwnedItemCount(user.getId(), ITEM_ALLIANCE_REDPACKET));
        out.put("ownedPresidentRedPackets", getOwnedItemCount(user.getId(), ITEM_PRESIDENT_REDPACKET));
        out.put("existingRpcs", Arrays.asList(74001, 74002, 74003, 74004));

        List<Map<String, Object>> activePackets = new ArrayList<Map<String, Object>>();
        if (user.hasAlliance()) {
            try {
                long now = nowSec();
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> rows = jdbc().queryForList(
                        "SELECT id, user_id, alliance_id, finish_time, message " +
                        "FROM red_package WHERE alliance_id = ? AND invalid = 0 AND finish_time > ? " +
                        "ORDER BY id DESC LIMIT 20",
                        new Object[] { user.getAllianceId(), now });
                if (rows != null) {
                    for (Map<String, Object> r : rows) {
                        Map<String, Object> pm = new LinkedHashMap<String, Object>();
                        pm.put("id", r.get("id"));
                        pm.put("senderUserId", r.get("user_id"));
                        pm.put("allianceId", r.get("alliance_id"));
                        pm.put("finishTime", r.get("finish_time"));
                        pm.put("message", r.get("message") != null ? String.valueOf(r.get("message")) : "");
                        activePackets.add(pm);
                    }
                }
            } catch (Exception e) {
                LoggerService.error("[Batch4Shop] queryRedPacketStatus sql warning uid=" + user.getId(), e);
            }
        }
        out.put("activeRedPackets", activePackets);
        out.put("activeCount", activePackets.size());
        return out;
    }

    public Map<String, Object> recordPopPanel(UserInfo user, int actType, long activityId, boolean clicked) {
        synchronized (lockFor(user.getId())) {
            long now = nowSec();
            int clickInc = clicked ? 1 : 0;
            jdbc().update(
                    "INSERT INTO user_batch4_pop_log " +
                    "(user_id, act_type, activity_id, show_count, click_count, last_clicked, last_pop_at, updated_at) " +
                    "VALUES (?, ?, ?, 1, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE show_count = show_count + 1, " +
                    "click_count = click_count + VALUES(click_count), " +
                    "last_clicked = VALUES(last_clicked), last_pop_at = VALUES(last_pop_at), " +
                    "updated_at = VALUES(updated_at)",
                    new Object[] { user.getId(), actType, activityId, clickInc, clickInc, now, now });

            Map<String, Object> out = new LinkedHashMap<String, Object>();
            out.put("ok", true);
            out.put("userId", user.getId());
            out.put("actType", actType);
            out.put("activityId", activityId);
            out.put("clicked", clicked);
            out.put("recordedAt", now);
            out.put("popLogs", loadPopLogs(user.getId()));
            return out;
        }
    }

    private List<Map<String, Object>> loadPopLogs(long userId) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT act_type, activity_id, show_count, click_count, last_clicked, last_pop_at " +
                    "FROM user_batch4_pop_log WHERE user_id = ? ORDER BY last_pop_at DESC LIMIT 50",
                    new Object[] { userId });
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    Map<String, Object> m = new LinkedHashMap<String, Object>();
                    m.put("actType", r.get("act_type") instanceof Number ? ((Number) r.get("act_type")).intValue() : 0);
                    m.put("activityId", r.get("activity_id") instanceof Number ? ((Number) r.get("activity_id")).longValue() : 0L);
                    m.put("showCount", r.get("show_count") instanceof Number ? ((Number) r.get("show_count")).intValue() : 0);
                    m.put("clickCount", r.get("click_count") instanceof Number ? ((Number) r.get("click_count")).intValue() : 0);
                    Object lc = r.get("last_clicked");
                    boolean lastClicked = (lc instanceof Boolean) ? ((Boolean) lc).booleanValue()
                            : (lc instanceof Number && ((Number) lc).intValue() != 0);
                    m.put("lastClicked", lastClicked);
                    m.put("lastPopAt", r.get("last_pop_at") instanceof Number ? ((Number) r.get("last_pop_at")).longValue() : 0L);
                    list.add(m);
                }
            }
        } catch (Exception e) {
            LoggerService.error("[Batch4Shop] loadPopLogs warning uid=" + userId, e);
        }
        return list;
    }

    public Map<String, Object> queryCommonWindowStatus(UserInfo user) {
        Map<String, Object> out = new LinkedHashMap<String, Object>();

        Map<String, Object> commonWindow = new LinkedHashMap<String, Object>();
        commonWindow.put("activityType", ACT_TYPE_COMMON_WINDOW);
        commonWindow.put("existingRpc", 892206);
        out.put("commonWindow", commonWindow);

        Map<String, Object> commonPopPanel = new LinkedHashMap<String, Object>();
        commonPopPanel.put("activityType", ACT_TYPE_COMMON_POP_PANEL);
        commonPopPanel.put("existingRpc", 892206);
        out.put("commonPopPanel", commonPopPanel);

        out.put("popLogs", loadPopLogs(user.getId()));

        // 1096 ExpeditionPrepare (existing RPCs 820089-820092 in ExpeditionWarHandler)
        Map<String, Object> expPrep = new LinkedHashMap<String, Object>();
        expPrep.put("activityType", ACT_TYPE_EXPEDITION_PREPARE);
        expPrep.put("existingRpcs", Arrays.asList(820089, 820090, 820091, 820092));
        boolean warActive = false;
        long warId = 0L;
        boolean inFight = false;
        try {
            if (ExpeditionWarService.instance != null) {
                ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
                if (war != null) {
                    warActive = true;
                    warId = war.getId();
                    inFight = war.inFight();
                }
            }
        } catch (Exception e) {
            LoggerService.error("[Batch4Shop] expeditionPrepare status warning", e);
        }
        expPrep.put("warActive", warActive);
        expPrep.put("warId", warId);
        expPrep.put("inFight", inFight);
        out.put("expeditionPrepare", expPrep);

        // 3059 UnchartedMonthlyAct (existing service UnrivaledMonthlyActivityService)
        Map<String, Object> monthly = new LinkedHashMap<String, Object>();
        monthly.put("activityType", ACT_TYPE_UNCHARTED_MONTHLY);
        monthly.put("existingRpcs", Arrays.asList(940050, 940051, 940052, 940053, 940054, 940055, 940056, 940057, 940058));
        boolean actOpen = false;
        long monthlyActId = 0L;
        int accScore = 0;
        int rankScore = 0;
        int battleCount = 0;
        try {
            if (UnrivaledMonthlyActivityManager.instance != null) {
                UnrivaledMonthlyActivityConf cur = UnrivaledMonthlyActivityManager.instance.getCurAct();
                if (cur != null) {
                    actOpen = true;
                    monthlyActId = cur.getId();
                    if (UnrivaledMonthlyActivityService.instance != null) {
                        UserUnrivaledMonthlyActivity ua = UnrivaledMonthlyActivityService.instance
                                .queryUserUnrivaledMonthlyActivity(user.getId(), monthlyActId);
                        if (ua != null) {
                            accScore = ua.getAccumulateScore();
                            rankScore = ua.getRankScore();
                            battleCount = ua.getBattleCount();
                        }
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("[Batch4Shop] unchartedMonthly status warning", e);
        }
        monthly.put("actOpen", actOpen);
        monthly.put("activityId", monthlyActId);
        monthly.put("accumulateScore", accScore);
        monthly.put("rankScore", rankScore);
        monthly.put("battleCount", battleCount);
        out.put("unchartedMonthlyAct", monthly);

        return out;
    }

    // ==================== FastJSON-Safe Pack Helpers (ZERO raw MessageBase/Reward!) ====================

    private static List<Reward> cloneRewards(List<Reward> src) {
        List<Reward> list = new ArrayList<Reward>();
        if (src != null) {
            for (Reward r : src) {
                if (r != null) {
                    list.add(r.clone());
                }
            }
        }
        return list;
    }

    private Map<String, Object> packReward(Reward r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("id", r.getId());
        m.put("level", r.getLevel());
        m.put("count", r.getCount());
        m.put("name", itemDisplayName(r.getId(), r.getLevel()));
        return m;
    }

    private List<Map<String, Object>> packRewards(List<Reward> list) {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        if (list != null) {
            for (Reward r : list) {
                if (r != null) {
                    out.add(packReward(r));
                }
            }
        }
        return out;
    }

    private Map<String, Object> packMysteryShopItem(ViewMysteryShopItem it) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (it == null) {
            return m;
        }
        int id = (it.id != null) ? it.id.intValue() : 0;
        int maxBuy = (it.maxBuy != null) ? it.maxBuy.intValue() : 0;
        int buyTimes = (it.buyTimes != null) ? it.buyTimes.intValue() : 0;
        MysteryCatalogItem def = mysteryCatalogById.get(Integer.valueOf(id));
        m.put("id", id);
        m.put("name", def != null ? def.name : ("商品#" + id));
        m.put("rarity", it.rarity != null ? it.rarity.intValue() : 0);
        m.put("maxBuy", maxBuy);
        m.put("buyTimes", buyTimes);
        m.put("remaining", maxBuy > 0 ? Math.max(0, maxBuy - buyTimes) : -1);
        m.put("cost", packReward(it.cost));
        m.put("item", packReward(it.item));
        return m;
    }

    private Map<String, Object> packMysteryStage(ViewMysteryStageReward st) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (st == null) {
            return m;
        }
        m.put("stageId", st.stageId != null ? st.stageId.intValue() : 0);
        m.put("score", st.score != null ? st.score.intValue() : 0);
        m.put("state", st.state != null ? st.state.intValue() : 0);
        m.put("claimedCount", st.claimedCount != null ? st.claimedCount.intValue() : 0);
        m.put("isNew", st.isNew != null && st.isNew.booleanValue());
        m.put("rewards", packRewards(st.rewards));
        m.put("shine", packRewards(st.shine));
        return m;
    }

    public Map<String, Object> packMysteryShop(MysteryShopResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("activityType", ACT_TYPE_MYSTERY_SHOP);
        m.put("totalSpend", r.totalSpend);
        m.put("stageClaimedMask", r.stageClaimedMask);
        m.put("refreshAt", r.refreshAt);
        m.put("crystalBalance", r.crystalBalance);
        List<Map<String, Object>> itemList = new ArrayList<Map<String, Object>>();
        if (r.items != null) {
            for (ViewMysteryShopItem it : r.items) {
                itemList.add(packMysteryShopItem(it));
            }
        }
        m.put("items", itemList);
        List<Map<String, Object>> stageList = new ArrayList<Map<String, Object>>();
        if (r.stageRewards != null) {
            for (ViewMysteryStageReward sr : r.stageRewards) {
                stageList.add(packMysteryStage(sr));
            }
        }
        m.put("stageRewards", stageList);
        if (r.updatedItem != null) {
            m.put("updatedItem", packMysteryShopItem(r.updatedItem));
        }
        if (r.updatedStage != null) {
            m.put("updatedStage", packMysteryStage(r.updatedStage));
        }
        m.put("grantedRewards", packRewards(r.grantedRewards));
        return m;
    }

    public Map<String, Object> packCommExchange(CommExchangeResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("activityType", ACT_TYPE_COMM_EXCHANGE);
        m.put("drawEndTime", r.drawEndTime);
        m.put("endTime", r.endTime);
        m.put("limits", r.limits != null ? new ArrayList<Integer>(r.limits) : new ArrayList<Integer>());

        List<Map<String, Object>> shopList = new ArrayList<Map<String, Object>>();
        if (r.shopItems != null) {
            for (ViewCommExchangeItem it : r.shopItems) {
                Map<String, Object> im = new LinkedHashMap<String, Object>();
                int cid = (it.configId != null) ? it.configId.intValue() : 0;
                int lb = (it.limitBuy != null) ? it.limitBuy.intValue() : 0;
                int bought = (r.boughtMap != null && r.boughtMap.containsKey(cid))
                        ? r.boughtMap.get(cid).intValue() : 0;
                CommExchangeCatalogItem def = commExchangeById.get(Integer.valueOf(cid));
                im.put("configId", cid);
                im.put("name", def != null ? def.name : ("兑换项#" + cid));
                im.put("limitBuy", lb);
                im.put("bought", bought);
                im.put("remaining", lb > 0 ? Math.max(0, lb - bought) : -1);
                im.put("isNew", it.isNew != null && it.isNew.booleanValue());
                im.put("price", packRewards(it.price));
                im.put("rewards", packRewards(it.rewards));
                shopList.add(im);
            }
        }
        m.put("items", shopList);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        return m;
    }

    public Map<String, Object> packStoredValue(StoredValueResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("activityType", ACT_TYPE_STORED_VALUE);
        m.put("rechargedGold", r.rechargedGold);
        m.put("claimedOrdersMask", r.claimedOrdersMask);
        List<Map<String, Object>> tierList = new ArrayList<Map<String, Object>>();
        if (r.tiers != null) {
            for (ViewStoredValueItem t : r.tiers) {
                Map<String, Object> tm = new LinkedHashMap<String, Object>();
                tm.put("order", t.order != null ? t.order.intValue() : 0);
                tm.put("totalMoney", t.totalMoney != null ? t.totalMoney.intValue() : 0);
                tm.put("needMoney", t.needMoney != null ? t.needMoney.intValue() : 0);
                tm.put("status", t.status != null ? t.status.intValue() : 0);
                tm.put("showSkill", t.showSkill != null && t.showSkill.booleanValue());
                tm.put("skillText", t.skillText != null ? t.skillText : "");
                tm.put("rewards", packRewards(t.rewards));
                tm.put("showReward", packRewards(t.showReward));
                tierList.add(tm);
            }
        }
        m.put("tiers", tierList);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        return m;
    }
}
