package com.camelgames.doomsdayserver.bean.chat;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ViewChatType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.FighterShareInfo;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TitanShareInfo;
import com.camelgames.doomsdayserver.bean.TitanSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliBattleShareReportSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuildingShare;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepareSkillChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighterSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroActiveSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareCrossMine;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareGiveFlower;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareHero;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSharePowerAssess;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSharePvpRally;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareSurvivalNodePos;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareTitan;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareTitanSkin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareUnrivaledMonthly;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareUraniumWishCard;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareValleyNodePos;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperAttribute;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarReplay;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewShareBigHit;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.ViewShareTeam;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import org.msgpack.util.json.JSONUnpacker;

import java.io.ByteArrayInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@CacheAnnotation(prefix = "alliance_c", timeout = 3600)
public final class AllianceChat extends ChatBasic {

    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "alliance_chat";
    public static final long CrossKingdomWarAllianceId = -100;

    private long allianceId;

    private ViewChatType type = ViewChatType.Message;

    private long atUserId;

    private ViewAlliBattleShareReportSimple alliBattleReportSimple;

    private long alliSkillChief;
    private int alliSkillGid;
    private int alliSkillLevel;
    private int targetGid;

    private int summonMonsterGid;
    private int summonMonsterLevel;
    private long summonMonsterNode;
    private String alliSkillKickUser = "";
    private String sharePos = "";
    private int shareX;
    private int shareY;
    private int shareGid;
    private int shareServerId;
    
    private String dismissName = "";
    private int dismissX;
    private int dismissY;

    private int equipGid;
    private int equipLevel;
    
    private int equipExcellentGid;
    private int equipExcellentValue;
    private int equipStrengthLvl = -1;
    private List<Integer> diamonds = Lists.newArrayList();
    
    private int heroGid;
    private int heroStar;
    
    private int alliBattleCommandType = 0;
    private String alliBattleCommandStr1 = "";
    private int gif;
    private int cityWarPoint = -1;

    private String v1 = "";
    private String v2 = "";
    private String v3 = "";
    private String v4 = "";
    private String v5 = "";
    private String shareHeroStr = "";
    
    private long shareTroopId = 0;
    private boolean isCrossWar = false;
    
    private int assessedPower = 0;
    private String partPower = "";
    private String buildingPower = "";
    private String equipPower = "";
    private String titanPower = "";
    private String zombiePower = "";
    private String heroPower = "";
    private String fighterPower = "";
    
    private int emojiGid;

    private long survivalShareId = -1;

    private int unrivaledMonthlyScore = -1;

    private static class ShareDecorateBuilding {
        public Long id;
        public int gid;
        public int level;
    }

    private static final TypeReference<ShareDecorateBuilding> shareDecorateBuilding = new TypeReference<ShareDecorateBuilding>() {};
    
    private static class ShareCrossMine {
        public int level;

        public long nodeId;

        public String desc;

        public int miningCount;
    }

    private static final TypeReference<ShareCrossMine> shareCrossMineType = new TypeReference<ShareCrossMine>() {
    };

    private static class ShareBigHit {
        public long userId;
        public int hitMojo;
    }

    private static final TypeReference<ShareBigHit> shareBigHitType = new TypeReference<ShareBigHit>() {
    };

    private static class ShareUraniumWishCard {
        public long userId;
        public int count;
    }

    private static final TypeReference<ShareUraniumWishCard> shareUraniumWishCard = new TypeReference<ShareUraniumWishCard>() {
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

    private static class ShareTitan {
        public String name;
        public int gid;
        public int type;
        public int xp;
        public int advanceLevel;
        public int advanceStage;
        public int power;
        public int equipGid;
        public List<Integer> skills = Lists.newArrayList();//gid,lv,active
        public List<Integer> equipsList = Lists.newArrayList();
        public List<Integer> equipPartsList = Lists.newArrayList();
        public List<Integer> equipSkillList = Lists.newArrayList();
        public List<Integer> effects = Lists.newArrayList();
    }
    
    private static final TypeReference<ShareTitan> shareTitanType = new TypeReference<ShareTitan>() {
    };
    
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
        public List<Integer> skills = Lists.newArrayList(); // gid,level,xp;gid,level,xp... 
        public List<String> superAttributes = Lists.newArrayList();
        public int heroSkinGid;
        public int heroSkinRank;
        public List<String> heroSkins = Lists.newArrayList();
    }
    
