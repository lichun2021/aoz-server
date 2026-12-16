package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.msgpack.annotation.Message;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 ForeverGuardian / ForeverCastle / ForeverCitySkill & ZombiePet Potential Awakening
 * MessagePack Config DTOs, View DTOs, and Official RPC Request/Response Definitions.
 *
 * Official Action IDs (verified from official-apk/extracted/lua/network/serverapi.txt):
 *   - ForeverGuardian / CityGuard:
 *       60030 LevelUpCityGuard        ({c_g_gid})
 *       60031 ShadeCityGuard          ({c_g_gid, c_t})
 *       60032 WearCityGuard           ({c_g_gid, w})
 *       60033 RecordCityGuardGuide    ({})
 *       60034 ShareCityGuard          ({world, c_g_gid, c_t})
 *   - ForeverCastle / ForeverSkins:
 *       60040 CityBuffLevelUp         ({gid}) -> {r}
 *       60041 ShareCitySkin           ({world, gid})
 *       60042 CitySkinSwitch          ({p})
 *   - ForeverCitySkill (至臻主堡皮肤主动技能 / 冰雪女王馈赠):
 *       971235 ForeverCitySkillClaim     ({tuid}) -> {r}
 *       971236 ForeverCitySkillQueryInfo ({tuid})
 *       971237 ForeverCitySkillUse       ({gid})  -> {succ, et}
 *   - ZombiePet Potential Awakening (宝宝潜能觉醒):
 *       870020 ZombiePetPotentialLevelUp ({gid, type})  (type=1 potential part, type=2 battle skill)
 */
public class RPCForeverGuardian {

    // ==================== Config DTOs (exposed via Conf.java) ====================

