package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalAlliInfo;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "SurvivalAlliInfo_")
public class SurvivalAlliInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_alli_info";

    protected long id;
    protected String name;
    protected String shortName;
    protected GameLanguage language;
    protected String flag;
    protected long customFlag;
    protected int customFlagEffect;
    protected long power;
    protected int serverId;
    protected boolean demolish;
    protected int memberCount;
    protected boolean dismiss;
    protected List<Long> familys = Lists.newArrayList();
    protected int mainCityLevel;//联盟主城等级
    protected int citySkinEffect;//联盟主城皮肤特效
    protected int serverRank;
    protected long allianceTroopPower;//联盟部队战力
    protected long top5Power;//联盟前五战力
    protected long top5TroopPower;//联盟前5部队战力
    protected long matchScore;//匹配分
    protected long initMatchScore;//初始匹配分
    protected List<Integer> chooseTime;//选择参赛时间段
    protected boolean selectedTime; // 手动选择参赛时间段
    protected int danGrading;//联盟段位分
    protected int serverOpenTime;//服务器开服时间
	protected Map<Integer, Integer> roundRankMap = Maps.newHashMap();
    protected Map<Integer, Long> roundWarMap = Maps.newHashMap();

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.name = rs.getString("name");
        this.shortName = rs.getString("short_name");
        this.language = IdEnum.get(GameLanguage.class, rs.getInt("language"));
        this.flag = rs.getString("flag");
        this.customFlag = rs.getLong("custom_flag");
        this.customFlagEffect = rs.getInt("custom_flag_effect");
        this.power = rs.getLong("power");
        this.serverId = rs.getInt("server_id");
        this.demolish = rs.getBoolean("demolish");
        this.memberCount = rs.getInt("member_count");
        this.dismiss = rs.getBoolean("dismiss");
        this.familys = GameUtility.convertStringToList(rs.getString("families"), Long.class);
        this.mainCityLevel = rs.getInt("main_city_level");
        this.citySkinEffect = rs.getInt("city_skin_effect");
        this.serverRank = rs.getInt("server_rank");
        this.allianceTroopPower = rs.getLong("alliance_troop_power");
        this.top5Power = rs.getLong("top5_power");
        this.top5TroopPower = rs.getLong("top5_troop_power");
        this.matchScore = rs.getLong("match_score");
        this.initMatchScore = rs.getLong("init_match_score");
        this.chooseTime = GameUtility.convertStringToList(rs.getString("choose_time"), Integer.class);
        this.selectedTime = rs.getBoolean("selected_time");
        this.danGrading = rs.getInt("dan_grading");
        this.serverOpenTime = rs.getInt("server_open_time");
        this.roundRankMap = GameUtility.convertIntListToMap(GameUtility.convertStringToList(rs.getString("round_rank_map"), Integer.class));
        this.roundWarMap = GameUtility.convertStringToIntLongMap(rs.getString("round_war"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"id", "name", "short_name", "language", "flag", "custom_flag", "custom_flag_effect", "power", "server_id", "demolish", "member_count", "dismiss", "families", "main_city_level", "city_skin_effect",
                "server_rank", "alliance_troop_power", "top5_power", "top5_troop_power", "match_score", "init_match_score", "choose_time", "selected_time", "dan_grading", "server_open_time", "round_rank_map", "round_war"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {this.id, this.name, this.shortName, this.language.id(), this.flag, this.customFlag, this.customFlagEffect, this.power, this.serverId, this.demolish, this.memberCount,
                this.dismiss, GameUtility.convertListToString(this.familys), mainCityLevel, citySkinEffect, serverRank, allianceTroopPower, top5Power, top5TroopPower, matchScore, this.initMatchScore,
                GameUtility.convertListToString(this.chooseTime), selectedTime ? 1 : 0, danGrading, this.serverOpenTime, GameUtility.convertIntMapToStr(roundRankMap),
                GameUtility.convertListToString(GameUtility.convertIntLongMapToIntList(roundWarMap))};
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] {"id"};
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
        return new long[] {this.id};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getShortName() {
        return shortName;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public String getFlag() {
        return flag;
    }

    public long getCustomFlag() {
        return customFlag;
    }

    public int getCustomFlagEffect() {
        return customFlagEffect;
    }

    public long getPower() {
        return power;
    }

    public int getServerId() {
        return serverId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public void setCustomFlag(long customFlag) {
        this.customFlag = customFlag;
    }

    public void setCustomFlagEffect(int customFlagEffect) {
        this.customFlagEffect = customFlagEffect;
    }

    public void setPower(long power) {
        this.power = power;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public boolean isDemolish() {
        return demolish;
    }

    public void setDemolish(boolean demolish) {
        this.demolish = demolish;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public boolean isDismiss() {
        return dismiss;
    }

    public void setDismiss(boolean dismiss) {
        this.dismiss = dismiss;
    }

    public String getAllianceCustomFlagStr() {
        if (this.customFlag != AllianceInfo.NoCustomFlag) {
            int flagEffect = this.customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : this.customFlagEffect;
            return this.flag + ";" + this.customFlag + "," + flagEffect;
        }
        return this.flag;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public List<Long> getFamilys() {
        return familys;
    }

    public void setFamilys(List<Long> familys) {
        this.familys = familys;
    }

    public int getMainCityLevel() {
        return mainCityLevel;
    }

    public void setMainCityLevel(int mainCityLevel) {
        this.mainCityLevel = mainCityLevel;
    }

    public int getCitySkinEffect() {
        return citySkinEffect;
    }

    public void setCitySkinEffect(int citySkinEffect) {
        this.citySkinEffect = citySkinEffect;
    }

    public int getServerRank() {
        return serverRank;
    }

    public void setServerRank(int serverRank) {
        this.serverRank = serverRank;
    }


    public long getAllianceTroopPower() {
        return allianceTroopPower;
    }

    public void setAllianceTroopPower(long allianceTroopPower) {
        this.allianceTroopPower = allianceTroopPower;
    }

    public long getTop5Power() {
        return top5Power;
    }

    public void setTop5Power(long top5Power) {
        this.top5Power = top5Power;
    }

    public long getTop5TroopPower() {
        return top5TroopPower;
    }

    public void setTop5TroopPower(long top5TroopPower) {
        this.top5TroopPower = top5TroopPower;
    }

    public List<Integer> getChooseTime() {
        return chooseTime;
    }

    public void setChooseTime(List<Integer> chooseTime) {
        this.chooseTime = chooseTime;
    }

    public boolean isSelectedTime() {
        return selectedTime;
    }

    public void setSelectedTime(boolean selectedTime) {
        this.selectedTime = selectedTime;
    }

    public long getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(long matchScore) {
        this.matchScore = matchScore;
    }

    public long getInitMatchScore() {
        return initMatchScore;
    }

    public void setInitMatchScore(long initMatchScore) {
        this.initMatchScore = initMatchScore;
    }

    public int getDanGrading() {
        return danGrading;
    }

    public void setDanGrading(int danGrading) {
        this.danGrading = danGrading;
    }
    
    public int getServerOpenTime() {
		return serverOpenTime;
	}

	public void setServerOpenTime(int serverOpenTime) {
		this.serverOpenTime = serverOpenTime;
	}

    public Map<Integer, Integer> getRoundRankMap() {
        return roundRankMap;
    }

    public void setRoundRankMap(Map<Integer, Integer> roundRankMap) {
        this.roundRankMap = roundRankMap;
    }
    
    public void putRoundRankMap(int roundId, int rank) {
        this.roundRankMap.put(roundId, rank);
    }

    public Map<Integer, Long> getRoundWarMap() {
        return roundWarMap;
    }

    public long getWarId(int roundId) {
        return this.roundWarMap.getOrDefault(roundId, 0L);
    }

    public void putRoundWarMap(int roundId, long warId) {
        this.roundWarMap.put(roundId, warId);
    }

    public void fillData(ViewSurvivalAlliInfo view) {
        this.id = view.id;
        this.name = view.name;
        this.shortName = view.shortName;
        this.language = IdEnum.get(GameLanguage.class, view.language);
        this.flag = view.flag;
        this.customFlag = view.customFlag;
        this.customFlagEffect = view.customFlagEffect;
        this.power = view.power;
        this.serverId = view.serverId;
        this.demolish = view.demolish;
        this.memberCount = view.memberCount;
        this.dismiss = view.dismiss;
        this.familys = view.familys;
        this.mainCityLevel = view.mainCityLevel;
        this.citySkinEffect = view.citySkinEffect;
        this.serverRank = view.rank;
        this.allianceTroopPower = view.troopPower;
        this.top5Power = view.top5Power;
        this.top5TroopPower = view.top5TroopPower;
        this.matchScore = view.matchScore;
        this.initMatchScore = view.initMatchScore;
        this.serverOpenTime = view.serverOpenTime;
    }

    public void fillCommonData(ViewSurvivalAlliInfo view) {
        this.id = view.id;
        this.name = view.name;
        this.shortName = view.shortName;
        this.language = IdEnum.get(GameLanguage.class, view.language);
        this.flag = view.flag;
        this.customFlag = view.customFlag;
        this.customFlagEffect = view.customFlagEffect;
        this.power = view.power;
        this.serverId = view.serverId;
        this.demolish = view.demolish;
        this.memberCount = view.memberCount;
        this.dismiss = view.dismiss;
        this.familys = view.familys;
        this.mainCityLevel = view.mainCityLevel;
        this.citySkinEffect = view.citySkinEffect;
    }

}