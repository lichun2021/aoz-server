package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;

public class AllianceBossConfManager {
    public static AllianceBossConfManager instance = new AllianceBossConfManager();

    public static AllianceBossConfManager getInstance() {
        return instance;
    }

    // startTime,endTime,rewardTime
    public long[] getTimeSpan(long now) {
        long weekStart = Time.mondayOfWeek(now);
        long startTime = weekStart;
        long endTime = weekStart + 7 * Time.Day - 6 * Time.Hour;
        long rewardTime = weekStart + 7 * Time.Day;
        return new long[] { startTime, endTime, rewardTime };
    }

    public List<Integer> getRewardByAllianceRank(int rankIndex) {
        List<AllianceBossRankRewardConf> confs = ConfigManager.getInstance().getAllianceBossRankConfs();
        if (confs.size() > rankIndex) {
            return RewardUtil.toList(confs.get(rankIndex).getRewards());
        } else {
            return null;
        }
    }

    public List<Integer> getRewardByUserRank(int index) {
        List<AllianceBossUserRankRewardConf> confs = ConfigManager.getInstance().getAllianceBossUserRankConfs();
        int rankIndex = index + 1;
        for (AllianceBossUserRankRewardConf conf : confs) {
            if (conf.getRank() <= rankIndex && rankIndex <= conf.getEndRank()) {
                return RewardUtil.toList(conf.getRewards());
            }
        }
        return new ArrayList<Integer>();
    }

    public long getNextWaveGenerateTime(long now, int wave) {
        return GlobalConf.instance.getAllianceBossCd() * 1000L;
    }

    public int getKillScore(int gid, int level) {
        return 100;
    }

    public List<WarriorConf> getNextWaveBossList(int wave) {
        AllianceBossWaveConf waveConf = getConfByWave(wave);
        int len = waveConf.getCount();
        List<WarriorConf> retList = new ArrayList<WarriorConf>();
        for (int index = 0; index < len; index++) {
            int monsterIndex = MathUtils.randomInt(waveConf.getMonsters().size());
            int monsterGid = waveConf.getMonsters().get(monsterIndex);
            WarriorConf wconf = WarriorConfManager.getInstance().getWarriorConf(monsterGid);
            if (wconf != null) {
                retList.add(wconf);
            } else {
                LoggerService.error("wave:" + wave + " error monster:" + JsonUtils.toString(waveConf.getMonsters()) + ",gid:" + monsterGid, new RuntimeException());
            }
        }
        return retList;
    }

    public AllianceBossWaveConf getConfByWave(int wave) {
        List<AllianceBossWaveConf> confList = ConfigManager.getInstance().getAllianceBossWaveList();
        AllianceBossWaveConf waveConf = null;
        if (confList.size() <= wave) {
            waveConf = confList.get(confList.size() - 1);
        } else {
            waveConf = confList.get(wave);
        }
        return waveConf;
    }

    public AllianceBossHurtConf getDpsRewardConf(int wave) {
        List<AllianceBossHurtConf> confs = ConfigManager.getInstance().getAllianceBossHurtConfs();
        AllianceBossHurtConf conf = null;
        if (confs.size() > wave) {
            conf = confs.get(wave);
        } else {
            conf = confs.get(confs.size() - 1);
        }

        return conf;

    }

    public boolean isBeyondMaxWave(int wave) {
        return wave >= ConfigManager.getInstance().getAllianceBossWaveList().size();
    }

    public boolean isMaxWave(int wave) {
        return wave == ConfigManager.getInstance().getAllianceBossWaveList().size() - 1;
    }

    public List<Reward> getUserBossScoreReward(int score) {
        List<AllianceBossHurtConf> confList = ConfigManager.getInstance().getAllianceBossHurtConfs();
        AllianceBossHurtConf rewardConf = null;
        for (AllianceBossHurtConf conf : confList) {
            if (score < conf.getScore()) {
                break;
            } else {
                rewardConf = conf;
            }
        }
        if (rewardConf != null) {
            return rewardConf.getResource();
        } else {
            return null;
        }
    }

}
