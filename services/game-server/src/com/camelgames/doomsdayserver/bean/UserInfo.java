package com.camelgames.doomsdayserver.bean;

import com.camelgames.ChannelUtil;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.DestroyIosState;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ResSlot;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "ui")
public class UserInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 4452899612289376650L;

    public static final String EntryTableName = "user_info";
    public static final int DEFAULT_LEVEL = 0;

    public static final long ADMIN_USER = 0;
    public final static long NO_USER = -1;
    public final static long NPC_USER = -2;
    public final static long ET_MONSTER = -3;
    public final static long SW_MONSTER = -4;
    public static final int DefaultMilitaryLevel = 0;
    public static final int DefaultMilitaryXp = 0;

    long id;
    int food;
    int oil;
    int iron;
    int rareEarth;
    
    int food2;
    int oil2;
    int iron2;
    int rareEarth2;
    
    int highEnergeOre;
    int mojo;// 金币
    int freeMojo;// 系统赠送金币
    int createTime = Time.nowInt();
    int xp;
    int level;
    int power;
    String name;
    long cityNodeId;
    String token;
    // 玩家注册渠道号
    String registerChannel;
    // 玩家当前登录渠道号
    String loginChannel;
    String countryCode;
    String ipCountry;
    String registerIpCountry;
    GameLanguage language;
    String bindChannel;
    String channelUserId;
    transient Object[] oldValues;
    long allianceId = AllianceInfo.NO_ALLIANCE;
    int lastRefreshUpkeepTime;
    int lastSyncTime;
    int stamina;
    int lastUpdateStaminaTime;
    boolean neverJoinAlliance = true; // 从未加入过联盟, 则首次创建或者加入联盟时, 会发送邮件奖励,默认是true
    int finishAlliancMoveCity; //是否完成联盟入盟迁城引导
	boolean noviceProtect = true; // 新手保护
    int serverId;

    String deviceId;
    String deviceModel;
    String referSource;
    String sourceChannel;
    String clientVersion;
    int beck;
    boolean modUser;
    int luckCoin;
    int crystalCoin;
    int militaryLevel;
    int militaryXp;
    int guardianXp;
    int guardianXpConvert;
    int guardianXpTime;
    boolean jumpedCrossWar;
    int jumpedServerId = -1;
    long jumpedCityNodeId;
    int prayerCard;
    int fromServerId = ConstantConfig.server_id;
    private boolean agreeGdpr;
    private int openFunctionStep;
    private int worldStageReward;
//    private int diligence;
    int zcoin;
    int pcoin;
    int endlessCoin;
    int magicCrystal;//魔晶石
    int mergeFromServer = 0;
    private String pi = "";
    private int aozCoin = 0;
    private int freeAozCoin = 0;
    private int gmAozCoin = 0;
    int gmtag = 0;
    private DestroyIosState destroyIosState = DestroyIosState.None; // 账号被销毁的状态
    private int destroyIosTime;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        name = rs.getString("name");
        food = rs.getInt("food");
        oil = rs.getInt("oil");
        iron = rs.getInt("iron");
        rareEarth = rs.getInt("rareEarth");
        food2 = rs.getInt("food2");
        oil2 = rs.getInt("oil2");
        iron2 = rs.getInt("iron2");
        rareEarth2 = rs.getInt("rareEarth2");
        highEnergeOre = rs.getInt("high_energe_ore");
        power = rs.getInt("power");
        mojo = rs.getInt("mojo");
        freeMojo = rs.getInt("free_mojo");
        createTime = rs.getInt("create_time");
        xp = rs.getInt("xp");
        level = rs.getInt("level");
        token = rs.getString("token");
        cityNodeId = rs.getLong("city_node");
        allianceId = rs.getInt("alliance_id");
        lastRefreshUpkeepTime = rs.getInt("last_refresh_upkeep_time");
        if (lastRefreshUpkeepTime == 0) {
            lastRefreshUpkeepTime = Time.nowInt();
        }
        language = IdEnum.get(GameLanguage.class, rs.getInt("language"));
        lastSyncTime = rs.getInt("last_sync_time");
        stamina = rs.getInt("stamina");
        lastUpdateStaminaTime = rs.getInt("last_update_stamina_time");
        registerChannel = rs.getString("register_channel");
        loginChannel = rs.getString("login_channel");
        bindChannel = rs.getString("bind_channel");
        channelUserId = rs.getString("ch_uid");
        neverJoinAlliance = rs.getBoolean("never_join_alliance");
        finishAlliancMoveCity = rs.getInt("finish_alliance_move_city");
        countryCode = rs.getString("country_code");
        noviceProtect = rs.getBoolean("novice_protect");
        serverId = rs.getInt("server_id");

        deviceId = rs.getString("device_id");
        deviceModel = rs.getString("device_model");
        referSource = rs.getString("refer_source");
        clientVersion = rs.getString("client_version");
        beck = rs.getInt("beck");
        // 设置为int,考虑到如果将来用户有一些其他的身份,可以将mod转化为 bit位标识32个身份
        modUser = rs.getInt("mod_user") > 0;
        luckCoin = rs.getInt("luck_coin");
        crystalCoin = rs.getInt("crystal_coin");
        sourceChannel = rs.getString("source_channel");
        militaryLevel = rs.getInt("military_level");
        militaryXp = rs.getInt("military_xp");
        guardianXp = rs.getInt("guardian_xp");
        guardianXpConvert = rs.getInt("guardian_xp_convert");
        guardianXpTime = rs.getInt("guardian_xp_time");
        jumpedCrossWar = rs.getBoolean("jumped_crosswar");
        jumpedServerId = rs.getInt("jumped_server_id");
        jumpedCityNodeId = rs.getLong("jumped_city_node");

        prayerCard = rs.getInt("prayer_card");
        
        agreeGdpr = rs.getBoolean("agree_gdpr");
        
        openFunctionStep = rs.getInt("open_function_step");
        
        worldStageReward = rs.getInt("world_stage_reward");
