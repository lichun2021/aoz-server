package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.locks.ReentrantLock;

public class WorldRoyalWar extends WorldRoyalEntity {

    private int startTime;
    private int endTime;
    private RoyalWarStatus status = RoyalWarStatus.Wait1;
    private int fight1S1; // 第一场第一阶段开始
    private int fight1S2;
    private int fight1S3;
    private int fight1End;

    private int fight2S1; // 第二场第一阶段开始
    private int fight2S2;
    private int fight2S3;
    private int fight2End;

    private int fight3S1; // 第三场第一阶段开始
    private int fight3S2;
    private int fight3S3;
    private int fight3End;
    private List<List<Integer>> servers = Lists.newArrayList();
    private int battleServerId;
//    private Map<RoyalWarStatus, Map<Long, Long>> scoreMap = Maps.newConcurrentMap(); // <RoyalWarStatus, <uid, score>>
    private Ranking scoreRank;
    private Map<Integer, Ranking> battleFieldScoreMap = Maps.newConcurrentMap(); //<battleField, <uid, score>>

    public WorldRoyalWar(long id) {
        this.id = id;
        this.warId = WorldRoyalEntity.NoWar;
    }

    @Override
    protected WorldRoyalEntity copyTo() {
        WorldRoyalWar obj = new WorldRoyalWar(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldRoyalEntity entity) {
        WorldRoyalWar obj = (WorldRoyalWar) entity;
        this.id = obj.id;
        this.warId = obj.warId;
        this.battleField = obj.battleField;
        this.startTime = obj.startTime;
        this.endTime = obj.endTime;
        this.status = obj.status;
        this.fight1S1 = obj.fight1S1;
        this.fight1S2 = obj.fight1S2;
        this.fight1S3 = obj.fight1S3;
        this.fight1End = obj.fight1End;
        this.fight2S1 = obj.fight2S1;
        this.fight2S2 = obj.fight2S2;
        this.fight2S3 = obj.fight2S3;
        this.fight2End = obj.fight2End;
        this.fight3S1 = obj.fight3S1;
        this.fight3S2 = obj.fight3S2;
        this.fight3S3 = obj.fight3S3;
        this.fight3End = obj.fight3End;
        this.servers = Lists.newArrayList(obj.servers);
        this.battleServerId = obj.battleServerId;
        this.scoreRank = obj.scoreRank;
        {
            Map<Integer, Ranking> map = Maps.newConcurrentMap();
            for (Entry<Integer, Ranking> ent : obj.battleFieldScoreMap.entrySet()) {
                map.put(ent.getKey(), ent.getValue());
            }
            this.battleFieldScoreMap = map;
        }
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    public RoyalWarStatus getStatus() {
        return status;
    }

    public void setStatus(RoyalWarStatus status) {
        this.status = status;
    }

    public int getFight1S1() {
        return fight1S1;
    }

    public void setFight1S1(int fight1S1) {
        this.fight1S1 = fight1S1;
    }

    public int getFight1S2() {
        return fight1S2;
    }

    public void setFight1S2(int fight1S2) {
        this.fight1S2 = fight1S2;
    }

    public int getFight1S3() {
        return fight1S3;
    }

    public void setFight1S3(int fight1S3) {
        this.fight1S3 = fight1S3;
    }

    public int getFight1End() {
        return fight1End;
    }

    public void setFight1End(int fight1End) {
        this.fight1End = fight1End;
    }

    public int getFight2S1() {
        return fight2S1;
    }

    public void setFight2S1(int fight2S1) {
        this.fight2S1 = fight2S1;
    }

    public int getFight2S2() {
        return fight2S2;
    }

    public void setFight2S2(int fight2S2) {
        this.fight2S2 = fight2S2;
    }

    public int getFight2S3() {
        return fight2S3;
    }

    public void setFight2S3(int fight2S3) {
        this.fight2S3 = fight2S3;
    }

    public int getFight2End() {
        return fight2End;
    }

    public void setFight2End(int fight2End) {
        this.fight2End = fight2End;
    }

    public int getFight3S1() {
        return fight3S1;
    }

    public void setFight3S1(int fight3S1) {
        this.fight3S1 = fight3S1;
    }

    public int getFight3S2() {
        return fight3S2;
    }

    public void setFight3S2(int fight3S2) {
        this.fight3S2 = fight3S2;
    }

    public int getFight3S3() {
        return fight3S3;
    }

    public void setFight3S3(int fight3S3) {
        this.fight3S3 = fight3S3;
    }

    public int getFight3End() {
        return fight3End;
    }

    public void setFight3End(int fight3End) {
        this.fight3End = fight3End;
    }

    public List<List<Integer>> getServers() {
        return servers;
    }

    public void setServers(List<List<Integer>> servers) {
        this.servers = servers;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }

    public RoyalWarStatus getStatus(int time) {
        if (time < fight1S1) {
            return RoyalWarStatus.Wait1;
        } else if (time < fight1S2) {
            return RoyalWarStatus.Fight1S1;
        } else if (time < fight1S3) {
            return RoyalWarStatus.Fight1S2;
        } else if (time < fight1End) {
            return RoyalWarStatus.Fight1S3;
        } else if (time < fight2S1) {
            return RoyalWarStatus.Wait2;
        } else if (time < fight2S2) {
            return RoyalWarStatus.Fight2S1;
        } else if (time < fight2S3) {
            return RoyalWarStatus.Fight2S2;
        } else if (time < fight2End) {
            return RoyalWarStatus.Fight2S3;
        } else if (time < fight3S1) {
            return RoyalWarStatus.Wait3;
        } else if (time < fight3S2) {
            return RoyalWarStatus.Fight3S1;
        } else if (time < fight3S3) {
            return RoyalWarStatus.Fight3S2;
        } else if (time < fight3End) {
            return RoyalWarStatus.Fight3S3;
        } else {
            return RoyalWarStatus.Finish;
        }
    }

    public boolean isFight1() {
        return this.status == RoyalWarStatus.Fight1S1 || this.status == RoyalWarStatus.Fight1S2 || this.status == RoyalWarStatus.Fight1S3;
    }

    public boolean isFight2() {
        return this.status == RoyalWarStatus.Fight2S1 || this.status == RoyalWarStatus.Fight2S2 || this.status == RoyalWarStatus.Fight2S3;
    }

    public boolean isFight3() {
        return this.status == RoyalWarStatus.Fight3S1 || this.status == RoyalWarStatus.Fight3S2 || this.status == RoyalWarStatus.Fight3S3;
    }

    public boolean inBattleServer() {
        return this.battleServerId == ConstantConfig.server_id;
    }

    private static final List<RoyalWarStatus> FIGHT_STATUS = Lists.newArrayList(RoyalWarStatus.Fight1S1, RoyalWarStatus.Fight1S2, RoyalWarStatus.Fight1S3, RoyalWarStatus.Fight2S1,
            RoyalWarStatus.Fight2S2, RoyalWarStatus.Fight2S3, RoyalWarStatus.Fight3S1, RoyalWarStatus.Fight3S2, RoyalWarStatus.Fight3S3);

    public void refreshScore(RoyalWarFlagUser flagUser, RoyalWarStatus status) {
        if (scoreRank == null) {
            scoreRank = new Ranking(RankInfoType.RoyalWarRank);
        }
        Ranking ranking = this.battleFieldScoreMap.get(flagUser.getBattleField());
        if (ranking == null) {
            ranking = new Ranking(RankInfoType.RoyalWarBattleField);
            this.battleFieldScoreMap.put(flagUser.getBattleField(), ranking);
        }

        long score = flagUser.getStatusScore(status);
        if (score > 0) {
            scoreRank.recordRanking(flagUser.getUserId(), score);
            ranking.recordRanking(flagUser.getUserId(), score);
        }
    }

    /**
     * 当前战斗处于第三阶段
     */
    public boolean inS3() {
        return this.status == RoyalWarStatus.Fight1S3 || this.status == RoyalWarStatus.Fight2S3 || this.status == RoyalWarStatus.Fight3S3;
    }
    
    public boolean inS1() {
        return this.status == RoyalWarStatus.Fight1S1 || this.status == RoyalWarStatus.Fight2S1 || this.status == RoyalWarStatus.Fight3S1;
    }
    
    public boolean inS2() {
        return this.status == RoyalWarStatus.Fight1S2 || this.status == RoyalWarStatus.Fight2S2 || this.status == RoyalWarStatus.Fight3S2;
    }
    
    public int getFightStage() {
    	if(inS1()) {
    		return 1;
    	}else if(inS2()){
			return 2;
		}else if(inS3()) {
			return 3;
		}else {
			return 0;
		}
    }

    public boolean inFight() {
        return RoyalWarStatus.inFightStatus(status);
    }

    public long getThirdStageTreatEndTime() {
        int protectTime = RoyalWarStatus.protectTimeMap().getOrDefault(status, 0);
        if (status == RoyalWarStatus.Fight1S3) {
            return fight1S3 * Time.Second + protectTime * Time.Second;
        } else if (status == RoyalWarStatus.Fight2S3) {
            return fight2S3 * Time.Second + protectTime * Time.Second;
        } else if (status == RoyalWarStatus.Fight3S3) {
            return fight3S3 * Time.Second + protectTime * Time.Second;
        }
        return 0;
    }

    public Ranking getRanking(int battleField) {
        return this.battleFieldScoreMap.get(battleField);
    }

    public int getRank(int battleField, long userId) {
        Ranking ranking = getRanking(battleField);
        if (ranking == null) {
            return -1;
        }
        if (!ranking.hasRanking(userId)) {
            return -1;
        }
        RankUnit unit = ranking.findById(userId);
        return unit.getIndex();
    }

    public Ranking getScoreRank() {
        return scoreRank;
    }

    public void clearRank() {
        if (scoreRank != null) {
            scoreRank.clear();
        }
        if (battleFieldScoreMap != null) {
            for (Ranking ranking : battleFieldScoreMap.values()) {
                if (ranking != null) {
                    ranking.clear();
                }
            }
        }
    }
}
