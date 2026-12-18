package com.camelgames.doomsdayserver.gameplay13885;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewAtkBossAttackResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewAtkBossDailyReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewAtkBossDiscountGift;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewAtkBossOneKeyResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewAtkBossReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewAtkBossRewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewDrawLuckyBigReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewDrawLuckyCellReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewDrawLuckyLoop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewDrawLuckyRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewLockBoxBoxDetail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewLockBoxDayDetail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewLockBoxRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewLockBoxRankRewardDetail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewLockBoxScoreReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch5GameplayA.ViewLockBoxTask;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Phase 4 Batch 5 GameplayA Service.
 * Single source of truth shared by:
 *   - Official MessagePack/HTTP RPC Handler (Batch5GameplayAHandler)
 *   - HybridCLR / HTTP JSON Bridge Servlet (Gameplay13885Servlet)
 *
 * Modules (3 standalone 1.3.885 gameplay activities):
 *   1. 3098 ShootTarget        (DrawLucky 930300-930305, 930307-930309) -> doomsday_game1.user_shoot_target
 *   2. 3079 LockBox            (970620-970625)                          -> doomsday_game1.user_lockbox
 *   3. 3069 FightBossActivity  (930220-930226, 90228-90229)             -> doomsday_game1.user_fight_boss
 *
 * Critical Rules Enforced:
 *   - STATIC INIT ORDER: `instance` is declared BELOW ALL `static final` constants and catalogs.
 *   - FASTJSON SAFETY: Every `pack*` method returns plain LinkedHashMap / ArrayList / primitives;
 *     ZERO raw `MessageBase` or `Reward` objects are placed inside HTTP JSON maps.
 *   - ITEM.XML VERIFIED: Every Reward GID + 0-based data level is verified in `conf/item.xml`.
 *   - D2 TRANSACTION ORDER: Validate -> RewardService pay/giveRewards -> JdbcTemplate persist.
 */
public class Batch5GameplayAService {

    // Official Activity Type IDs (verified in official-apk/extracted/lua/utils/globaltype.txt)
    public static final int ACT_TYPE_FIGHT_BOSS = 3069;
    public static final int ACT_TYPE_LOCK_BOX = 3079;
    public static final int ACT_TYPE_SHOOT_TARGET = 3098;

    // Default Activity IDs
    public static final long DEFAULT_SHOOT_TARGET_ACT_ID = 3098001L;
    public static final long DEFAULT_LOCK_BOX_ACT_ID = 3079001L;
    public static final long DEFAULT_FIGHT_BOSS_ACT_ID = 3069001L;

    // Official Currency & Activity Item GIDs
    public static final int GID_MOJO = GlobalType.mojo.id();            // 67174411 金币
    public static final int OFFICIAL_ITEM_SHOOT_AMMO = 67240522;        // ShootTargetAmmo (打靶子弹; gold fallback if unregistered)
    public static final int ITEM_LOCKBOX_KEY = 67502368;                // 战术密码 (item.xml lv=1 -> data lv=0)
    public static final int ITEM_FIGHTBOSS_AMMO = 67502355;             // 充气锤 (item.xml lv=1 -> data lv=0)

    // Verified Reward Item GIDs (ALL verified in services/game-server/conf/item.xml)
    // NOTE: XML <level> is mapped via ConfUtil.getDataLevel(lv) = max(0, lv - 1)
    public static final int ITEM_SPEED_COMMON = 67240022;               // 通用加速: lv0=5m, lv1=1h, lv2=2h, lv3=8h
    public static final int ITEM_SPEED_BUILD = 67240036;                // 建筑加速: lv0=5m, lv1=1h, lv2=2h, lv3=8h
    public static final int ITEM_SPEED_HEAL = 67240050;                 // 治疗加速: lv0=5m, lv1=1h, lv2=2h, lv3=8h
    public static final int ITEM_SPEED_RECRUIT = 67240064;              // 招募加速: lv0=5m, lv1=1h, lv2=2h, lv3=8h
    public static final int ITEM_SPEED_TECH = 67240078;                 // 科技加速: lv0=5m, lv1=1h, lv2=2h, lv3=8h
    public static final int ITEM_PACK_OIL = 67240092;                   // 石油包: lv3=50K, lv4=100K
    public static final int ITEM_PACK_IRON = 67240098;                  // 铁矿包: lv3=10K, lv4=20K
    public static final int ITEM_PACK_RARE = 67240104;                  // 稀土包: lv3=5K, lv4=10K
    public static final int ITEM_PACK_FOOD = 67240110;                  // 粮食包: lv3=50K, lv4=100K
    public static final int ITEM_LEADER_MEDAL = 67240124;               // 领袖勋章: lv2=100, lv3=500
    public static final int ITEM_RES_BOX = 67240142;                    // 资源宝箱: lv0=1级, lv1=2级, lv2=3级, lv3=4级
    public static final int ITEM_SENIOR_RECRUIT = 67240179;             // 高级招募令: lv0
    public static final int ITEM_HERO_SKILL_EXP = 67240181;             // 英雄技能经验50: lv0
    public static final int ITEM_PURPLE_HERO_SHARD = 67240186;          // 紫色英雄碎片: lv0
    public static final int ITEM_LUCKY_BOX = 67240195;                  // 幸运宝箱: lv0
    public static final int ITEM_GOLD_BOX = 67240220;                   // 黄金魔盒: lv1=q4, lv2=q5
    public static final int ITEM_URANIUM_BOX = 67240233;                // 铀矿魔盒: lv0=q3, lv1=q4, lv2=q5
    public static final int ITEM_SUPER_BONE = 67240280;                 // 超金骨骼: lv0
    public static final int ITEM_NORMAL_ARM_BOX = 67240328;             // 普通军备箱: lv0
    public static final int ITEM_SENIOR_ARM_BOX = 67240329;             // 高级军备箱: lv0
    public static final int ITEM_TITAN_ALLOY = 67240368;                // 泰坦装备合金: lv0
    public static final int ITEM_TITAN_CHIP = 67240369;                 // 泰坦装备芯片: lv0
    public static final int ITEM_WARPLANE_ALLOY = 67240388;             // 战机合金: lv0
    public static final int ITEM_WARPLANE_BLUEPRINT = 67240389;         // 战机蓝图: lv0
    public static final int ITEM_WARPLANE_PART = 67240390;              // 战机组件: lv0
    public static final int ITEM_WARPLANE_MODULE = 67240391;            // 战机数据模组: lv0
    public static final int ITEM_HERO_EQUIP_ALLOY = 67240437;           // 副官装备合金: lv0
    public static final int ITEM_HERO_EQUIP_STONE = 67240438;           // 副官装备精石: lv0
    public static final int ITEM_HERO_EQUIP_CORE = 67240439;            // 副官装备精核: lv0
    public static final int ITEM_FBA_PARTY_SKIN = 67240452;             // 自选派对副官皮肤: lv0
    public static final int ITEM_FBA_GRIFFIN_MAT = 67240454;            // 狮鹫升级道具: lv0
    public static final int ITEM_WARPLANE_CORE = 67240458;              // 战机装备核心: lv0
    public static final int ITEM_ETERNAL_CORE = 67240463;               // 永恒核心: lv0
    public static final int ITEM_FBA_DANCE_SHARD = 67698805;            // 舞动甜心碎片: lv0
    public static final int ITEM_DIAMOND_PACK = 67239980;               // 钻石礼包(100): lv5

    // ==================== 1. 3098 ShootTarget Constants ====================
    public static final int SHOOT_CELL_COUNT = 15;
    public static final int SHOOT_BIG_CELL_ID = 1;
    public static final int SHOOT_MOJO_PER_SHOT = 50;
    public static final int SHOOT_SCORE_PER_SHOT = 10;
    public static final int SHOOT_SCORE_BIG_BONUS = 100;
    private static final int[] SHOOT_LOOP_MILESTONES = new int[] { 2, 5, 10, 15, 25 };

    // ==================== 2. 3079 LockBox Constants ====================
    public static final int LOCKBOX_TOTAL_DAYS = 7;
    public static final int LOCKBOX_KEYS_REQUIRED = 5;
    private static final int[] LOCKBOX_SCORE_TIERS = new int[] { 100, 300, 600, 1000, 1500 };
    private static final int LOCKBOX_KEY_TIER_INDEX = 2; // 3rd tier (score=600) awards 1 Tactical Key (67502368)
    private static final String[] LOCKBOX_DAY_TITLES = new String[] {
            "第一阶段：前线集结", "第二阶段：城防加固", "第三阶段：科研突破",
            "第四阶段：战备扩军", "第五阶段：精锐出击", "第六阶段：战机整备", "第七阶段：终极决战"
    };
    private static final String[] LOCKBOX_DAY_DESCS = new String[] {
            "完成城市建设与资源筹备任务，赢取战术密码。",
            "强化基地防御与设施升级，推进密码破解进度。",
            "推进科技研究并消耗加速道具，获取大量行动积分。",
            "扩充主力部队规模，达成积分目标解锁密码。",
            "参与野外清剿与首领作战，赢取高阶战备物资。",
            "强化副官与战机武装，冲刺每日积分榜前列。",
            "综合战力全面冲刺，集齐5枚战术密码开启超级密码箱！"
    };

    // ==================== 3. 3069 FightBossActivity Constants ====================
    public static final int FBA_BOSS1_MAX_HP = 100;
    public static final int FBA_UNLOCK_AUTO_ATK = 5;
    public static final int FBA_AIRDROP_CONVERT_RATIO = 100;
    public static final int FBA_COST_PER_ATTACK = 1;
    public static final int FBA_MOJO_PER_ATTACK = 30;
    public static final int FBA_DAILY_SCORE_TARGET = 100;
    public static final int FBA_RANK_MIN_SCORE = 100;
    public static final int FBA_ONE_KEY_TIP_COUNT = 10;
    public static final int FBA_ONE_KEY_USE_LIMIT = 100;
    public static final int FBA_MAX_REWARD_LOGS = 200;
    public static final int FBA_MAX_AIRDROP_LOGS = 50;
    public static final String FBA_BOX_ICON = "icon_FightbossBox_dragon";

    // ==================== Static Catalog Classes ====================

    public static class ShootBigPrizeDef {
        public final int confId;
        public final int rewardType; // 0=Normal, 1=Treasure
        public final int limitCount;
        public final int recommend;
        public final int gid;
        public final int level;
        public final int count;

        public ShootBigPrizeDef(int confId, int rewardType, int limitCount, int recommend, int gid, int level, int count) {
            this.confId = confId;
            this.rewardType = rewardType;
            this.limitCount = limitCount;
            this.recommend = recommend;
            this.gid = gid;
            this.level = level;
            this.count = count;
        }

        public Reward toReward() {
            return new Reward(gid, level, count);
        }
    }

    public static class ShootSmallCellDef {
        public final int cellId; // 2..15
        public final int confId;
        public final int gid;
        public final int level;
        public final int count;

        public ShootSmallCellDef(int cellId, int confId, int gid, int level, int count) {
            this.cellId = cellId;
            this.confId = confId;
            this.gid = gid;
            this.level = level;
            this.count = count;
        }

        public Reward toReward() {
            return new Reward(gid, level, count);
        }
    }

    public static class FbaGiftDef {
        public final int id;
        public final int payConfigId; // -1 = free sequential claim
        public final boolean newTip;
        public final boolean shineTip;
        public final List<int[]> rewardSpecs; // each: {gid, level, count}

        public FbaGiftDef(int id, int payConfigId, boolean newTip, boolean shineTip, List<int[]> rewardSpecs) {
            this.id = id;
            this.payConfigId = payConfigId;
            this.newTip = newTip;
            this.shineTip = shineTip;
            this.rewardSpecs = rewardSpecs;
        }

        public List<Reward> toRewards() {
            List<Reward> list = new ArrayList<Reward>();
            for (int[] s : rewardSpecs) {
                list.add(new Reward(s[0], s[1], s[2]));
            }
            return list;
        }
    }

    public static class FbaBossRewardDef {
        public final int id;
        public final int bossId; // 1=Normal, 2=Super
        public final int type;   // 1=attack, 2=defeat
        public final int ratio;
        public final int maxCount;
        public final boolean newTip;
        public final boolean shineTip;
        public final int gid;
        public final int level;
        public final int count;

        public FbaBossRewardDef(int id, int bossId, int type, int ratio, int maxCount,
                boolean newTip, boolean shineTip, int gid, int level, int count) {
            this.id = id;
            this.bossId = bossId;
            this.type = type;
            this.ratio = ratio;
            this.maxCount = maxCount;
            this.newTip = newTip;
            this.shineTip = shineTip;
            this.gid = gid;
            this.level = level;
            this.count = count;
        }

        public Reward toReward() {
            return new Reward(gid, level, count);
        }
    }

    private static final List<ShootBigPrizeDef> SHOOT_BIG_PRIZES = Collections.unmodifiableList(Arrays.asList(
            // Normal round grand prizes (r_t = 0)
            new ShootBigPrizeDef(101, 0, 10, 1, ITEM_SENIOR_RECRUIT, 0, 5),
            new ShootBigPrizeDef(102, 0, 10, 0, ITEM_TITAN_CHIP, 0, 10),
            new ShootBigPrizeDef(103, 0, 10, 0, ITEM_WARPLANE_BLUEPRINT, 0, 10),
            new ShootBigPrizeDef(104, 0, 10, 0, ITEM_HERO_EQUIP_CORE, 0, 10),
            new ShootBigPrizeDef(105, 0, 10, 0, ITEM_SENIOR_ARM_BOX, 0, 3),
            new ShootBigPrizeDef(106, 0, 10, 0, ITEM_URANIUM_BOX, 2, 2),
            // Treasure round grand prizes (r_t = 1, selectable on multiples of 5)
            new ShootBigPrizeDef(201, 1, 5, 1, ITEM_ETERNAL_CORE, 0, 5),
            new ShootBigPrizeDef(202, 1, 5, 1, ITEM_WARPLANE_CORE, 0, 5),
            new ShootBigPrizeDef(203, 1, 5, 0, ITEM_SUPER_BONE, 0, 10),
            new ShootBigPrizeDef(204, 1, 5, 0, ITEM_GOLD_BOX, 2, 5)
    ));

    private static final List<ShootSmallCellDef> SHOOT_SMALL_CELLS = Collections.unmodifiableList(Arrays.asList(
            new ShootSmallCellDef(2, 1002, ITEM_SPEED_COMMON, 1, 3),
            new ShootSmallCellDef(3, 1003, ITEM_SPEED_BUILD, 1, 3),
            new ShootSmallCellDef(4, 1004, ITEM_SPEED_RECRUIT, 1, 3),
            new ShootSmallCellDef(5, 1005, ITEM_SPEED_TECH, 1, 3),
            new ShootSmallCellDef(6, 1006, ITEM_SPEED_HEAL, 1, 3),
            new ShootSmallCellDef(7, 1007, ITEM_PACK_FOOD, 3, 2),
            new ShootSmallCellDef(8, 1008, ITEM_PACK_OIL, 3, 2),
            new ShootSmallCellDef(9, 1009, ITEM_PACK_IRON, 3, 2),
            new ShootSmallCellDef(10, 1010, ITEM_PACK_RARE, 3, 2),
            new ShootSmallCellDef(11, 1011, ITEM_RES_BOX, 1, 2),
            new ShootSmallCellDef(12, 1012, ITEM_LUCKY_BOX, 0, 2),
            new ShootSmallCellDef(13, 1013, ITEM_HERO_SKILL_EXP, 0, 5),
            new ShootSmallCellDef(14, 1014, ITEM_PURPLE_HERO_SHARD, 0, 5),
            new ShootSmallCellDef(15, 1015, ITEM_LEADER_MEDAL, 2, 2)
    ));