    private static final TypeReference<ShareHero> shareHeroType = new TypeReference<ShareHero>() {};
    
    private static class ShareValleyNodePos {
        public int serverId;

        public int nodeId;

        public String allianceShortName;
        
        public int spy;
        
        public long warId;

        public long shareAlliId;
    }

    private static final TypeReference<ShareValleyNodePos> shareValleyNodePosType = new TypeReference<ShareValleyNodePos>() {
    };

    private static class ShareTkNodePos {
        public int serverId;

        public int nodeId;

        public String allianceShortName;

        public int spy;

        public long warId;
    }

    private static final TypeReference<ShareValleyNodePos> shareTkNodePosType = new TypeReference<ShareValleyNodePos>() {
    };
    
    private static class ShareSurvivalNodePos {
        public int serverId;

        public int nodeId;

        public String allianceShortName;
        
        public int spy;
        
        public long warId;

        public long shareAlliId;
    }

    private static final TypeReference<ShareSurvivalNodePos> shareSurvivalNodePosType = new TypeReference<ShareSurvivalNodePos>() {
    };

    private static class ShareFighter {
        public int gid;
        public String name;
        public int number;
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
        this.allianceId = rs.getInt("alliance_id");
        this.type = IdEnum.get(ViewChatType.class, rs.getInt("type"));
        this.atUserId = rs.getLong("at_user_id");

        try {
            String tempStr = rs.getString("alli_battle_report_info");
            if (!Strings.isNullOrEmpty(tempStr)) {
                JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(tempStr.getBytes()));
                this.alliBattleReportSimple = unpacker.read(ViewAlliBattleShareReportSimple.class);
            }
        } catch (Exception e) {
            LoggerService.debug("parse AlliBattleShareReport failed", e);
        }
        this.alliSkillChief = rs.getLong("alli_skill_chief");
        this.alliSkillGid = rs.getInt("alli_skill_gid");
        this.alliSkillLevel = rs.getInt("alli_skill_level");
        this.targetGid = rs.getInt("target_gid");
        this.summonMonsterGid = rs.getInt("summon_monster_gid");
        this.summonMonsterLevel = rs.getInt("summon_monster_level");
        this.summonMonsterNode = rs.getLong("summon_monster_node");
        this.alliSkillKickUser = rs.getString("alli_skill_kick_user");
        this.sharePos = rs.getString("share_pos");
        this.shareX = rs.getInt("share_x");
        this.shareY = rs.getInt("share_y");
        this.shareGid = rs.getInt("share_gid");
        this.shareServerId = rs.getInt("share_server_id");
        this.equipGid = rs.getInt("equip_gid");
        this.equipLevel = rs.getInt("equip_level");

        this.dismissName = rs.getString("dismiss_name");
        this.dismissX = rs.getInt("dismiss_x");
        this.dismissY = rs.getInt("dismiss_y");
        
        this.equipExcellentGid = rs.getInt("equip_excellent_gid");
        this.equipExcellentValue = rs.getInt("equip_excellent_value");
        this.equipStrengthLvl = rs.getInt("equip_strength_lvl");
        
        this.heroGid = rs.getInt("hero_gid");
        this.heroStar = rs.getInt("hero_star");
        
        this.alliBattleCommandType = rs.getInt("abct");
        this.alliBattleCommandStr1 = rs.getString("abcs1");
        this.gif = rs.getInt("gif");
        this.cityWarPoint = rs.getInt("city_war_point");

