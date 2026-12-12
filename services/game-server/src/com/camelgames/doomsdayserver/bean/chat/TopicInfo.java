package com.camelgames.doomsdayserver.bean.chat;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.SortComparator;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.FighterShareInfo;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TitanShareInfo;
import com.camelgames.doomsdayserver.bean.TitanSkin;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HeroConf;
import com.camelgames.doomsdayserver.configs.HeroConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliBattleShareReportSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuildingShare;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroActiveSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareGiveFlower;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareHero;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSharePowerAssess;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareTitan;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareTitanSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareUnrivaledMonthly;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareUraniumWishCard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarReplay;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewShareBigHit;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewShareTeam;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.msgpack.util.json.JSONUnpacker;

import java.io.ByteArrayInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;

@CacheAnnotation(prefix = "topic_i", timeout = 3600)
public class TopicInfo extends ChatBasic {

    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "topic_info";

    private List<Long> likes = Lists.newArrayList(); // like列表
    private List<Long> unlikes = Lists.newArrayList(); // unlike列表
    private Map<Integer, Integer> gifts = Maps.newHashMap(); // 赠送的道具数量
    private List<Long> comments = Lists.newArrayList();
    private long titleId;
    private boolean share; // 分享到世界频道
    private int lastCommentTime;
    private boolean onlySender = false; // 发的玩家可以发出去，其他玩家收不到
    private long drawId = 0L;
    private long battleReport = 0L;
    private long alliBattleReport = BattleReport.NO_REPORT;
    private ViewAlliBattleShareReportSimple alliBattleReportSimple;
    private boolean ticker = false;
    
    private int equipGid;
    private int equipLevel;
    private int equipExcellentGid;
    private int equipExcellentValue;
    private int equipStrengthLvl = -1;
    private List<Integer> diamonds = Lists.newArrayList();

    private int heroGid;
    private int heroStar;

    private int cityWarPoint = -1;
    private int presidentPackageId;
    private String titan = "";
    private String shareHeroStr = "";
    private String v1 = "";
    private String team;
    private String bigHit;
    private int type;

    private int assessedPower = 0;
    private String partPower = "";
    private String buildingPower = "";
    private String equipPower = "";
    private String titanPower = "";
    private String zombiePower = "";
    private String heroPower = "";
    private String fighterPower = "";

    private int emojiGid = 0;

    private String decorateBuilding = "";
    private String decorateDock = "";
    private String fighter = "";

    private String giveFlower = "";

    /**
     * 堡垒录像分享
     */
    private long survivalShareId = -1;
    private int unrivaledMonthlyScore = -1;

    private static class ShareBigHit {
        public long userId;
        public int hitMojo;
    }

    private static final TypeReference<ShareBigHit> shareBigHitType = new TypeReference<ShareBigHit>() {
    };

    private static class ShareTeam {
        public String teamName;
        public long teamId;
        public int limitColor;
        public int limitLv;
        public List<String> colorAndLvs = Lists.newArrayList();//color,lv,color,lv
        public long actId;
    }

    private static final TypeReference<ShareTeam> shareTeamType = new TypeReference<ShareTeam>() {
    };

    private static class ShareUraniumWishCard {
        public long userId;
        public int count;
    }

    private static final TypeReference<ShareUraniumWishCard> shareUraniumWishCard = new TypeReference<ShareUraniumWishCard>() {
    };

    private static class ShareTitan {
        public String name;
        public int gid;
        public int type;
        public int xp;
        public int advanceLevel;
        public int advanceStage;
        public int power;
        public int equipGid; // 分享单件装备
        public List<Integer> skills = Lists.newArrayList();//gid,lv,active
        public List<Integer> equipsList = Lists.newArrayList();
        public List<Integer> equipPartsList = Lists.newArrayList();
        public List<Integer> equipSkillList = Lists.newArrayList();
        public List<Integer> effects = Lists.newArrayList();
    }

    private static final TypeReference<ShareTitan> shareTitanType = new TypeReference<ShareTitan>() {
    };

    private static class ShareDecorateBuilding {
        public int gid;
        public int level;
    }

    private static final TypeReference<ShareDecorateBuilding> shareDecorateBuilding = new TypeReference<ShareDecorateBuilding>() {};
    
