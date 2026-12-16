package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.msgpack.annotation.Message;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * AOZ 1.3.885 Warplane Extended Config / View / RPC MessagePack DTOs.
 *
 * Covers:
 *   - Config DTOs matching official 1.3.885 fighter_confs.json:
 *       * skin   (68616195 幻彩星梭, 16 star levels 0..15 with s_s skinShow)
 *       * eqp    (6 parts 101580802..101580807, 55 levels 0..54 each)
 *       * eqp_sk (18 equip skills, 30 levels 0..29 each)
 *   - View DTOs matching official 1.3.885 DataManager / WarPlaneDatas:FromMp:
 *       * f_e_s  -> ViewFighterEquip      ({ id, fid, gid, lv, lc })
 *       * f_es_e -> ViewFighterEquipSkill ({ gid, lv, lc })
 *   - Typed RPC payload DTOs for 62010 / 62011 / 62012 / 62013.
 *
 * NOTE: Deliberately does NOT place duplicate @MessageAction on RequestMessage/ResponseMessage
 * subclasses because 62010/62011 (RPCFighterSkinLevelUp / RPCFighterSkinWear) and 62012/62013
 * (RPCWarplaneWingman) already register those @MessageAction bindings in RequestProcessor.loadMessages().
 */
public class RPCWarplaneExt {

    // ==================== Config DTOs (fighter_confs.skin / eqp / eqp_sk) ====================

    @Message
    public static class FighterExtSkinLevelConf extends MessageBase {
        @MessageField(name = "s_l")
        public int starLevel;

        @MessageField(name = "i_g")
        public int itemGid;

        @MessageField(name = "i_n")
        public int itemNum;

        @MessageField(name = "at_e")
        public List<Integer> attributeEffect = new ArrayList<Integer>();

        @MessageField(name = "s_e")
        public List<Integer> starEffect = new ArrayList<Integer>();

        @MessageField(name = "te")
        public String text = "";

        @MessageField(name = "po")
        public int power;

        @MessageField(name = "s_s")
        public int skinShow;
    }

    @Message
    public static class FighterExtSkinConf extends MessageBase {
        @MessageField(name = "gid")
        public int gid;

        @MessageField(name = "ty")
        public int type;

        @MessageField(name = "lv_conf")
        public List<FighterExtSkinLevelConf> skinLevelConfs = new ArrayList<FighterExtSkinLevelConf>();

        public FighterExtSkinLevelConf getLevelConf(int starLevel) {
            for (FighterExtSkinLevelConf lc : skinLevelConfs) {
                if (lc.starLevel == starLevel) {
                    return lc;
                }
            }
            return null;
        }

        public int getMaxStarLevel() {
            int max = -1;
            for (FighterExtSkinLevelConf lc : skinLevelConfs) {
                if (lc.starLevel > max) {
                    max = lc.starLevel;
                }
            }
            return max;
        }
    }

    @Message
    public static class FighterEquipLevelConf extends MessageBase {
        @MessageField(name = "lv")
        public int level;

        @MessageField(name = "cost_i")
        public List<Reward> costs = new ArrayList<Reward>();

        @MessageField(name = "ef")
        public Map<Integer, Integer> effects = new LinkedHashMap<Integer, Integer>();

        @MessageField(name = "power")
        public int power;

        @MessageField(name = "uls")
        public List<Integer> unlockSkills = new ArrayList<Integer>();

        @MessageField(name = "smlv")
        public int skillMaxLevel;
    }

    @Message
    public static class FighterEquipConf extends MessageBase {
        @MessageField(name = "e_gid")
        public int equipGid;

        @MessageField(name = "lv_confs")
        public List<FighterEquipLevelConf> levelConfs = new ArrayList<FighterEquipLevelConf>();

        public FighterEquipLevelConf getLevelConf(int level) {
            for (FighterEquipLevelConf lc : levelConfs) {
                if (lc.level == level) {
                    return lc;
                }
            }
            return null;
        }

        public int getMaxLevel() {
            int max = 0;
            for (FighterEquipLevelConf lc : levelConfs) {
                if (lc.level > max) {
                    max = lc.level;
                }
            }
            return max;
        }
    }

    @Message
    public static class FighterEquipSkillLevelConf extends MessageBase {
        @MessageField(name = "lv")
        public int level;

