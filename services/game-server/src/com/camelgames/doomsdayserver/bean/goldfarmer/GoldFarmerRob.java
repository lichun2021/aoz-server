package com.camelgames.doomsdayserver.bean.goldfarmer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "GoldFarmerRob_")
public class GoldFarmerRob extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "gold_farmer_rob";

    private long id;
    private long userId;
    private int dateId;
    private long createTime = Time.nowLong();
    private long atkId;
    private String atkIp = "";
    private String atkName = "";
    private String atkDeviceId = "";
    private int atkOnline;
    private int atkUserLvl;
    private int atkCityLvl;
    private long atkAlliId;
    private String atkAlliFull = "";
    private String atkAlliShort = "";
    private long atkServer;
    private long atkNode;
    private long atkSurvive;
    private long atkDeath;
    private long atkWound;
    private long atkKill;
    private long atkPower;
    private long defId;
    private String defIp = "";
    private String defName = "";
    private String defDeviceId = "";
    private int defOnline;
    private int defUserLvl;
    private int defCityLvl;
    private long defAlliId;
    private String defAlliFull = "";
    private String defAlliShort = "";
    private long defServer;
    private long defNode;
    private long defSurvive;
    private long defDeath;
    private long defWound;
    private long defKill;
    private long defPower;
    private long food;
    private long oil;
    private long iron;
    private long rareEarth;
    private int quickFight;
    private int win;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        dateId = rs.getInt("date_id");
        createTime = rs.getLong("create_time");
        atkId = rs.getLong("atk_id");
        atkIp = rs.getString("atk_ip");
        atkName = rs.getString("atk_name");
        atkDeviceId = rs.getString("atk_device_id");
        atkOnline = rs.getInt("atk_online");
        atkUserLvl = rs.getInt("atk_user_lvl");
        atkCityLvl = rs.getInt("atk_city_lvl");
        atkAlliId = rs.getLong("atk_alli_id");
        atkAlliFull = rs.getString("atk_alli_full");
        atkAlliShort = rs.getString("atk_alli_short");
        atkServer = rs.getInt("atk_server");
        atkNode = rs.getLong("atk_node");
        atkSurvive = rs.getLong("atk_survive");
        atkDeath = rs.getLong("atk_death");
        atkWound = rs.getLong("atk_wound");
        atkKill = rs.getLong("atk_kill");
        atkPower = rs.getLong("atk_power");
        defId = rs.getLong("def_id");
        defIp = rs.getString("def_ip");
        defName = rs.getString("def_name");
        defDeviceId = rs.getString("def_device_id");
        defOnline = rs.getInt("def_online");
        defUserLvl = rs.getInt("def_user_lvl");
        defCityLvl = rs.getInt("def_city_lvl");
        defAlliId = rs.getLong("def_alli_id");
        defAlliFull = rs.getString("def_alli_full");
        defAlliShort = rs.getString("def_alli_short");
        defServer = rs.getInt("def_server");
        defNode = rs.getLong("def_node");
        defSurvive = rs.getLong("def_survive");
        defDeath = rs.getLong("def_death");
        defWound = rs.getLong("def_wound");
        defKill = rs.getLong("def_kill");
        defPower = rs.getLong("def_power");
        food = rs.getLong("food");
        oil = rs.getLong("oil");
        rareEarth = rs.getLong("rare_earth");
        iron = rs.getLong("iron");
        quickFight = rs.getInt("quick_fight");
        win = rs.getInt("win");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "date_id", "create_time", "atk_id", "atk_ip", "atk_name", "atk_device_id", "atk_online", "atk_user_lvl", "atk_city_lvl", "atk_alli_id", "atk_alli_full",
                "atk_alli_short", "atk_server", "atk_node", "atk_survive", "atk_death", "atk_wound", "atk_kill", "atk_power", "def_id", "def_ip", "def_name", "def_device_id", "def_online",
                "def_user_lvl", "def_city_lvl", "def_alli_id", "def_alli_full", "def_alli_short", "def_server", "def_node", "def_survive", "def_death", "def_wound", "def_kill", "def_power", "food",
                "oil", "rare_earth", "iron", "quick_fight", "win" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, dateId, createTime, atkId, atkIp, atkName, atkDeviceId, atkOnline, atkUserLvl, atkCityLvl, atkAlliId, atkAlliFull, atkAlliShort, atkServer, atkNode,
                atkSurvive, atkDeath, atkWound, atkKill, atkPower, defId, defIp, defName, defDeviceId, defOnline, defUserLvl, defCityLvl, defAlliId, defAlliFull, defAlliShort, defServer, defNode,
                defSurvive, defDeath, defWound, defKill, defPower, food, oil, rareEarth, iron, quickFight, win };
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
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getUserId() {
        return userId;
    }

    public int getDateId() {
        return dateId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public String getAtkIp() {
        return atkIp;
    }

    public String getAtkDeviceId() {
        return atkDeviceId;
    }

    public int getAtkOnline() {
        return atkOnline;
    }

    public int getAtkUserLvl() {
        return atkUserLvl;
    }

    public int getAtkCityLvl() {
        return atkCityLvl;
    }

    public long getAtkAlliId() {
        return atkAlliId;
    }

    public String getAtkAlliFull() {
        return atkAlliFull;
    }

    public String getAtkAlliShort() {
        return atkAlliShort;
    }

    public long getAtkServer() {
        return atkServer;
    }

    public long getAtkNode() {
        return atkNode;
    }

    public long getAtkDeath() {
        return atkDeath;
    }

    public long getAtkWound() {
        return atkWound;
    }

    public String getDefIp() {
        return defIp;
    }

    public String getDefDeviceId() {
        return defDeviceId;
    }

    public int getDefOnline() {
        return defOnline;
    }

    public int getDefUserLvl() {
        return defUserLvl;
    }

    public int getDefCityLvl() {
        return defCityLvl;
    }

    public long getDefAlliId() {
        return defAlliId;
    }

    public String getDefAlliFull() {
        return defAlliFull;
    }

    public String getDefAlliShort() {
        return defAlliShort;
    }

    public long getDefServer() {
        return defServer;
    }

    public long getDefNode() {
        return defNode;
    }

    public long getDefDeath() {
        return defDeath;
    }

    public long getDefWound() {
        return defWound;
    }

    public long getFood() {
        return food;
    }

    public long getOil() {
        return oil;
    }

    public long getRareEarth() {
        return rareEarth;
    }

    public long getIron() {
        return iron;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public void setAtkIp(String atkIp) {
        this.atkIp = atkIp;
    }

    public void setAtkDeviceId(String atkDeviceId) {
        this.atkDeviceId = atkDeviceId;
    }

    public void setAtkOnline(int atkOnline) {
        this.atkOnline = atkOnline;
    }

    public void setAtkUserLvl(int atkUserLvl) {
        this.atkUserLvl = atkUserLvl;
    }

    public void setAtkCityLvl(int atkCityLvl) {
        this.atkCityLvl = atkCityLvl;
    }

    public void setAtkAlliId(long atkAlliId) {
        this.atkAlliId = atkAlliId;
    }

    public void setAtkAlliFull(String atkAlliFull) {
        this.atkAlliFull = atkAlliFull;
    }

    public void setAtkAlliShort(String atkAlliShort) {
        this.atkAlliShort = atkAlliShort;
    }

    public void setAtkServer(long atkServer) {
        this.atkServer = atkServer;
    }

    public void setAtkNode(long atkNode) {
        this.atkNode = atkNode;
    }

    public void setAtkDeath(long atkDeath) {
        this.atkDeath = atkDeath;
    }

    public void setAtkWound(long atkWound) {
        this.atkWound = atkWound;
    }

    public void setDefIp(String defIp) {
        this.defIp = defIp;
    }

    public void setDefDeviceId(String defDeviceId) {
        this.defDeviceId = defDeviceId;
    }

    public void setDefOnline(int defOnline) {
        this.defOnline = defOnline;
    }

    public void setDefUserLvl(int defUserLvl) {
        this.defUserLvl = defUserLvl;
    }

    public void setDefCityLvl(int defCityLvl) {
        this.defCityLvl = defCityLvl;
    }

    public void setDefAlliId(long defAlliId) {
        this.defAlliId = defAlliId;
    }

    public void setDefAlliFull(String defAlliFull) {
        this.defAlliFull = defAlliFull;
    }

    public void setDefAlliShort(String defAlliShort) {
        this.defAlliShort = defAlliShort;
    }

    public void setDefServer(long defServer) {
        this.defServer = defServer;
    }

    public void setDefNode(long defNode) {
        this.defNode = defNode;
    }

    public void setDefDeath(long defDeath) {
        this.defDeath = defDeath;
    }

    public void setDefWound(long defWound) {
        this.defWound = defWound;
    }

    public void setFood(long food) {
        this.food = food;
    }

    public void setOil(long oil) {
        this.oil = oil;
    }

    public void setRareEarth(long rareEarth) {
        this.rareEarth = rareEarth;
    }

    public void setIron(long iron) {
        this.iron = iron;
    }

    public int getQuickFight() {
        return quickFight;
    }

    public void setQuickFight(int quickFight) {
        this.quickFight = quickFight;
    }

    public long getAtkPower() {
        return atkPower;
    }

    public long getDefPower() {
        return defPower;
    }

    public void setAtkPower(long atkPower) {
        this.atkPower = atkPower;
    }

    public void setDefPower(long defPower) {
        this.defPower = defPower;
    }

    public long getAtkSurvive() {
        return atkSurvive;
    }

    public long getAtkKill() {
        return atkKill;
    }

    public long getDefSurvive() {
        return defSurvive;
    }

    public long getDefKill() {
        return defKill;
    }

    public void setAtkSurvive(long atkSurvive) {
        this.atkSurvive = atkSurvive;
    }

    public void setAtkKill(long atkKill) {
        this.atkKill = atkKill;
    }

    public void setDefSurvive(long defSurvive) {
        this.defSurvive = defSurvive;
    }

    public void setDefKill(long defKill) {
        this.defKill = defKill;
    }

    public long getAtkId() {
        return atkId;
    }

    public long getDefId() {
        return defId;
    }

    public void setAtkId(long atkId) {
        this.atkId = atkId;
    }

    public void setDefId(long defId) {
        this.defId = defId;
    }

    public int getWin() {
        return win;
    }

    public void setWin(int win) {
        this.win = win;
    }

    public String getAtkName() {
        return atkName;
    }

    public String getDefName() {
        return defName;
    }

    public void setAtkName(String atkName) {
        this.atkName = atkName;
    }

    public void setDefName(String defName) {
        this.defName = defName;
    }

    public void addRobMap(List<Integer> rss) {
        if (rss == null) {
            return;
        }
        for (int idx = 0; idx < rss.size(); idx += 2) {
            int gid = rss.get(idx);
            int count = rss.get(idx + 1);
            if (gid == GlobalType.food.id()) {
                this.food = count;
            } else if (gid == GlobalType.oil.id()) {
                this.oil = count;
            } else if (gid == GlobalType.rareEarth.id()) {
                this.rareEarth = count;
            } else if (gid == GlobalType.iron.id()) {
                this.iron = count;
            }
        }
    }

}
