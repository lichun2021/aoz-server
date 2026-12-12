package com.camelgames.doomsdayserver.expeditionwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "expedition_war_")
public class ExpeditionWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "expedition_war";

    private long id;
    private long startTime;
    private long endTime;
    private ExpeditionWarType warType = ExpeditionWarType.Preseason;
    private ExpeditionWarStatus warStatus = ExpeditionWarStatus.Wait1;
    private long fight1;
    private long fight1End;
    private long fight2;
    private long fight2End;
    private long fight3;
    private long fight3End;
    private int battleServerId;
    private long activityId;
    private long seasonIdx;
    private long loopIdx;
    private int winServer;
    private long createTime = Time.nowLong();
    private long confId;
    private long clientSeasonIdx;

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.startTime = rs.getLong("start_time");
        this.endTime = rs.getLong("end_time");
        this.warType = IdEnum.get(ExpeditionWarType.class, rs.getInt("war_type"));
        this.warStatus = IdEnum.get(ExpeditionWarStatus.class, rs.getInt("war_status"));
        this.fight1 = rs.getLong("fight1");
        this.fight1End = rs.getLong("fight1_end");
        this.fight2 = rs.getLong("fight2");
        this.fight2End = rs.getLong("fight2_end");
        this.fight3 = rs.getLong("fight3");
        this.fight3End = rs.getLong("fight3_end");
        this.battleServerId = rs.getInt("battle_server_id");
        this.activityId = rs.getLong("activity_id");
        this.seasonIdx = rs.getLong("season_idx");
        this.loopIdx = rs.getLong("loop_idx");
        this.winServer = rs.getInt("win_server");
        this.createTime = rs.getLong("create_time");
        this.confId = rs.getLong("conf_id");
        this.clientSeasonIdx = rs.getLong("client_season_idx");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "start_time", "end_time", "war_type", "war_status", "fight1", "fight1_end", "fight2", "fight2_end", "fight3", "fight3_end", "battle_server_id", "activity_id",
                "season_idx", "loop_idx", "win_server", "create_time", "conf_id", "client_season_idx" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.startTime, this.endTime, this.warType.id(), this.warStatus.id(), this.fight1, this.fight1End, this.fight2, this.fight2End, this.fight3, this.fight3End,
                this.battleServerId, this.activityId, this.seasonIdx, this.loopIdx, this.winServer, this.createTime, this.confId, this.clientSeasonIdx};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public ExpeditionWarType getWarType() {
        return warType;
    }

    public void setWarType(ExpeditionWarType warType) {
        this.warType = warType;
    }

    public long getFight1() {
        return fight1;
    }

    public void setFight1(long fight1) {
        this.fight1 = fight1;
    }

    public long getFight1End() {
        return fight1End;
    }

    public void setFight1End(long fight1End) {
        this.fight1End = fight1End;
    }

    public long getFight2() {
        return fight2;
    }

    public void setFight2(long fight2) {
        this.fight2 = fight2;
    }

    public long getFight2End() {
        return fight2End;
    }

    public void setFight2End(long fight2End) {
        this.fight2End = fight2End;
    }

    public long getFight3() {
        return fight3;
    }

    public void setFight3(long fight3) {
        this.fight3 = fight3;
    }

    public long getFight3End() {
        return fight3End;
    }

    public void setFight3End(long fight3End) {
        this.fight3End = fight3End;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public void setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public long getSeasonIdx() {
        return seasonIdx;
    }

    public void setSeasonIdx(long seasonIdx) {
        this.seasonIdx = seasonIdx;
    }

    public int getWinServer() {
        return winServer;
    }

    public void setWinServer(int winServer) {
        this.winServer = winServer;
    }

    public long getLoopIdx() {
        return loopIdx;
    }

    public void setLoopIdx(long loopIdx) {
        this.loopIdx = loopIdx;
    }

    public ExpeditionWarStatus getWarStatus() {
        return warStatus;
    }

    public void setWarStatus(ExpeditionWarStatus warStatus) {
        this.warStatus = warStatus;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public boolean inBattleServer() {
        return this.battleServerId == ConstantConfig.server_id;
    }

    public boolean inFight() {
        return this.warStatus == ExpeditionWarStatus.Fight1 || this.warStatus == ExpeditionWarStatus.Fight2 || this.warStatus == ExpeditionWarStatus.Fight3;
    }

    public boolean inBetStage() {
        return this.warType != ExpeditionWarType.Preseason && Time.nowLong() <= this.fight1 - GlobalConf.instance.getExpeditionWarBetTime() * Time.Second;
    }

    public boolean inFinishStage() {
        return this.warStatus == ExpeditionWarStatus.WaitFinish || this.warStatus == ExpeditionWarStatus.Finish;
    }

    public void setFightTime(long startTime) {
        this.startTime = CrossKingdomWarTimeManager.monday(startTime);
        this.endTime = this.startTime + Time.Week;
        this.fight1 = startTime + Time.Hour * 2;
        this.fight1End = this.fight1 + Time.Second * GlobalConf.instance.getExpeditionWarFightTime();
        this.fight2 = this.fight1End + Time.Second * GlobalConf.instance.getExpeditionWarWaitTime();
        this.fight2End = this.fight2 + Time.Second * GlobalConf.instance.getExpeditionWarFightTime();
        this.fight3 = this.fight2End + Time.Second * GlobalConf.instance.getExpeditionWarWaitTime();
        this.fight3End = this.fight3 + Time.Second * GlobalConf.instance.getExpeditionWarFightTime();
    }

    public void setFightTimeTest(long startTime) {
        this.startTime = startTime;
        this.endTime = startTime + Time.Day;
        this.fight1 = startTime;
        this.fight1End = this.fight1 + Time.Second * 60 * 60 * 10;
        this.fight2 = this.fight1End + Time.Second * 5 * 60;
        this.fight2End = this.fight2 + Time.Second * 60 * 60 * 10;
        this.fight3 = this.fight2End + Time.Second * 5 * 60;
        this.fight3End = this.fight3 + Time.Second * 60 * 60 * 10;
    }

    public boolean inCreateMineStage() {
        if (this.warStatus == ExpeditionWarStatus.Fight1) {
            return Time.nowLong() >= this.fight1 + GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second;
        }
        if (this.warStatus == ExpeditionWarStatus.Fight2) {
            return Time.nowLong() >= this.fight2 + GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second;
        }
        if (this.warStatus == ExpeditionWarStatus.Fight3) {
            return Time.nowLong() >= this.fight3 + GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second;
        }
        return false;
    }
    
    //第一次刷新节点不发送跑马灯，后续刷新才发送
    public boolean canSendRefreshTicker() {
        if (this.warStatus == ExpeditionWarStatus.Fight1) {
            return Time.nowLong() >= this.fight1 + GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second + Time.Minute * 10;
        }
        if (this.warStatus == ExpeditionWarStatus.Fight2) {
            return Time.nowLong() >= this.fight2 + GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second + Time.Minute * 10;
        }
        if (this.warStatus == ExpeditionWarStatus.Fight3) {
            return Time.nowLong() >= this.fight3 + GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second + Time.Minute * 10;
        }
        return false;
    }
    
    public boolean inReCreateMineStage() {
    	long protectTime = GlobalConf.instance.getExpeditionWarTowerProtectTime() * Time.Second;
    	long recreateTime = GlobalConf.instance.getExpeditionWarPointRefreshTime() * Time.Second;
    	boolean result = false;
    	for(int i = 1;i <= 20;i++) {
    		if (this.warStatus == ExpeditionWarStatus.Fight1) {
    			if(Time.nowLong() >= this.fight1 + protectTime+ recreateTime*i
                		&& Time.nowLong() <= this.fight1 + protectTime+ recreateTime*i+ Time.Second * 10)
    				result = true;
            }
    		if (this.warStatus == ExpeditionWarStatus.Fight2) {
    			if(Time.nowLong() >= this.fight2 + protectTime+ recreateTime*i
                		&& Time.nowLong() <= this.fight2 + protectTime+ recreateTime*i+ Time.Second * 10)
    				result = true;
            }
    		if (this.warStatus == ExpeditionWarStatus.Fight3) {
    			if(Time.nowLong() >= this.fight3 + protectTime+ recreateTime*i
                		&& Time.nowLong() <= this.fight3 + protectTime+ recreateTime*i+ Time.Second * 10)
    				result = true;
            }
    	}
        
        return result;
    }

    public boolean inDeleteMineStage() {
        return !this.inFight();
    }

    public long getEndShowTime() {
        return this.endTime + Time.Day;
    }

    public String getScoreName() {
        if (this.warStatus == ExpeditionWarStatus.Fight1) {
            return "score1";
        } else if (this.warStatus == ExpeditionWarStatus.Fight2) {
            return "score2";
        } else if (this.warStatus == ExpeditionWarStatus.Fight3) {
            return "score3";
        }
        return "";
    }

    public long getConfId() {
        return confId;
    }

    public void setConfId(long confId) {
        this.confId = confId;
    }
    
    public long getClientSeasonIdx() {
		return clientSeasonIdx;
	}

	public void setClientSeasonIdx(long clientSeasonIdx) {
		this.clientSeasonIdx = clientSeasonIdx;
	}

	@Override
    public String toString() {
        return "ExpeditionWar{" +
                "WarId=" + id +","+
                "活动id=" + activityId +","+
                "赛季=" + seasonIdx +","+
                "战斗类型(0,1,2分别是小组赛，半决赛，决赛)=" + warType.id() +","+
                ", 开始时间=" + Time.formatDateTime1(startTime) +
                ", 结束时间=" + Time.formatDateTime1(endTime) +
                ", fight1=" + Time.formatDateTime1(fight1) +
                ", fight1_end=" + Time.formatDateTime1(fight1End) +
                ", fight2=" + Time.formatDateTime1(fight2) +
                ", fight2_end=" + Time.formatDateTime1(fight2End) +
                ", fight3=" + Time.formatDateTime1(fight3) +
                ", fight3_end=" + Time.formatDateTime1(fight3End) +
                '}';
    }
}
