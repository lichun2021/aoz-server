package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AOZ 1.3.885 Titan Battle Skill Star-Up Configuration.
 * Serialized to client as Conf.titan_skill_star_cs:
 *   List<{sk_gid, lv_confs:[{s_gid, s_lv, s_cost, fp, att_eff, req_lv}]}>
 * Matches official Lua TitanBeast/Config/TitanSkillStarConfigs.txt.
 */
public class TitanSkillStarConf extends MessageBase {

    int skillGid;
    List<TitanSkillStarLevelConf> levelConfs = Lists.newArrayList();

    public static class TitanSkillStarLevelConf extends MessageBase {
        int starGid;
        int starLv;
        List<Reward> starCost = Lists.newArrayList();
        int fightPower;
        List<Integer> attributeEffect = Lists.newArrayList();
        int requireSkillLevel;

        public TitanSkillStarLevelConf() {
        }

        public TitanSkillStarLevelConf(Row row) {
            this.starGid = row.getCellByName("starGid").getInt();
            this.starLv = row.getCellByName("starLv").getInt();
            this.fightPower = row.getCellByName("fightPower").getInt(0);
            this.requireSkillLevel = row.getCellByName("requireSkillLevel").getInt(1);
            String costStr = row.getCellByName("starCost").getString();
            if (!StringUtil.isNullOrTrimEmpty(costStr)) {
                ConfUtil.parseRewardWithLevel(costStr, this.starCost);
            }
            String effStr = row.getCellByName("attributeEffect").getString();
            if (!StringUtil.isNullOrTrimEmpty(effStr)) {
                this.attributeEffect = GameUtility.convertStringToList(effStr, Integer.class);
            }
        }

        public static TitanSkillStarLevelConf of(
                int starGid, int starLv, List<Reward> starCost,
                int fightPower, List<Integer> attributeEffect, int requireSkillLevel) {
            TitanSkillStarLevelConf c = new TitanSkillStarLevelConf();
            c.starGid = starGid;
            c.starLv = starLv;
            c.starCost = (starCost != null) ? starCost : Lists.<Reward>newArrayList();
            c.fightPower = fightPower;
            c.attributeEffect = (attributeEffect != null) ? attributeEffect : Lists.<Integer>newArrayList();
            c.requireSkillLevel = requireSkillLevel;
            return c;
        }

        @MessageField(name = "s_gid")
        public int getStarGid() {
            return starGid;
        }

        @MessageField(name = "s_lv")
        public int getStarLv() {
            return starLv;
        }

        @MessageField(name = "s_cost")
        public List<Reward> getStarCost() {
            return starCost;
        }

        @MessageField(name = "fp")
        public int getFightPower() {
            return fightPower;
        }

        @MessageField(name = "att_eff")
        public List<Integer> getAttributeEffect() {
            return attributeEffect;
        }

        @MessageField(name = "req_lv")
        public int getRequireSkillLevel() {
            return requireSkillLevel;
        }
    }

    public void init(Row row) {
        this.skillGid = row.getCellByName("skillGid").getInt();
    }

    public void addLevelConf(Row row) {
        this.levelConfs.add(new TitanSkillStarLevelConf(row));
    }

    @MessageField(name = "sk_gid")
    public int getSkillGid() {
        return skillGid;
    }

    @MessageField(name = "lv_confs")
    public List<TitanSkillStarLevelConf> getLevelConfs() {
        return levelConfs;
    }

    public int getMaxStar() {
        int max = 0;
        for (TitanSkillStarLevelConf lc : levelConfs) {
            if (lc != null && lc.starLv > max) {
                max = lc.starLv;
            }
        }
        return max;
    }

    public TitanSkillStarLevelConf getLevelConfByStar(int starLv) {
        for (TitanSkillStarLevelConf lc : levelConfs) {
            if (lc != null && lc.starLv == starLv) {
                return lc;
            }
        }
        return null;
    }

