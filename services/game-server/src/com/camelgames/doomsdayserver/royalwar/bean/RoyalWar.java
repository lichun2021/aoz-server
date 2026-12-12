package com.camelgames.doomsdayserver.royalwar.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "royal_war_")
public class RoyalWar extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "royal_war";

    private long id;

    private int previewTime;
    private int startTime;
    private int endTime;
    private int endviewTime;
    private RoyalWarStatus status = RoyalWarStatus.Wait1; // 当前状态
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
    private long activityId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.previewTime = rs.getInt("preview_time");
        this.startTime = rs.getInt("start_time");
        this.endTime = rs.getInt("end_time");
        this.endviewTime = rs.getInt("endview_time");
        this.status = IdEnum.get(RoyalWarStatus.class, rs.getInt("status"));
        this.fight1S1 = rs.getInt("fight1_s1");
        this.fight1S2 = rs.getInt("fight1_s2");
        this.fight1S3 = rs.getInt("fight1_s3");
        this.fight1End = rs.getInt("fight1_end");

        this.fight2S1 = rs.getInt("fight2_s1");
        this.fight2S2 = rs.getInt("fight2_s2");
        this.fight2S3 = rs.getInt("fight2_s3");
        this.fight2End = rs.getInt("fight2_end");

        this.fight3S1 = rs.getInt("fight3_s1");
        this.fight3S2 = rs.getInt("fight3_s2");
        this.fight3S3 = rs.getInt("fight3_s3");
        this.fight3End = rs.getInt("fight3_end");

        this.servers = convertServers(rs.getString("servers"));
        this.battleServerId = rs.getInt("battle_server_id");
        this.activityId = rs.getLong("activity_id");
    }

    private List<List<Integer>> convertServers(String serverString) {
        List<List<Integer>> lst = Lists.newArrayList();
        String[] serverStringArr = serverString.split(";");
        for (String serverSp : serverStringArr) {
            List<Integer> servers = GameUtility.convertStringToList(serverSp, Integer.class);
            lst.add(servers);
        }
        return lst;
    }

    private String convertServers(List<List<Integer>> servers) {
        List<String> lst = Lists.newArrayList();
        for (List<Integer> s : servers) {
            lst.add(StringUtils.join(s, ","));
        }
        return StringUtils.join(lst, ";");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "preview_time", "start_time", "end_time", "endview_time", "status", "fight1_s1", "fight1_s2", "fight1_s3", "fight1_end",
                "fight2_s1", "fight2_s2", "fight2_s3", "fight2_end", "fight3_s1", "fight3_s2", "fight3_s3", "fight3_end",
                "servers", "battle_server_id", "activity_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.previewTime, this.startTime, this.endTime, this.endviewTime, this.status.id(), this.fight1S1, this.fight1S2,
                this.fight1S3, this.fight1End, this.fight2S1, this.fight2S2, this.fight2S3, this.fight2End, this.fight3S1,
                this.fight3S2, this.fight3S3, this.fight3End, convertServers(this.servers), this.battleServerId, this.activityId };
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

    public int initBattleField(int serverId) {
        int battleField = 0;
        for (int i = 0; i < servers.size(); i++) {
            List<Integer> bSvrs = servers.get(i);
            if (bSvrs.contains(serverId)) {
                battleField = i + 1;
                break;
            }
        }
        return battleField;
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public boolean inBattleServer() {
        return this.battleServerId == ConstantConfig.server_id;
    }

    public boolean inFight() {
        return this.status == RoyalWarStatus.Fight1S1 || this.status == RoyalWarStatus.Fight1S2 || this.status == RoyalWarStatus.Fight1S3 || //
                this.status == RoyalWarStatus.Fight2S1 || this.status == RoyalWarStatus.Fight2S2 || this.status == RoyalWarStatus.Fight2S3 || //
                this.status == RoyalWarStatus.Fight3S1 || this.status == RoyalWarStatus.Fight3S2 || this.status == RoyalWarStatus.Fight3S3;
    }

    public static int getStage(int battleField) {
        if (battleField >= 1 && battleField <= 4) {
            return 1;
        } else if (battleField >= 5 && battleField <= 6) {
            return 2;
        } else if (battleField == 7) {
            return 3;
        }
        return 0;
    }

    public static int getStage(RoyalWarStatus status) {
        switch (status) {
            case Fight1S1:
            case Fight2S1:
            case Fight3S1:
                return 1;
            case Fight1S2:
            case Fight2S2:
            case Fight3S2:
                return 2;
            case Fight1S3:
            case Fight2S3:
            case Fight3S3:
                return 3;
            default:
                return 0;
        }
    }

    public int getCurRWStartTime(RoyalWarStatus status) {
        switch (status) {
            case Wait1:
                return startTime;
            case Fight1S1:
                return fight1S1;
            case Fight1S2:
                return fight1S2;
            case Fight1S3:
                return fight1S3;
            case Wait2:
                return fight1End;
            case Fight2S1:
                return fight2S1;
            case Fight2S2:
                return fight2S2;
            case Fight2S3:
                return fight2S3;
            case Wait3:
                return fight2End;
            case Fight3S1:
                return fight3S1;
            case Fight3S2:
                return fight3S2;
            case Fight3S3:
                return fight3S3;
            case Finish:
                return fight3End;
            default:
                return 0;
        }
    }

    public int getCurRWEndtime(RoyalWarStatus status) {
        switch (status) {
            case Wait1:
                return fight1S1;
            case Fight1S1:
                return fight1S2;
            case Fight1S2:
                return fight1S3;
            case Fight1S3:
                return fight1End;
            case Wait2:
                return fight2S1;
            case Fight2S1:
                return fight2S2;
            case Fight2S2:
                return fight2S3;
            case Fight2S3:
                return fight2End;
            case Wait3:
                return fight3S1;
            case Fight3S1:
                return fight3S2;
            case Fight3S2:
                return fight3S3;
            case Fight3S3:
                return fight3End;
            case Finish:
                return this.endTime;
            default:
                return 0;
        }
    }

    public int getNextFightStartTime(RoyalWarStatus status) {
        switch (status) {
            case Wait1:
                return fight1S1;
            case Fight1S1:
            case Fight1S2:
            case Fight1S3:
            case Wait2:
                return fight2S1;
            case Fight2S1:
            case Fight2S2:
            case Fight2S3:
            case Wait3:
                return fight3S1;
            default:
                return 0;
        }
    }

    /**
     * Multimap<t1, [s1, s2]> t1时由状态s1切换到s2
     */
    public Multimap<Long, RoyalWarStatus> getStatusChangeMap() {
        Multimap<Long, RoyalWarStatus> map = ArrayListMultimap.create();
        long now = Time.nowLong();
        if (this.status == RoyalWarStatus.Fight1S1 || this.status == RoyalWarStatus.Fight1S2 || this.status == RoyalWarStatus.Fight1S3) {
            if (now < this.fight1S2 * Time.Second) {
                map.put(this.fight1S2 * Time.Second, RoyalWarStatus.Fight1S1);
                map.put(this.fight1S2 * Time.Second, RoyalWarStatus.Fight1S2);
            }
            if (now < this.fight1S3 * Time.Second) {
                map.put(this.fight1S3 * Time.Second, RoyalWarStatus.Fight1S2);
                map.put(this.fight1S3 * Time.Second, RoyalWarStatus.Fight1S3);
            }
        }
        if (this.status == RoyalWarStatus.Fight2S1 || this.status == RoyalWarStatus.Fight2S2 || this.status == RoyalWarStatus.Fight2S3) {
            if (now < this.fight2S2 * Time.Second) {
                map.put(this.fight2S2 * Time.Second, RoyalWarStatus.Fight2S1);
                map.put(this.fight2S2 * Time.Second, RoyalWarStatus.Fight2S2);
            }
            if (now < this.fight2S3 * Time.Second) {
                map.put(this.fight2S3 * Time.Second, RoyalWarStatus.Fight2S2);
                map.put(this.fight2S3 * Time.Second, RoyalWarStatus.Fight2S3);
            }
        }
        if (this.status == RoyalWarStatus.Fight3S1 || this.status == RoyalWarStatus.Fight3S2 || this.status == RoyalWarStatus.Fight3S3) {
            if (now < this.fight3S2 * Time.Second) {
                map.put(this.fight3S2 * Time.Second, RoyalWarStatus.Fight3S1);
                map.put(this.fight3S2 * Time.Second, RoyalWarStatus.Fight3S2);
            }
            if (now < this.fight3S3 * Time.Second) {
                map.put(this.fight3S3 * Time.Second, RoyalWarStatus.Fight3S2);
                map.put(this.fight3S3 * Time.Second, RoyalWarStatus.Fight3S3);
            }
        }
        return map;
    }

    /**
     * 当前战斗处于第三阶段
     */
    public boolean inS3() {
        return this.status == RoyalWarStatus.Fight1S3 || this.status == RoyalWarStatus.Fight2S3 || this.status == RoyalWarStatus.Fight3S3;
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

    public int getPreviewTime() {
        return previewTime;
    }

    public void setPreviewTime(int previewTime) {
        this.previewTime = previewTime;
    }

    public int getEndviewTime() {
        return endviewTime;
    }

    public void setEndviewTime(int endviewTime) {
        this.endviewTime = endviewTime;
    }
    
    public int getFightStage() {
    	if(this.status == RoyalWarStatus.Fight1S1 || this.status == RoyalWarStatus.Fight2S1 || this.status == RoyalWarStatus.Fight3S1) {
    		return 1;
    	}else if(this.status == RoyalWarStatus.Fight1S2 || this.status == RoyalWarStatus.Fight2S2 || this.status == RoyalWarStatus.Fight3S2){
			return 2;
		}else if(this.status == RoyalWarStatus.Fight1S3|| this.status == RoyalWarStatus.Fight2S3 || this.status == RoyalWarStatus.Fight3S3) {
			return 3;
		}else {
			return 0;
		}
    }

    public RoyalWarStatus getStatus(int now) {
        RoyalWarStatus cur = null;
        if (now < this.getFight1S1()) {
            cur = RoyalWarStatus.Wait1;
        } else if (now < this.getFight1S2()) {
            cur = RoyalWarStatus.Fight1S1;
        } else if (now < this.getFight1S3()) {
            cur = RoyalWarStatus.Fight1S2;
        } else if (now < this.getFight1End()) {
            cur = RoyalWarStatus.Fight1S3;
        } else if (now < this.getFight2S1()) {
            cur = RoyalWarStatus.Wait2;
        } else if (now < this.getFight2S2()) {
            cur = RoyalWarStatus.Fight2S1;
        } else if (now < this.getFight2S3()) {
            cur = RoyalWarStatus.Fight2S2;
        } else if (now < this.getFight2End()) {
            cur = RoyalWarStatus.Fight2S3;
        } else if (now < this.getFight3S1()) {
            cur = RoyalWarStatus.Wait3;
        } else if (now < this.getFight3S2()) {
            cur = RoyalWarStatus.Fight3S1;
        } else if (now < this.getFight3S3()) {
            cur = RoyalWarStatus.Fight3S2;
        } else if (now < this.getFight3End()) {
            cur = RoyalWarStatus.Fight3S3;
        } else if (now < this.getEndTime()) {
            cur = RoyalWarStatus.Finish;
        } else {
            cur = RoyalWarStatus.Finish;
        }
        return cur;
    }

    public boolean isSettle() {
        int now = Time.nowInt();
        RoyalWarStatus status = this.getStatus(now);
        return status.id() == this.status.id();
    }
}