    private static class ShareTitanSkin{
        public String name;
        public int gid; 
        public int type; 
        public int xp;
        public int advanceLevel;
        public int advanceStage;
        public int power;
        public List<Integer> skills = Lists.newArrayList();//gid,lv,active
        public int skinGid;
        public int skinLevel;
        public int equipGid;
        public int skinTotalStar;
        public List<Integer> equipsList = Lists.newArrayList();
        public List<Integer> equipPartsList = Lists.newArrayList();
        public List<Integer> equipSkillList = Lists.newArrayList();
        public List<Integer> effects = Lists.newArrayList();
    }
    
    private static final TypeReference<ShareTitanSkin> shareTitanSkinType = new TypeReference<ShareTitanSkin>() {
    };

    private static class ShareHero {
        public int heroGid;
        public int star;
        public int stage;
        public int level;
        public String activeSkill;
        public List<Integer> skills = Lists.newArrayList();// gid,level,xp;gid,level,xp...
        public List<String> superAttributes = Lists.newArrayList();
        public int heroSkinGid;
        public int heroSkinRank;
        public List<String> heroSkins = Lists.newArrayList();
    }
    
    private static final TypeReference<ShareHero> shareHeroType = new TypeReference<ShareHero>() {};

    private static class ShareFighter {
        public int gid;
        public int number;
        public String name;
        public int advance;
        public int advanceNum;
        public int level;
        public int xp;
        public int power;
        public int skinGid;
        public int skinLevel;
        public List<String> skill;
    }