    private static final List<FbaBossRewardDef> FBA_BOSS_REWARDS = Collections.unmodifiableList(Arrays.asList(
            // Boss 1 (Normal) Attack Rewards (bid=1, t=1)
            new FbaBossRewardDef(1001, 1, 1, 2000, 0, false, false, ITEM_SPEED_COMMON, 1, 2),
            new FbaBossRewardDef(1002, 1, 1, 1800, 0, false, false, ITEM_SPEED_RECRUIT, 1, 2),
            new FbaBossRewardDef(1003, 1, 1, 1600, 0, false, false, ITEM_RES_BOX, 1, 2),
            new FbaBossRewardDef(1004, 1, 1, 1500, 0, false, false, ITEM_HERO_SKILL_EXP, 0, 3),
            new FbaBossRewardDef(1005, 1, 1, 1200, 0, false, false, ITEM_LUCKY_BOX, 0, 1),
            new FbaBossRewardDef(1006, 1, 1, 1000, 0, false, true, ITEM_SENIOR_RECRUIT, 0, 1),
            new FbaBossRewardDef(1007, 1, 1, 900, 0, true, true, ITEM_TITAN_ALLOY, 0, 3),
            // Boss 1 (Normal) Defeat Rewards (bid=1, t=2)
            new FbaBossRewardDef(2001, 1, 2, 4000, 0, true, true, ITEM_GOLD_BOX, 1, 1),
            new FbaBossRewardDef(2002, 1, 2, 3000, 0, false, true, ITEM_NORMAL_ARM_BOX, 0, 2),
            new FbaBossRewardDef(2003, 1, 2, 3000, 0, false, false, ITEM_SPEED_COMMON, 2, 3),
            // Boss 2 (Super) Attack Rewards (bid=2, t=1)
            new FbaBossRewardDef(3001, 2, 1, 500, 5, true, true, ITEM_FBA_DANCE_SHARD, 0, 2),
            new FbaBossRewardDef(3002, 2, 1, 800, 3, true, true, ITEM_FBA_PARTY_SKIN, 0, 1),
            new FbaBossRewardDef(3003, 2, 1, 1200, 10, false, true, ITEM_FBA_GRIFFIN_MAT, 0, 3),
            new FbaBossRewardDef(3004, 2, 1, 1500, 0, false, true, ITEM_WARPLANE_MODULE, 0, 2),
            new FbaBossRewardDef(3005, 2, 1, 2000, 0, false, false, ITEM_HERO_EQUIP_STONE, 0, 3),
            new FbaBossRewardDef(3006, 2, 1, 2000, 0, false, false, ITEM_URANIUM_BOX, 1, 1),
            new FbaBossRewardDef(3007, 2, 1, 2000, 0, false, false, ITEM_SPEED_COMMON, 3, 1)
    ));

    private static final List<FbaGiftDef> FBA_GIFT_CHAIN = Collections.unmodifiableList(Arrays.asList(
            new FbaGiftDef(1, -1, true, true, Arrays.asList(
                    new int[] { ITEM_FIGHTBOSS_AMMO, 0, 5 },
                    new int[] { ITEM_SPEED_COMMON, 1, 3 },
                    new int[] { ITEM_RES_BOX, 1, 2 }
            )),
            new FbaGiftDef(2, -1, false, true, Arrays.asList(
                    new int[] { ITEM_FIGHTBOSS_AMMO, 0, 8 },
                    new int[] { ITEM_LUCKY_BOX, 0, 2 },
                    new int[] { ITEM_SPEED_RECRUIT, 2, 2 }
            )),
            new FbaGiftDef(3, -1, false, true, Arrays.asList(
                    new int[] { ITEM_FIGHTBOSS_AMMO, 0, 10 },
                    new int[] { ITEM_SENIOR_RECRUIT, 0, 2 },
                    new int[] { ITEM_GOLD_BOX, 1, 1 }
            )),
            new FbaGiftDef(4, -1, false, true, Arrays.asList(
                    new int[] { ITEM_FIGHTBOSS_AMMO, 0, 15 },
                    new int[] { ITEM_TITAN_CHIP, 0, 3 },
                    new int[] { ITEM_WARPLANE_BLUEPRINT, 0, 3 }
            ))
    ));

    // CRITICAL STATIC INIT ORDER: `instance` MUST be declared BELOW ALL `static final` constants & catalogs!
    public static final Batch5GameplayAService instance = new Batch5GameplayAService();

    private final Random random = new Random();

    // ==================== Shared Infrastructure ====================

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