//        diligence = rs.getInt("diligence");
        zcoin = rs.getInt("zcoin");
        ipCountry = rs.getString("ip_country");
        registerIpCountry = rs.getString("register_ip_country");
        pcoin = rs.getInt("pcoin");
        endlessCoin = rs.getInt("endless_coin");
        magicCrystal = rs.getInt("magic_crystal");
        this.mergeFromServer = rs.getInt("merge_from_server");
        pi = rs.getString("pi");
        aozCoin = rs.getInt("flame");
        freeAozCoin = rs.getInt("free_flame");
        gmAozCoin = rs.getInt("gm_flame");
        gmtag = rs.getInt("gmtag");
        this.destroyIosState = IdEnum.get(DestroyIosState.class, rs.getInt("destroy_ios_state"));
        this.destroyIosTime = rs.getInt("destroy_ios_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "name", "food", "oil", "iron", "rareEarth","food2", "oil2", "iron2", "rareEarth2", "high_energe_ore", "power", "mojo", "free_mojo", "create_time", "xp", "level",
                "token", "city_node", "alliance_id", "last_refresh_upkeep_time", "language", "last_sync_time", "stamina", "last_update_stamina_time",
                "register_channel", "login_channel", "bind_channel", "ch_uid", "never_join_alliance", "finish_alliance_move_city","country_code", "novice_protect", "server_id",
                "device_id", "device_model", "refer_source", "client_version", "beck", "mod_user", "luck_coin", "crystal_coin", "source_channel",
                "military_level", "military_xp", "guardian_xp", "guardian_xp_convert", "guardian_xp_time", "prayer_card", "jumped_crosswar", "jumped_server_id",
                "jumped_city_node", "agree_gdpr", "open_function_step", "world_stage_reward", "zcoin", "ip_country", "register_ip_country", "pcoin",
                "endless_coin", "magic_crystal","merge_from_server" ,"pi", "flame", "free_flame", "gm_flame", "gmtag", "destroy_ios_state", "destroy_ios_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, name, food, oil, iron, rareEarth, food2, oil2, iron2, rareEarth2, highEnergeOre, power, mojo, freeMojo, createTime, xp, level, token, cityNodeId, allianceId,
                lastRefreshUpkeepTime, language.id(), lastSyncTime, stamina, lastUpdateStaminaTime, registerChannel, loginChannel, this.bindChannel,
                channelUserId, neverJoinAlliance, finishAlliancMoveCity, countryCode, noviceProtect, serverId, deviceId, deviceModel, referSource, clientVersion, beck,
                modUser ? 1 : 0, luckCoin, crystalCoin, sourceChannel, militaryLevel, militaryXp, guardianXp, guardianXpConvert, guardianXpTime, prayerCard,
                jumpedCrossWar, jumpedServerId, jumpedCityNodeId, agreeGdpr, openFunctionStep, worldStageReward, zcoin, ipCountry, registerIpCountry, pcoin,
                endlessCoin,magicCrystal, mergeFromServer ,pi, aozCoin, freeAozCoin, gmAozCoin, gmtag,
                destroyIosState == null ? DestroyIosState.None.id() : destroyIosState.id(), this.destroyIosTime};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        oldValues = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "food", "oil", "iron", "rareEarth", "food2", "oil2", "iron2", "rareEarth2", "magic_crystal", "flame", "free_flame", "gm_flame", "zcoin", "pcoin",
                "guardian_xp", "free_mojo", "mojo", "stamina" };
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

    public int getFood() {
        return food;
    }

    public void setFood(int food) {
        this.food = food;
    }

    public int getOil() {
        return oil;
    }

    public void setOil(int oil) {
        this.oil = oil;
    }

    public int getRareEarth() {
        return rareEarth;
    }

    public void setRareEarth(int rareEarth) {
        this.rareEarth = rareEarth;
    }

    public int getIron() {
        return iron;
    }

    public void setIron(int iron) {
        this.iron = iron;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public int getMojo() {
        return mojo;
    }

    public void setMojo(int mojo) {
        this.mojo = mojo;
    }

    public int getFreeMojo() {
        return freeMojo;
    }

    public void setFreeMojo(int freeMojo) {
        this.freeMojo = freeMojo;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public int getXp() {
        return xp;
    }

    public long getCityNodeId() {
        if (!isLocalUser()) {
            return jumpedCityNodeId;
        } else {
            return cityNodeId;
        }
    }

    public void setCityNodeId(long cityNodeId) {
        if (!isLocalUser()) {
            this.jumpedCityNodeId = cityNodeId;
        } else {
            this.cityNodeId = cityNodeId;
        }
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMojoAndFreeMojo() {
        return mojo + freeMojo;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public boolean hasAlliance() {
        return allianceId != AllianceInfo.NO_ALLIANCE;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getLastRefreshUpkeepTime() {
        return lastRefreshUpkeepTime;
    }

    public void setLastRefreshUpkeepTime(int lastRefreshUpkeepTime) {
        this.lastRefreshUpkeepTime = lastRefreshUpkeepTime;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public int getLastSyncTime() {
        return lastSyncTime;
    }

    public void setLastSyncTime(int lastSyncTime) {
        this.lastSyncTime = lastSyncTime;
    }

    public int getStamina() {
        return stamina;
    }

    public void setStamina(int stamina) {
        this.stamina = stamina;
    }

    public int getLastUpdateStaminaTime() {
        return lastUpdateStaminaTime;
    }

    public void setLastUpdateStaminaTime(int lastUpdateStaminaTime) {
        this.lastUpdateStaminaTime = lastUpdateStaminaTime;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public String getRegisterChannel() {
        return registerChannel;
    }

    public void setRegisterChannel(String registerChannel) {
        this.registerChannel = registerChannel;
    }

    public String getLoginChannel() {
        return loginChannel;
    }

    public void setLoginChannel(String loginChannel) {
        this.loginChannel = loginChannel;
    }

    public String getChannelUserId() {
        return channelUserId;
    }

    public void setChannelUserId(String channelUserId) {
        this.channelUserId = channelUserId;
    }

    public boolean hasBindAccount() {
        return !StringUtils.isEmpty(channelUserId) && !StringUtils.isEmpty(bindChannel);
    }

    public boolean isNeverJoinAlliance() {
        return neverJoinAlliance;
    }

    public void setNeverJoinAlliance(boolean neverJoinAlliance) {
        this.neverJoinAlliance = neverJoinAlliance;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        if (countryCode != null && countryCode.contains("@")) {
            countryCode = countryCode.split("@")[0];
        }
        this.countryCode = countryCode;
    }

    public boolean isNoviceProtect() {
        return noviceProtect;
    }

    public void setNoviceProtect(boolean noviceProtect) {
        this.noviceProtect = noviceProtect;
    }

    public Integer getNoviceProtectInt() {
        return noviceProtect ? 1 : 0;
    }

    public String getBindChannel() {
        return bindChannel;
    }

    public void setBindChannel(String bindChannel) {
        this.bindChannel = bindChannel;
    }

    public Integer neverJoinAlliance() {
        return this.neverJoinAlliance ? 1 : 0;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        if (deviceId != null && deviceId.length() > 80) {
            deviceId = deviceId.substring(0, 80);
        }
        this.deviceId = deviceId;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        if (deviceModel != null && deviceModel.length() > 80) {
            deviceModel = deviceModel.substring(0, 80);
        }
        this.deviceModel = deviceModel;
    }

    public String getReferSource() {
        return referSource;
    }

    public void setReferSource(String referSource) {
        if (referSource != null && referSource.length() > 80) {
            referSource = referSource.substring(0, 80);
        }
        this.referSource = referSource;
    }

    public String getClientVersion() {
        return clientVersion;
    }

    public void setClientVersion(String clientVersion) {
        this.clientVersion = clientVersion;
    }

    public boolean isDeadAccount() {
        return Time.nowInt() - this.lastSyncTime > 3600 * 72;
    }

    public int getBeck() {
        return beck;
    }

    public void setBeck(int beck) {
        this.beck = beck;
    }

    public void setMod(boolean mod) {
        this.modUser = mod;
    }

    public boolean isMod() {
        return modUser;
    }

    public int getLuckCoin() {
        return luckCoin;
    }

    public int getCrystalCoin() {
        return crystalCoin;
    }

    public void setLuckCoin(int luckCoin) {
        this.luckCoin = luckCoin;
    }

    public void setCrystalCoin(int crystalCoin) {
        this.crystalCoin = crystalCoin;
    }

    public boolean isNpc() {
        return id == UserInfo.NPC_USER;
    }

    public String getSourceChannel() {
        return sourceChannel;
    }

    public void setSourceChannel(String channel) {
        if (channel != null && channel.length() > 80) {
            channel = channel.substring(0, 80);
        }
        this.sourceChannel = channel;

    }

    public int getMilitaryLevel() {
        return militaryLevel;
    }

    public int getMilitaryXp() {
        return militaryXp;
    }

    public void setMilitaryLevel(int militaryLevel) {
        this.militaryLevel = militaryLevel;
    }

    public void setMilitaryXp(int militaryXp) {
        this.militaryXp = militaryXp;
    }

    public int getGuardianXp() {
        return guardianXp;
    }

    public int getGuardianXpConvert() {
        return guardianXpConvert;
    }

    public int getGuardianXpTime() {
        return guardianXpTime;
    }

    public UserInfo setGuardianXp(int guardianXp) {
        this.guardianXp = guardianXp;
        return this;
    }

    public UserInfo setGuardianXpConvert(int guardianXpConvert) {
        this.guardianXpConvert = guardianXpConvert;
        return this;
    }

    public UserInfo setGuardianXpTime(int guardianXpTime) {
        this.guardianXpTime = guardianXpTime;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getPrayerCard() {
        return prayerCard;
    }

    public void setPrayerCard(int prayerCard) {
        this.prayerCard = prayerCard;
    }

    public boolean isCrossWarJumpedOutUser() {
        return this.isJumpedCrossWar() && this.isLocalUser();
    }

    public boolean isJumpedCrossWar() {
        return jumpedCrossWar;
    }

    public void setJumpedCrossWar(boolean jumpedCrossWar) {
        this.jumpedCrossWar = jumpedCrossWar;
    }

    public int getJumpedServerId() {
        return jumpedServerId;
    }

    public boolean isJumpedToServer(int serverId) {
        return isJumpedCrossWar() && getJumpedServerId() == serverId;
    }

    public void setJumpedServerId(int jumpedServerId) {
        this.jumpedServerId = jumpedServerId;
    }

    public long getJumpedCityNodeId() {
        return jumpedCityNodeId;
    }

    public void setJumpedCityNodeId(long jumpedCityNodeId) {
        this.jumpedCityNodeId = jumpedCityNodeId;
    }

    public int getFromServerId() {
        return fromServerId;
    }

    public void setFromServerId(int fromServerId) {
        this.fromServerId = fromServerId;
    }

    public boolean isLocalUser() {
        return this.fromServerId == ConstantConfig.server_id;
    }
    
    public int getRealX() {
        return MapNode.idToX(this.cityNodeId);
    }
    
    public int getRealY() {
        return MapNode.idToY(this.cityNodeId);
    }
    
    public boolean isShowBindIDCardPanelClient() {
        return this.isCNOfficeClient() || this.isDev();
    }
    
    public boolean isDev() {
        return this.loginChannel.equals("camel_ios_dev") || this.loginChannel.equals("camel_google_dev")
                || this.loginChannel.equals("camel_pc_dev");
    }

    /**
     * 版署防沉迷目前只针对这两个
     * @return
     */
    public boolean isBanShuClient(){
        return StringUtils.equals(loginChannel, "camel_google_dev") || StringUtils.equals(loginChannel, "camel_banshu");
    }
    public boolean isCNOfficeClient(){
        return isCNClient() && !StringUtils.equals(loginChannel, "camel_google_taiqi");
    }
    
    public boolean isTaiqiClient(){
        return StringUtils.equals(loginChannel, "camel_google_taiqi");
    }

    /**
     * camel_google_zhaoz 马甲包（仅安卓）,这个包暂时不进入CN服，也不算CNClient
     * 
     * camel_ios_cn CN包-iOS
     * 
     * camel_google_cn CN包-安卓官方
     * 
     * camel_google_cn_baidu CN包-安卓百度
     * 
     * camel_google_cn_taptap CN包-安卓Taptap
     * 
     * camel_google_cn_tencent CN包-安卓tencent
     * 
     * camel_google_cn_3839 CN包-安卓3839
     * 
     * 进入aoz国内服的包
     * 
     * @return
     */
    public boolean isCNClient(){
        return isCNGoogleClient() || isCNIOSClient() || StringUtils.equals(loginChannel, "camel_banshu"); //不直接用isBanShuClient的原因是因为版署函数包括了camel_google_dev,历史遗留的一些问题
    }

    public boolean isCNIOSClient() {
        return ChannelUtil.isCNIOSClient(loginChannel);
    }

    public boolean isCNGoogleClient() {
        return ChannelUtil.isCNGoogleClient(loginChannel);
    }

    public boolean isCNGoogleClientRegister() {
        return ChannelUtil.isCNGoogleClient(this.registerChannel);
    }

    public boolean isCNIOSClientRegister() {
        return ChannelUtil.isCNIOSClient(this.registerChannel);
    }

    public boolean isLoginChannelContainIOS() {
        return this.loginChannel.contains("ios");
    }

    /**
     * 显示人民币价格单位的包
     * 
     * @return
     */
    public boolean isRMBClient() {
        return isCNClient() || ChannelUtil.isMaJiaChannel(loginChannel) || StringUtils.equals(loginChannel, "camel_google_taiqi");
        //        return StringUtils.equals(loginChannel, "camel_cn_google") || StringUtils.equals(loginChannel, "camel_google_taiqi")
        //                || StringUtils.equals(loginChannel, "camel_cn_taptap") || StringUtils.equals(loginChannel, "camel_google_zhaoz")
        //                || StringUtils.equals(loginChannel, "camel_ios_cn" ) || StringUtils.equals(loginChannel, "camel_google_cn" );
    }
    
    public boolean isAgreeGdpr() {
        return this.agreeGdpr;
    }

    public void setAgreeGdpr(boolean b) {
        this.agreeGdpr = b;
        
    }
    
    public int getOpenFunctionStep(){
        return this.openFunctionStep;
    }
    
    public void setOpenFunctionStep(int step){
        this.openFunctionStep = step;
    }
    
    public int getWorldStageReward() {
        return worldStageReward;
    }

    public void setWorldStageReward(int worldStageReward) {
        this.worldStageReward = worldStageReward;
    }

    public int getHighEnergeOre() {
        return highEnergeOre;
    }

    public void setHighEnergeOre(int highEnergeOre) {
        this.highEnergeOre = highEnergeOre;
    }
    
    public int getZcoin() {
        return zcoin;
    }

    public void setZcoin(int zcoin) {
        this.zcoin = zcoin;
    }

    public String getIpCountry() {
        return ipCountry;
    }

    public void setIpCountry(String ipCountry) {
        this.ipCountry = ipCountry;
    }

    public String getRegisterIpCountry() {
        return registerIpCountry;
    }

    public void setRegisterIpCountry(String registerIpCountry) {
        this.registerIpCountry = registerIpCountry;
    }
    
    public int getPcoin() {
        return pcoin;
    }

    public void setPcoin(int pcoin) {
        this.pcoin = pcoin;
    }

    public int getEndlessCoin() {
        return endlessCoin;
    }

    public void setEndlessCoin(int endlessCoin) {
        this.endlessCoin = endlessCoin;
    }

    public int getMergeFromServer() {
        return mergeFromServer;
    }

    public void setMergeFromServer(int mergeFromServer) {
        this.mergeFromServer = mergeFromServer;
    }
    
    public int getMagicCrystal() {
        return magicCrystal;
    }

    public void setMagicCrystal(int magicCrystal) {
        this.magicCrystal = magicCrystal;
    }
    
    public int getFinishAlliancMoveCity() {
		return finishAlliancMoveCity;
	}

	public void setFinishAlliancMoveCity(int finishAlliancMoveCity) {
		this.finishAlliancMoveCity = finishAlliancMoveCity;
	}
	
	public String getPi() {
        return pi;
    }

    public void setPi(String pi) {
        this.pi = pi;
    }
	
    public int getRes(ResSlot slot, GlobalType resGid) {
        if (slot == ResSlot.First) {
            switch (resGid) {
            case food:
                return this.food;
            case oil:
                return this.oil;
            case iron:
                return this.iron;
            case rareEarth:
                return this.rareEarth;
            }
        } else if (slot == ResSlot.Second) {
            switch (resGid) {
            case food:
                return this.food2;
            case oil:
                return this.oil2;
            case iron:
                return this.iron2;
            case rareEarth:
                return this.rareEarth2;
            }
        }
        return 0;
    }

    public void setRes(GlobalType resGid, long res) {
        Map<ResSlot, Integer> rssMap = Maps.newHashMap();
        for (ResSlot slot : ResSlot.values()) {
            int a = (int) Math.min(ConstantConfig.resourceLimit, res);
            rssMap.put(slot, a);
            res -= a;
        }
        switch (resGid) {
        case food:
            this.food = rssMap.get(ResSlot.First);
            this.food2 = rssMap.get(ResSlot.Second);
            break;
        case oil:
            this.oil = rssMap.get(ResSlot.First);
            this.oil2 = rssMap.get(ResSlot.Second);
            break;
        case iron:
            this.iron = rssMap.get(ResSlot.First);
            this.iron2 = rssMap.get(ResSlot.Second);
            break;
        case rareEarth:
            this.rareEarth = rssMap.get(ResSlot.First);
            this.rareEarth2 = rssMap.get(ResSlot.Second);
            break;
        }
    }

    public long getTotalRes(GlobalType resGid) {
        long cnt = 0;
        for (ResSlot slot : ResSlot.values()) {
            cnt += this.getRes(slot, resGid);
        }
        return cnt;
    }

    public int getAozCoin() {
        return aozCoin;
    }

    public void setAozCoin(int aozCoin) {
        this.aozCoin = aozCoin;
    }

    public int getFreeAozCoin() {
        return freeAozCoin;
    }

    public void setFreeAozCoin(int freeAozCoin) {
        this.freeAozCoin = freeAozCoin;
    }
    
    public int getGmAozCoin() {
        return gmAozCoin;
    }

    public void setGmAozCoin(int gmAozCoin) {
        this.gmAozCoin = gmAozCoin;
    }

    public int getAOZCoinAndFreeAOZCoin() {
        return this.aozCoin + this.freeAozCoin + this.gmAozCoin;
    }
    
    public Map<GlobalType, Integer> getAOZCoinMap() {
        Map<GlobalType, Integer> map = Maps.newHashMap();
        map.put(GlobalType.aozCoin, this.aozCoin);
        map.put(GlobalType.freeAozCoin, this.freeAozCoin);
        map.put(GlobalType.gmAozCoin, this.gmAozCoin);
        return map;
    }
    
    public int getGmtag() {
        return gmtag;
    }

    public void setGmtag(int gmtag) {
        this.gmtag = gmtag;
    }

    public DestroyIosState getDestroyIosState() {
        return destroyIosState;
    }

    public void setDestroyIosState(DestroyIosState destroyIosState) {
        this.destroyIosState = destroyIosState;
    }

    public Integer getDestroyIosTime() {
        return destroyIosState == DestroyIosState.WaitDestroy ? destroyIosTime : null;
    }

    public void setDestroyIosTime(int destroyIosTime) {
        this.destroyIosTime = destroyIosTime;
    }

    public boolean isDestroyIos() {
        return destroyIosState == DestroyIosState.FinishDestroy;
    }

    public boolean isCamelAppgalleryRegister() {
        return StringUtils.equals(registerChannel, ChannelUtil.camel_appgallery);
    }

    public boolean isCamelAppgalleryLogin() {
        return StringUtils.equals(loginChannel, ChannelUtil.camel_appgallery);
    }

    public boolean isGooglePurchaseOrder() {
        return isDev() || this.loginChannel.equals("camel_google");
    }

    public boolean isVNGoogleClient() {
        return StringUtils.equals(loginChannel, ChannelUtil.camel_google_vn);
    }

}
