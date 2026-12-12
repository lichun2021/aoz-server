package com.camelgames.doomsdayserver.service.activity;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;

public abstract class ActivityManager {

    public abstract ActivityType getType();

    public abstract void checkStatus();

    public abstract boolean addActivityConf(ActivityBaseConf newConf);

    public abstract boolean removeActivityConf(long activityConfId);

    public abstract boolean updateActivityConf(ActivityBaseConf newConf);

    public int getActivityLeftProcess(long userId, long activityId) {
        //没有奖励领取环节，不参与奖励领取排序，默认返回值GameEnums.ActivityLeftProcessValue.Unsupport.id();
        return GameEnums.ActivityLeftProcessValue.Unsupport.id();
    }

    public abstract List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language);

    public static final String cycle_kill_solider_reward_name = "KillSolider";
    public static final String cycle_produce_solider_reward_name = "ProduceSolider";
    public static final String cycle_collect_solider_reward_name = "CollectResource";
    public static final String cycle_enhance_power_reward_name = "EnhancePower";
    public static final String cycle_kill_monster_reward_name = "killMonster";
    public static final String common_map_mine_extra_reward_name = "act_common/map_min_extra";
    public static final String common_city_mine_extra_reward_name = "act_common/city_min_extra";
    public static final String common_kill_monster_extra_reward_name = "act_common/Kill_monster_extra";//地图野怪
    public static final String  act_kill_monster_score_reward_name="act_monster/score";//世界boss，活动野怪，个人积分奖励
    public static final String  act_kill_monster_killed_reward_name="act_monster/Killed";//世界boss，活动野怪，个人击杀奖励
    public static final String  act_kill_monster_alli_killed_reward_name="act_monster/alli_Killed";//世界boss，活动野怪，联盟击杀奖励
    public static final String  alliance_boss_alli_rank_reward_name="alliance_boss/alli_rank";//领地boss，联盟排名奖励
    public static final String  alliance_boss_user_rank_reward_name="alliance_boss/user_rank";//领地boss，个人排名奖励
    public static final String  ruins_extra_reward_name="act_common/ruins_extra";//地图野怪
    public static final String water_monster_score_reward_name="water_monster_score";//水怪伤害奖励
    public static final String water_monster_kill_reward_name="water_monster_kill";//水怪杀敌奖励
    public static final String water_monster_alli_kill_reward_name="water_monster_kill_alli";//水怪杀敌奖励
    public static final String summon_monster_score_reward_name = "summon_monster_score";// 联盟召唤boss伤害奖励
    public static final String summon_monster_kill_reward_name = "summon_monster_kill";// 联盟召唤boss杀敌奖励
    public static final String summon_monster_alli_kill_reward_name = "summon_monster_kill_alli";// 联盟召唤boss杀敌奖励

    public static final String artifact_boss_score_reward_name = "artifact_boss_score";// 神器活动boss伤害奖励
    public static final String artifact_boss_kill_reward_name = "artifact_boss_kill";// 神器活动boss杀敌奖励
    public static final String artifact_boss_alli_kill_reward_name = "artifact_boss_kill_alli";// 神器活动boss杀敌奖励-联盟

    public static void addActivityRewardLog(long userId, String name, List<Reward> rewards, String... values) {
        if (rewards.size() == 0) {
            return;
        }
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward, values);
                log.setLogName(name);
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("common activity add reward log error,user=" + userId + " name=" + name, e);
        }
    }
}