    private static final TypeReference<ShareFighter> shareFighter = new TypeReference<ShareFighter>() {
    };
    
    
	@Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.likes = GameUtility.convertStringToList(rs.getString("likes"), Long.class);
        this.unlikes = GameUtility.convertStringToList(rs.getString("unlikes"), Long.class);
        this.gifts = GameUtility.parseTypeCountStringToMap(rs.getString("gifts"));
        this.comments = GameUtility.convertStringToList(rs.getString("comments"), Long.class);
        this.titleId = rs.getLong("title_id");
        this.share = rs.getBoolean("share");
        this.lastCommentTime = rs.getInt("last_comment_time");
        this.onlySender = rs.getBoolean("only_sender");
        this.drawId = rs.getLong("draw_id");
        this.battleReport = rs.getLong("battle_report");
        this.alliBattleReport = rs.getLong("alli_battle_report");
        try {
            String tempStr = rs.getString("alli_battle_report_info");
            if (!Strings.isNullOrEmpty(tempStr)) {
                JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(tempStr.getBytes()));
                this.alliBattleReportSimple = unpacker.read(ViewAlliBattleShareReportSimple.class);
            }
        } catch (Exception e) {
            LoggerService.debug("parse AlliBattleShareReport failed", e);
        }
        this.ticker = rs.getBoolean("ticker");
        this.equipGid = rs.getInt("equip_gid");
        this.equipLevel = rs.getInt("equip_level");
        this.equipExcellentGid = rs.getInt("equip_excellent_gid");
        this.equipExcellentValue = rs.getInt("equip_excellent_value");
        this.equipStrengthLvl = rs.getInt("equip_strength_lvl");
        this.heroGid = rs.getInt("hero_gid");
        this.heroStar = rs.getInt("hero_star");
        this.cityWarPoint = rs.getInt("city_war_point");
        this.presidentPackageId = rs.getInt("president_package_id");
        this.titan = rs.getString("titan");
        this.team = rs.getString("team");
        this.bigHit = rs.getString("bighit");
        this.shareHeroStr = rs.getString("share_hero");
        this.v1 = rs.getString("v1");
        this.diamonds = GameUtility.convertStringToList(rs.getString("diamonds"), Integer.class);

        this.assessedPower = rs.getInt("assessed_power");
        this.partPower = rs.getString("part_power");
        this.buildingPower = rs.getString("building_power");
        this.equipPower = rs.getString("equip_power");
        this.titanPower = rs.getString("titan_power");
        this.zombiePower = rs.getString("zombie_power");
        this.heroPower = rs.getString("hero_power");
        this.fighterPower = rs.getString("fighter_power");
        this.emojiGid = rs.getInt("emoji");
        this.decorateBuilding = rs.getString("deco_building");
        this.decorateDock = rs.getString("deco_dock");
        this.fighter = rs.getString("fighter");
        this.giveFlower = rs.getString("give_flower");
        this.type = rs.getInt("type");
        this.survivalShareId = rs.getLong("sur_share_id");
        this.unrivaledMonthlyScore = rs.getInt("unrivaled_monthly_score");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "send_time", "likes", "unlikes", "gifts", "comments", "title_id", "text_id", "share", "last_comment_time", "only_sender", "draw_id", "battle_report",
                "alli_battle_report", "alli_battle_report_info", "ticker", "equip_gid", "equip_level", "equip_excellent_gid", "equip_excellent_value", "equip_strength_lvl", "hero_gid", "hero_star",
                "city_war_point", "president_package_id", "titan", "team", "share_hero", "v1", "diamonds", "bighit",
                "assessed_power", "part_power", "building_power", "equip_power", "titan_power", "zombie_power", "hero_power", "fighter_power", "emoji", "deco_building", "deco_dock", "fighter", "give_flower",
                "type", "sur_share_id", "unrivaled_monthly_score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.sendTime, GameUtility.convertListToString(this.likes), GameUtility.convertListToString(this.unlikes), GameUtility.parseTypeCountMapToString(
                this.gifts), GameUtility.convertListToString(this.comments), this.titleId, this.textId, this.share, this.lastCommentTime, this.onlySender, this.drawId, this.battleReport,
                this.alliBattleReport, this.alliBattleReportSimple == null ? null : this.alliBattleReportSimple.toString(), this.ticker,
                this.equipGid, this.equipLevel, this.equipExcellentGid,
                this.equipExcellentValue, this.equipStrengthLvl, this.heroGid, heroStar, this.cityWarPoint, this.presidentPackageId, this.titan,
                this.team, this.shareHeroStr, this.v1,
                GameUtility.convertListToString(diamonds), this.bigHit,
                assessedPower, partPower, buildingPower, equipPower, titanPower, zombiePower, heroPower, fighterPower, emojiGid, decorateBuilding, decorateDock, fighter, giveFlower,
                type, survivalShareId, unrivaledMonthlyScore };
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public List<Long> getLikes() {
        return likes;
    }

    public void setLikes(List<Long> likes) {
        this.likes = likes;
    }

    public List<Long> getUnlikes() {
        return unlikes;
    }

    public void setUnlikes(List<Long> unlikes) {
        this.unlikes = unlikes;
    }

    public Map<Integer, Integer> getGifts() {
        return gifts;
    }

    public void setGifts(Map<Integer, Integer> gifts) {
        this.gifts = gifts;
    }

    public List<Long> getComments() {
        return comments;
    }

    public void setComments(List<Long> comments) {
        this.comments = comments;
    }

    public boolean isShare() {
        return share;
    }

    public void setShare(boolean share) {
        this.share = share;
    }

    public int getGift(GlobalType item) {
        return this.gifts.containsKey(item.id()) ? this.gifts.get(item.id()) : 0;
    }

    public void addGift(GlobalType item, int num) {
        int count = num;
        if (this.gifts.containsKey(item.id()))
            count += this.gifts.get(item.id());
        this.gifts.put(item.id(), count);
    }

    public int getLastCommentTime() {
        return lastCommentTime;
    }

    public void setLastCommentTime(int lastCommentTime) {
        this.lastCommentTime = lastCommentTime;
    }

    public long getTitleId() {
        return titleId;
    }

    public void setTitleId(long titleId) {
        this.titleId = titleId;
    }

    public List<Long> getMax3Comments() {
        SortedSet<Long> sortComments = new TreeSet<Long>(SortComparator.desc(Long.class));
        sortComments.addAll(comments);

        List<Long> newComments = Lists.newArrayList();
        for (long comment : sortComments) {
            if (newComments.size() > 3)
                break;
            newComments.add(comment);
        }
        return newComments;
    }

    public int getCommentNum() {
        return this.comments.size();
    }

    public boolean isOnlySender() {
        return onlySender;
    }

    public void setOnlySender(boolean onlySender) {
        this.onlySender = onlySender;
    }

    public long getDrawId() {
        return drawId;
    }

    public void setDrawId(long drawId) {
        this.drawId = drawId;
    }

    public long getBattleReport() {
        return battleReport;
    }

    public void setBattleReport(long battleReport) {
        this.battleReport = battleReport;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getAlliBattleReport() {
        return alliBattleReport;
    }

    public TopicInfo setAlliBattleReport(long alliBattleReport) {
        this.alliBattleReport = alliBattleReport;
        return this;
    }

    public ViewAlliBattleShareReportSimple getAlliBattleReportSimple() {
        return alliBattleReportSimple;
    }

    public TopicInfo setAlliBattleReportSimple(ViewAlliBattleShareReportSimple alliBattleReportSimple) {
        this.alliBattleReportSimple = alliBattleReportSimple;
        return this;
    }

    public boolean isTicker() {
        return ticker;
    }

    public void setTicker(boolean ticker) {
        this.ticker = ticker;
    }
    
    public int getEquipGid() {
        return equipGid;
    }

    public int getEquipLevel() {
        return equipLevel;
    }

    public void setEquipGid(int equipGid) {
        this.equipGid = equipGid;
    }

    public void setEquipLevel(int equipLevel) {
        this.equipLevel = equipLevel;
    }

    public int getEquipExcellentGid() {
        return equipExcellentGid;
    }

    public void setEquipExcellentGid(int equipExcellentGid) {
        this.equipExcellentGid = equipExcellentGid;
    }

    public int getEquipExcellentValue() {
        return equipExcellentValue;
    }

    public void setEquipExcellentValue(int equipExcellentValue) {
        this.equipExcellentValue = equipExcellentValue;
    }

    public int getEquipStrengthLvl() {
        return equipStrengthLvl;
    }

    public void setEquipStrengthLvl(int equipStrengthLvl) {
        this.equipStrengthLvl = equipStrengthLvl;
    }
    
    public int getHeroGid() {
        return heroGid;
    }

    public void setHeroGid(int heroGid) {
        this.heroGid = heroGid;
    }

    public int getHeroStar() {
        return heroStar;
    }

    public void setHeroStar(int heroStar) {
        this.heroStar = heroStar;
    }

    public int getCityWarPoint() {
        return cityWarPoint;
    }

    public void setCityWarPoint(int cityWarPoint) {
        this.cityWarPoint = cityWarPoint;
    }

    public int getPresidentPackageId() {
        return presidentPackageId;
    }

    public void setPresidentPackageId(int presidentPackageId) {
        this.presidentPackageId = presidentPackageId;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public String getTitan() {
        return titan;
    }

    public void setTitan(String titan) {
        this.titan = titan;
    }

    public String getShareHeroStr() {
	    return shareHeroStr;
	}
	
	public String getV1() {
	    return v1;
	}
	
	public void setV1(String v1) {
        this.v1 = v1;
    }

    public void setDiamonds(List<Integer> diamonds) {
        this.diamonds = diamonds;
    }

    public List<Integer> getDiamonds() {
        return diamonds;
    }

    public int getEmojiGid() {
        return emojiGid;
    }

    public void setEmojiGid(int emojiGid) {
        this.emojiGid = emojiGid;
    }

    public String getDecorateBuilding() {
        return decorateBuilding;
    }

    public String getFighter() {
        return fighter;
    }

    public void setFighter(String fighter) {
        this.fighter = fighter;
    }

    public String getGiveFlower() {
        return giveFlower;
    }

    public void setGiveFlower(String giveFlower) {
        this.giveFlower = giveFlower;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public void setDecorateBuilding(List<ViewDecorateBuilding> viewDecorateBuildings) {
        List<ShareDecorateBuilding> buildings = Lists.newArrayList();
        for (ViewDecorateBuilding view : viewDecorateBuildings) {
            ShareDecorateBuilding building = new ShareDecorateBuilding();
            building.gid = view.gid;
            building.level = view.level;
            buildings.add(building);
        }
        this.decorateBuilding = JSON.toJSONString(buildings);
    }

    public String getDecorateDock() {
        return decorateDock;
    }

    public void setDecorateDock(List<ViewDecorateBuilding> viewDecorateDocks) {
        List<ShareDecorateBuilding> docks = Lists.newArrayList();
        for (ViewDecorateBuilding view : viewDecorateDocks) {
            ShareDecorateBuilding building = new ShareDecorateBuilding();
            building.gid = view.gid;
            building.level = view.level;
            docks.add(building);
        }
        this.decorateDock = JSON.toJSONString(docks);
    }

    public String getBigHit() {
        return bigHit;
    }

    public void setBigHit(String bigHit) {
        this.bigHit = bigHit;
    }

    public void setShareTeamInfo(String name, long teamId, int limitColor, int limitLv, List<String> colorAndLvs, long actId) {
        ShareTeam shareTeam = new ShareTeam();
        shareTeam.teamName = name;
        shareTeam.teamId = teamId;
        shareTeam.limitColor = limitColor;
        shareTeam.limitLv = limitLv;
        shareTeam.colorAndLvs = colorAndLvs;
        shareTeam.actId = actId;
        this.team = JSON.toJSONString(shareTeam);
    }

    public ViewShareTeam getShareTeam() {
        ShareTeam shareTeam = JSON.parseObject(this.team, shareTeamType);
        ViewShareTeam view = new ViewShareTeam();
        view.name = shareTeam.teamName;
        view.teamId = shareTeam.teamId;
        view.limitColor = shareTeam.limitColor;
        view.limitLv = shareTeam.limitLv;
        view.colorAndLvs = shareTeam.colorAndLvs;
        view.actId = shareTeam.actId;
        return view;
    }

    public void setShareUraniumWishCard(UserInfo user, int count) {
        ShareUraniumWishCard shareWishCard = new ShareUraniumWishCard();
        shareWishCard.userId = user.getId();
        shareWishCard.count = count;
        this.type = GameEnums.ViewChatType.UraniumWishCard.id();
        this.v1 = JSON.toJSONString(shareWishCard);
    }

    public ViewShareUraniumWishCard getShareUraniumWishCard() {
        ShareUraniumWishCard shareWishCard = JSON.parseObject(this.v1, shareUraniumWishCard);
        ViewShareUraniumWishCard view = new ViewShareUraniumWishCard();
        view.userId = shareWishCard.userId;
        view.count = shareWishCard.count;
        return view;
    }

    public void setShareBigHit(UserInfo user, int hitMojo) {
        ShareBigHit shareBigHit = new ShareBigHit();
        shareBigHit.userId = user.getId();
        shareBigHit.hitMojo = hitMojo;
        this.bigHit = JSON.toJSONString(shareBigHit);
    }

    public ViewShareBigHit getShareBigHit() {
        ShareBigHit shareBigHit = JSON.parseObject(this.bigHit, shareBigHitType);
        ViewShareBigHit view = new ViewShareBigHit();
        view.userId = shareBigHit.userId;
        view.hitMojo = shareBigHit.hitMojo;
        return view;
    }

    public int getAssessedPower() {
        return assessedPower;
    }

    public String getPartPower() {
        return partPower;
    }

    public void setShareTitanInfo(String name, int gid, int type, int xp, int advanceLevel, int advanceStage, int power, List<Integer> skills) {
    	ShareTitan shareTitan = new ShareTitan();
    	shareTitan.name = name;
    	shareTitan.gid = gid;
    	shareTitan.type = type;
    	shareTitan.xp = xp;
    	shareTitan.advanceLevel = advanceLevel;
    	shareTitan.advanceStage = advanceStage;
    	shareTitan.power = power;
    	shareTitan.skills = skills;
    	this.titan = JSON.toJSONString(shareTitan);
    }

    public void setShareTitanInfo(TitanShareInfo titanShareInfo) {
        ShareTitan shareTitan = new ShareTitan();
        Titan titan = titanShareInfo.getTitan();
        shareTitan.name = titan.getName();
        shareTitan.gid = titan.getGid();
        shareTitan.type = titan.getType();
        shareTitan.xp = titan.getXp();
        shareTitan.advanceLevel = titan.getAdvanceLevel();
        shareTitan.advanceStage = titan.getAdvanceStage();
        shareTitan.power = titanShareInfo.titanPower();
        shareTitan.equipGid = titanShareInfo.getEquipGid();
        shareTitan.skills = titanShareInfo.shareTitanSkillsList();
        shareTitan.equipsList = titanShareInfo.shareTitanEquipsList();
        shareTitan.equipPartsList = titanShareInfo.shareTitanEquipPartsList();
        shareTitan.equipSkillList = titanShareInfo.shareTitanEquipSkillList();
        shareTitan.effects = titanShareInfo.titanEffects();
        this.titan = JSON.toJSONString(shareTitan);
    }
    
    public ViewShareTitan getShareTitan() {
    	ShareTitan shareTitan = JSON.parseObject(this.titan, shareTitanType);
    	ViewShareTitan view = new ViewShareTitan();
    	view.name = shareTitan.name;
    	view.gid = shareTitan.gid;
    	view.type = shareTitan.type;
    	view.xp = shareTitan.xp;
    	view.advanceLevel = shareTitan.advanceLevel;
    	view.advanceStage = shareTitan.advanceStage;
    	view.power = shareTitan.power;
    	view.skills = shareTitan.skills;
    	view.equipGid = shareTitan.equipGid;
        view.equipsList = shareTitan.equipsList;
        view.equipPartsList = shareTitan.equipPartsList;
        view.equipSkillList = shareTitan.equipSkillList;
        view.effects = shareTitan.effects;
    	return view;
    }
    
    public void setShareTitanSkinInfo(String name, int gid, int type, int xp, int advanceLevel, int advanceStage, int power, List<Integer> skills, int skinGid, int skinLevel){
    	ShareTitanSkin shareTitan = new ShareTitanSkin();
    	shareTitan.name = name;
        shareTitan.gid = gid;
        shareTitan.type = type;
        shareTitan.xp = xp;
        shareTitan.advanceLevel = advanceLevel;
        shareTitan.advanceStage = advanceStage;
        shareTitan.power = power;
        shareTitan.skills = skills;
        shareTitan.skinGid = skinGid;
        shareTitan.skinLevel = skinLevel;
    	this.v1 = JSON.toJSONString(shareTitan);
    }
    
    public void setShareTitanSkinInfo(TitanShareInfo titanShareInfo){
        ShareTitanSkin shareTitan = new ShareTitanSkin();
        Titan titan = titanShareInfo.getTitan();
        TitanSkin titanSkin = titanShareInfo.getTitanSkin();
        shareTitan.name = titan.getName();
        shareTitan.gid = titan.getGid();
        shareTitan.type = titan.getType();
        shareTitan.xp = titan.getXp();
        shareTitan.advanceLevel = titan.getAdvanceLevel();
        shareTitan.advanceStage = titan.getAdvanceStage();
        shareTitan.power = titanShareInfo.titanPower();
        shareTitan.skills = titanShareInfo.shareTitanSkillsList();
        shareTitan.skinGid = titanSkin == null ? 0 : titanSkin.getGid();
        shareTitan.skinLevel = titanSkin == null ? 0 : titanSkin.getLevel();
        shareTitan.equipGid = titanShareInfo.getEquipGid();
        shareTitan.equipsList = titanShareInfo.shareTitanEquipsList();
        shareTitan.equipPartsList = titanShareInfo.shareTitanEquipPartsList();
        shareTitan.equipSkillList = titanShareInfo.shareTitanEquipSkillList();
        shareTitan.skinTotalStar = titanShareInfo.getSkinTotalStar();
        shareTitan.effects = titanShareInfo.titanEffects();
        this.v1 = JSON.toJSONString(shareTitan);
    }
    
    public ViewShareTitanSkin getShareTitanSkin() {
    	ShareTitanSkin shareTitanSkin = JSON.parseObject(this.v1, shareTitanSkinType);
    	ViewShareTitanSkin view = new ViewShareTitanSkin();
    	view.name = shareTitanSkin.name;
        view.gid = shareTitanSkin.gid;
        view.type = shareTitanSkin.type;
        view.xp = shareTitanSkin.xp;
        view.advanceLevel = shareTitanSkin.advanceLevel;
        view.advanceStage = shareTitanSkin.advanceStage;
        view.power = shareTitanSkin.power;
        view.skills = shareTitanSkin.skills;
        view.skinGid = shareTitanSkin.skinGid;
        view.skinLevel = shareTitanSkin.skinLevel;
        view.equipGid = shareTitanSkin.equipGid;
        view.equipsList = shareTitanSkin.equipsList;
        view.equipPartsList = shareTitanSkin.equipPartsList;
        view.equipSkillList = shareTitanSkin.equipSkillList;
        view.skinTotalStar = shareTitanSkin.skinTotalStar;
        view.effects = shareTitanSkin.effects;
    	return view;
    }
    
    public void setShareHero(ViewShareHero view) {
        ShareHero shareHero = new ShareHero();
        List<String> sa = new ArrayList<>();
        shareHero.heroGid = view.heroGid;
        shareHero.star = view.star;
        shareHero.stage = view.stage;
        shareHero.level = view.level;
        shareHero.activeSkill = view.activeSkill.toString();
        shareHero.skills = view.skills;
        for (int i = 0; i < view.superAttributes.size(); i++) sa.add(view.superAttributes.get(i).toString());
        shareHero.superAttributes = sa;
        if (view.wearSkinGid != null && view.wearSkinGidRank != null) {
            shareHero.heroSkinGid = view.wearSkinGid;
            shareHero.heroSkinRank = view.wearSkinGidRank;
        }
        List<String> sb = new ArrayList<>();
        for (int i = 0; i < view.heroSkins.size(); i++) sb.add(view.heroSkins.get(i).toString());
        shareHero.heroSkins = sb;
        this.shareHeroStr = JSON.toJSONString(shareHero);
    }
    
    public ViewShareHero getShareHero() {
        ViewShareHero view = new ViewShareHero();
        if (StringUtil.isNullOrTrimEmpty(this.shareHeroStr)) return null;
        ShareHero shareHero = null;
        try {
            shareHero = JSON.parseObject(this.shareHeroStr, shareHeroType);
        } catch (Exception e) {
            return null;
        }
        if (shareHero == null) {
            return null;
        }
        HeroConf heroConf = HeroConfManager.instance.getHeroConf(shareHero.heroGid);
        if (heroConf.getRank() < 3) return null;
        ViewHeroActiveSkill activeSkill = new ViewHeroActiveSkill();
        List<ViewSuperAttribute> attributes = new ArrayList<>();
        activeSkill.extractFromJSONString(shareHero.activeSkill);
        view.heroGid = shareHero.heroGid;
        view.star = shareHero.star;
        view.stage = shareHero.stage;
        view.level = shareHero.level;
        view.activeSkill = activeSkill;
        view.skills = shareHero.skills;
        for (int i = 0; i < shareHero.superAttributes.size(); i++) {
            ViewSuperAttribute v = new ViewSuperAttribute();
            v.extractFromJSONString(shareHero.superAttributes.get(i));
            attributes.add(v);
        }
        view.superAttributes = attributes;
        if (shareHero.heroSkinGid > 0) {
            view.wearSkinGid = shareHero.heroSkinGid;
            view.wearSkinGidRank = shareHero.heroSkinRank;
        }
        List<ViewHeroSkin> heroSkins = new ArrayList<>();
        for (int i = 0; i < shareHero.heroSkins.size(); i++) {
            ViewHeroSkin v = new ViewHeroSkin();
            v.extractFromJSONString(shareHero.heroSkins.get(i));
            heroSkins.add(v);
        }
        view.heroSkins = heroSkins;
        return view;
    }

    public void setPowerAssessShare(ViewSharePowerAssess view) {
        this.assessedPower = view.assessedPower;
        this.partPower = String.join(",", view.partPower);
        this.buildingPower = GameUtility.convertListToString(view.buildingPower);
        this.equipPower = GameUtility.convertListToString(view.equipPower);
        this.titanPower = GameUtility.convertListToString(view.titanPower);
        this.zombiePower = GameUtility.convertListToString(view.zombiePower);
        this.heroPower = GameUtility.convertListToString(view.heroPower);
        this.fighterPower = GameUtility.convertListToString(view.fighterPower);
    }

    public ViewSharePowerAssess getPowerAssessShare() {
        ViewSharePowerAssess view = new ViewSharePowerAssess();
        view.assessedPower = assessedPower;
        view.partPower = new ArrayList<String>(Arrays.asList(partPower.split(",")));
        view.buildingPower = GameUtility.convertStringToList(buildingPower, Integer.class);
        view.equipPower = GameUtility.convertStringToList(equipPower, Integer.class);
        view.titanPower = GameUtility.convertStringToList(titanPower, Integer.class);
        view.zombiePower = GameUtility.convertStringToList(zombiePower, Integer.class);
        view.heroPower = GameUtility.convertStringToList(heroPower, Integer.class);
        view.fighterPower = GameUtility.convertStringToList(fighterPower, Integer.class);
        return view;
    }
    public ViewDecorateBuildingShare getShareDecorateBuilding() {
        List<ShareDecorateBuilding> buildings = JSON.parseArray(this.decorateBuilding, ShareDecorateBuilding.class);
        List<ViewDecorateBuilding> views = Lists.newArrayList();
        for (ShareDecorateBuilding building : buildings) {
            ViewDecorateBuilding view = new ViewDecorateBuilding();
            view.gid = building.gid;
            view.level = building.level;
            views.add(view);
        }
        ViewDecorateBuildingShare view = new ViewDecorateBuildingShare();
        view.viewDecorateBuildingList = views;
        return view;
    }
    public ViewDecorateBuildingShare getShareDecorateDock() {
        List<ShareDecorateBuilding> buildings = JSON.parseArray(this.decorateDock, ShareDecorateBuilding.class);
        List<ViewDecorateBuilding> views = Lists.newArrayList();
        for (ShareDecorateBuilding building : buildings) {
            ViewDecorateBuilding view = new ViewDecorateBuilding();
            view.gid = building.gid;
            view.level = building.level;
            views.add(view);
        }
        ViewDecorateBuildingShare view = new ViewDecorateBuildingShare();
        view.viewDecorateBuildingList = views;
        return view;
    }

    public void setShareFighterInfo(FighterShareInfo fighterShareInfo) {
        ShareFighter shareFighter = new ShareFighter();
        Fighter fighter = fighterShareInfo.getFighter();
        shareFighter.gid = fighter.getGid();
        shareFighter.number = fighter.getNumber();
        shareFighter.level = fighter.getLevel();
        shareFighter.xp = fighter.getXp();
        shareFighter.advance = fighter.getAdvance();
        shareFighter.advanceNum = fighter.getAdvanceNum();
        shareFighter.name = fighter.getName();
        shareFighter.power = fighterShareInfo.getFighterPower();
        shareFighter.skinGid = fighter.getWearSkinGid();
        if (fighterShareInfo.getFighterSkin() != null) {
            shareFighter.skinLevel = fighterShareInfo.getFighterSkin().getLevel();
        }
        List<String> sf = Lists.newArrayList();
        List<ViewFighterSkill> view = fighterShareInfo.getFighterSkill();
        for (ViewFighterSkill viewFighterSkill : view) {
            if (FighterService.instance.checkFighterSkillStage(fighter, viewFighterSkill.gid)) {
                sf.add(viewFighterSkill.toString());
            }
        }
        shareFighter.skill = sf;
        this.fighter = JSON.toJSONString(shareFighter);
    }

    public ViewShareFighter getShareFighter() {
        ShareFighter m = null;
        try {
            m = JSON.parseObject(this.fighter, shareFighter);
        } catch (Exception e) {
            return null;
        }
        if (m == null) {
            return null;
        }
        ViewShareFighter view = new ViewShareFighter();
        view.gid = m.gid;
        view.number = m.number;
        view.level = m.level;
        view.xp = m.xp;
        view.advance = m.advance;
        view.advanceNum = m.advanceNum;
        view.name = m.name;
        view.power = m.power;
        view.skinGid = m.skinGid;
        view.skinLevel = m.skinLevel;
        List<ViewFighterSkill> skill = Lists.newArrayList();
        for (String s : m.skill) {
            ViewFighterSkill v = new ViewFighterSkill();
            v.extractFromJSONString(s);
            skill.add(v);
        }
        view.skill = skill;
        return view;
    }

    private static class ShareGiveFlower {
        public long score;
        public int rank;
    }

    private static final TypeReference<ShareGiveFlower> shareGiveFlower = new TypeReference<ShareGiveFlower>() {
    };

    public void setShareGiveFlower(ViewShareGiveFlower viewShareGiveFlower) {
        ShareGiveFlower share = new ShareGiveFlower();
        share.score = viewShareGiveFlower.score;
        share.rank = viewShareGiveFlower.rank;
        this.giveFlower = JSON.toJSONString(share);
    }

    public ViewShareGiveFlower getViewShareGiveFlower() {
        ShareGiveFlower m = null;
        try {
            m = JSON.parseObject(this.giveFlower, shareGiveFlower);
        } catch (Exception e) {
            return null;
        }
        if (m == null) {
            return null;
        }
        ViewShareGiveFlower view = new ViewShareGiveFlower();
        view.score = m.score;
        view.rank = m.rank;
        return view;
    }

    public long getSurvivalShareId() {
        return survivalShareId;
    }

    public void setSurvivalShareId(long survivalShareId) {
        this.survivalShareId = survivalShareId;
    }

    public int getUnrivaledMonthlyScore() {
        return unrivaledMonthlyScore;
    }

    public void setUnrivaledMonthlyScore(int unrivaledMonthlyScore) {
        this.unrivaledMonthlyScore = unrivaledMonthlyScore;
    }

    public ViewShareUnrivaledMonthly getViewUnrivaledMonthly() {
        ViewShareUnrivaledMonthly view = new ViewShareUnrivaledMonthly();
        view.score = unrivaledMonthlyScore;
        return view;
    }

    public ViewSurvivalWarReplay getSurvivalReplay() {
        ViewSurvivalWarReplay ext = new ViewSurvivalWarReplay();
        TopicSurvivalShare share = ChatService.instance.findShare(survivalShareId);
        ext.warId = share.getSurvivalWarId();
        ext.alli = share.getSurvivalAlli();
        ext.seasonIdx = share.getSurvivalSeason();
        ext.loopIdx = share.getSurvivalLoop();
        ext.rank = share.getSurvivalRank();
        return ext;
    }
}