    /**
     * Build the 10 official 1.3.885 Titan battle-skill star configurations
     * (5 Bison + 5 Empress) verified against official Lua:
     *   - TitanBeast/TitanBeastGlobal.txt (GetTitanSkillStarDescriptionValues)
     *   - BattleEngine/BattleGlobal.txt & BattleEngine/Titan/TitanSpell_Plus.txt
     *   - TitanBeast/Config/TitanSkillStarConfigs.txt
     *   - TitanBeast/UI/DD_MB_TitanTalentUpgrade.txt (cost item 67240278 生物改造液)
     */
    public static Map<Integer, TitanSkillStarConf> createDefaultConfs() {
        Map<Integer, TitanSkillStarConf> map = new LinkedHashMap<Integer, TitanSkillStarConf>();

        // Cost item: 67240278 (生物改造液, exists in item.xml & DD_MB_TitanTalentUpgrade ItemSourceConfig)
        // Note: Client Reward expects 1-based level (cost.level - 1 == 0).
        int costItemGid = 67240278;
        int[] costCounts = new int[] { 20, 40, 80, 140, 220, 0 }; // index = curStar (0->1 uses [0], maxStar=5 has no cost)
        int[] fightPowers = new int[] { 0, 12000, 24000, 40000, 60000, 85000 };
        int[] reqSkillLvs = new int[] { 1, 1, 5, 10, 15, 20 }; // 1-based (client turns into max(0, req_lv - 1))

        // Bison (21) battle skills -> starGid
        // 1. 源能打击 (100925446) -> 源能战意 (84017171): 不屈·全兵种伤害提升
        map.put(100925446, buildValueStarConf(100925446, 84017171, 50462872,
                new int[] { 0, 10, 20, 30, 45, 60 }, costItemGid, costCounts, fightPowers, reqSkillLvs));
        // 2. 毁灭射线 (100925447) -> 毁灭锁定 (100990983): buff 234881143
        map.put(100925447, buildBuffStarConf(100925447, 100990983, 234881143,
                costItemGid, costCounts, fightPowers, reqSkillLvs));
        // 3. 源能守护 (100925448) -> 源能壁垒 (100990984): buff 234881144
        map.put(100925448, buildBuffStarConf(100925448, 100990984, 234881144,
                costItemGid, costCounts, fightPowers, reqSkillLvs));
        // 4. 壁垒光环 (101056517) -> 过载压制 (101056519): 敌方生化丧尸+中程攻击降低 (val/10 %)
        map.put(101056517, buildValueStarConf(101056517, 101056519, 50397279,
                new int[] { 0, 20, 40, 60, 80, 100 }, costItemGid, costCounts, fightPowers, reqSkillLvs));
        // 5. 致命光环 (101056518) -> 能量共振 (101056520): 己方部队攻击提升 (val/10 %)
        map.put(101056518, buildValueStarConf(101056518, 101056520, 50397254,
                new int[] { 0, 20, 40, 60, 80, 100 }, costItemGid, costCounts, fightPowers, reqSkillLvs));

        // Empress (20) battle skills -> starGid
        // 6. 骨刺 (100925442) -> 骨刺蓄势 (84017172): 坚毅·全兵种伤害提升
        map.put(100925442, buildValueStarConf(100925442, 84017172, 50462872,
                new int[] { 0, 10, 20, 30, 45, 60 }, costItemGid, costCounts, fightPowers, reqSkillLvs));
        // 7. 王之鼓舞 (100925443) -> 女皇猎杀 (100990985): buff 234881145
        map.put(100925443, buildBuffStarConf(100925443, 100990985, 234881145,
                costItemGid, costCounts, fightPowers, reqSkillLvs));
        // 8. 血腥盛宴 (100925444) -> 血宴狂化 (100990986): buff 234881142
        map.put(100925444, buildBuffStarConf(100925444, 100990986, 234881142,
                costItemGid, costCounts, fightPowers, reqSkillLvs));
        // 9. 首领光环 (101056514) -> 共生威压 (101056521): 敌方近程+远程攻击降低 (val/10 %)
        map.put(101056514, buildValueStarConf(101056514, 101056521, 50397279,
                new int[] { 0, 20, 40, 60, 80, 100 }, costItemGid, costCounts, fightPowers, reqSkillLvs));
        // 10. 虔诚光环 (101056515) -> 裂变庇护 (101056522): 己方部队防御和生命提升 (val/10 %)
        map.put(101056515, buildValueStarConf(101056515, 101056522, 50397255,
                new int[] { 0, 20, 40, 60, 80, 100 }, costItemGid, costCounts, fightPowers, reqSkillLvs));

        return map;
    }

    private static TitanSkillStarConf buildValueStarConf(
            int skillGid, int starGid, int effId, int[] effVals,
            int costItemGid, int[] costCounts, int[] fightPowers, int[] reqSkillLvs) {
        TitanSkillStarConf conf = new TitanSkillStarConf();
        conf.skillGid = skillGid;
        for (int star = 0; star < costCounts.length; star++) {
            List<Reward> cost = Lists.newArrayList();
            if (costCounts[star] > 0) {
                cost.add(new Reward(costItemGid, 1, costCounts[star]));
            }
            List<Integer> eff = (star == 0)
                    ? Lists.<Integer>newArrayList()
                    : Arrays.asList(effId, effVals[star]);
            conf.levelConfs.add(TitanSkillStarLevelConf.of(
                    starGid, star, cost, fightPowers[star], eff, reqSkillLvs[star]));
        }
        return conf;
    }

    private static TitanSkillStarConf buildBuffStarConf(
            int skillGid, int starGid, int buffGid,
            int costItemGid, int[] costCounts, int[] fightPowers, int[] reqSkillLvs) {
        TitanSkillStarConf conf = new TitanSkillStarConf();
        conf.skillGid = skillGid;
        for (int star = 0; star < costCounts.length; star++) {
            List<Reward> cost = Lists.newArrayList();
            if (costCounts[star] > 0) {
                cost.add(new Reward(costItemGid, 1, costCounts[star]));
            }
            List<Integer> eff = Collections.singletonList(buffGid);
            conf.levelConfs.add(TitanSkillStarLevelConf.of(
                    starGid, star, cost, fightPowers[star], eff, reqSkillLvs[star]));
        }
        return conf;
    }
}
