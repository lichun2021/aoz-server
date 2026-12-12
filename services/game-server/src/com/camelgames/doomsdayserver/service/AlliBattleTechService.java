package com.camelgames.doomsdayserver.service;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.CrossMilitaryRankConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;

public class AlliBattleTechService {

    public static AlliBattleTechService instance = new AlliBattleTechService();

    /**
     * 数值可控,军衔的上限在最外层加， 不受科技等的影响
     * 
     * 原来的上限*科技百分比 + 军攻效果值
     */
    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        CrossMilitaryRankConf conf = ConfigManager.getInstance().getCrossMilitaryRankConfMap().get(user.getMilitaryLevel());
        return conf == null ? 0 : conf.getTechEffectValue(type.id());
    }

    /**
     * 返回生效的效果，注意，由于业务需求，只有部分效果会返回
     * 
     * @param user
     * @return
     */
    public Map<Integer, Integer> getTechEffectMapSpecial(UserInfo user) {
        CrossMilitaryRankConf conf = ConfigManager.getInstance().getCrossMilitaryRankConfMap().get(user.getMilitaryLevel());
        if (conf != null) {
            Map<Integer, Integer> map = new HashMap<Integer, Integer>();
            for (TechEffectType effectType : new TechEffectType[] { TechEffectType.battleAtt, TechEffectType.battleHp }) {
                int value = getTechEffectValue(user, effectType);
                if (value != 0) {
                    GameUtility.addAnyValue(map, effectType.getId(), value);
                }
            }
            return map;
        } else {
            return null;
        }
    }

}