    /**
     * Conf field: "c_g_c_c" -> Map<Integer, List<CityGuardColorConf>>
     * Parsed by official Lua: UI/ForeverGuardian/Config/FG_Config.txt (colorConfig:ctor)
     */
    @Message
    public static class CityGuardColorConf extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "g_c")
        public Integer colorType;

        @MessageField(name = "r")
        public Integer rare;

        @MessageField(name = "o_n")
        public Integer unlockNum;

        @MessageField(name = "c_i_id")
        public Integer costItemId;

        @MessageField(name = "c_i_c")
        public Integer costCount;

        @MessageField(name = "c_i_id2")
        public Integer costItemId2;

        @MessageField(name = "c_i_c2")
        public Integer costCount2;

        @MessageField(name = "c_e")
        public Map<Integer, Integer> colorEffect = new LinkedHashMap<Integer, Integer>();

        @MessageField(name = "hide")
        public Integer hide;

        @MessageField(name = "cp")
        public Integer cosmeticPoint;
    }

    /**
     * Conf field: "c_g_l_c" -> Map<Integer, List<CityGuardLevelConf>>
     * Parsed by official Lua: UI/ForeverGuardian/Config/FG_Config.txt (levelConfig:ctor)
     */
    @Message
    public static class CityGuardLevelConf extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "g_l")
        public Integer level;

        @MessageField(name = "s_res")
        public String stageRes;

        @MessageField(name = "po")
        public Integer power;

        @MessageField(name = "c_i_id")
        public Integer costItemId;

        @MessageField(name = "c_i_c")
        public Integer costCount;

        @MessageField(name = "eff1")
        public Map<Integer, Integer> eff1 = new LinkedHashMap<Integer, Integer>();

        @MessageField(name = "eff2")
        public Map<Integer, Integer> eff2 = new LinkedHashMap<Integer, Integer>();

        @MessageField(name = "cp")
        public Integer cosmeticPoint;

        @MessageField(name = "dis")
        public Integer display;
    }

    /**
     * Conf field: "fcs_c" -> List<ForeverCitySkillConf>
     * Parsed by official Lua: UI/ForeverCastle/FC_Config/FC_Config.txt (FCConfig:SkillFromMp)
     */
    @Message
    public static class ForeverCitySkillConf extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "skinId")
        public Integer skinId;

        @MessageField(name = "duration")
        public Integer duration;

        @MessageField(name = "cd")
        public Integer cd;

        @MessageField(name = "personalDailyLimit")
        public Integer personalDailyLimit;

        @MessageField(name = "activationTotalLimit")
        public Integer activationTotalLimit;
    }

    /**
     * Conf field: "zom_p_po_c" -> List<ZombiePetPotentialConf>
     * Parsed by official Lua: Configs/ZombiePetPotentialConfs.txt
     */
    @Message
    public static class ZombiePetPotentialConf extends MessageBase {
        @MessageField(name = "a_e")
        public List<Integer> attributeEffects = new ArrayList<Integer>();

        @MessageField(name = "b_id")
        public Integer babyId;

        @MessageField(name = "c_i")
        public List<Reward> costItems = new ArrayList<Reward>();

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "po")
        public Integer power;

        @MessageField(name = "pos")
        public Integer pos;

        @MessageField(name = "te")
        public String text;

        @MessageField(name = "u_l")
        public Integer unlockLevel;
    }

    /**
     * Conf field: "zom_p_bs_c" -> List<ZombiePetBattleSkillConf>
     * Parsed by official Lua: BattleEngine/Configs/ZombiePetBattleSkillConfs.txt
     */
    @Message
    public static class ZombiePetBattleSkillConf extends MessageBase {
        @MessageField(name = "at_e")
        public List<Integer> attributeEffect = new ArrayList<Integer>();

        @MessageField(name = "b_id")
        public Integer babyId;

        @MessageField(name = "ca_d")
        public List<Integer> castData = new ArrayList<Integer>();

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "n_lv")
        public Integer needLv;

        @MessageField(name = "po")
        public Integer power;

        @MessageField(name = "s_pr")
        public String skillPreview;

        @MessageField(name = "c_item")
        public List<Reward> costItem = new ArrayList<Reward>();
    }

    /**
     * Conf field: "zom_p_param_c" -> ZombiePetParamConf
     * Parsed by official Lua: Configs/ZombiePetParamConf.txt
     */
    @Message
    public static class ZombiePetParamConf extends MessageBase {
        @MessageField(name = "b1_a_city_lv")
        public Integer baby1ActiveCityLevel;

        @MessageField(name = "b1_a_lv")
        public Integer baby1ActiveLevel;

        @MessageField(name = "b1_u_city_lv")
        public Integer baby1UnlockCityLevel;

        @MessageField(name = "b1_u_li")
        public List<Integer> baby1UnlockLevelList = new ArrayList<Integer>();

        @MessageField(name = "b1_u_lv")
        public Integer baby1UnlockLevel;

        @MessageField(name = "b1_u_models")
        public List<Integer> baby1UnlockModels = new ArrayList<Integer>();

        @MessageField(name = "b1_u_p_lv")
        public Integer baby1UnlockTimePotential;

        @MessageField(name = "b1_u_t")
        public Integer baby1UnlockTime;

        @MessageField(name = "b2_a_city_lv")
        public Integer baby2ActiveCityLevel;

        @MessageField(name = "b2_a_lv")
        public Integer baby2ActiveLevel;

        @MessageField(name = "b2_u_city_lv")
        public Integer baby2UnlockCityLevel;

        @MessageField(name = "b2_u_li")
        public List<Integer> baby2UnlockLevelList = new ArrayList<Integer>();

        @MessageField(name = "b2_u_lv")
        public Integer baby2UnlockLevel;

        @MessageField(name = "b2_u_models")
        public List<Integer> baby2UnlockModels = new ArrayList<Integer>();

        @MessageField(name = "b2_u_p_lv")
        public Integer baby2UnlockTimePotential;

        @MessageField(name = "b2_u_t")
        public Integer baby2UnlockTime;

        @MessageField(name = "b_new_story")
        public List<Integer> babyNewStoryIDList = new ArrayList<Integer>();

        @MessageField(name = "b_rm_story")
        public List<Integer> babyRemoveStoryIDList = new ArrayList<Integer>();
    }

    // ==================== View DTOs (sent in ViewUser / ViewUpdate) ====================

    /**
     * ViewUser field: "c_g" -> List<ViewCityGuard>
     * Parsed by official Lua: UI/ForeverGuardian/FG_Data.txt (OwnData:ctor)
     * NOTE: u_c_t is the list of ALREADY UNLOCKED colorTypes (verified in GuardianPart:GetHasUnlockColor).
     */
    public static class ViewCityGuard extends MessageBase {
        @MessageField(name = "c_t")
        public Integer colorType;

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "u_c_t")
        public List<Integer> unlockColorTypeList = new ArrayList<Integer>();

        @MessageField(name = "r")
        public Integer rare;

        @MessageField(name = "w")
        public Boolean hasWear;

        @MessageField(name = "s_r")
        public Integer stage;
    }

    /**
     * ViewUser field: "fcs_s" -> List<ViewForeverCitySkinSkill>
     * Parsed by official Lua: Data/MiscData.txt:1054-1066
     * status (s): 0=unlearned, 1=learned/ready, 2=active, 3=cooldown.
     */
    public static class ViewForeverCitySkinSkill extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "s")
        public Integer status;

        @MessageField(name = "st")
        public Long startTime;

        @MessageField(name = "ft")
        public Long finishTime;
    }

    /**
     * ViewUser field: "zom_p_parts" -> List<ViewZombiePetPotentialPart>
     * Parsed by official Lua: Data/ServerGen/ViewZombiePetPotentialParts.txt
     */
    public static class ViewZombiePetPotentialPart extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "p_gid")
        public Integer petGid;
    }

    /**
     * ViewUser field: "zom_b_skills" -> List<ViewZombiePetBattleSkill>
     * Parsed by official Lua: Data/ServerGen/ViewZombiePetBattleSkills.txt
     */
    public static class ViewZombiePetBattleSkill extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "p_gid")
        public Integer petGid;
    }

    // ==================== ForeverGuardian / CityGuard RPCs (60030-60034) ====================

    @MessageAction(action = RPCAction.levelUpCityGuard)
    public static class LevelUpCityGuardRequest extends RequestMessage {
        @MessageField(name = "c_g_gid")
        public Integer cityGuardGid;
    }

    @MessageAction(action = RPCAction.levelUpCityGuard)
    public static class LevelUpCityGuardResponse extends ResponseMessage {
        @MessageField(name = "c_g")
        public ViewCityGuard guard;
    }

    @MessageAction(action = RPCAction.shadeCityGuard)
    public static class ShadeCityGuardRequest extends RequestMessage {
        @MessageField(name = "c_g_gid")
        public Integer cityGuardGid;

        @MessageField(name = "c_t")
        public Integer colorType;
    }

    @MessageAction(action = RPCAction.shadeCityGuard)
    public static class ShadeCityGuardResponse extends ResponseMessage {
        @MessageField(name = "c_g")
        public ViewCityGuard guard;
    }

    @MessageAction(action = RPCAction.wearCityGuard)
    public static class WearCityGuardRequest extends RequestMessage {
        @MessageField(name = "c_g_gid")
        public Integer cityGuardGid;

        @MessageField(name = "w")
        public Boolean wear;
    }

    @MessageAction(action = RPCAction.wearCityGuard)
    public static class WearCityGuardResponse extends ResponseMessage {
        @MessageField(name = "c_g")
        public ViewCityGuard guard;
    }

    @MessageAction(action = RPCAction.recordCityGuardGuide)
    public static class RecordCityGuardGuideRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.recordCityGuardGuide)
    public static class RecordCityGuardGuideResponse extends ResponseMessage {
        @MessageField(name = "c_g_g")
        public Boolean hasGuide;
    }

    @MessageAction(action = RPCAction.shareCityGuard)
    public static class ShareCityGuardRequest extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;

        @MessageField(name = "c_g_gid")
        public Integer cityGuardGid;

        @MessageField(name = "c_t")
        public Integer colorType;
    }

    @MessageAction(action = RPCAction.shareCityGuard)
    public static class ShareCityGuardResponse extends ResponseMessage {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "c_t")
        public Integer colorType;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "po")
        public Integer power;
    }

    // ==================== ForeverCastle / ForeverSkin RPCs (60040-60042) ====================

    @MessageAction(action = RPCAction.cityBuffLevelUp)
    public static class CityBuffLevelUpRequest extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;
    }

    @MessageAction(action = RPCAction.cityBuffLevelUp)
    public static class CityBuffLevelUpResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lv")
        public Integer level;
    }

    @MessageAction(action = RPCAction.shareCitySkin)
    public static class ShareCitySkinRequest extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;

        @MessageField(name = "gid")
        public Integer gid;
    }

    @MessageAction(action = RPCAction.shareCitySkin)
    public static class ShareCitySkinResponse extends ResponseMessage {
        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "l")
        public Integer level;

        @MessageField(name = "sk_l")
        public Integer skinLevel;
    }

    @MessageAction(action = RPCAction.citySkinSwitch)
    public static class CitySkinSwitchRequest extends RequestMessage {
        @MessageField(name = "p")
        public Boolean permanent;
    }

    @MessageAction(action = RPCAction.citySkinSwitch)
    public static class CitySkinSwitchResponse extends ResponseMessage {
        @MessageField(name = "p")
        public Boolean permanent;
    }

    // ==================== ForeverCitySkill RPCs (971235-971237) ====================

    @MessageAction(action = RPCAction.foreverCitySkillClaim)
    public static class ForeverCitySkillClaimRequest extends RequestMessage {
        @MessageField(name = "tuid")
        public Long targetUserId;
    }

    @MessageAction(action = RPCAction.foreverCitySkillClaim)
    public static class ForeverCitySkillClaimResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "rem")
        public Integer remaining;

        @MessageField(name = "daily")
        public Integer dailyClaimed;
    }

    @MessageAction(action = RPCAction.foreverCitySkillQueryInfo)
    public static class ForeverCitySkillQueryInfoRequest extends RequestMessage {
        @MessageField(name = "tuid")
        public Long targetUserId;
    }

    @MessageAction(action = RPCAction.foreverCitySkillQueryInfo)
    public static class ForeverCitySkillQueryInfoResponse extends ResponseMessage {
        @MessageField(name = "tuid")
        public Long targetUserId;

        @MessageField(name = "gid")
        public Integer skillGid;

        @MessageField(name = "s")
        public Integer status;

        @MessageField(name = "st")
        public Long startTime;

        @MessageField(name = "ft")
        public Long finishTime;

        @MessageField(name = "et")
        public Long effectEndTime;

        @MessageField(name = "rem")
        public Integer remaining;

        @MessageField(name = "total")
        public Integer totalLimit;

        @MessageField(name = "claimed")
        public Boolean claimed;

        @MessageField(name = "daily")
        public Integer dailyClaimed;

        @MessageField(name = "daily_l")
        public Integer personalDailyLimit;

        @MessageField(name = "r")
        public List<Reward> rewards;
    }

    @MessageAction(action = RPCAction.foreverCitySkillUse)
    public static class ForeverCitySkillUseRequest extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;
    }

    @MessageAction(action = RPCAction.foreverCitySkillUse)
    public static class ForeverCitySkillUseResponse extends ResponseMessage {
        // NOTE: "succ" is inherited from BaseResponseMessage.success (@MessageField(name = "succ"))
        @MessageField(name = "et")
        public Long effectEndTime;

        @MessageField(name = "id")
        public Long activationId;

        @MessageField(name = "s")
        public Integer status;

        @MessageField(name = "st")
        public Long startTime;

        @MessageField(name = "ft")
        public Long finishTime;
    }

    // ==================== ZombiePet Potential Awakening RPC (870020) ====================

    @MessageAction(action = RPCAction.zombiePetPotentialLevelUp)
    public static class ZombiePetPotentialLevelUpRequest extends RequestMessage {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "type")
        public Integer type; // 1 = potential part (zom_p_parts), 2 = battle skill (zom_b_skills)
    }

    @MessageAction(action = RPCAction.zombiePetPotentialLevelUp)
    public static class ZombiePetPotentialLevelUpResponse extends ResponseMessage {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "type")
        public Integer type;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "p_gid")
        public Integer petGid;

        @MessageField(name = "po")
        public Integer power;
    }
}