        @MessageField(name = "cost_i")
        public List<Reward> costs = new ArrayList<Reward>();

        @MessageField(name = "att_eff")
        public List<Integer> attributeEffect = new ArrayList<Integer>();

        @MessageField(name = "att_eff_s")
        public List<Integer> attributeEffectShow = new ArrayList<Integer>();

        @MessageField(name = "cast_data")
        public List<Double> castData = new ArrayList<Double>();

        @MessageField(name = "power")
        public int power;

        @MessageField(name = "pr")
        public String preview = "";

        @MessageField(name = "txt")
        public String text = "";
    }

    @Message
    public static class FighterEquipSkillConf extends MessageBase {
        @MessageField(name = "gid")
        public int gid;

        @MessageField(name = "t")
        public int type;

        @MessageField(name = "lv_confs")
        public List<FighterEquipSkillLevelConf> levelConfs = new ArrayList<FighterEquipSkillLevelConf>();

        public FighterEquipSkillLevelConf getLevelConf(int level) {
            for (FighterEquipSkillLevelConf lc : levelConfs) {
                if (lc.level == level) {
                    return lc;
                }
            }
            return null;
        }

        public int getMaxLevel() {
            int max = 0;
            for (FighterEquipSkillLevelConf lc : levelConfs) {
                if (lc.level > max) {
                    max = lc.level;
                }
            }
            return max;
        }
    }

    // ==================== View Sync DTOs (all / creates / changes: f_e_s & f_es_e) ====================

    /**
     * Serializes as element of all.f_e_s / creates.f_e_s / changes.f_e_s.
     * Official Lua: WarPlaneDatas:Init/Update -> wpEquipMap[v.fid][v.gid] = v,
     * DD_FP_WarPlaneEquipment -> ServerAPI:FighterEquipUpgrade(itemData.data.id).
     */
    @Message
    public static class ViewFighterEquip extends MessageBase {
        @MessageField(name = "id")
        public long id;

        @MessageField(name = "fid")
        public long fighterId;

        @MessageField(name = "gid")
        public int equipGid;

        @MessageField(name = "lv")
        public int level;

        @MessageField(name = "lc")
        public Boolean locked;
    }

    /**
     * Serializes as element of all.f_es_e / creates.f_es_e / changes.f_es_e.
     * Official Lua: WarPlaneDatas:FromMp -> if not v.lc then self.equipSkill[v.gid] = v.lv.
     */
    @Message
    public static class ViewFighterEquipSkill extends MessageBase {
        @MessageField(name = "gid")
        public int skillGid;

        @MessageField(name = "lv")
        public int level;

        @MessageField(name = "lc")
        public Boolean locked;
    }

    // ==================== RPC Payload DTOs (62010 / 62011 / 62012 / 62013) ====================

    @Message
    public static class SkinLevelUpReq extends MessageBase {
        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "s_gid")
        public Integer skinGid;
    }

    @Message
    public static class SkinLevelUpResp extends MessageBase {
        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "s_gid")
        public Integer skinGid;

        @MessageField(name = "s_l")
        public Integer starLevel;

        @MessageField(name = "s_s")
        public Integer skinShow;

        @MessageField(name = "power")
        public Integer power;
    }

    @Message
    public static class SkinWearReq extends MessageBase {
        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "s_gid")
        public Integer skinGid;
    }

    @Message
    public static class SkinWearResp extends MessageBase {
        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "s_gid")
        public Integer skinGid;

        @MessageField(name = "s_l")
        public Integer starLevel;
    }

    @Message
    public static class EquipUpgradeReq extends MessageBase {
        @MessageField(name = "id")
        public Long equipId;
    }

    @Message
    public static class EquipUpgradeResp extends MessageBase {
        @MessageField(name = "id")
        public Long equipId;

        @MessageField(name = "fid")
        public Long fighterId;

        @MessageField(name = "gid")
        public Integer equipGid;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "power")
        public Integer power;

        @MessageField(name = "uls")
        public List<Integer> unlockedSkills;
    }

    @Message
    public static class EquipSkillUpgradeReq extends MessageBase {
        @MessageField(name = "gid")
        public Integer skillGid;
    }

    @Message
    public static class EquipSkillUpgradeResp extends MessageBase {
        @MessageField(name = "gid")
        public Integer skillGid;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "power")
        public Integer power;
    }
}