        this.v1 = rs.getString("v1");
        this.v2 = rs.getString("v2");
        this.v3 = rs.getString("v3");
        this.v4 = rs.getString("v4");
        this.v5 = rs.getString("v5");
        this.shareHeroStr = rs.getString("share_hero");
        this.diamonds = GameUtility.convertStringToList(rs.getString("diamonds"), Integer.class);
        
        this.shareTroopId = rs.getLong("share_troop_id");
        this.isCrossWar = rs.getBoolean("is_cross_war");
        
        this.assessedPower = rs.getInt("assessed_power");
        this.partPower = rs.getString("part_power");
        this.buildingPower = rs.getString("building_power");
        this.equipPower = rs.getString("equip_power");
        this.titanPower = rs.getString("titan_power");
        this.zombiePower = rs.getString("zombie_power");
        this.heroPower = rs.getString("hero_power");
        this.fighterPower = rs.getString("fighter_power");
        this.emojiGid = rs.getInt("emoji");
        this.survivalShareId = rs.getLong("sur_share_id");
        this.unrivaledMonthlyScore = rs.getInt("unrivaled_monthly_score");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "type", "user_id", "send_time", "text_id", "at_user_id", "alli_battle_report_info", "alli_skill_chief", "alli_skill_gid", "alli_skill_level",
                "target_gid", "summon_monster_gid", "summon_monster_level", "summon_monster_node", "alli_skill_kick_user", "share_pos", "share_x", "share_y",
                "share_gid", "share_server_id", "equip_gid", "equip_level", "dismiss_name", "dismiss_x", "dismiss_y","equip_excellent_gid", "equip_excellent_value",
                "equip_strength_lvl", "hero_gid", "hero_star", "abct", "abcs1", "gif", "city_war_point", "v1", "v2", "v3", "v4", "v5", "share_hero", "diamonds", "share_troop_id", "is_cross_war",
                "assessed_power", "part_power", "building_power", "equip_power", "titan_power", "zombie_power", "hero_power", "fighter_power", "emoji", "sur_share_id", "unrivaled_monthly_score" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.type.id(), this.userId, this.sendTime, this.textId, this.atUserId, this.alliBattleReportSimple == null ? null
                : this.alliBattleReportSimple.toString(), this.alliSkillChief, this.alliSkillGid, this.alliSkillLevel, targetGid, this.summonMonsterGid, this.summonMonsterLevel,
                this.summonMonsterNode, this.alliSkillKickUser, this.sharePos, this.shareX, this.shareY, this.shareGid, this.shareServerId, this.equipGid,
                this.equipLevel, this.dismissName, this.dismissX, this.dismissY ,this.equipExcellentGid, this.equipExcellentValue, this.equipStrengthLvl
                , this.heroGid, this.heroStar, this.alliBattleCommandType, this.alliBattleCommandStr1, this.gif, this.cityWarPoint, this.v1, this.v2, this.v3,this.v4,this.v5, shareHeroStr,
                GameUtility.convertListToString(diamonds), shareTroopId, isCrossWar,
                assessedPower, partPower, buildingPower, equipPower, titanPower, zombiePower, heroPower, fighterPower, emojiGid, survivalShareId, unrivaledMonthlyScore };
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "alliance_id" };
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.allianceId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public ViewChatType getType() {
        return type;
    }

    public void setType(ViewChatType type) {
        this.type = type;
    }

    public long getAtUserId() {
        return atUserId;
    }

    public void setAtUserId(long atUserId) {
        this.atUserId = atUserId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public ViewAlliBattleShareReportSimple getAlliBattleReportSimple() {
        return alliBattleReportSimple;
    }

    public AllianceChat setAlliBattleReportSimple(ViewAlliBattleShareReportSimple alliBattleReportSimple) {
        this.alliBattleReportSimple = alliBattleReportSimple;
        return this;
    }

    public long getAlliSkillChief() {
        return alliSkillChief;
    }

    public int getAlliSkillGid() {
        return alliSkillGid;
    }

    public int getAlliSkillLevel() {
        return alliSkillLevel;
    }

    public AllianceChat setAlliSkillChief(long alliSkillChief) {
        this.alliSkillChief = alliSkillChief;
        return this;
    }

    public AllianceChat setAlliSkillGid(int alliSkillGid) {
        this.alliSkillGid = alliSkillGid;
        return this;
    }

    public AllianceChat setAlliSkillLevel(int alliSkillLevel) {
        this.alliSkillLevel = alliSkillLevel;
        return this;
    }

    public int getTargetGid() {
        return targetGid;
    }

    public void setTargetGid(int targetGid) {
        this.targetGid = targetGid;
    }

    public int getSummonMonsterGid() {
        return summonMonsterGid;
    }

    public long getSummonMonsterNode() {
        return summonMonsterNode;
    }

    public void setSummonMonsterGid(int summonMonsterGid) {
        this.summonMonsterGid = summonMonsterGid;
    }

    public void setSummonMonsterNode(long summonMonsterNode) {
        this.summonMonsterNode = summonMonsterNode;
    }

    public int getSummonMonsterLevel() {
        return summonMonsterLevel;
    }

    public void setSummonMonsterLevel(int summonMonsterLevel) {
        this.summonMonsterLevel = summonMonsterLevel;
    }

    public String getAlliSkillKickUser() {
        return alliSkillKickUser;
    }

    public void setAlliSkillKickUser(String alliSkillKickUser) {
        this.alliSkillKickUser = alliSkillKickUser;
    }

    public String getSharePos() {
        return sharePos;
    }

    public void setSharePos(String sharePos) {
        this.sharePos = sharePos;
    }

    public int getShareX() {
        return shareX;
    }

    public int getShareY() {
        return shareY;
    }

    public int getShareGid() {
        return shareGid;
    }

    public void setShareX(int shareX) {
        this.shareX = shareX;
    }

    public void setShareY(int shareY) {
        this.shareY = shareY;
    }

    public void setShareGid(int shareGid) {
        this.shareGid = shareGid;
    }

    public int getShareServerId() {
        return shareServerId;
    }

    public void setShareServerId(int shareServerId) {
        this.shareServerId = shareServerId;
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

    public String getDismissName() {
        return dismissName;
    }

    public void setDismissName(String dismissName) {
        this.dismissName = dismissName;
    }

    public int getDismissX() {
        return dismissX;
    }

    public void setDismissX(int dismissX) {
        this.dismissX = dismissX;
    }

    public int getDismissY() {
        return dismissY;
    }

    public void setDismissY(int dismissY) {
        this.dismissY = dismissY;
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
    
    public int getAlliBattleCommandType() {
        return alliBattleCommandType;
    }

    public void setAlliBattleCommandType(int alliBattleCommandType) {
        this.alliBattleCommandType = alliBattleCommandType;
    }

    public String getAlliBattleCommandStr1() {
        return alliBattleCommandStr1;
    }

    public void setAlliBattleCommandStr1(String alliBattleCommandStr1) {
        this.alliBattleCommandStr1 = alliBattleCommandStr1;
    }
    
    public int getGif() {
        return gif;
    }

    public void setGif(int gif) {
        this.gif = gif;
    }

    public int getCityWarPoint() {
        return cityWarPoint;
    }

    public void setCityWarPoint(int cityWarPoint) {
        this.cityWarPoint = cityWarPoint;
    }

    public String getV1() {
        return v1;
    }

    public void setV1(String v1) {
        this.v1 = v1;
    }

    public String getV2() {
        return v2;
    }

    public void setV2(String v2) {
        this.v2 = v2;
    }

    public String getV3() {
        return v3;
    }

    public void setV3(String v3) {
        this.v3 = v3;
    }
    
    public String getV4() {
        return v4;
    }

    public void setV4(String v4) {
        this.v4 = v4;
    }
    
    public String getV5() {
        return v5;
    }

    public void setV5(String v5) {
        this.v5 = v5;
    }
    
    public void setDiamonds(List<Integer> diamonds) {
        this.diamonds = diamonds;
    }
    
    public List<Integer> getDiamonds() {
        return diamonds;
    }
    
    public long getShareTroopId() {
        return shareTroopId;
    }
    
    public void setShareTroopId(long id) {
        shareTroopId = id;
    }
    
    public boolean isCrossWar() {
        return isCrossWar;
    }
    
    public void setCrossWar(boolean b) {
        isCrossWar = b;
    }
    
    public int getEmojiGid() {
        return emojiGid;
    }

    public void setEmojiGid(int emojiGid) {
        this.emojiGid = emojiGid;
    }

    public void setDecorateBuilding(List<ViewDecorateBuilding> viewDecorateBuildings) {
        List<ShareDecorateBuilding> buildings = Lists.newArrayList();
        for (ViewDecorateBuilding view : viewDecorateBuildings) {
            ShareDecorateBuilding building = new ShareDecorateBuilding();
            building.gid = view.gid;
            building.level = view.level;
            buildings.add(building);
        }
        this.v1 = JSON.toJSONString(buildings);
    }

    public ViewDecorateBuildingShare getShareDecorateBuilding() {
        Assertion.isTrue(this.getType() == ViewChatType.DecorateBuilding, RPCErrorType.ErrorDataError, "error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
        List<ShareDecorateBuilding> buildings = JSON.parseArray(this.v1, ShareDecorateBuilding.class);
        List<ViewDecorateBuilding> views = Lists.newArrayList();
        for (ShareDecorateBuilding building : buildings) {
            ViewDecorateBuilding view = new ViewDecorateBuilding();
            view.id = building.id;
            view.gid = building.gid;
            view.level = building.level;
            views.add(view);
        }
        ViewDecorateBuildingShare buildingShare = new ViewDecorateBuildingShare();
        buildingShare.viewDecorateBuildingList = views;
        return buildingShare;
    }

    public ViewDecorateBuildingShare getShareDecorateDock() {
        Assertion.isTrue(this.getType() == ViewChatType.DecorateDock, RPCErrorType.ErrorDataError, "error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
        List<ShareDecorateBuilding> buildings = JSON.parseArray(this.v1, ShareDecorateBuilding.class);
        List<ViewDecorateBuilding> views = Lists.newArrayList();
        for (ShareDecorateBuilding building : buildings) {
            ViewDecorateBuilding view = new ViewDecorateBuilding();
            view.id = building.id;
            view.gid = building.gid;
            view.level = building.level;
            views.add(view);
        }
        ViewDecorateBuildingShare buildingShare = new ViewDecorateBuildingShare();
        buildingShare.viewDecorateBuildingList = views;
        return buildingShare;
    }

    public void setShareCrossMineInfo(long nodeId, int level, String desc, int miningCount) {
        ShareCrossMine m = new ShareCrossMine();
        m.nodeId = nodeId;
        m.level = level;
        m.desc = desc;
        m.miningCount = miningCount;
        this.v1 = JSON.toJSONString(m);
    }

    public ViewShareCrossMine getShareCrossMineView() {
        Assertion.isTrue(this.getType() == ViewChatType.ShareCrossMine, "error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
        ShareCrossMine m = JSON.parseObject(this.v1, shareCrossMineType);
        ViewShareCrossMine view = new ViewShareCrossMine();
        view.desc = m.desc;
        view.level = m.level;
        view.miningCount = m.miningCount;
        view.nodeId = m.nodeId;
        return view;
    }

    public void setShareTeamInfo(String name, long teamId, int limitColor, int limitLv, List<String> colorAndLvs, long actId) {
        ShareTeam shareTeam = new ShareTeam();
        shareTeam.teamName = name;
        shareTeam.teamId = teamId;
        shareTeam.limitColor = limitColor;
        shareTeam.limitLv = limitLv;
        shareTeam.colorAndLvs = colorAndLvs;
        shareTeam.actId = actId;
        this.v1 = JSON.toJSONString(shareTeam);
    }

    public ViewShareBigHit getShareBigHit() {
        Assertion.isTrue(this.getType() == ViewChatType.BigHitShare, "getShareBigHit error! user=%d, id =%d, type=%s", this.userId, this.id,
                this.getType().toString());
        ShareBigHit shareBigHit = JSON.parseObject(this.v1, shareBigHitType);
        ViewShareBigHit view = new ViewShareBigHit();
        view.userId = shareBigHit.userId;
        view.hitMojo = shareBigHit.hitMojo;
        return view;
    }

    public void setShareBigHit(long userId, int hitMojo) {
        ShareBigHit shareBigHit = new ShareBigHit();
        shareBigHit.hitMojo = hitMojo;
        shareBigHit.userId = userId;
        this.v1 = JSON.toJSONString(shareBigHit);
    }

    public ViewShareUraniumWishCard getShareUraniumWishCard() {
        Assertion.isTrue(this.getType() == ViewChatType.UraniumWishCard, "getShareUraniumWishCard error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
        ShareUraniumWishCard uraniumWishCard = JSON.parseObject(this.v1, shareUraniumWishCard);
        ViewShareUraniumWishCard view = new ViewShareUraniumWishCard();
        view.userId = uraniumWishCard.userId;
        view.count = uraniumWishCard.count;
        return view;
    }

    public void setShareUraniumWishCard(long userId, int count) {
        ShareUraniumWishCard shareCard = new ShareUraniumWishCard();
        shareCard.userId = userId;
        shareCard.count = count;
        this.v1 = JSON.toJSONString(shareCard);
    }

    public ViewShareTeam getShareTeam() {
        Assertion.isTrue(this.getType() == ViewChatType.TeamRacingTeamShare, "getShareTeam error! user=%d, id =%d, type=%s", this.userId, this.id,
                this.getType().toString());
        ShareTeam shareTeam = JSON.parseObject(this.v1, shareTeamType);
        ViewShareTeam view = new ViewShareTeam();
        view.name = shareTeam.teamName;
        view.teamId = shareTeam.teamId;
        view.limitColor = shareTeam.limitColor;
        view.limitLv = shareTeam.limitLv;
        view.colorAndLvs = shareTeam.colorAndLvs;
        view.actId = shareTeam.actId;
        return view;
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
    	this.v1 = JSON.toJSONString(shareTitan);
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
        this.v1 = JSON.toJSONString(shareTitan);
    }
    
    public ViewShareTitan getShareTitan() {
    	Assertion.isTrue(this.getType() == ViewChatType.ShareTitan, "getShareTitan error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
    	ShareTitan shareTitan = JSON.parseObject(this.v1, shareTitanType);
    	ViewShareTitan view = new ViewShareTitan();
    	view.name = shareTitan.name;
    	view.gid = shareTitan.gid;
    	view.type = shareTitan.type;
    	view.xp = shareTitan.xp;
    	view.advanceLevel = shareTitan.advanceLevel;
    	view.advanceStage = shareTitan.advanceStage;
    	view.power = shareTitan.power;
    	view.equipGid = shareTitan.equipGid;
    	view.skills = shareTitan.skills;
        view.equipsList = shareTitan.equipsList;
        view.equipPartsList = shareTitan.equipPartsList;
        view.equipSkillList = shareTitan.equipSkillList;
        view.effects = shareTitan.effects;
    	return view;
    }
    
    public void setShareTitanSkinInfo(String name,int gid,int type, int xp,int advanceLevel,int advanceStage,int power,List<Integer> skills, int skinGid, int skinLevel){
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
    	Assertion.isTrue(this.getType() == ViewChatType.ShareTitanSkin, "getShareTitanSkin error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
    	ShareTitanSkin shareTitan = JSON.parseObject(this.v1, shareTitanSkinType);
    	ViewShareTitanSkin view = new ViewShareTitanSkin();
    	view.name = shareTitan.name;
        view.gid = shareTitan.gid;
        view.type = shareTitan.type;
        view.xp = shareTitan.xp;
        view.advanceLevel = shareTitan.advanceLevel;
        view.advanceStage = shareTitan.advanceStage;
        view.power = shareTitan.power;
        view.skills = shareTitan.skills;
        view.skinGid = shareTitan.skinGid;
        view.skinLevel = shareTitan.skinLevel;
        view.equipGid = shareTitan.equipGid;
        view.equipsList = shareTitan.equipsList;
        view.equipPartsList = shareTitan.equipPartsList;
        view.equipSkillList = shareTitan.equipSkillList;
        view.skinTotalStar = shareTitan.skinTotalStar;
        view.effects = shareTitan.effects;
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
        Assertion.isTrue(this.getType() == ViewChatType.ShareHero, "getShareHero error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
        ViewShareHero view = new ViewShareHero();
        if (StringUtil.isNullOrTrimEmpty(this.shareHeroStr)) {
            return null;
        }
        ShareHero shareHero = null;
        try {
            shareHero = JSON.parseObject(this.shareHeroStr, shareHeroType);
        } catch (Exception e) {
            return null;
        }
        if (shareHero == null) {
            return null;
        }
        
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
    
    public ViewSharePvpRally getPvpRallyShare() {
        Assertion.isTrue(this.getType() == ViewChatType.PvpRallyShare, "getPvpRallyShare error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
        ViewSharePvpRally view = new ViewSharePvpRally();
        view.id = shareTroopId;
        view.serverId = this.shareServerId;
        view.x = this.shareX;
        view.y = this.shareY;
        view.name = this.sharePos;
        view.isCrossWar = this.isCrossWar;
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
        Assertion.isTrue(this.getType() == ViewChatType.powerAssessShare, "getPowerAssessShare error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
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
    
    public void setShareValleyWarNodePos(int nodeId, int serverId, String allianceShortName, int spy, long warId, long alliId) {
        ShareValleyNodePos m = new ShareValleyNodePos();
        m.nodeId = nodeId;
        m.serverId = serverId;
        m.allianceShortName = allianceShortName;
        m.spy = spy;
        m.warId = warId;
        m.shareAlliId = alliId;
        this.v1 = JSON.toJSONString(m);
    }
    
    public ViewShareValleyNodePos getShareValleyNodePosView() {
        Assertion.isTrue(this.getType() == ViewChatType.ShareValleyNodePos, "error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
        ShareValleyNodePos m = JSON.parseObject(this.v1, shareValleyNodePosType);
        ViewShareValleyNodePos view = new ViewShareValleyNodePos();
        view.serverId = m.serverId;
        view.nodeId = m.nodeId;
        view.spy = m.spy;
        view.allianceShortName = m.allianceShortName;
        view.warId = m.warId;

        return view;
    }

    public void setShareTkWarNodePos(int nodeId, int serverId, String allianceShortName, int spy, long warId, long shareAlliId) {
        ShareValleyNodePos m = new ShareValleyNodePos();
        m.nodeId = nodeId;
        m.serverId = serverId;
        m.allianceShortName = allianceShortName;
        m.spy = spy;
        m.warId = warId;
        m.shareAlliId = shareAlliId;
        this.v1 = JSON.toJSONString(m);
    }

    public ViewShareValleyNodePos getShareTkNodePosView() {
        Assertion.isTrue(this.getType() == ViewChatType.TkShareNodePos, "error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
        ShareValleyNodePos m = JSON.parseObject(this.v1, shareTkNodePosType);
        ViewShareValleyNodePos view = new ViewShareValleyNodePos();
        view.serverId = m.serverId;
        view.nodeId = m.nodeId;
        view.spy = m.spy;
        view.allianceShortName = m.allianceShortName;
        view.warId = m.warId;
        view.alliId = m.shareAlliId;
        return view;
    }
    
    public void setShareSurvivalWarNodePos(int nodeId, int serverId, String allianceShortName, int spy, long warId) {
        ShareSurvivalNodePos m = new ShareSurvivalNodePos();
        m.nodeId = nodeId;
        m.serverId = serverId;
        m.allianceShortName = allianceShortName;
        m.spy = spy;
        m.warId = warId;
        this.v1 = JSON.toJSONString(m);
    }
    
    public ViewShareSurvivalNodePos getShareSurvivalNodePosView() {
        Assertion.isTrue(this.getType() == ViewChatType.ShareSurvivalNodePos, "error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
        ShareSurvivalNodePos m = JSON.parseObject(this.v1, shareSurvivalNodePosType);
        ViewShareSurvivalNodePos view = new ViewShareSurvivalNodePos();
        view.serverId = m.serverId;
        view.nodeId = m.nodeId;
        view.spy = m.spy;
        view.allianceShortName = m.allianceShortName;
        view.warId = m.warId;

        return view;
    }

    public void setShareFighter(FighterShareInfo fighterShareInfo) {
        ShareFighter m = new ShareFighter();
        Fighter fighter = fighterShareInfo.getFighter();
        m.gid = fighter.getGid();
        m.number = fighter.getNumber();
        m.level = fighter.getLevel();
        m.advance = fighter.getAdvance();
        m.advanceNum = fighter.getAdvanceNum();
        m.xp = fighter.getXp();
        m.name = fighter.getName();
        m.power = fighterShareInfo.getFighterPower();
        m.skinGid = fighter.getWearSkinGid();
        if (fighterShareInfo.getFighterSkin() != null) {
            m.skinLevel = fighterShareInfo.getFighterSkin().getLevel();
        }
        List<String> sf = Lists.newArrayList();
        List<ViewFighterSkill> view = fighterShareInfo.getFighterSkill();
        for (ViewFighterSkill viewFighterSkill : view) {
            if (FighterService.instance.checkFighterSkillStage(fighter, viewFighterSkill.gid)) {
                sf.add(viewFighterSkill.toString());
            }
        }
        m.skill = sf;
        this.v1 = JSON.toJSONString(m);
    }

    public ViewShareFighter getShareFighter() {
        Assertion.isTrue(this.getType() == ViewChatType.Fighter, "error! user=%d, id =%d, type=%s", this.userId, this.id, this.getType().toString());
        ShareFighter m = null;
        try {
            m = JSON.parseObject(this.v1, shareFighter);
        } catch (Exception e) {
            return null;
        }
        if (m == null) {
            return null;
        }
        ViewShareFighter view = new ViewShareFighter();
        view.gid = m.gid;
        view.level = m.level;
        view.number = m.number;
        view.advance = m.advance;
        view.advanceNum = m.advanceNum;
        view.name = m.name;
        view.power = m.power;
        view.xp = m.xp;
        view.skinGid = m.skinGid;
        view.skinLevel = m.skinLevel;
        List<ViewFighterSkill> skill = Lists.newArrayList();
        if (m.skill != null) {
            for (String s : m.skill) {
                ViewFighterSkill v = new ViewFighterSkill();
                v.extractFromJSONString(s);
                skill.add(v);
            }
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
        this.v1 = JSON.toJSONString(share);
    }

    public ViewShareGiveFlower getViewShareGiveFlower() {
        ShareGiveFlower m = null;
        try {
            m = JSON.parseObject(this.v1, shareGiveFlower);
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

    private static class EWPrepareSkillChat {
        public String name;
        public int skillGid;
    }

    private static final TypeReference<EWPrepareSkillChat> ewPrepareSkillChat = new TypeReference<EWPrepareSkillChat>() {
    };

    public void setEwPrepareSkillChat(String name, int skillGid) {
        EWPrepareSkillChat skill = new EWPrepareSkillChat();
        skill.name = name;
        skill.skillGid = skillGid;
        this.v1 = JSON.toJSONString(skill);
    }

    public ViewEWPrepareSkillChat getViewEWPrepareSkillChat() {
        EWPrepareSkillChat m = null;
        try {
            m = JSON.parseObject(this.v1, ewPrepareSkillChat);
        } catch (Exception e) {
            return null;
        }
        if (m == null) {
            return null;
        }
        ViewEWPrepareSkillChat view = new ViewEWPrepareSkillChat();
        view.name = m.name;
        view.skillGid = m.skillGid;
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
