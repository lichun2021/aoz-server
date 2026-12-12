package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.HeroConf;
import com.camelgames.doomsdayserver.configs.HeroConf.HeroStarConf;
import com.camelgames.doomsdayserver.configs.HeroConfManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@CacheAnnotation(prefix = "hero_")
public class HeroInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -912694737505788301L;

    public static final String EntryTableName = "hero_info";

    private long id;
    private long userId;
    private int gid;
    private int level;
    private int star;
    private int starStage;
    private int xp;
    private int basicSkillId;
    private List<Integer> skillList = new ArrayList<Integer>();//gid,level,xp,gid,level,xp
    private long activeSkillId;
    private int skinGid;
    
    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.star = rs.getInt("star");
        this.starStage = rs.getInt("star_stage");
        this.xp = rs.getInt("xp");
        this.basicSkillId = rs.getInt("basic_skill_gid");
        String skills = rs.getString("skills");
        String[] skillArray = skills.split(",");
        for(String s : skillArray){
            skillList.add(Integer.parseInt(s));
        }
        this.activeSkillId = rs.getLong("active_skill_id");
        this.skinGid = rs.getInt("skin_gid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "level", "star", "star_stage", "basic_skill_gid", "skills", "xp" ,"active_skill_id", "skin_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.gid, this.level, this.star, this.starStage, this.basicSkillId, GameUtility.convertListToString(skillList),this.xp,this.activeSkillId, this.skinGid };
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

    public int getStar() {
        return star;
    }

    public void setStar(int star) {
        this.star = star;
    }
    
    public int getStarStage() {
        return starStage;
    }

    public void setStarStage(int starStage) {
        this.starStage = starStage;
    }


    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }
    
    public int getBasicSkillGid() {
        return basicSkillId;
    }

    public void setBasicSkillGid(int basicSkillGid) {
        this.basicSkillId = basicSkillGid;
    }

    public List<Integer> getSkillList() {
        return skillList;
    }

    public void setSkillList(List<Integer> skillList) {
        this.skillList = skillList;
    }
    
    public long getActiveSkillId() {
        return activeSkillId;
    }

    public void setActiveSkillId(long activeSkillId) {
        this.activeSkillId = activeSkillId;
    }

    public void setSkinGid(int skinGid) {
        this.skinGid = skinGid;
    }

    public int getSkinGid() {
        return skinGid;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
    
    /**
     * 升星级阶段
     */
    public void upgradeStarStage() {
        HeroConf conf = HeroConfManager.instance.getHeroConf(gid);
        HeroStarConf starConf = conf.getStarConf(star);
        List<Integer> abilityList = starConf.getAbility();
        if(star == conf.getMaxStar()){
            return;
        }
        if(starStage == abilityList.size() - 1){
            star += 1;
            starStage = 0;
        }else{
            starStage += 1;
        }
    }

}