    private static String todayUtc() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }

    private static long endOfDayOffsetSec(int dayOffsetFromToday) {
        long now = nowSec();
        long dayStart = (now / 86400L) * 86400L;
        return dayStart + (dayOffsetFromToday + 1L) * 86400L;
    }

    private static boolean isItemRegistered(int itemGid) {
        if (itemGid <= 0) {
            return false;
        }
        try {
            return ConfigManager.getInstance() != null
                    && ConfigManager.getInstance().getItemConfMap() != null
                    && ConfigManager.getInstance().getItemConfMap().containsKey(itemGid);
        } catch (Exception ignored) {
            return false;
        }
    }

    private int getTotalOwnedItemCount(long userId, int itemGid) {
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
        } catch (Exception ignored) {
            return 0;
        }
    }

    /**
     * Pays item cost using owned item units first (when registered & owned),
     * falling back to gold/mojo for the remaining deficit so gameplay remains
     * playable even without IAP bullet packs. Returns null on success or Chinese error.
     */
    private String payItemOrMojoPartial(UserInfo user, int itemGid, int needCount, int mojoPerUnit, String sceneLabel) {
        if (needCount <= 0) {
            return null;
        }
        int ownedUse = 0;
        if (itemGid > 0 && isItemRegistered(itemGid)) {
            int owned = getTotalOwnedItemCount(user.getId(), itemGid);
            ownedUse = Math.min(owned, needCount);
        }
        int deficit = needCount - ownedUse;
        int mojoCost = deficit * mojoPerUnit;
        if (mojoCost > 0 && user.getMojoAndFreeMojo() < mojoCost) {
            return sceneLabel + " 道具与金币不足（需要 " + rewardDisplayName(itemGid) + " x" + needCount
                    + " 或补充金币 " + mojoCost + "）";
        }
        if (ownedUse > 0) {
            List<ItemInfo> items = ItemService.instance.getItems(user.getId(), itemGid);
            int remain = ownedUse;
            if (items != null) {
                for (ItemInfo item : items) {
                    if (remain <= 0) {
                        break;
                    }
                    if (item == null || item.getCount() <= 0 || item.isExpireTime()) {
                        continue;
                    }
                    int take = Math.min(remain, item.getCount());
                    RewardService.getInstance().pay(user, itemGid, take, item.getLevel());
                    remain -= take;
                }
            }
            if (remain > 0) {
                int extraMojo = remain * mojoPerUnit;
                if (extraMojo > 0) {
                    if (user.getMojoAndFreeMojo() < extraMojo) {
                        return sceneLabel + " 金币不足";
                    }
                    RewardService.getInstance().pay(user, GID_MOJO, extraMojo);
                }
            }
        }
        if (mojoCost > 0) {
            RewardService.getInstance().pay(user, GID_MOJO, mojoCost);
        }
        return null;
    }

    public String rewardDisplayName(int gid) {
        if (gid == OFFICIAL_ITEM_SHOOT_AMMO) return "打靶子弹";
        if (gid == ITEM_LOCKBOX_KEY) return "战术密码";
        if (gid == ITEM_FIGHTBOSS_AMMO) return "充气锤";
        if (gid == ITEM_SPEED_COMMON) return "通用加速";
        if (gid == ITEM_SPEED_BUILD) return "建筑加速";
        if (gid == ITEM_SPEED_HEAL) return "治疗加速";
        if (gid == ITEM_SPEED_RECRUIT) return "士兵招募加速";
        if (gid == ITEM_SPEED_TECH) return "科技研发加速";
        if (gid == ITEM_PACK_OIL) return "石油包";
        if (gid == ITEM_PACK_IRON) return "铁矿包";
        if (gid == ITEM_PACK_RARE) return "稀土包";
        if (gid == ITEM_PACK_FOOD) return "粮食包";
        if (gid == ITEM_LEADER_MEDAL) return "领袖勋章";
        if (gid == ITEM_RES_BOX) return "资源宝箱";
        if (gid == ITEM_SENIOR_RECRUIT) return "高级招募令";
        if (gid == ITEM_HERO_SKILL_EXP) return "英雄技能经验";
        if (gid == ITEM_PURPLE_HERO_SHARD) return "紫色英雄碎片";
        if (gid == ITEM_LUCKY_BOX) return "幸运宝箱";
        if (gid == ITEM_GOLD_BOX) return "黄金魔盒";
        if (gid == ITEM_URANIUM_BOX) return "铀矿魔盒";
        if (gid == ITEM_SUPER_BONE) return "超金骨骼";
        if (gid == ITEM_NORMAL_ARM_BOX) return "普通军备箱";
        if (gid == ITEM_SENIOR_ARM_BOX) return "高级军备箱";
        if (gid == ITEM_TITAN_ALLOY) return "泰坦装备合金";
        if (gid == ITEM_TITAN_CHIP) return "泰坦装备芯片";
        if (gid == ITEM_WARPLANE_ALLOY) return "战机合金";
        if (gid == ITEM_WARPLANE_BLUEPRINT) return "战机蓝图";
        if (gid == ITEM_WARPLANE_PART) return "战机组件";
        if (gid == ITEM_WARPLANE_MODULE) return "战机数据模组";
        if (gid == ITEM_HERO_EQUIP_ALLOY) return "副官装备合金";
        if (gid == ITEM_HERO_EQUIP_STONE) return "副官装备精石";
        if (gid == ITEM_HERO_EQUIP_CORE) return "副官装备精核";
        if (gid == ITEM_FBA_PARTY_SKIN) return "自选派对副官皮肤";
        if (gid == ITEM_FBA_GRIFFIN_MAT) return "狮鹫升级道具";
        if (gid == ITEM_WARPLANE_CORE) return "战机装备核心";
        if (gid == ITEM_ETERNAL_CORE) return "永恒核心";
        if (gid == ITEM_FBA_DANCE_SHARD) return "舞动甜心碎片";
        if (gid == ITEM_DIAMOND_PACK) return "钻石礼包";
        if (gid == GID_MOJO) return "金币";
        return "Item#" + gid;
    }

    private static boolean asBool(Object v) {
        if (v == null) {
            return false;
        }
        if (v instanceof Boolean) {
            return ((Boolean) v).booleanValue();
        }
        if (v instanceof Number) {
            return ((Number) v).intValue() != 0;
        }
        String s = String.valueOf(v).trim();
        return "1".equals(s) || "true".equalsIgnoreCase(s);
    }

    public static Map<String, Object> packReward(Reward r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        if (r == null) {
            return m;
        }
        m.put("id", r.getId());
        m.put("level", r.getLevel());
        m.put("count", r.getCount());
        m.put("name", instance.rewardDisplayName(r.getId()));
        return m;
    }

    public static List<Map<String, Object>> packRewards(List<Reward> rewards) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        if (rewards != null) {
            for (Reward r : rewards) {
                if (r != null) {
                    list.add(packReward(r));
                }
            }
        }
        return list;
    }

    private static List<Reward> mergeRewards(List<Reward> raw) {
        Map<String, Reward> merged = new LinkedHashMap<String, Reward>();
        if (raw != null) {
            for (Reward r : raw) {
                if (r == null || r.getCount() <= 0) {
                    continue;
                }
                String key = r.getId() + ":" + r.getLevel();
                Reward prev = merged.get(key);
                if (prev == null) {
                    merged.put(key, new Reward(r.getId(), r.getLevel(), r.getCount()));
                } else {
                    merged.put(key, new Reward(prev.getId(), prev.getLevel(), prev.getCount() + r.getCount()));
                }
            }
        }
        return new ArrayList<Reward>(merged.values());
    }

    private static JSONArray rewardsToJsonArray(List<Reward> rewards) {
        JSONArray arr = new JSONArray();
        if (rewards != null) {
            for (Reward r : rewards) {
                if (r == null || r.getCount() <= 0) {
                    continue;
                }
                JSONObject o = new JSONObject();
                o.put("gid", r.getId());
                o.put("lv", r.getLevel());
                o.put("cnt", r.getCount());
                arr.add(o);
            }
        }
        return arr;
    }

    private static List<Reward> parseRewardsJson(String json) {
        List<Reward> list = new ArrayList<Reward>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (o == null) {
                        continue;
                    }
                    int gid = o.getIntValue("gid");
                    int lv = o.getIntValue("lv");
                    int cnt = o.getIntValue("cnt");
                    if (gid > 0 && cnt > 0) {
                        list.add(new Reward(gid, lv, cnt));
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore corrupt json
        }
        return list;
    }

    private static Map<Integer, Integer> parseIntIntMapJson(String json) {
        Map<Integer, Integer> map = new LinkedHashMap<Integer, Integer>();
        if (json == null || json.trim().isEmpty()) {
            return map;
        }
        try {
            JSONObject obj = JSON.parseObject(json);
            if (obj != null) {
                for (Map.Entry<String, Object> e : obj.entrySet()) {
                    try {
                        int k = Integer.parseInt(e.getKey());
                        int v = (e.getValue() instanceof Number) ? ((Number) e.getValue()).intValue() : Integer.parseInt(String.valueOf(e.getValue()));
                        map.put(Integer.valueOf(k), Integer.valueOf(v));
                    } catch (Exception ignored) {
                        // skip bad entry
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore corrupt json
        }
        return map;
    }

    private static String intIntMapToJson(Map<Integer, Integer> map) {
        JSONObject obj = new JSONObject();
        if (map != null) {
            for (Map.Entry<Integer, Integer> e : map.entrySet()) {
                obj.put(String.valueOf(e.getKey()), e.getValue());
            }
        }
        return obj.toJSONString();
    }

    private static String safeUserName(UserInfo user) {
        if (user != null && user.getName() != null && !user.getName().isEmpty()) {
            return user.getName();
        }
        return "Commander#" + (user != null ? user.getId() : 0L);
    }

    // ==================== Shared Rank Row ====================

    public static class ActivityRankRow {
        public int rank;
        public long uid;
        public String name;
        public long score;
        public int serverId;
    }

    // ================================================================================
    // 1. 3098 ShootTarget (打靶抽奖, DrawLucky 930300-930305, 930307-930309)
    // ================================================================================

    public static class ShootCellRecord {
        public int cellId;
        public int confId;
        public int bigReward; // 0 or 1
        public int loop;
        public int gid;
        public int level;
        public int count;

        public Reward toReward() {
            return new Reward(gid, level, count);
        }

        public ViewDrawLuckyCellReward toView() {
            ViewDrawLuckyCellReward v = new ViewDrawLuckyCellReward();
            v.bigReward = Integer.valueOf(bigReward);
            v.cellId = Integer.valueOf(cellId);
            v.confId = Integer.valueOf(confId);
            v.loop = Integer.valueOf(loop);
            v.reward = toReward();
            return v;
        }
    }

    private static class ShootTargetState {
        long userId;
        long actId;
        int drawLoop = 1;
        int bigRewardConfId = 0;
        boolean bigRewardPreset = false;
        Map<Integer, Integer> bigRewardCounts = new LinkedHashMap<Integer, Integer>();
        List<ShootCellRecord> gridCells = new ArrayList<ShootCellRecord>();
        List<ShootCellRecord> previewSeq = new ArrayList<ShootCellRecord>();
        List<Reward> pendingRewards = new ArrayList<Reward>();
        List<Reward> claimedRewards = new ArrayList<Reward>();
        long loopRewardMask = 0L;
        long score = 0L;
        int drawCount = 0;
    }

    public static class ShootTargetResult {
        public boolean ok;
        public String message;
        public long actId;
        public int drawLoop;
        public boolean treasureRound;
        public int bigRewardConfId;
        public boolean bigRewardPreset;
        public Reward bigReward;
        public List<ShootCellRecord> cellRewards = new ArrayList<ShootCellRecord>();
        public List<ShootCellRecord> previewRewards = new ArrayList<ShootCellRecord>();
        public List<ShootCellRecord> previewDrawList = new ArrayList<ShootCellRecord>();
        public List<Integer> rewardLoopList = new ArrayList<Integer>();
        public Map<Integer, Integer> bigRewardCounts = new LinkedHashMap<Integer, Integer>();
        public List<Reward> pendingRewards = new ArrayList<Reward>();
        public List<Reward> claimedRewards = new ArrayList<Reward>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public boolean rewardTip;
        public int drawCount;
        public long score;
        public boolean hitBigPrize;
        public List<ActivityRankRow> ranks = new ArrayList<ActivityRankRow>();
        public ActivityRankRow selfRank;
    }

    private static boolean isTreasureRound(int drawLoop) {
        return drawLoop > 0 && (drawLoop % 5 == 0);
    }

    private static ShootBigPrizeDef findShootBigPrize(int confId) {
        for (ShootBigPrizeDef d : SHOOT_BIG_PRIZES) {
            if (d.confId == confId) {
                return d;
            }
        }
        return null;
    }

    private static JSONArray cellListToJson(List<ShootCellRecord> cells) {
        JSONArray arr = new JSONArray();
        if (cells != null) {
            for (ShootCellRecord c : cells) {
                JSONObject o = new JSONObject();
                o.put("c_id", c.cellId);
                o.put("conf_id", c.confId);
                o.put("b_r", c.bigReward);
                o.put("loop", c.loop);
                o.put("gid", c.gid);
                o.put("lv", c.level);
                o.put("cnt", c.count);
                arr.add(o);
            }
        }
        return arr;
    }

    private static List<ShootCellRecord> parseCellListJson(String json) {
        List<ShootCellRecord> list = new ArrayList<ShootCellRecord>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (o == null) {
                        continue;
                    }
                    ShootCellRecord c = new ShootCellRecord();
                    c.cellId = o.getIntValue("c_id");
                    c.confId = o.getIntValue("conf_id");
                    c.bigReward = o.getIntValue("b_r");
                    c.loop = o.getIntValue("loop");
                    c.gid = o.getIntValue("gid");
                    c.level = o.getIntValue("lv");
                    c.count = o.getIntValue("cnt");
                    if (c.gid > 0 && c.count > 0) {
                        list.add(c);
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore corrupt json
        }
        return list;
    }

    private ShootTargetState loadOrCreateShootTarget(long userId, long actId) {
        long effAct = (actId > 0L) ? actId : DEFAULT_SHOOT_TARGET_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT draw_loop, big_reward_conf_id, big_reward_preset, big_reward_counts_json, " +
                "grid_cells_json, preview_seq_json, pending_rewards_json, claimed_rewards_json, " +
                "loop_reward_mask, score, draw_count " +
                "FROM user_shoot_target WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effAct });
        ShootTargetState st = new ShootTargetState();
        st.userId = userId;
        st.actId = effAct;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.drawLoop = Math.max(1, ((Number) r.get("draw_loop")).intValue());
            st.bigRewardConfId = ((Number) r.get("big_reward_conf_id")).intValue();
            st.bigRewardPreset = asBool(r.get("big_reward_preset"));
            st.bigRewardCounts = parseIntIntMapJson((String) r.get("big_reward_counts_json"));
            st.gridCells = parseCellListJson((String) r.get("grid_cells_json"));
            st.previewSeq = parseCellListJson((String) r.get("preview_seq_json"));
            st.pendingRewards = parseRewardsJson((String) r.get("pending_rewards_json"));
            st.claimedRewards = parseRewardsJson((String) r.get("claimed_rewards_json"));
            st.loopRewardMask = ((Number) r.get("loop_reward_mask")).longValue();
            st.score = ((Number) r.get("score")).longValue();
            st.drawCount = ((Number) r.get("draw_count")).intValue();
        } else {
            jdbc().update(
                    "INSERT IGNORE INTO user_shoot_target " +
                    "(user_id, act_id, draw_loop, big_reward_conf_id, big_reward_preset, big_reward_counts_json, " +
                    "grid_cells_json, preview_seq_json, pending_rewards_json, claimed_rewards_json, " +
                    "loop_reward_mask, score, draw_count) " +
                    "VALUES (?, ?, 1, 0, 0, '{}', '[]', '[]', '[]', '[]', 0, 0, 0)",
                    new Object[] { userId, effAct });
        }
        return st;
    }

    private void saveShootTarget(ShootTargetState st) {
        jdbc().update(
                "INSERT INTO user_shoot_target " +
                "(user_id, act_id, draw_loop, big_reward_conf_id, big_reward_preset, big_reward_counts_json, " +
                "grid_cells_json, preview_seq_json, pending_rewards_json, claimed_rewards_json, " +
                "loop_reward_mask, score, draw_count) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "draw_loop = VALUES(draw_loop), big_reward_conf_id = VALUES(big_reward_conf_id), " +
                "big_reward_preset = VALUES(big_reward_preset), big_reward_counts_json = VALUES(big_reward_counts_json), " +
                "grid_cells_json = VALUES(grid_cells_json), preview_seq_json = VALUES(preview_seq_json), " +
                "pending_rewards_json = VALUES(pending_rewards_json), claimed_rewards_json = VALUES(claimed_rewards_json), " +
                "loop_reward_mask = VALUES(loop_reward_mask), score = VALUES(score), draw_count = VALUES(draw_count)",
                new Object[] {
                        st.userId, st.actId, st.drawLoop, st.bigRewardConfId, st.bigRewardPreset ? 1 : 0,
                        intIntMapToJson(st.bigRewardCounts),
                        cellListToJson(st.gridCells).toJSONString(),
                        cellListToJson(st.previewSeq).toJSONString(),
                        rewardsToJsonArray(st.pendingRewards).toJSONString(),
                        rewardsToJsonArray(st.claimedRewards).toJSONString(),
                        st.loopRewardMask, st.score, st.drawCount
                });
    }

    private List<ShootCellRecord> buildStaticPreviewSmallCells(int loop) {
        List<ShootCellRecord> out = new ArrayList<ShootCellRecord>();
        for (ShootSmallCellDef d : SHOOT_SMALL_CELLS) {
            ShootCellRecord rec = new ShootCellRecord();
            rec.cellId = d.cellId;
            rec.confId = d.confId;
            rec.bigReward = 0;
            rec.loop = loop;
            rec.gid = d.gid;
            rec.level = d.level;
            rec.count = d.count;
            out.add(rec);
        }
        return out;
    }

    private void ensurePreviewSequence(ShootTargetState st) {
        if (st.previewSeq != null && !st.previewSeq.isEmpty()) {
            return;
        }
        ShootBigPrizeDef big = findShootBigPrize(st.bigRewardConfId);
        if (big == null) {
            return;
        }
        Set<Integer> revealedIds = new HashSet<Integer>();
        for (ShootCellRecord c : st.gridCells) {
            revealedIds.add(Integer.valueOf(c.cellId));
        }
        List<ShootCellRecord> remaining = new ArrayList<ShootCellRecord>();
        for (ShootSmallCellDef d : SHOOT_SMALL_CELLS) {
            if (!revealedIds.contains(Integer.valueOf(d.cellId))) {
                ShootCellRecord rec = new ShootCellRecord();
                rec.cellId = d.cellId;
                rec.confId = d.confId;
                rec.bigReward = 0;
                rec.loop = st.drawLoop;
                rec.gid = d.gid;
                rec.level = d.level;
                rec.count = d.count;
                remaining.add(rec);
            }
        }
        ShootCellRecord bigRec = new ShootCellRecord();
        bigRec.cellId = SHOOT_BIG_CELL_ID;
        bigRec.confId = big.confId;
        bigRec.bigReward = 1;
        bigRec.loop = st.drawLoop;
        bigRec.gid = big.gid;
        bigRec.level = big.level;
        bigRec.count = big.count;
        if (!revealedIds.contains(Integer.valueOf(SHOOT_BIG_CELL_ID))) {
            remaining.add(bigRec);
        } else {
            // If cell 1 was already used as a small cell visually, pick first unrevealed cellId for big prize
            int fallbackCell = SHOOT_BIG_CELL_ID;
            for (int cid = 1; cid <= SHOOT_CELL_COUNT; cid++) {
                if (!revealedIds.contains(Integer.valueOf(cid))) {
                    fallbackCell = cid;
                    break;
                }
            }
            bigRec.cellId = fallbackCell;
            remaining.add(bigRec);
        }

        // Shuffle remaining cells; place big prize into a weighted slot (biased toward 3..remaining.size())
        Collections.shuffle(remaining, random);
        st.previewSeq = remaining;
    }

    private List<Integer> extractClaimedLoops(long mask) {
        List<Integer> list = new ArrayList<Integer>();
        for (int i = 0; i < SHOOT_LOOP_MILESTONES.length; i++) {
            if ((mask & (1L << i)) != 0L) {
                list.add(Integer.valueOf(SHOOT_LOOP_MILESTONES[i]));
            }
        }
        return list;
    }

    private ShootTargetResult buildShootTargetResult(ShootTargetState st, boolean ok, String msg,
            List<ShootCellRecord> overrideDrawCells, List<Reward> granted, boolean hitBigPrize) {
        ShootTargetResult res = new ShootTargetResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.drawLoop = st.drawLoop;
        res.treasureRound = isTreasureRound(st.drawLoop);
        res.bigRewardConfId = st.bigRewardConfId;
        res.bigRewardPreset = st.bigRewardPreset;
        ShootBigPrizeDef big = findShootBigPrize(st.bigRewardConfId);
        res.bigReward = (big != null) ? big.toReward() : null;
        res.cellRewards = (overrideDrawCells != null) ? new ArrayList<ShootCellRecord>(overrideDrawCells)
                : new ArrayList<ShootCellRecord>(st.gridCells);
        res.previewRewards = buildStaticPreviewSmallCells(st.drawLoop);
        res.previewDrawList = new ArrayList<ShootCellRecord>(st.previewSeq);
        res.rewardLoopList = extractClaimedLoops(st.loopRewardMask);
        res.bigRewardCounts = new LinkedHashMap<Integer, Integer>(st.bigRewardCounts);
        res.pendingRewards = new ArrayList<Reward>(st.pendingRewards);
        res.claimedRewards = new ArrayList<Reward>(st.claimedRewards);
        res.grantedRewards = (granted != null) ? new ArrayList<Reward>(granted) : new ArrayList<Reward>();
        res.rewardTip = !st.pendingRewards.isEmpty();
        res.drawCount = st.drawCount;
        res.score = st.score;
        res.hitBigPrize = hitBigPrize;
        return res;
    }

    public List<ViewDrawLuckyLoop> buildShootLoopRewardViews() {
        List<ViewDrawLuckyLoop> list = new ArrayList<ViewDrawLuckyLoop>();
        for (int i = 0; i < SHOOT_LOOP_MILESTONES.length; i++) {
            ViewDrawLuckyLoop v = new ViewDrawLuckyLoop();
            v.loop = Integer.valueOf(SHOOT_LOOP_MILESTONES[i]);
            v.rewards = getShootLoopRewards(SHOOT_LOOP_MILESTONES[i]);
            list.add(v);
        }
        return list;
    }

    private List<Reward> getShootLoopRewards(int loop) {
        if (loop == 2) {
            return Arrays.asList(new Reward(ITEM_SENIOR_RECRUIT, 0, 2), new Reward(ITEM_SPEED_COMMON, 2, 3));
        } else if (loop == 5) {
            return Arrays.asList(new Reward(ITEM_GOLD_BOX, 1, 2), new Reward(ITEM_TITAN_CHIP, 0, 3));
        } else if (loop == 10) {
            return Arrays.asList(new Reward(ITEM_SENIOR_ARM_BOX, 0, 2), new Reward(ITEM_WARPLANE_BLUEPRINT, 0, 5));
        } else if (loop == 15) {
            return Arrays.asList(new Reward(ITEM_URANIUM_BOX, 2, 2), new Reward(ITEM_HERO_EQUIP_CORE, 0, 5));
        } else if (loop == 25) {
            return Arrays.asList(new Reward(ITEM_ETERNAL_CORE, 0, 3), new Reward(ITEM_WARPLANE_CORE, 0, 3));
        }
        return Collections.emptyList();
    }

    public List<ViewDrawLuckyBigReward> buildShootBigRewardViews(ShootTargetResult res) {
        List<ViewDrawLuckyBigReward> list = new ArrayList<ViewDrawLuckyBigReward>();
        for (ShootBigPrizeDef d : SHOOT_BIG_PRIZES) {
            ViewDrawLuckyBigReward v = new ViewDrawLuckyBigReward();
            v.confId = Integer.valueOf(d.confId);
            Integer cnt = (res != null && res.bigRewardCounts != null) ? res.bigRewardCounts.get(Integer.valueOf(d.confId)) : null;
            v.drawCount = Integer.valueOf(cnt != null ? cnt.intValue() : 0);
            v.limitCount = Integer.valueOf(d.limitCount);
            v.reward = d.toReward();
            v.rewardType = Integer.valueOf(d.rewardType);
            v.recommend = Integer.valueOf(d.recommend);
            list.add(v);
        }
        return list;
    }

    public List<ViewDrawLuckyCellReward> toShootCellViews(List<ShootCellRecord> records) {
        List<ViewDrawLuckyCellReward> list = new ArrayList<ViewDrawLuckyCellReward>();
        if (records != null) {
            for (ShootCellRecord rec : records) {
                if (rec != null) {
                    list.add(rec.toView());
                }
            }
        }
        return list;
    }

    public List<ViewDrawLuckyRankReward> buildShootRankRewardViews() {
        List<ViewDrawLuckyRankReward> list = new ArrayList<ViewDrawLuckyRankReward>();
        list.add(makeShootRankTier(1, 1, Arrays.asList(
                new Reward(ITEM_ETERNAL_CORE, 0, 10), new Reward(ITEM_WARPLANE_CORE, 0, 10), new Reward(ITEM_GOLD_BOX, 2, 5))));
        list.add(makeShootRankTier(2, 2, Arrays.asList(
                new Reward(ITEM_ETERNAL_CORE, 0, 6), new Reward(ITEM_WARPLANE_CORE, 0, 6), new Reward(ITEM_GOLD_BOX, 2, 3))));
        list.add(makeShootRankTier(3, 3, Arrays.asList(
                new Reward(ITEM_ETERNAL_CORE, 0, 4), new Reward(ITEM_WARPLANE_CORE, 0, 4), new Reward(ITEM_GOLD_BOX, 2, 2))));
        list.add(makeShootRankTier(4, 10, Arrays.asList(
                new Reward(ITEM_TITAN_CHIP, 0, 8), new Reward(ITEM_WARPLANE_BLUEPRINT, 0, 8))));
        list.add(makeShootRankTier(11, 50, Arrays.asList(
                new Reward(ITEM_SENIOR_RECRUIT, 0, 5), new Reward(ITEM_SPEED_COMMON, 3, 2))));
        return list;
    }

    private ViewDrawLuckyRankReward makeShootRankTier(int st, int end, List<Reward> rwds) {
        ViewDrawLuckyRankReward v = new ViewDrawLuckyRankReward();
        v.startRank = Integer.valueOf(st);
        v.endRank = Integer.valueOf(end);
        v.rewards = new ArrayList<Reward>(rwds);
        return v;
    }

    public ShootTargetResult queryShootTargetPanel(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            ShootTargetState st = loadOrCreateShootTarget(user.getId(), actId);
            return buildShootTargetResult(st, true, "OK", null, null, false);
        }
    }

    public ShootTargetResult previewShootTarget(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            ShootTargetState st = loadOrCreateShootTarget(user.getId(), actId);
            if (st.bigRewardConfId <= 0 || findShootBigPrize(st.bigRewardConfId) == null) {
                return buildShootTargetResult(st, false, "请先选择本轮大奖", null, null, false);
            }
            ensurePreviewSequence(st);
            saveShootTarget(st);
            return buildShootTargetResult(st, true, "OK", null, null, false);
        }
    }

    public ShootTargetResult settingShootTarget(UserInfo user, long actId, int type, Integer confId) {
        synchronized (lockFor(user.getId())) {
            ShootTargetState st = loadOrCreateShootTarget(user.getId(), actId);
            if (type == 0) {
                return buildShootTargetResult(st, true, "OK", null, null, false);
            }
            int targetConfId = (confId != null) ? confId.intValue() : 0;
            ShootBigPrizeDef def = findShootBigPrize(targetConfId);
            if (def == null) {
                return buildShootTargetResult(st, false, "无效的大奖配置 id=" + targetConfId, null, null, false);
            }
            if (def.rewardType == 1 && !isTreasureRound(st.drawLoop)) {
                return buildShootTargetResult(st, false, "当前为普通轮，仅宝藏轮（5的倍数轮）可选择宝藏大奖", null, null, false);
            }
            Integer wonObj = st.bigRewardCounts.get(Integer.valueOf(def.confId));
            int won = (wonObj != null) ? wonObj.intValue() : 0;
            if (def.limitCount > 0 && won >= def.limitCount) {
                return buildShootTargetResult(st, false, "该大奖已达本期获取上限", null, null, false);
            }
            st.bigRewardConfId = def.confId;
            // Rebuild preview sequence with new grand prize for unrevealed cells
            st.previewSeq.clear();
            ensurePreviewSequence(st);
            saveShootTarget(st);
            return buildShootTargetResult(st, true, "已选定本轮大奖", null, null, false);
        }
    }

    public ShootTargetResult previewSettingShootTarget(UserInfo user, long actId, int type) {
        synchronized (lockFor(user.getId())) {
            ShootTargetState st = loadOrCreateShootTarget(user.getId(), actId);
            st.bigRewardPreset = (type == 1);
            saveShootTarget(st);
            return buildShootTargetResult(st, true, st.bigRewardPreset ? "已开启大奖预设" : "已取消大奖预设", null, null, false);
        }
    }

    public ShootTargetResult shootTarget(UserInfo user, long actId, int reqCount, int auto, int cellId) {
        synchronized (lockFor(user.getId())) {
            ShootTargetState st = loadOrCreateShootTarget(user.getId(), actId);
            ShootBigPrizeDef big = findShootBigPrize(st.bigRewardConfId);
            if (big == null) {
                return buildShootTargetResult(st, false, "请先选择本轮大奖", null, null, false);
            }
            ensurePreviewSequence(st);
            if (st.previewSeq.isEmpty()) {
                return buildShootTargetResult(st, false, "本轮靶位已全部翻开", null, null, false);
            }

            int shots = (auto == 1) ? Math.max(1, Math.min(reqCount, st.previewSeq.size())) : 1;
            if (auto == 0 && cellId >= 1 && cellId <= SHOOT_CELL_COUNT) {
                for (ShootCellRecord c : st.gridCells) {
                    if (c.cellId == cellId) {
                        return buildShootTargetResult(st, false, "该靶位已翻开 cellId=" + cellId, null, null, false);
                    }
                }
            }

            // D2 Step 2: Pay ammo (67240522 if registered & owned) else mojo fallback
            String payErr = payItemOrMojoPartial(user, OFFICIAL_ITEM_SHOOT_AMMO, shots, SHOOT_MOJO_PER_SHOT, "打靶射击");
            if (payErr != null) {
                return buildShootTargetResult(st, false, payErr, null, null, false);
            }

            List<ShootCellRecord> responseCells = new ArrayList<ShootCellRecord>(st.gridCells);
            List<Reward> hitRewards = new ArrayList<Reward>();
            boolean hitBig = false;
            int actualShots = 0;

            for (int i = 0; i < shots && !st.previewSeq.isEmpty(); i++) {
                ShootCellRecord popped = st.previewSeq.remove(0);
                // On manual click, bind the popped outcome to the exact cellId the player clicked
                if (auto == 0 && cellId >= 1 && cellId <= SHOOT_CELL_COUNT) {
                    popped.cellId = cellId;
                }
                popped.loop = st.drawLoop;
                st.gridCells.add(popped);
                responseCells.add(popped);
                Reward r = popped.toReward();
                hitRewards.add(r);
                st.pendingRewards.add(r);
                actualShots++;
                st.drawCount++;
                st.score += SHOOT_SCORE_PER_SHOT;

                if (popped.bigReward == 1) {
                    hitBig = true;
                    st.score += SHOOT_SCORE_BIG_BONUS;
                    Integer prevWon = st.bigRewardCounts.get(Integer.valueOf(big.confId));
                    st.bigRewardCounts.put(Integer.valueOf(big.confId), Integer.valueOf((prevWon != null ? prevWon.intValue() : 0) + 1));
                    break;
                }
            }

            // Merge pending rewards for clean display
            st.pendingRewards = mergeRewards(st.pendingRewards);

            // Advance round on hitting big prize or finishing all 15 cells
            if (hitBig || st.previewSeq.isEmpty()) {
                st.drawLoop++;
                st.gridCells.clear();
                st.previewSeq.clear();
                // Keep preset big reward if enabled, under limit, and compatible with new round type
                boolean keepPreset = false;
                if (st.bigRewardPreset) {
                    Integer wonObj = st.bigRewardCounts.get(Integer.valueOf(big.confId));
                    int won = (wonObj != null) ? wonObj.intValue() : 0;
                    boolean underLimit = (big.limitCount <= 0 || won < big.limitCount);
                    boolean roundCompatible = (big.rewardType == 0 || isTreasureRound(st.drawLoop));
                    keepPreset = underLimit && roundCompatible;
                }
                if (!keepPreset) {
                    st.bigRewardConfId = 0;
                } else {
                    ensurePreviewSequence(st);
                }
            }

            saveShootTarget(st);
            String msg = hitBig ? ("命中本轮大奖！已进入第 " + st.drawLoop + " 轮") : ("射击成功 x" + actualShots);
            return buildShootTargetResult(st, true, msg, responseCells, hitRewards, hitBig);
        }
    }

    public ShootTargetResult claimShootTargetLoopReward(UserInfo user, long actId, int loop) {
        synchronized (lockFor(user.getId())) {
            ShootTargetState st = loadOrCreateShootTarget(user.getId(), actId);
            int idx = -1;
            for (int i = 0; i < SHOOT_LOOP_MILESTONES.length; i++) {
                if (SHOOT_LOOP_MILESTONES[i] == loop) {
                    idx = i;
                    break;
                }
            }
            if (idx < 0) {
                return buildShootTargetResult(st, false, "无效的轮次奖励档位 loop=" + loop, null, null, false);
            }
            if (st.drawLoop < loop) {
                return buildShootTargetResult(st, false, "当前轮次 " + st.drawLoop + " 未达到第 " + loop + " 轮", null, null, false);
            }
            if ((st.loopRewardMask & (1L << idx)) != 0L) {
                return buildShootTargetResult(st, false, "第 " + loop + " 轮奖励已领取", null, null, false);
            }
            List<Reward> rewards = getShootLoopRewards(loop);
            RewardService.getInstance().giveRewards(user, rewards);
            st.loopRewardMask |= (1L << idx);
            saveShootTarget(st);
            return buildShootTargetResult(st, true, "已领取第 " + loop + " 轮奖励", null, rewards, false);
        }
    }

    public ShootTargetResult claimShootTargetRewards(UserInfo user, long actId, int type) {
        synchronized (lockFor(user.getId())) {
            ShootTargetState st = loadOrCreateShootTarget(user.getId(), actId);
            if (type == 0) {
                return buildShootTargetResult(st, true, "OK", null, null, false);
            }
            if (st.pendingRewards.isEmpty()) {
                return buildShootTargetResult(st, false, "当前无可领取的寄存奖励", null, null, false);
            }
            List<Reward> toGrant = mergeRewards(st.pendingRewards);
            RewardService.getInstance().giveRewards(user, toGrant);
            st.claimedRewards.addAll(toGrant);
            st.claimedRewards = mergeRewards(st.claimedRewards);
            st.pendingRewards.clear();
            saveShootTarget(st);
            return buildShootTargetResult(st, true, "已领取全部寄存奖励", null, toGrant, false);
        }
    }

    public ShootTargetResult queryShootTargetRank(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            ShootTargetState st = loadOrCreateShootTarget(user.getId(), actId);
            ShootTargetResult res = buildShootTargetResult(st, true, "OK", null, null, false);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT r.user_id, r.draw_loop, r.score, COALESCE(u.name, '') AS user_name " +
                    "FROM user_shoot_target r LEFT JOIN user_info u ON u.id = r.user_id " +
                    "WHERE r.act_id = ? AND r.score > 0 " +
                    "ORDER BY r.draw_loop DESC, r.score DESC, r.user_id ASC LIMIT 50",
                    new Object[] { st.actId });
            int idx = 1;
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    ActivityRankRow row = new ActivityRankRow();
                    row.rank = idx++;
                    row.uid = ((Number) r.get("user_id")).longValue();
                    String nm = (r.get("user_name") != null) ? String.valueOf(r.get("user_name")) : "";
                    row.name = nm.isEmpty() ? ("Commander#" + row.uid) : nm;
                    long drawLoop = (r.get("draw_loop") instanceof Number)
                            ? ((Number) r.get("draw_loop")).longValue() : 1L;
                    row.score = Math.max(1L, drawLoop);
                    row.serverId = ConstantConfig.server_id;
                    res.ranks.add(row);
                    if (row.uid == user.getId()) {
                        res.selfRank = row;
                    }
                }
            }
            if (res.selfRank == null) {
                ActivityRankRow self = new ActivityRankRow();
                self.uid = user.getId();
                self.name = safeUserName(user);
                self.score = Math.max(1L, (long) st.drawLoop);
                self.serverId = ConstantConfig.server_id;
                if (st.score > 0L) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> cntRows = jdbc().queryForList(
                            "SELECT COUNT(*) AS ahead FROM user_shoot_target " +
                            "WHERE act_id = ? AND score > 0 AND (draw_loop > ? OR (draw_loop = ? AND (score > ? OR (score = ? AND user_id < ?))))",
                            new Object[] { st.actId, st.drawLoop, st.drawLoop, st.score, st.score, user.getId() });
                    int ahead = (cntRows != null && !cntRows.isEmpty() && cntRows.get(0).get("ahead") instanceof Number)
                            ? ((Number) cntRows.get(0).get("ahead")).intValue() : 0;
                    self.rank = ahead + 1;
                } else {
                    self.rank = 0;
                }
                res.selfRank = self;
            }
            return res;
        }
    }

    public ShootTargetResult queryShootTargetRankReward(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            ShootTargetState st = loadOrCreateShootTarget(user.getId(), actId);
            return buildShootTargetResult(st, true, "OK", null, null, false);
        }
    }

    public Map<String, Object> packShootTarget(ShootTargetResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("drawLoop", r.drawLoop);
        m.put("treasureRound", r.treasureRound);
        m.put("bigRewardConfId", r.bigRewardConfId);
        m.put("bigRewardPreset", r.bigRewardPreset);
        m.put("bigReward", r.bigReward != null ? packReward(r.bigReward) : null);
        m.put("rewardTip", r.rewardTip);
        m.put("drawCount", r.drawCount);
        m.put("score", r.score);
        m.put("hitBigPrize", r.hitBigPrize);
        m.put("rewardLoopList", new ArrayList<Integer>(r.rewardLoopList));

        List<Map<String, Object>> cells = new ArrayList<Map<String, Object>>();
        for (ShootCellRecord c : r.cellRewards) {
            Map<String, Object> cm = new LinkedHashMap<String, Object>();
            cm.put("cellId", c.cellId);
            cm.put("confId", c.confId);
            cm.put("bigReward", c.bigReward);
            cm.put("loop", c.loop);
            cm.put("reward", packReward(c.toReward()));
            cells.add(cm);
        }
        m.put("cellRewards", cells);

        List<Map<String, Object>> previews = new ArrayList<Map<String, Object>>();
        for (ShootCellRecord c : r.previewDrawList) {
            Map<String, Object> pm = new LinkedHashMap<String, Object>();
            pm.put("cellId", c.cellId);
            pm.put("confId", c.confId);
            pm.put("bigReward", c.bigReward);
            pm.put("reward", packReward(c.toReward()));
            previews.add(pm);
        }
        m.put("previewDrawList", previews);

        List<Map<String, Object>> bigOptions = new ArrayList<Map<String, Object>>();
        for (ShootBigPrizeDef d : SHOOT_BIG_PRIZES) {
            Map<String, Object> bm = new LinkedHashMap<String, Object>();
            bm.put("confId", d.confId);
            bm.put("rewardType", d.rewardType);
            bm.put("limitCount", d.limitCount);
            Integer won = r.bigRewardCounts.get(Integer.valueOf(d.confId));
            bm.put("drawCount", won != null ? won.intValue() : 0);
            bm.put("recommend", d.recommend);
            bm.put("reward", packReward(d.toReward()));
            bigOptions.add(bm);
        }
        m.put("bigRewardList", bigOptions);

        List<Map<String, Object>> loopList = new ArrayList<Map<String, Object>>();
        for (int milestone : SHOOT_LOOP_MILESTONES) {
            Map<String, Object> lm = new LinkedHashMap<String, Object>();
            lm.put("loop", milestone);
            lm.put("claimed", r.rewardLoopList.contains(Integer.valueOf(milestone)));
            lm.put("rewards", packRewards(getShootLoopRewards(milestone)));
            loopList.add(lm);
        }
        m.put("loopRewards", loopList);

        m.put("pendingRewards", packRewards(r.pendingRewards));
        m.put("claimedRewards", packRewards(r.claimedRewards));
        m.put("grantedRewards", packRewards(r.grantedRewards));

        List<Map<String, Object>> rankOut = new ArrayList<Map<String, Object>>();
        for (ActivityRankRow row : r.ranks) {
            Map<String, Object> rm = new LinkedHashMap<String, Object>();
            rm.put("rank", row.rank);
            rm.put("uid", row.uid);
            rm.put("name", row.name);
            rm.put("score", row.score);
            rm.put("serverId", row.serverId);
            rankOut.add(rm);
        }
        m.put("ranks", rankOut);
        if (r.selfRank != null) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("rank", r.selfRank.rank);
            sm.put("uid", r.selfRank.uid);
            sm.put("name", r.selfRank.name);
            sm.put("score", r.selfRank.score);
            sm.put("serverId", r.selfRank.serverId);
            m.put("selfRank", sm);
        }
        return m;
    }

    // ================================================================================
    // 2. 3079 LockBox (超级密码箱, 970620-970625)
    // ================================================================================

    private static class LockBoxState {
        long userId;
        long actId;
        int currentDay = 1;
        int boxStatus = 0; // 0=locked, 1=unlocked, 2=opened
        int keyCount = 0;
        long totalScore = 0L;
        Map<Integer, Integer> dayScores = new LinkedHashMap<Integer, Integer>();
        Map<Integer, Integer> dayClues = new LinkedHashMap<Integer, Integer>();
        long claimedRewardsMask = 0L;
        boolean guideDone = false;
    }

    public static class LockBoxDayView {
        public int day;
        public String title;
        public String desc;
        public String mainPage;
        public String taskPage;
        public long countDownTimestamp;
        public int currentScore;
        public int rank;
        public int dayExpireStatus; // 0=ended, 1=in_progress, 2=not_started
        public int dayRewardStatus; // 0=incomplete, 1=all_claimed
        public List<LockBoxTierView> scoreRewards = new ArrayList<LockBoxTierView>();
        public List<LockBoxTaskView> tasks = new ArrayList<LockBoxTaskView>();
    }

    public static class LockBoxTierView {
        public int score;
        public int rewardStatus; // 1=not_reached, 2=claimable, 3=claimed
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class LockBoxTaskView {
        public int taskId;
        public String taskDesc;
        public int points;
        public int getPoints;
        public int jumpId;
    }

    public static class LockBoxRankGroup {
        public int day; // 0=total, 1..7=daily
        public ActivityRankRow selfRank;
        public List<ActivityRankRow> rows = new ArrayList<ActivityRankRow>();
    }

    public static class LockBoxResult {
        public boolean ok;
        public String message;
        public long actId;
        public int currentDay;
        public int boxStatus;
        public int keyCount;
        public long totalScore;
        public boolean guideDone;
        public List<Reward> boxRewards = new ArrayList<Reward>();
        public List<LockBoxDayView> dayDetails = new ArrayList<LockBoxDayView>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<LockBoxRankGroup> rankGroups = new ArrayList<LockBoxRankGroup>();
    }

    private List<Reward> buildLockBoxGrandRewards() {
        return Arrays.asList(
                new Reward(ITEM_ETERNAL_CORE, 0, 5),
                new Reward(ITEM_WARPLANE_CORE, 0, 5),
                new Reward(ITEM_SENIOR_ARM_BOX, 0, 3),
                new Reward(ITEM_GOLD_BOX, 2, 3),
                new Reward(ITEM_SENIOR_RECRUIT, 0, 10)
        );
    }

    private List<Reward> buildLockBoxTierRewards(int day, int tierIndex) {
        if (tierIndex == 0) {
            return Arrays.asList(new Reward(ITEM_SPEED_COMMON, 1, 2), new Reward(ITEM_PACK_FOOD, 3, 2));
        } else if (tierIndex == 1) {
            return Arrays.asList(new Reward(ITEM_RES_BOX, 1, 2), new Reward(ITEM_SPEED_BUILD, 1, 3));
        } else if (tierIndex == LOCKBOX_KEY_TIER_INDEX) {
            // 3rd tier (score=600) awards 1 Tactical Key (67502368) + bonus reward
            return Arrays.asList(new Reward(ITEM_LOCKBOX_KEY, 0, 1), new Reward(ITEM_LUCKY_BOX, 0, 2));
        } else if (tierIndex == 3) {
            return Arrays.asList(new Reward(ITEM_SENIOR_RECRUIT, 0, 2), new Reward(ITEM_SPEED_COMMON, 2, 3));
        } else {
            int bonusGid = (day % 2 == 1) ? ITEM_TITAN_CHIP : ITEM_WARPLANE_BLUEPRINT;
            return Arrays.asList(new Reward(bonusGid, 0, 3), new Reward(ITEM_GOLD_BOX, 1, 1));
        }
    }

    private List<LockBoxTaskView> buildLockBoxDayTasks(int day, int dayScore) {
        List<LockBoxTaskView> list = new ArrayList<LockBoxTaskView>();
        int baseId = day * 100;
        String[][] defs = new String[][] {
                { "消耗任意加速道具（每10分钟）", "50", "117440765" },
                { "升级建筑或科研提升战力（每1000战力）", "100", "117440765" },
                { "野外击杀丧尸或采集资源", "80", "117440765" },
                { "参与联盟互助或招募精锐士兵", "120", "117440765" }
        };
        for (int i = 0; i < defs.length; i++) {
            LockBoxTaskView t = new LockBoxTaskView();
            t.taskId = baseId + i + 1;
            t.taskDesc = "第" + day + "天 · " + defs[i][0];
            t.points = Integer.parseInt(defs[i][1]);
            t.getPoints = Math.min(dayScore, t.points * 5);
            t.jumpId = Integer.parseInt(defs[i][2]);
            list.add(t);
        }
        return list;
    }

    private static int lockBoxBitIndex(int day, int tierIndex) {
        return (day - 1) * LOCKBOX_SCORE_TIERS.length + tierIndex;
    }

    private LockBoxState loadOrCreateLockBox(long userId, long actId) {
        long effAct = (actId > 0L) ? actId : DEFAULT_LOCK_BOX_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT current_day, box_status, key_count, total_score, day_scores_json, " +
                "day_clues_json, claimed_rewards_mask, guide_done " +
                "FROM user_lockbox WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effAct });
        LockBoxState st = new LockBoxState();
        st.userId = userId;
        st.actId = effAct;
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.currentDay = Math.max(1, Math.min(LOCKBOX_TOTAL_DAYS, ((Number) r.get("current_day")).intValue()));
            st.boxStatus = ((Number) r.get("box_status")).intValue();
            st.keyCount = ((Number) r.get("key_count")).intValue();
            st.totalScore = ((Number) r.get("total_score")).longValue();
            st.dayScores = parseIntIntMapJson((String) r.get("day_scores_json"));
            st.dayClues = parseIntIntMapJson((String) r.get("day_clues_json"));
            st.claimedRewardsMask = ((Number) r.get("claimed_rewards_mask")).longValue();
            st.guideDone = asBool(r.get("guide_done"));
        } else {
            for (int d = 1; d <= LOCKBOX_TOTAL_DAYS; d++) {
                st.dayScores.put(Integer.valueOf(d), Integer.valueOf(0));
            }
            jdbc().update(
                    "INSERT IGNORE INTO user_lockbox " +
                    "(user_id, act_id, current_day, box_status, key_count, total_score, day_scores_json, " +
                    "day_clues_json, claimed_rewards_mask, guide_done) " +
                    "VALUES (?, ?, 1, 0, 0, 0, ?, '{}', 0, 0)",
                    new Object[] { userId, effAct, intIntMapToJson(st.dayScores) });
        }
        return st;
    }

    private void saveLockBox(LockBoxState st) {
        jdbc().update(
                "INSERT INTO user_lockbox " +
                "(user_id, act_id, current_day, box_status, key_count, total_score, day_scores_json, " +
                "day_clues_json, claimed_rewards_mask, guide_done) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "current_day = VALUES(current_day), box_status = VALUES(box_status), " +
                "key_count = VALUES(key_count), total_score = VALUES(total_score), " +
                "day_scores_json = VALUES(day_scores_json), day_clues_json = VALUES(day_clues_json), " +
                "claimed_rewards_mask = VALUES(claimed_rewards_mask), guide_done = VALUES(guide_done)",
                new Object[] {
                        st.userId, st.actId, st.currentDay, st.boxStatus, st.keyCount, st.totalScore,
                        intIntMapToJson(st.dayScores), intIntMapToJson(st.dayClues),
                        st.claimedRewardsMask, st.guideDone ? 1 : 0
                });
    }

    private List<LockBoxDayView> buildLockBoxDayViews(LockBoxState st) {
        List<LockBoxDayView> list = new ArrayList<LockBoxDayView>();
        for (int d = 1; d <= LOCKBOX_TOTAL_DAYS; d++) {
            LockBoxDayView dv = new LockBoxDayView();
            dv.day = d;
            dv.title = LOCKBOX_DAY_TITLES[d - 1];
            dv.desc = LOCKBOX_DAY_DESCS[d - 1];
            dv.mainPage = "lockbox_day_" + d;
            dv.taskPage = "lockbox_task_" + d;
            Integer scObj = st.dayScores.get(Integer.valueOf(d));
            int dayScore = (scObj != null) ? scObj.intValue() : 0;
            dv.currentScore = dayScore;
            dv.rank = (dayScore > 0) ? 1 : 0;

            if (d < st.currentDay) {
                dv.dayExpireStatus = 0; // ended (still claimable if reached)
                dv.countDownTimestamp = nowSec() - 60L;
            } else if (d == st.currentDay) {
                dv.dayExpireStatus = 1; // in progress
                dv.countDownTimestamp = endOfDayOffsetSec(0);
            } else {
                dv.dayExpireStatus = 2; // not started
                dv.countDownTimestamp = endOfDayOffsetSec(d - st.currentDay);
            }

            boolean allClaimed = true;
            for (int t = 0; t < LOCKBOX_SCORE_TIERS.length; t++) {
                int threshold = LOCKBOX_SCORE_TIERS[t];
                LockBoxTierView tv = new LockBoxTierView();
                tv.score = threshold;
                tv.rewards = buildLockBoxTierRewards(d, t);
                boolean claimed = (st.claimedRewardsMask & (1L << lockBoxBitIndex(d, t))) != 0L;
                if (claimed) {
                    tv.rewardStatus = 3; // received
                } else if (d <= st.currentDay && dayScore >= threshold) {
                    tv.rewardStatus = 2; // claimable
                    allClaimed = false;
                } else {
                    tv.rewardStatus = 1; // not reached
                    allClaimed = false;
                }
                dv.scoreRewards.add(tv);
            }
            dv.dayRewardStatus = allClaimed ? 1 : 0;
            dv.tasks = buildLockBoxDayTasks(d, dayScore);
            list.add(dv);
        }
        return list;
    }

    private LockBoxResult buildLockBoxResult(LockBoxState st, boolean ok, String msg, List<Reward> granted) {
        LockBoxResult res = new LockBoxResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.currentDay = st.currentDay;
        res.boxStatus = st.boxStatus;
        res.keyCount = st.keyCount;
        res.totalScore = st.totalScore;
        res.guideDone = st.guideDone;
        res.boxRewards = buildLockBoxGrandRewards();
        res.dayDetails = buildLockBoxDayViews(st);
        res.grantedRewards = (granted != null) ? new ArrayList<Reward>(granted) : new ArrayList<Reward>();
        return res;
    }

    public ViewLockBoxBoxDetail toLockBoxBoxDetailView(LockBoxResult res) {
        ViewLockBoxBoxDetail v = new ViewLockBoxBoxDetail();
        v.boxRewards = new ArrayList<Reward>(res.boxRewards);
        v.boxStatus = Integer.valueOf(res.boxStatus);
        v.currentKeyCount = Integer.valueOf(res.keyCount);
        return v;
    }

    public List<ViewLockBoxDayDetail> toLockBoxDayDetailViews(List<LockBoxDayView> days) {
        List<ViewLockBoxDayDetail> out = new ArrayList<ViewLockBoxDayDetail>();
        if (days != null) {
            for (LockBoxDayView dv : days) {
                ViewLockBoxDayDetail v = new ViewLockBoxDayDetail();
                v.countDownTimestamp = Long.valueOf(dv.countDownTimestamp);
                v.currentScore = Integer.valueOf(dv.currentScore);
                v.day = Integer.valueOf(dv.day);
                v.desc = dv.desc;
                v.mainPage = dv.mainPage;
                v.rank = Integer.valueOf(dv.rank);
                v.title = dv.title;
                v.taskPage = dv.taskPage;
                v.dayExpireStatus = Integer.valueOf(dv.dayExpireStatus);
                v.dayRewardStatus = Integer.valueOf(dv.dayRewardStatus);
                for (LockBoxTierView tv : dv.scoreRewards) {
                    ViewLockBoxScoreReward sr = new ViewLockBoxScoreReward();
                    sr.score = Integer.valueOf(tv.score);
                    sr.rewardStatus = Integer.valueOf(tv.rewardStatus);
                    sr.rewards = new ArrayList<Reward>(tv.rewards);
                    v.scoreRewards.add(sr);
                }
                for (LockBoxTaskView tk : dv.tasks) {
                    ViewLockBoxTask vt = new ViewLockBoxTask();
                    vt.taskId = Integer.valueOf(tk.taskId);
                    vt.taskDesc = tk.taskDesc;
                    vt.points = Integer.valueOf(tk.points);
                    vt.getPoints = Integer.valueOf(tk.getPoints);
                    vt.jumpId = Integer.valueOf(tk.jumpId);
                    v.tasks.add(vt);
                }
                out.add(v);
            }
        }
        return out;
    }

    public List<ViewLockBoxRankReward> buildLockBoxRankRewardViews() {
        List<ViewLockBoxRankReward> all = new ArrayList<ViewLockBoxRankReward>();
        for (int d = 0; d <= LOCKBOX_TOTAL_DAYS; d++) {
            ViewLockBoxRankReward rr = new ViewLockBoxRankReward();
            rr.day = Integer.valueOf(d);
            boolean isTotal = (d == 0);
            rr.details.add(makeLockBoxRankDetail(1, 1, isTotal
                    ? Arrays.asList(new Reward(ITEM_ETERNAL_CORE, 0, 8), new Reward(ITEM_GOLD_BOX, 2, 5))
                    : Arrays.asList(new Reward(ITEM_SENIOR_RECRUIT, 0, 5), new Reward(ITEM_SPEED_COMMON, 3, 2))));
            rr.details.add(makeLockBoxRankDetail(2, 3, isTotal
                    ? Arrays.asList(new Reward(ITEM_ETERNAL_CORE, 0, 4), new Reward(ITEM_GOLD_BOX, 2, 3))
                    : Arrays.asList(new Reward(ITEM_SENIOR_RECRUIT, 0, 3), new Reward(ITEM_SPEED_COMMON, 2, 3))));
            rr.details.add(makeLockBoxRankDetail(4, 10, isTotal
                    ? Arrays.asList(new Reward(ITEM_TITAN_CHIP, 0, 6), new Reward(ITEM_WARPLANE_BLUEPRINT, 0, 6))
                    : Arrays.asList(new Reward(ITEM_LUCKY_BOX, 0, 3), new Reward(ITEM_RES_BOX, 2, 2))));
            rr.details.add(makeLockBoxRankDetail(11, 50, isTotal
                    ? Arrays.asList(new Reward(ITEM_SENIOR_RECRUIT, 0, 3), new Reward(ITEM_SPEED_COMMON, 2, 4))
                    : Arrays.asList(new Reward(ITEM_SPEED_COMMON, 1, 4), new Reward(ITEM_RES_BOX, 1, 2))));
            all.add(rr);
        }
        return all;
    }

    private ViewLockBoxRankRewardDetail makeLockBoxRankDetail(int s, int e, List<Reward> rwds) {
        ViewLockBoxRankRewardDetail d = new ViewLockBoxRankRewardDetail();
        d.startIndex = Integer.valueOf(s);
        d.endIndex = Integer.valueOf(e);
        d.rewardList = new ArrayList<Reward>(rwds);
        return d;
    }

    public LockBoxResult queryLockBoxPanel(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LockBoxState st = loadOrCreateLockBox(user.getId(), actId);
            return buildLockBoxResult(st, true, "OK", null);
        }
    }

    public LockBoxResult addLockBoxScore(UserInfo user, long actId, int day, int delta) {
        synchronized (lockFor(user.getId())) {
            LockBoxState st = loadOrCreateLockBox(user.getId(), actId);
            int effDay = Math.max(1, Math.min(LOCKBOX_TOTAL_DAYS, day > 0 ? day : st.currentDay));
            int add = Math.max(1, Math.min(100000, delta));
            Integer prev = st.dayScores.get(Integer.valueOf(effDay));
            int nextScore = (prev != null ? prev.intValue() : 0) + add;
            st.dayScores.put(Integer.valueOf(effDay), Integer.valueOf(nextScore));
            st.dayClues.put(Integer.valueOf(effDay), Integer.valueOf(nextScore));
            if (effDay > st.currentDay) {
                st.currentDay = effDay;
            }
            long total = 0L;
            for (Integer v : st.dayScores.values()) {
                if (v != null && v.intValue() > 0) {
                    total += v.intValue();
                }
            }
            st.totalScore = total;
            saveLockBox(st);
            return buildLockBoxResult(st, true, "第" + effDay + "天积分 +" + add, null);
        }
    }

    public LockBoxResult takeLockBoxReward(UserInfo user, long actId, int day, int score) {
        synchronized (lockFor(user.getId())) {
            LockBoxState st = loadOrCreateLockBox(user.getId(), actId);
            if (day < 1 || day > LOCKBOX_TOTAL_DAYS) {
                return buildLockBoxResult(st, false, "无效的天数 day=" + day, null);
            }
            if (day > st.currentDay) {
                return buildLockBoxResult(st, false, "第" + day + "天活动尚未解锁", null);
            }
            int tierIdx = -1;
            for (int i = 0; i < LOCKBOX_SCORE_TIERS.length; i++) {
                if (LOCKBOX_SCORE_TIERS[i] == score) {
                    tierIdx = i;
                    break;
                }
            }
            if (tierIdx < 0) {
                return buildLockBoxResult(st, false, "无效的积分奖励档位 score=" + score, null);
            }
            Integer curObj = st.dayScores.get(Integer.valueOf(day));
            int curScore = (curObj != null) ? curObj.intValue() : 0;
            if (curScore < score) {
                return buildLockBoxResult(st, false, "第" + day + "天积分不足（" + curScore + "/" + score + "）", null);
            }
            int bit = lockBoxBitIndex(day, tierIdx);
            if ((st.claimedRewardsMask & (1L << bit)) != 0L) {
                return buildLockBoxResult(st, false, "该积分档位奖励已领取", null);
            }

            List<Reward> rewards = buildLockBoxTierRewards(day, tierIdx);
            RewardService.getInstance().giveRewards(user, rewards);

            st.claimedRewardsMask |= (1L << bit);
            for (Reward rw : rewards) {
                if (rw.getId() == ITEM_LOCKBOX_KEY) {
                    st.keyCount += rw.getCount();
                }
            }
            if (st.keyCount >= LOCKBOX_KEYS_REQUIRED && st.boxStatus == 0) {
                st.boxStatus = 1; // unlocked!
            }
            saveLockBox(st);
            return buildLockBoxResult(st, true, "已领取第" + day + "天 " + score + " 积分奖励", rewards);
        }
    }

    public LockBoxResult openLockBox(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LockBoxState st = loadOrCreateLockBox(user.getId(), actId);
            if (st.boxStatus == 2) {
                return buildLockBoxResult(st, false, "超级密码箱已开启", null);
            }
            if (st.keyCount < LOCKBOX_KEYS_REQUIRED) {
                return buildLockBoxResult(st, false, "战术密码不足（" + st.keyCount + "/" + LOCKBOX_KEYS_REQUIRED + "）", null);
            }
            List<Reward> rewards = buildLockBoxGrandRewards();
            RewardService.getInstance().giveRewards(user, rewards);
            st.boxStatus = 2;
            saveLockBox(st);
            return buildLockBoxResult(st, true, "超级密码箱已开启，获得豪华奖励！", rewards);
        }
    }

    public LockBoxResult finishLockBoxGuide(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LockBoxState st = loadOrCreateLockBox(user.getId(), actId);
            st.guideDone = true;
            saveLockBox(st);
            return buildLockBoxResult(st, true, "引导已完成", null);
        }
    }

    public LockBoxResult queryLockBoxRank(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LockBoxState st = loadOrCreateLockBox(user.getId(), actId);
            LockBoxResult res = buildLockBoxResult(st, true, "OK", null);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT r.user_id, r.total_score, r.day_scores_json, COALESCE(u.name, '') AS user_name " +
                    "FROM user_lockbox r LEFT JOIN user_info u ON u.id = r.user_id " +
                    "WHERE r.act_id = ? AND r.total_score > 0 " +
                    "ORDER BY r.total_score DESC, r.user_id ASC LIMIT 50",
                    new Object[] { st.actId });

            // Build day=0 (Total) and day=1..7 (Daily) rank groups
            for (int d = 0; d <= LOCKBOX_TOTAL_DAYS; d++) {
                LockBoxRankGroup group = new LockBoxRankGroup();
                group.day = d;
                List<ActivityRankRow> candidates = new ArrayList<ActivityRankRow>();
                if (rows != null) {
                    for (Map<String, Object> r : rows) {
                        long uid = ((Number) r.get("user_id")).longValue();
                        String nm = (r.get("user_name") != null) ? String.valueOf(r.get("user_name")) : "";
                        long sc;
                        if (d == 0) {
                            sc = ((Number) r.get("total_score")).longValue();
                        } else {
                            Map<Integer, Integer> dm = parseIntIntMapJson((String) r.get("day_scores_json"));
                            Integer v = dm.get(Integer.valueOf(d));
                            sc = (v != null) ? v.longValue() : 0L;
                        }
                        if (sc > 0L) {
                            ActivityRankRow row = new ActivityRankRow();
                            row.uid = uid;
                            row.name = nm.isEmpty() ? ("Commander#" + uid) : nm;
                            row.score = sc;
                            row.serverId = ConstantConfig.server_id;
                            candidates.add(row);
                        }
                    }
                }
                Collections.sort(candidates, new Comparator<ActivityRankRow>() {
                    @Override
                    public int compare(ActivityRankRow a, ActivityRankRow b) {
                        int c = Long.compare(b.score, a.score);
                        return (c != 0) ? c : Long.compare(a.uid, b.uid);
                    }
                });
                int idx = 1;
                for (ActivityRankRow row : candidates) {
                    row.rank = idx++;
                    group.rows.add(row);
                    if (row.uid == user.getId()) {
                        group.selfRank = row;
                    }
                }
                if (group.selfRank == null) {
                    ActivityRankRow self = new ActivityRankRow();
                    self.uid = user.getId();
                    self.name = safeUserName(user);
                    self.serverId = ConstantConfig.server_id;
                    if (d == 0) {
                        self.score = st.totalScore;
                    } else {
                        Integer v = st.dayScores.get(Integer.valueOf(d));
                        self.score = (v != null) ? v.longValue() : 0L;
                    }
                    self.rank = 0;
                    group.selfRank = self;
                }
                res.rankGroups.add(group);
            }
            return res;
        }
    }

    public LockBoxResult queryLockBoxRankReward(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            LockBoxState st = loadOrCreateLockBox(user.getId(), actId);
            return buildLockBoxResult(st, true, "OK", null);
        }
    }

    public Map<String, Object> packLockBox(LockBoxResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("currentDay", r.currentDay);
        m.put("boxStatus", r.boxStatus);
        m.put("keyCount", r.keyCount);
        m.put("keysRequired", LOCKBOX_KEYS_REQUIRED);
        m.put("totalScore", r.totalScore);
        m.put("guideDone", r.guideDone);
        m.put("boxRewards", packRewards(r.boxRewards));
        m.put("grantedRewards", packRewards(r.grantedRewards));

        List<Map<String, Object>> days = new ArrayList<Map<String, Object>>();
        for (LockBoxDayView dv : r.dayDetails) {
            Map<String, Object> dm = new LinkedHashMap<String, Object>();
            dm.put("day", dv.day);
            dm.put("title", dv.title);
            dm.put("desc", dv.desc);
            dm.put("currentScore", dv.currentScore);
            dm.put("rank", dv.rank);
            dm.put("dayExpireStatus", dv.dayExpireStatus);
            dm.put("dayRewardStatus", dv.dayRewardStatus);
            dm.put("countDownTimestamp", dv.countDownTimestamp);
            List<Map<String, Object>> tiers = new ArrayList<Map<String, Object>>();
            for (LockBoxTierView tv : dv.scoreRewards) {
                Map<String, Object> tm = new LinkedHashMap<String, Object>();
                tm.put("score", tv.score);
                tm.put("rewardStatus", tv.rewardStatus);
                tm.put("rewards", packRewards(tv.rewards));
                tiers.add(tm);
            }
            dm.put("scoreRewards", tiers);
            List<Map<String, Object>> tasks = new ArrayList<Map<String, Object>>();
            for (LockBoxTaskView tk : dv.tasks) {
                Map<String, Object> tkm = new LinkedHashMap<String, Object>();
                tkm.put("taskId", tk.taskId);
                tkm.put("taskDesc", tk.taskDesc);
                tkm.put("points", tk.points);
                tkm.put("getPoints", tk.getPoints);
                tkm.put("jumpId", tk.jumpId);
                tasks.add(tkm);
            }
            dm.put("tasks", tasks);
            days.add(dm);
        }
        m.put("dayDetails", days);

        List<Map<String, Object>> rankGroupsOut = new ArrayList<Map<String, Object>>();
        for (LockBoxRankGroup g : r.rankGroups) {
            Map<String, Object> gm = new LinkedHashMap<String, Object>();
            gm.put("day", g.day);
            List<Map<String, Object>> rowsOut = new ArrayList<Map<String, Object>>();
            for (ActivityRankRow row : g.rows) {
                Map<String, Object> rm = new LinkedHashMap<String, Object>();
                rm.put("rank", row.rank);
                rm.put("uid", row.uid);
                rm.put("name", row.name);
                rm.put("score", row.score);
                rm.put("serverId", row.serverId);
                rowsOut.add(rm);
            }
            gm.put("rows", rowsOut);
            if (g.selfRank != null) {
                Map<String, Object> sm = new LinkedHashMap<String, Object>();
                sm.put("rank", g.selfRank.rank);
                sm.put("uid", g.selfRank.uid);
                sm.put("name", g.selfRank.name);
                sm.put("score", g.selfRank.score);
                sm.put("serverId", g.selfRank.serverId);
                gm.put("selfRank", sm);
            }
            rankGroupsOut.add(gm);
        }
        m.put("rankGroups", rankGroupsOut);
        return m;
    }

    // ================================================================================
    // 3. 3069 FightBossActivity (玩具大冒险 / 打 Boss 活动, 930220-930226 & 90228-90229)
    // ================================================================================

    public static class FbaAttackStep {
        public int bossId;
        public int leftFreeTime;
        public boolean isFreeAttack;
        public int boss1LeftHp;
        public boolean boss1Dead;
        public boolean boss2Show;
        public boolean boss2Dead;
        public boolean showGetAirDrop;
        public int airDropScore;
        public int airDropBulletCount;
        public int dayScore;
        public long personalScore;
        public List<Reward> attackRewards = new ArrayList<Reward>();

        public ViewAtkBossAttackResult toView() {
            ViewAtkBossAttackResult v = new ViewAtkBossAttackResult();
            v.bossId = Integer.valueOf(bossId);
            v.leftFreeTime = Integer.valueOf(leftFreeTime);
            v.isFreeAttack = Boolean.valueOf(isFreeAttack);
            v.boss1LeftHp = Integer.valueOf(boss1LeftHp);
            v.boss1Dead = Boolean.valueOf(boss1Dead);
            v.boss2Show = Boolean.valueOf(boss2Show);
            v.boss2Dead = Boolean.valueOf(boss2Dead);
            v.showGetAirDrop = Boolean.valueOf(showGetAirDrop);
            v.airDropScore = Integer.valueOf(airDropScore);
            v.airDropBulletCount = Integer.valueOf(airDropBulletCount);
            v.dayScore = Integer.valueOf(dayScore);
            v.personalScore = Long.valueOf(personalScore);
            v.attackReward = new ArrayList<Reward>(attackRewards);
            return v;
        }
    }

    public static class FbaRewardLogEntry {
        public int type; // 1=atk boss1, 2=kill boss1, 3=atk boss2, 4=airdrop
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class FbaAirdropLogEntry {
        public long uid;
        public String name;
        public int serverId;
        public int bulletCount;
        public long timestamp;
    }

    public static class FbaGiftView {
        public int id;
        public int state; // 0=locked, 1=can_get, 2=received
        public int payConfigId;
        public boolean newTip;
        public boolean shineTip;
        public List<Reward> rewards = new ArrayList<Reward>();

        public ViewAtkBossDiscountGift toView() {
            ViewAtkBossDiscountGift v = new ViewAtkBossDiscountGift();
            v.id = Integer.valueOf(id);
            v.state = Integer.valueOf(state);
            v.payConfigId = Integer.valueOf(payConfigId);
            v.newTip = Boolean.valueOf(newTip);
            v.shineTip = Boolean.valueOf(shineTip);
            v.rewards = new ArrayList<Reward>(rewards);
            return v;
        }
    }

    public static class FbaOneKeySummary {
        public int allCount;
        public int freeCount;
        public boolean getAirDrop;
        public List<Reward> airDropRewards = new ArrayList<Reward>();
        public List<Reward> atkBoss2Rewards = new ArrayList<Reward>();
        public List<Reward> atkBoss1Rewards = new ArrayList<Reward>();
        public List<Reward> killBoss1Rewards = new ArrayList<Reward>();

        public ViewAtkBossOneKeyResult toView() {
            ViewAtkBossOneKeyResult v = new ViewAtkBossOneKeyResult();
            v.allCount = Integer.valueOf(allCount);
            v.freeCount = Integer.valueOf(freeCount);
            v.getAirDrop = Boolean.valueOf(getAirDrop);
            v.airDropRewards = new ArrayList<Reward>(airDropRewards);
            v.atkBoss2Rewards = new ArrayList<Reward>(atkBoss2Rewards);
            v.atkBoss1Rewards = new ArrayList<Reward>(atkBoss1Rewards);
            v.killBoss1Rewards = new ArrayList<Reward>(killBoss1Rewards);
            return v;
        }
    }

    private static class FightBossState {
        long userId;
        long actId;
        int bossId = 1;
        int boss1Hp = FBA_BOSS1_MAX_HP;
        int bossStage = 1;
        int totalAtkTimes = 0;
        int leftFreeTime = 0;
        long personalScore = 0L;
        int dayScore = 0;
        String dayScoreDate = "";
        String everydayRewardDate = "";
        int airdropScore = 100;
        int airdropCount = 0;
        long giftClaimedMask = 0L;
        List<FbaAirdropLogEntry> airdropLogs = new ArrayList<FbaAirdropLogEntry>();
        List<FbaRewardLogEntry> rewardLogs = new ArrayList<FbaRewardLogEntry>();
    }

    public static class FightBossResult {
        public boolean ok;
        public String message;
        public long actId;
        public int bossId;
        public int boss1Hp;
        public int boss1MaxHp = FBA_BOSS1_MAX_HP;
        public int bossStage;
        public int totalAtkTimes;
        public int leftFreeTime;
        public long personalScore;
        public int dayScore;
        public int dailyRewardState; // 0=locked, 1=claimable, 2=claimed
        public int airdropScore;
        public int airdropBulletCount;
        public int airdropCount;
        public int myRankIndex;
        public boolean hasGiftTip;
        public boolean isSellOut;
        public List<FbaAttackStep> attackSteps = new ArrayList<FbaAttackStep>();
        public FbaAttackStep finalStep;
        public FbaOneKeySummary oneKeySummary;
        public List<Reward> latestRewards = new ArrayList<Reward>();
        public List<Reward> grantedRewards = new ArrayList<Reward>();
        public List<FbaGiftView> gifts = new ArrayList<FbaGiftView>();
        public FbaGiftView nextOrUpdatedGift;
        public List<ActivityRankRow> ranks = new ArrayList<ActivityRankRow>();
        public ActivityRankRow selfRank;
        public List<FbaAirdropLogEntry> airdropLogs = new ArrayList<FbaAirdropLogEntry>();
        public List<FbaRewardLogEntry> rewardLogs = new ArrayList<FbaRewardLogEntry>();
    }

    private static JSONArray fbaRewardLogsToJson(List<FbaRewardLogEntry> logs) {
        JSONArray arr = new JSONArray();
        if (logs != null) {
            for (FbaRewardLogEntry e : logs) {
                JSONObject o = new JSONObject();
                o.put("t", e.type);
                o.put("r", rewardsToJsonArray(e.rewards));
                arr.add(o);
            }
        }
        return arr;
    }

    private static List<FbaRewardLogEntry> parseFbaRewardLogsJson(String json) {
        List<FbaRewardLogEntry> list = new ArrayList<FbaRewardLogEntry>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (o == null) {
                        continue;
                    }
                    FbaRewardLogEntry e = new FbaRewardLogEntry();
                    e.type = o.getIntValue("t");
                    JSONArray ra = o.getJSONArray("r");
                    if (ra != null) {
                        e.rewards = parseRewardsJson(ra.toJSONString());
                    }
                    if (e.type > 0 && !e.rewards.isEmpty()) {
                        list.add(e);
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore corrupt json
        }
        return list;
    }

    private static JSONArray fbaAirdropLogsToJson(List<FbaAirdropLogEntry> logs) {
        JSONArray arr = new JSONArray();
        if (logs != null) {
            for (FbaAirdropLogEntry e : logs) {
                JSONObject o = new JSONObject();
                o.put("uid", e.uid);
                o.put("name", e.name);
                o.put("sid", e.serverId);
                o.put("cnt", e.bulletCount);
                o.put("ts", e.timestamp);
                arr.add(o);
            }
        }
        return arr;
    }

    private static List<FbaAirdropLogEntry> parseFbaAirdropLogsJson(String json) {
        List<FbaAirdropLogEntry> list = new ArrayList<FbaAirdropLogEntry>();
        if (json == null || json.trim().isEmpty()) {
            return list;
        }
        try {
            JSONArray arr = JSON.parseArray(json);
            if (arr != null) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    if (o == null) {
                        continue;
                    }
                    FbaAirdropLogEntry e = new FbaAirdropLogEntry();
                    e.uid = o.getLongValue("uid");
                    e.name = o.getString("name");
                    e.serverId = o.getIntValue("sid");
                    e.bulletCount = o.getIntValue("cnt");
                    e.timestamp = o.getLongValue("ts");
                    if (e.uid > 0L && e.bulletCount > 0) {
                        list.add(e);
                    }
                }
            }
        } catch (Exception ignored) {
            // ignore corrupt json
        }
        return list;
    }

    private FightBossState loadOrCreateFightBoss(long userId, long actId) {
        long effAct = (actId > 0L) ? actId : DEFAULT_FIGHT_BOSS_ACT_ID;
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = jdbc().queryForList(
                "SELECT boss_id, boss1_hp, boss_stage, total_atk_times, left_free_time, " +
                "personal_score, day_score, day_score_date, everyday_reward_date, " +
                "airdrop_score, airdrop_count, gift_claimed_mask, airdrop_logs_json, reward_logs_json " +
                "FROM user_fight_boss WHERE user_id = ? AND act_id = ?",
                new Object[] { userId, effAct });
        FightBossState st = new FightBossState();
        st.userId = userId;
        st.actId = effAct;
        String today = todayUtc();
        if (rows != null && !rows.isEmpty()) {
            Map<String, Object> r = rows.get(0);
            st.bossId = Math.max(1, Math.min(2, ((Number) r.get("boss_id")).intValue()));
            st.boss1Hp = Math.max(1, ((Number) r.get("boss1_hp")).intValue());
            st.bossStage = Math.max(1, ((Number) r.get("boss_stage")).intValue());
            st.totalAtkTimes = ((Number) r.get("total_atk_times")).intValue();
            st.leftFreeTime = ((Number) r.get("left_free_time")).intValue();
            st.personalScore = ((Number) r.get("personal_score")).longValue();
            st.dayScore = ((Number) r.get("day_score")).intValue();
            st.dayScoreDate = (r.get("day_score_date") != null) ? String.valueOf(r.get("day_score_date")) : "";
            st.everydayRewardDate = (r.get("everyday_reward_date") != null) ? String.valueOf(r.get("everyday_reward_date")) : "";
            st.airdropScore = Math.max(100, ((Number) r.get("airdrop_score")).intValue());
            st.airdropCount = ((Number) r.get("airdrop_count")).intValue();
            st.giftClaimedMask = ((Number) r.get("gift_claimed_mask")).longValue();
            st.airdropLogs = parseFbaAirdropLogsJson((String) r.get("airdrop_logs_json"));
            st.rewardLogs = parseFbaRewardLogsJson((String) r.get("reward_logs_json"));
            if (!today.equals(st.dayScoreDate)) {
                st.dayScore = 0;
                st.dayScoreDate = today;
            }
        } else {
            st.dayScoreDate = today;
            jdbc().update(
                    "INSERT IGNORE INTO user_fight_boss " +
                    "(user_id, act_id, boss_id, boss1_hp, boss_stage, total_atk_times, left_free_time, " +
                    "personal_score, day_score, day_score_date, everyday_reward_date, " +
                    "airdrop_score, airdrop_count, gift_claimed_mask, airdrop_logs_json, reward_logs_json) " +
                    "VALUES (?, ?, 1, ?, 1, 0, 0, 0, 0, ?, '', 100, 0, 0, '[]', '[]')",
                    new Object[] { userId, effAct, FBA_BOSS1_MAX_HP, today });
        }
        return st;
    }

    private void saveFightBoss(FightBossState st) {
        jdbc().update(
                "INSERT INTO user_fight_boss " +
                "(user_id, act_id, boss_id, boss1_hp, boss_stage, total_atk_times, left_free_time, " +
                "personal_score, day_score, day_score_date, everyday_reward_date, " +
                "airdrop_score, airdrop_count, gift_claimed_mask, airdrop_logs_json, reward_logs_json) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "boss_id = VALUES(boss_id), boss1_hp = VALUES(boss1_hp), boss_stage = VALUES(boss_stage), " +
                "total_atk_times = VALUES(total_atk_times), left_free_time = VALUES(left_free_time), " +
                "personal_score = VALUES(personal_score), day_score = VALUES(day_score), " +
                "day_score_date = VALUES(day_score_date), everyday_reward_date = VALUES(everyday_reward_date), " +
                "airdrop_score = VALUES(airdrop_score), airdrop_count = VALUES(airdrop_count), " +
                "gift_claimed_mask = VALUES(gift_claimed_mask), " +
                "airdrop_logs_json = VALUES(airdrop_logs_json), reward_logs_json = VALUES(reward_logs_json)",
                new Object[] {
                        st.userId, st.actId, st.bossId, st.boss1Hp, st.bossStage, st.totalAtkTimes, st.leftFreeTime,
                        st.personalScore, st.dayScore, st.dayScoreDate, st.everydayRewardDate,
                        st.airdropScore, st.airdropCount, st.giftClaimedMask,
                        fbaAirdropLogsToJson(st.airdropLogs).toJSONString(),
                        fbaRewardLogsToJson(st.rewardLogs).toJSONString()
                });
    }

    private int computeFbaMyRankIndex(long actId, long userId, long personalScore) {
        if (personalScore <= 0L) {
            return 0;
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> cntRows = jdbc().queryForList(
                "SELECT COUNT(*) AS ahead FROM user_fight_boss " +
                "WHERE act_id = ? AND (personal_score > ? OR (personal_score = ? AND user_id < ?))",
                new Object[] { actId, personalScore, personalScore, userId });
        int ahead = (cntRows != null && !cntRows.isEmpty() && cntRows.get(0).get("ahead") instanceof Number)
                ? ((Number) cntRows.get(0).get("ahead")).intValue() : 0;
        return ahead + 1;
    }

    private int computeFbaDailyState(FightBossState st) {
        String today = todayUtc();
        if (today.equals(st.everydayRewardDate)) {
            return 2; // claimed
        }
        if (st.dayScore >= FBA_DAILY_SCORE_TARGET) {
            return 1; // claimable
        }
        return 0; // locked
    }

    private List<Reward> buildFbaDailyRewards() {
        return Arrays.asList(
                new Reward(ITEM_FIGHTBOSS_AMMO, 0, 3),
                new Reward(ITEM_FBA_PARTY_SKIN, 0, 1),
                new Reward(ITEM_SPEED_COMMON, 2, 2),
                new Reward(ITEM_RES_BOX, 2, 1)
        );
    }

    public ViewAtkBossDailyReward buildFbaDailyRewardView(FightBossResult res) {
        ViewAtkBossDailyReward v = new ViewAtkBossDailyReward();
        v.id = Integer.valueOf(1);
        v.stageId = Integer.valueOf(FBA_DAILY_SCORE_TARGET);
        v.points = Integer.valueOf(res.dayScore);
        v.state = Integer.valueOf(res.dailyRewardState);
        v.hasDailyTip = Boolean.valueOf(res.dailyRewardState == 1);
        v.rewards = buildFbaDailyRewards();
        return v;
    }

    public List<ViewAtkBossReward> buildFbaBossRewardViews() {
        List<ViewAtkBossReward> list = new ArrayList<ViewAtkBossReward>();
        for (FbaBossRewardDef d : FBA_BOSS_REWARDS) {
            ViewAtkBossReward v = new ViewAtkBossReward();
            v.id = Integer.valueOf(d.id);
            v.bossId = Integer.valueOf(d.bossId);
            v.type = Integer.valueOf(d.type);
            v.ratio = Integer.valueOf(d.ratio);
            v.maxCount = Integer.valueOf(d.maxCount);
            v.newTip = Boolean.valueOf(d.newTip);
            v.shineTip = Boolean.valueOf(d.shineTip);
            v.rewards = Collections.singletonList(d.toReward());
            list.add(v);
        }
        return list;
    }

    public List<ActivityRankReward> buildFbaRankRewardViews() {
        List<ActivityRankReward> list = new ArrayList<ActivityRankReward>();
        list.add(makeFbaRankReward(1, 1, Arrays.asList(
                new Reward(ITEM_FBA_DANCE_SHARD, 0, 20), new Reward(ITEM_ETERNAL_CORE, 0, 8), new Reward(ITEM_GOLD_BOX, 2, 5))));
        list.add(makeFbaRankReward(2, 2, Arrays.asList(
                new Reward(ITEM_FBA_DANCE_SHARD, 0, 12), new Reward(ITEM_ETERNAL_CORE, 0, 5), new Reward(ITEM_GOLD_BOX, 2, 3))));
        list.add(makeFbaRankReward(3, 3, Arrays.asList(
                new Reward(ITEM_FBA_DANCE_SHARD, 0, 8), new Reward(ITEM_ETERNAL_CORE, 0, 3), new Reward(ITEM_GOLD_BOX, 2, 2))));
        list.add(makeFbaRankReward(4, 10, Arrays.asList(
                new Reward(ITEM_FBA_GRIFFIN_MAT, 0, 10), new Reward(ITEM_SENIOR_RECRUIT, 0, 5))));
        list.add(makeFbaRankReward(11, 50, Arrays.asList(
                new Reward(ITEM_LUCKY_BOX, 0, 5), new Reward(ITEM_SPEED_COMMON, 2, 5))));
        return list;
    }

    private ActivityRankReward makeFbaRankReward(int start, int end, List<Reward> rwds) {
        ActivityRankReward rr = new ActivityRankReward();
        rr.startIndex = start;
        rr.endIndex = end;
        rr.rewards = new ArrayList<Reward>(rwds);
        return rr;
    }

    private List<FbaGiftView> buildFbaGiftViews(long giftMask) {
        List<FbaGiftView> list = new ArrayList<FbaGiftView>();
        boolean foundFirstUnclaimed = false;
        for (int i = 0; i < FBA_GIFT_CHAIN.size(); i++) {
            FbaGiftDef d = FBA_GIFT_CHAIN.get(i);
            FbaGiftView gv = new FbaGiftView();
            gv.id = d.id;
            gv.payConfigId = d.payConfigId;
            gv.newTip = d.newTip;
            gv.shineTip = d.shineTip;
            gv.rewards = d.toRewards();
            boolean claimed = (giftMask & (1L << i)) != 0L;
            if (claimed) {
                gv.state = 2; // received
            } else if (!foundFirstUnclaimed) {
                gv.state = 1; // can_get
                foundFirstUnclaimed = true;
            } else {
                gv.state = 0; // locked until previous claimed
            }
            list.add(gv);
        }
        return list;
    }

    private Reward rollFbaPool(int bossId, int type) {
        List<FbaBossRewardDef> pool = new ArrayList<FbaBossRewardDef>();
        int totalWeight = 0;
        for (FbaBossRewardDef d : FBA_BOSS_REWARDS) {
            if (d.bossId == bossId && d.type == type) {
                pool.add(d);
                totalWeight += Math.max(1, d.ratio);
            }
        }
        if (pool.isEmpty()) {
            return new Reward(ITEM_SPEED_COMMON, 1, 1);
        }
        int r = random.nextInt(totalWeight);
        int acc = 0;
        for (FbaBossRewardDef d : pool) {
            acc += Math.max(1, d.ratio);
            if (r < acc) {
                return d.toReward();
            }
        }
        return pool.get(0).toReward();
    }

    private void appendFbaRewardLog(FightBossState st, int type, List<Reward> rewards) {
        if (rewards == null || rewards.isEmpty()) {
            return;
        }
        FbaRewardLogEntry entry = new FbaRewardLogEntry();
        entry.type = type;
        entry.rewards = new ArrayList<Reward>(rewards);
        st.rewardLogs.add(0, entry);
        while (st.rewardLogs.size() > FBA_MAX_REWARD_LOGS) {
            st.rewardLogs.remove(st.rewardLogs.size() - 1);
        }
    }

    private void appendFbaAirdropLog(FightBossState st, UserInfo user, int bullets) {
        FbaAirdropLogEntry entry = new FbaAirdropLogEntry();
        entry.uid = user.getId();
        entry.name = safeUserName(user);
        entry.serverId = ConstantConfig.server_id;
        entry.bulletCount = bullets;
        entry.timestamp = nowSec();
        st.airdropLogs.add(0, entry);
        while (st.airdropLogs.size() > FBA_MAX_AIRDROP_LOGS) {
            st.airdropLogs.remove(st.airdropLogs.size() - 1);
        }
    }

    private FightBossResult buildFightBossResult(FightBossState st, boolean ok, String msg) {
        FightBossResult res = new FightBossResult();
        res.ok = ok;
        res.message = msg;
        res.actId = st.actId;
        res.bossId = st.bossId;
        res.boss1Hp = st.boss1Hp;
        res.bossStage = st.bossStage;
        res.totalAtkTimes = st.totalAtkTimes;
        res.leftFreeTime = st.leftFreeTime;
        res.personalScore = st.personalScore;
        res.dayScore = st.dayScore;
        res.dailyRewardState = computeFbaDailyState(st);
        res.airdropScore = st.airdropScore;
        res.airdropBulletCount = Math.max(1, st.airdropScore / FBA_AIRDROP_CONVERT_RATIO);
        res.airdropCount = st.airdropCount;
        res.myRankIndex = computeFbaMyRankIndex(st.actId, st.userId, st.personalScore);
        res.gifts = buildFbaGiftViews(st.giftClaimedMask);
        boolean sellOut = true;
        boolean freeAvail = false;
        for (FbaGiftView gv : res.gifts) {
            if (gv.state != 2) {
                sellOut = false;
            }
            if (gv.state == 1 && gv.payConfigId < 0) {
                freeAvail = true;
            }
        }
        res.isSellOut = sellOut;
        res.hasGiftTip = freeAvail;
        res.rewardLogs = new ArrayList<FbaRewardLogEntry>(st.rewardLogs);
        res.airdropLogs = new ArrayList<FbaAirdropLogEntry>(st.airdropLogs);
        return res;
    }

    public FightBossResult queryFightBossInfo(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            FightBossState st = loadOrCreateFightBoss(user.getId(), actId);
            return buildFightBossResult(st, true, "OK");
        }
    }

    private FbaAttackStep executeSingleBossAttack(UserInfo user, FightBossState st, boolean isFree,
            List<Reward> allGrantedOut, FbaOneKeySummary oneKey) {
        FbaAttackStep step = new FbaAttackStep();
        step.isFreeAttack = isFree;
        st.totalAtkTimes++;
        if (oneKey != null) {
            oneKey.allCount++;
            if (isFree) {
                oneKey.freeCount++;
            }
        }

        if (st.bossId == 1) {
            int dmg = 20 + random.nextInt(16); // 20..35 damage per attack
            st.boss1Hp -= dmg;
            st.personalScore += 10L;
            st.dayScore += 10;
            st.airdropScore += 10;

            Reward atkR = rollFbaPool(1, 1);
            step.attackRewards.add(atkR);
            allGrantedOut.add(atkR);
            appendFbaRewardLog(st, 1, Collections.singletonList(atkR));
            if (oneKey != null) {
                oneKey.atkBoss1Rewards.add(atkR);
            }

            if (st.boss1Hp <= 0) {
                step.boss1Dead = true;
                st.bossStage++;
                st.boss1Hp = FBA_BOSS1_MAX_HP;
                st.personalScore += 30L;
                st.dayScore += 30;
                Reward killR = rollFbaPool(1, 2);
                step.attackRewards.add(killR);
                allGrantedOut.add(killR);
                appendFbaRewardLog(st, 2, Collections.singletonList(killR));
                if (oneKey != null) {
                    oneKey.killBoss1Rewards.add(killR);
                }

                // Trigger Super Boss every 2nd kill or 40% chance
                if ((st.bossStage % 2 == 0) || random.nextInt(100) < 40) {
                    step.boss2Show = true;
                    st.bossId = 2;
                }
                // 20% chance Lucky Time (+2 free attacks)
                if (!isFree && random.nextInt(100) < 20) {
                    st.leftFreeTime += 2;
                }
            }
        } else {
            // Boss 2 (Super Boss)
            st.personalScore += 25L;
            st.dayScore += 25;
            st.airdropScore += 20;

            Reward atkR = rollFbaPool(2, 1);
            step.attackRewards.add(atkR);
            allGrantedOut.add(atkR);
            appendFbaRewardLog(st, 3, Collections.singletonList(atkR));
            if (oneKey != null) {
                oneKey.atkBoss2Rewards.add(atkR);
            }

            // 25% chance to win Airdrop pool
            if (random.nextInt(100) < 25) {
                int bullets = Math.max(2, Math.min(20, st.airdropScore / FBA_AIRDROP_CONVERT_RATIO));
                Reward airR = new Reward(ITEM_FIGHTBOSS_AMMO, 0, bullets);
                step.showGetAirDrop = true;
                step.attackRewards.add(airR);
                allGrantedOut.add(airR);
                appendFbaRewardLog(st, 4, Collections.singletonList(airR));
                appendFbaAirdropLog(st, user, bullets);
                st.airdropCount++;
                st.airdropScore = 100;
                if (oneKey != null) {
                    oneKey.getAirDrop = true;
                    oneKey.airDropRewards.add(airR);
                }
                // Super Boss leaves after airdrop
                step.boss2Dead = true;
                st.bossId = 1;
                st.boss1Hp = FBA_BOSS1_MAX_HP;
            } else if (random.nextInt(100) < 35) {
                step.boss2Dead = true;
                st.bossId = 1;
                st.boss1Hp = FBA_BOSS1_MAX_HP;
            }
        }

        step.bossId = st.bossId;
        step.leftFreeTime = st.leftFreeTime;
        step.boss1LeftHp = st.boss1Hp;
        step.airDropScore = st.airdropScore;
        step.airDropBulletCount = Math.max(1, st.airdropScore / FBA_AIRDROP_CONVERT_RATIO);
        step.dayScore = st.dayScore;
        step.personalScore = st.personalScore;
        return step;
    }

    public FightBossResult attackFightBoss(UserInfo user, long actId, int reqCount) {
        synchronized (lockFor(user.getId())) {
            FightBossState st = loadOrCreateFightBoss(user.getId(), actId);
            int count = Math.max(1, Math.min(10, reqCount));
            int freeToUse = Math.min(st.leftFreeTime, count);
            int paidNeeded = count - freeToUse;

            // D2 Step 2: Pay ammo (67502355 充气锤) else mojo fallback
            if (paidNeeded > 0) {
                String payErr = payItemOrMojoPartial(user, ITEM_FIGHTBOSS_AMMO,
                        paidNeeded * FBA_COST_PER_ATTACK, FBA_MOJO_PER_ATTACK, "玩具大冒险攻击");
                if (payErr != null) {
                    return buildFightBossResult(st, false, payErr);
                }
            }

            List<FbaAttackStep> steps = new ArrayList<FbaAttackStep>();
            List<Reward> allGranted = new ArrayList<Reward>();
            for (int i = 0; i < count; i++) {
                boolean isFree = false;
                if (freeToUse > 0) {
                    freeToUse--;
                    st.leftFreeTime = Math.max(0, st.leftFreeTime - 1);
                    isFree = true;
                }
                FbaAttackStep step = executeSingleBossAttack(user, st, isFree, allGranted, null);
                steps.add(step);
            }

            List<Reward> merged = mergeRewards(allGranted);
            if (!merged.isEmpty()) {
                RewardService.getInstance().giveRewards(user, merged);
            }
            saveFightBoss(st);

            FightBossResult res = buildFightBossResult(st, true, "攻击完成 x" + count);
            res.attackSteps = steps;
            res.finalStep = steps.isEmpty() ? null : steps.get(steps.size() - 1);
            res.grantedRewards = merged;
            return res;
        }
    }

    public FightBossResult oneKeyFightBoss(UserInfo user, long actId, int reqCount) {
        synchronized (lockFor(user.getId())) {
            FightBossState st = loadOrCreateFightBoss(user.getId(), actId);
            int count = Math.max(1, Math.min(100, reqCount));
            int freeToUse = Math.min(st.leftFreeTime, count);
            int paidNeeded = count - freeToUse;

            if (paidNeeded > 0) {
                String payErr = payItemOrMojoPartial(user, ITEM_FIGHTBOSS_AMMO,
                        paidNeeded * FBA_COST_PER_ATTACK, FBA_MOJO_PER_ATTACK, "玩具大冒险一键攻击");
                if (payErr != null) {
                    return buildFightBossResult(st, false, payErr);
                }
            }

            FbaOneKeySummary summary = new FbaOneKeySummary();
            List<Reward> allGranted = new ArrayList<Reward>();
            FbaAttackStep lastStep = null;

            for (int i = 0; i < count; i++) {
                boolean isFree = false;
                if (freeToUse > 0) {
                    freeToUse--;
                    st.leftFreeTime = Math.max(0, st.leftFreeTime - 1);
                    isFree = true;
                }
                lastStep = executeSingleBossAttack(user, st, isFree, allGranted, summary);
            }

            summary.airDropRewards = mergeRewards(summary.airDropRewards);
            summary.atkBoss2Rewards = mergeRewards(summary.atkBoss2Rewards);
            summary.atkBoss1Rewards = mergeRewards(summary.atkBoss1Rewards);
            summary.killBoss1Rewards = mergeRewards(summary.killBoss1Rewards);

            List<Reward> merged = mergeRewards(allGranted);
            if (!merged.isEmpty()) {
                RewardService.getInstance().giveRewards(user, merged);
            }
            saveFightBoss(st);

            FightBossResult res = buildFightBossResult(st, true, "一键攻击完成 x" + count);
            res.finalStep = lastStep;
            res.oneKeySummary = summary;
            res.latestRewards = merged;
            res.grantedRewards = merged;
            return res;
        }
    }

    public FightBossResult takeFightBossEverydayReward(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            FightBossState st = loadOrCreateFightBoss(user.getId(), actId);
            int state = computeFbaDailyState(st);
            if (state == 2) {
                return buildFightBossResult(st, false, "今日积分宝箱已领取");
            }
            if (state == 0) {
                return buildFightBossResult(st, false, "今日积分不足（" + st.dayScore + "/" + FBA_DAILY_SCORE_TARGET + "）");
            }
            List<Reward> rewards = buildFbaDailyRewards();
            RewardService.getInstance().giveRewards(user, rewards);
            st.everydayRewardDate = todayUtc();
            saveFightBoss(st);

            FightBossResult res = buildFightBossResult(st, true, "已领取每日积分宝箱");
            res.grantedRewards = rewards;
            return res;
        }
    }

    public FightBossResult queryFightBossRank(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            FightBossState st = loadOrCreateFightBoss(user.getId(), actId);
            FightBossResult res = buildFightBossResult(st, true, "OK");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT r.user_id, r.personal_score, COALESCE(u.name, '') AS user_name " +
                    "FROM user_fight_boss r LEFT JOIN user_info u ON u.id = r.user_id " +
                    "WHERE r.act_id = ? AND r.personal_score > 0 " +
                    "ORDER BY r.personal_score DESC, r.user_id ASC LIMIT 50",
                    new Object[] { st.actId });
            int idx = 1;
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    ActivityRankRow row = new ActivityRankRow();
                    row.rank = idx++;
                    row.uid = ((Number) r.get("user_id")).longValue();
                    String nm = (r.get("user_name") != null) ? String.valueOf(r.get("user_name")) : "";
                    row.name = nm.isEmpty() ? ("Commander#" + row.uid) : nm;
                    row.score = ((Number) r.get("personal_score")).longValue();
                    row.serverId = ConstantConfig.server_id;
                    res.ranks.add(row);
                    if (row.uid == user.getId()) {
                        res.selfRank = row;
                    }
                }
            }
            if (res.selfRank == null && st.personalScore > 0L) {
                ActivityRankRow self = new ActivityRankRow();
                self.uid = user.getId();
                self.name = safeUserName(user);
                self.score = st.personalScore;
                self.serverId = ConstantConfig.server_id;
                self.rank = computeFbaMyRankIndex(st.actId, user.getId(), st.personalScore);
                res.selfRank = self;
            }
            return res;
        }
    }

    public FightBossResult queryFightBossAirdropLog(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            FightBossState st = loadOrCreateFightBoss(user.getId(), actId);
            FightBossResult res = buildFightBossResult(st, true, "OK");
            // Aggregate recent server-wide airdrop logs from user_fight_boss
            List<FbaAirdropLogEntry> globalLogs = new ArrayList<FbaAirdropLogEntry>();
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = jdbc().queryForList(
                    "SELECT airdrop_logs_json FROM user_fight_boss " +
                    "WHERE act_id = ? AND airdrop_count > 0 ORDER BY updated_at DESC LIMIT 30",
                    new Object[] { st.actId });
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    globalLogs.addAll(parseFbaAirdropLogsJson((String) r.get("airdrop_logs_json")));
                }
            }
            Collections.sort(globalLogs, new Comparator<FbaAirdropLogEntry>() {
                @Override
                public int compare(FbaAirdropLogEntry a, FbaAirdropLogEntry b) {
                    return Long.compare(b.timestamp, a.timestamp);
                }
            });
            if (globalLogs.size() > FBA_MAX_AIRDROP_LOGS) {
                globalLogs = new ArrayList<FbaAirdropLogEntry>(globalLogs.subList(0, FBA_MAX_AIRDROP_LOGS));
            }
            res.airdropLogs = globalLogs;
            return res;
        }
    }

    public FightBossResult queryFightBossRewardLog(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            FightBossState st = loadOrCreateFightBoss(user.getId(), actId);
            return buildFightBossResult(st, true, "OK");
        }
    }

    public FightBossResult queryFightBossGifts(UserInfo user, long actId) {
        synchronized (lockFor(user.getId())) {
            FightBossState st = loadOrCreateFightBoss(user.getId(), actId);
            return buildFightBossResult(st, true, "OK");
        }
    }

    public FightBossResult claimFightBossGift(UserInfo user, long actId, int giftId) {
        synchronized (lockFor(user.getId())) {
            FightBossState st = loadOrCreateFightBoss(user.getId(), actId);
            List<FbaGiftView> currentGifts = buildFbaGiftViews(st.giftClaimedMask);
            int targetIdx = -1;
            for (int i = 0; i < currentGifts.size(); i++) {
                if (currentGifts.get(i).id == giftId) {
                    targetIdx = i;
                    break;
                }
            }
            if (targetIdx < 0) {
                return buildFightBossResult(st, false, "无效的特惠补给 id=" + giftId);
            }
            FbaGiftView target = currentGifts.get(targetIdx);
            if (target.state == 2) {
                return buildFightBossResult(st, false, "该特惠补给已领取");
            }
            if (target.state == 0) {
                return buildFightBossResult(st, false, "请先领取前置特惠补给");
            }

            List<Reward> rewards = target.rewards;
            RewardService.getInstance().giveRewards(user, rewards);
            st.giftClaimedMask |= (1L << targetIdx);
            saveFightBoss(st);

            FightBossResult res = buildFightBossResult(st, true, "已领取特惠补给 #" + giftId);
            res.grantedRewards = rewards;
            // Per official FBA_Data.txt:361-394: return NEXT gift (now state=1) so client marks previous as received & unlocks next;
            // if last gift, return the last gift itself (state=2) so client marks isSellOut=true.
            if (targetIdx + 1 < res.gifts.size()) {
                res.nextOrUpdatedGift = res.gifts.get(targetIdx + 1);
            } else {
                res.nextOrUpdatedGift = res.gifts.get(targetIdx);
            }
            return res;
        }
    }

    public List<ViewAtkBossRewardLog> toFbaRewardLogViews(List<FbaRewardLogEntry> logs) {
        List<ViewAtkBossRewardLog> list = new ArrayList<ViewAtkBossRewardLog>();
        if (logs != null) {
            for (FbaRewardLogEntry e : logs) {
                ViewAtkBossRewardLog v = new ViewAtkBossRewardLog();
                v.type = Integer.valueOf(e.type);
                v.rewards = new ArrayList<Reward>(e.rewards);
                list.add(v);
            }
        }
        return list;
    }

    public List<ViewAtkBossDiscountGift> toFbaGiftViews(List<FbaGiftView> gifts) {
        List<ViewAtkBossDiscountGift> list = new ArrayList<ViewAtkBossDiscountGift>();
        if (gifts != null) {
            for (FbaGiftView g : gifts) {
                list.add(g.toView());
            }
        }
        return list;
    }

    public Map<String, Object> packFightBoss(FightBossResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("ok", r.ok);
        m.put("message", r.message);
        m.put("actId", r.actId);
        m.put("bossId", r.bossId);
        m.put("boss1Hp", r.boss1Hp);
        m.put("boss1MaxHp", r.boss1MaxHp);
        m.put("bossStage", r.bossStage);
        m.put("totalAtkTimes", r.totalAtkTimes);
        m.put("canAutoAttack", r.totalAtkTimes >= FBA_UNLOCK_AUTO_ATK);
        m.put("leftFreeTime", r.leftFreeTime);
        m.put("personalScore", r.personalScore);
        m.put("dayScore", r.dayScore);
        m.put("dailyTargetScore", FBA_DAILY_SCORE_TARGET);
        m.put("dailyRewardState", r.dailyRewardState);
        m.put("airdropScore", r.airdropScore);
        m.put("airdropBulletCount", r.airdropBulletCount);
        m.put("airdropCount", r.airdropCount);
        m.put("myRankIndex", r.myRankIndex);
        m.put("hasGiftTip", r.hasGiftTip);
        m.put("isSellOut", r.isSellOut);
        m.put("grantedRewards", packRewards(r.grantedRewards));
        m.put("latestRewards", packRewards(r.latestRewards));

        List<Map<String, Object>> stepsOut = new ArrayList<Map<String, Object>>();
        for (FbaAttackStep s : r.attackSteps) {
            stepsOut.add(packFbaStep(s));
        }
        m.put("attackSteps", stepsOut);
        if (r.finalStep != null) {
            m.put("finalStep", packFbaStep(r.finalStep));
        }
        if (r.oneKeySummary != null) {
            Map<String, Object> okm = new LinkedHashMap<String, Object>();
            okm.put("allCount", r.oneKeySummary.allCount);
            okm.put("freeCount", r.oneKeySummary.freeCount);
            okm.put("getAirDrop", r.oneKeySummary.getAirDrop);
            okm.put("airDropRewards", packRewards(r.oneKeySummary.airDropRewards));
            okm.put("atkBoss1Rewards", packRewards(r.oneKeySummary.atkBoss1Rewards));
            okm.put("killBoss1Rewards", packRewards(r.oneKeySummary.killBoss1Rewards));
            okm.put("atkBoss2Rewards", packRewards(r.oneKeySummary.atkBoss2Rewards));
            m.put("oneKeySummary", okm);
        }

        List<Map<String, Object>> giftsOut = new ArrayList<Map<String, Object>>();
        for (FbaGiftView g : r.gifts) {
            Map<String, Object> gm = new LinkedHashMap<String, Object>();
            gm.put("id", g.id);
            gm.put("state", g.state);
            gm.put("payConfigId", g.payConfigId);
            gm.put("rewards", packRewards(g.rewards));
            giftsOut.add(gm);
        }
        m.put("gifts", giftsOut);

        List<Map<String, Object>> ranksOut = new ArrayList<Map<String, Object>>();
        for (ActivityRankRow row : r.ranks) {
            Map<String, Object> rm = new LinkedHashMap<String, Object>();
            rm.put("rank", row.rank);
            rm.put("uid", row.uid);
            rm.put("name", row.name);
            rm.put("score", row.score);
            rm.put("serverId", row.serverId);
            ranksOut.add(rm);
        }
        m.put("ranks", ranksOut);
        if (r.selfRank != null) {
            Map<String, Object> sm = new LinkedHashMap<String, Object>();
            sm.put("rank", r.selfRank.rank);
            sm.put("uid", r.selfRank.uid);
            sm.put("name", r.selfRank.name);
            sm.put("score", r.selfRank.score);
            sm.put("serverId", r.selfRank.serverId);
            m.put("selfRank", sm);
        }

        List<Map<String, Object>> airLogsOut = new ArrayList<Map<String, Object>>();
        for (FbaAirdropLogEntry e : r.airdropLogs) {
            Map<String, Object> am = new LinkedHashMap<String, Object>();
            am.put("uid", e.uid);
            am.put("name", e.name);
            am.put("serverId", e.serverId);
            am.put("bulletCount", e.bulletCount);
            am.put("timestamp", e.timestamp);
            airLogsOut.add(am);
        }
        m.put("airdropLogs", airLogsOut);

        List<Map<String, Object>> rwdLogsOut = new ArrayList<Map<String, Object>>();
        int cap = Math.min(r.rewardLogs.size(), 50);
        for (int i = 0; i < cap; i++) {
            FbaRewardLogEntry e = r.rewardLogs.get(i);
            Map<String, Object> lm = new LinkedHashMap<String, Object>();
            lm.put("type", e.type);
            lm.put("rewards", packRewards(e.rewards));
            rwdLogsOut.add(lm);
        }
        m.put("rewardLogs", rwdLogsOut);
        return m;
    }

    private Map<String, Object> packFbaStep(FbaAttackStep s) {
        Map<String, Object> sm = new LinkedHashMap<String, Object>();
        sm.put("bossId", s.bossId);
        sm.put("leftFreeTime", s.leftFreeTime);
        sm.put("isFreeAttack", s.isFreeAttack);
        sm.put("boss1LeftHp", s.boss1LeftHp);
        sm.put("boss1Dead", s.boss1Dead);
        sm.put("boss2Show", s.boss2Show);
        sm.put("boss2Dead", s.boss2Dead);
        sm.put("showGetAirDrop", s.showGetAirDrop);
        sm.put("airDropScore", s.airDropScore);
        sm.put("airDropBulletCount", s.airDropBulletCount);
        sm.put("dayScore", s.dayScore);
        sm.put("personalScore", s.personalScore);
        sm.put("attackRewards", packRewards(s.attackRewards));
        return sm;
    }
}
