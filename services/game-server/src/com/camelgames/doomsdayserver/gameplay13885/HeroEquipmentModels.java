package com.camelgames.doomsdayserver.gameplay13885;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * AOZ 1.3.885 Hero Exclusive Equipment & Mastery MessagePack DTOs.
 * Exact wire field names verified against official client Lua:
 *   - official-apk/extracted/lua/ui/hero/heroconfigs.txt (HeroEquipmentLevelConf, HeroEquipmentMasteryLevelConf)
 *   - official-apk/extracted/lua/ui/hero/heroequipdata.txt (HeroEquipData:FromMp)
 *   - official-apk/extracted/server_config_json/e_l_c.json & e_m_l_c.json
 */
public class HeroEquipmentModels {

    /**
     * Single equipment level config entry inside Conf.e_l_c (Map<equipGid, List<HeroEquipLevelConf>>).
     */
    public static class HeroEquipLevelConf extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "r")
        public Integer rank;

        @MessageField(name = "po")
        public Integer power;

        @MessageField(name = "ic")
        public String icon;

        @MessageField(name = "co")
        public List<Reward> cost;

        @MessageField(name = "eff1")
        public List<List<Integer>> effects;

        @MessageField(name = "text")
        public List<String> text;

        @MessageField(name = "ma")
        public List<Integer> mastery;

        @MessageField(name = "ma_lm")
        public Integer masteryLevelMax;
    }

    /**
     * Single mastery level config entry inside Conf.e_m_l_c (Map<masteryGid, List<HeroEquipMasteryLevelConf>>).
     */
    public static class HeroEquipMasteryLevelConf extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "po")
        public Integer power;

        @MessageField(name = "co")
        public List<Reward> cost;

        @MessageField(name = "eff")
        public List<Integer> effects;
    }

    /**
     * Per-hero equipment runtime state entry inside ViewHero.eq (List<ViewHeroEquipment>).
     * Matches HeroEquipData:FromMp(mp) in lua/ui/hero/heroequipdata.txt.
     */
    public static class ViewHeroEquipment extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        /** Equipment slot type: 1=Weapon (HeroEquipmentType.Weapon), 2=Accessory (HeroEquipmentType.Accessory). */
        @MessageField(name = "nu")
        public Integer type;

        /** True when hero star has not yet met the unlock star requirement (Weapon=3, Accessory=4). */
        @MessageField(name = "lo")
        public Boolean locked;

        /** 0 = not activated yet; 1..30 = active level. */
        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "ma1_g")
        public Integer mastery1Gid;

        @MessageField(name = "ma1_l")
        public Integer mastery1Level;

        @MessageField(name = "ma2_g")
        public Integer mastery2Gid;

        @MessageField(name = "ma2_l")
        public Integer mastery2Level;

        /** Total power of this equipment including active masteries (0 when lv == 0). */
        @MessageField(name = "po")
        public Integer power;
    }
}
