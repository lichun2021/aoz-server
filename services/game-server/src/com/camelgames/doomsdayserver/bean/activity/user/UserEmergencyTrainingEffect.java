package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "u_e_t_effect")
public class UserEmergencyTrainingEffect extends EntryObject implements SqlObject {
    private static final long serialVersionUID = - 7120254335691776996L;
    private long id;
    private long userId;
    private long activityId;
    private List<Integer> permanent = new ArrayList<>(); // 永久生效的属性
    private List<Integer> temporary = new ArrayList<>(); // 回合性生效的属性
    private List<Integer> heroSkill = new ArrayList<>();

    transient Object[] oldColumnValue;
    public static final String EntryTableName = "user_et_effect";

    public UserEmergencyTrainingEffect() {}

    public UserEmergencyTrainingEffect(long userId, long activityId) {
        this.userId = userId;
        this.activityId = activityId;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        activityId = rs.getLong("activity_id");
        permanent = GameUtility.convertStringToList(rs.getString("permanent"), Integer.class);
        temporary = GameUtility.convertStringToList(rs.getString("temporary"), Integer.class);
        heroSkill = GameUtility.convertStringToList(rs.getString("hero_skill"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "permanent", "temporary", "hero_skill" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, GameUtility.convertListToString(permanent), GameUtility.convertListToString(temporary),
                GameUtility.convertListToString(heroSkill) };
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
        return id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public List<Integer> getPermanent() {
        return permanent;
    }

    public void setPermanent(List<Integer> permanent) {
        this.permanent = permanent;
    }

    public List<Integer> getTemporary() {
        return temporary;
    }

    public void setTemporary(List<Integer> temporary) {
        this.temporary = temporary;
    }

    public List<Integer> getHeroSkill() {
        return heroSkill;
    }

    public void setHeroSkill(List<Integer> heroSkill) {
        this.heroSkill = heroSkill;
    }

    public void addTemporaryBuff(List<Integer> effects, UserEmergencyTrainingNode node) {
        Map<Integer, Integer> map = GameUtility.add(GameUtility.convertIntListToMap(temporary), GameUtility.convertIntListToMap(effects));
        temporary = GameUtility.convertMapToIntList(map);
        EmergencyTrainingActivityService.instance.logBuff(userId, activityId, "addTemporary", effects, temporary, node);
    }

    public void addPermanentBuff(List<Integer> effects) {
        addPermanentBuff(effects, null);
    }

    public void addPermanentBuff(List<Integer> effects, UserEmergencyTrainingNode node) {
        Map<Integer, Integer> map = GameUtility.add(GameUtility.convertIntListToMap(permanent), TechEffectType.convertGlobalEffects(GameUtility.convertIntListToMap(effects)));
        permanent = GameUtility.convertMapToIntList(map);
        EmergencyTrainingActivityService.instance.logBuff(userId, activityId, "addPermanent", effects, permanent, node);
    }

    public void addHeroSkill(List<Integer> effects, UserEmergencyTrainingNode node) {
        Map<Integer, Integer> map = GameUtility.add(GameUtility.convertIntListToMap(heroSkill), GameUtility.convertIntListToMap(effects));
        heroSkill = GameUtility.convertMapToIntList(map);
        EmergencyTrainingActivityService.instance.logBuff(userId, activityId, "addHeroSkill", effects, heroSkill, node);
    }
}
