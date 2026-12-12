package com.camelgames.doomsdayserver.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.HeroSkillStatus;
import com.camelgames.doomsdayserver.GameEnums.HeroSkillType;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.HeroActiveSkillConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroActiveSkill;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "hero_active_skill_")
public class HeroActiveSkill extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335191776996L;

    public static final String EntryTableName = "hero_active_skill";

    private long id;
    private long userId;
    private long heroId;
    private int gid;
    private HeroSkillStatus state = HeroSkillStatus.unlearned;
    private int startTime;
    private int finishTime;
    
    private int canUseTime;
    private int level;
    private int heroGid;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.heroId = rs.getLong("hero_id");
        this.gid = rs.getInt("gid");
        this.state = IdEnum.get(HeroSkillStatus.class, rs.getInt("state"));
        this.startTime = rs.getInt("start_time");
        this.finishTime = rs.getInt("finish_time");
        this.canUseTime = rs.getInt("can_use_time");
        this.level = rs.getInt("level");
        this.heroGid = rs.getInt("hero_gid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id","hero_id" , "gid", "state", "start_time", "finish_time","can_use_time","level" ,"hero_gid"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId,this.heroId, this.gid, this.state.id(), this.startTime, this.finishTime, this.canUseTime,this.level,this.heroGid};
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
    
    public long getHeroId() {
        return heroId;
    }

    public void setHeroId(long heroId) {
        this.heroId = heroId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public HeroSkillStatus getState() {
        return state;
    }

    public void setState(HeroSkillStatus state) {
        this.state = state;
    }

    public void learn() {
        if(gid == HeroSkillType.crit.id() || gid == HeroSkillType.tqtb.id()
                || gid == HeroSkillType.recoverWound.id()|| gid == HeroSkillType.alliBattleBuff.id()
                || gid == HeroSkillType.rallySizeAdd.id()|| gid == HeroSkillType.airForce.id()
                || gid == HeroSkillType.muteEnemy.id()|| gid == HeroSkillType.hitMaxArmy.id() 
                || gid == HeroSkillType.crossAddBuff.id() || gid == HeroSkillType.doubleStrike.id()
                || gid == HeroSkillType.tacticsBlocking.id() || gid == HeroSkillType.superCritical.id()
                || gid == HeroSkillType.energyAmmo.id() || gid == HeroSkillType.energyConfinement.id()) {
            this.state = HeroSkillStatus.inBuff;
        }else {
            this.state = HeroSkillStatus.learned;  
        }
        this.startTime = this.finishTime = 0;
    }

    public void unlearn() {
        this.state = HeroSkillStatus.unlearned;
        this.startTime = this.finishTime = 0;
    }

    public void inBuff() {
        HeroActiveSkillConf conf = ConfigManager.getInstance().getHeroActiveSkillConfMap().get(gid);
        
        this.state = HeroSkillStatus.inBuff;
        this.startTime = Time.nowInt();
        this.finishTime = this.startTime + conf.getDuration();
    }

    public void inCD() {
        HeroActiveSkillConf conf = ConfigManager.getInstance().getHeroActiveSkillConfMap().get(gid);

        this.state = HeroSkillStatus.inCD;
        this.startTime = Time.nowInt();
        this.finishTime = this.startTime + conf.getCd();
    }

    public boolean isUnlearned() {
        return this.state == HeroSkillStatus.unlearned;
    }

    public boolean isLearned() {
        return this.state == HeroSkillStatus.learned;
    }

    public boolean isInBuff() {
        return this.state == HeroSkillStatus.inBuff;
    }

    public boolean isInCD() {
        return this.state == HeroSkillStatus.inCD;
    }
    
    public int getCanUseTime() {
        return canUseTime;
    }

    public void setCanUseTime(int canUseTime) {
        this.canUseTime = canUseTime;
    }
    
    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }
    
    public int getHeroGid() {
        return heroGid;
    }

    public void setHeroGid(int heroGid) {
        this.heroGid = heroGid;
    }


    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public ViewHeroActiveSkill toView() {
        
        ViewHeroActiveSkill view = new ViewHeroActiveSkill();
        view.id = this.getId();
        view.gid = this.getGid();
        view.status = this.getState().id();
        view.startTime = this.getStartTime();
        view.finishTime = this.getFinishTime();
        view.canUseTime = this.getCanUseTime();
        view.level = this.getLevel();
        view.heroId = this.heroId;
        
        return view;
    }

}