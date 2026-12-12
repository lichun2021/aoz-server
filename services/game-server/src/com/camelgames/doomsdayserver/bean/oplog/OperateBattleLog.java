package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "OperateBattleLog_")
public class OperateBattleLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_battle_log";

    protected int pvp;
    protected int fastPvp;
    protected int pve;
    protected int gatherFood;
    protected int gatherOil;
    protected int gatherRareEarth;
    protected int gatherIron;
    protected int gatherMojo;
    protected int gatherHighEnergeOre;
    protected int ruins;
    protected int challenge;
    protected int rebel;
    protected int territoryDef;
    protected boolean eliteWar;
    protected boolean eliteAdvanture;
    protected boolean kingdomWar;
    protected boolean crossKingdomWar;
    protected boolean spaceWar;
    protected boolean legendWar;
    protected boolean allivs;
    protected boolean allivsBet;
    protected int[][] remKillLevels = new int[][] { { -1, -1 }, { -1, -1 }, { -1, -1 } };

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.pvp = rs.getInt("pvp");
        this.fastPvp = rs.getInt("fastpvp");
        this.pve = rs.getInt("pve");
        this.gatherFood = rs.getInt("gather_f");
        this.gatherOil = rs.getInt("gather_o");
        this.gatherRareEarth = rs.getInt("gather_r");
        this.gatherIron = rs.getInt("gather_i");
        this.gatherMojo = rs.getInt("gather_g");
        this.gatherHighEnergeOre = rs.getInt("gather_h");
        this.ruins = rs.getInt("ruins");
        this.challenge = rs.getInt("challenge");
        this.rebel = rs.getInt("rebel");
        this.territoryDef = rs.getInt("terri_def");
        this.eliteWar = rs.getBoolean("elite_war");
        this.eliteAdvanture = rs.getBoolean("elite_advt");
        this.kingdomWar = rs.getBoolean("realm_war");
        this.crossKingdomWar = rs.getBoolean("cross_rw");
        this.spaceWar = rs.getBoolean("void_war");
        this.legendWar = rs.getBoolean("legend_war");
        this.allivs = rs.getBoolean("chapion_war");
        this.allivsBet = rs.getBoolean("chapion_war_bet");
        for (int remId = 0; remId < 3; remId++) {
            for (int index = 0; index < 2; index++) {
                remKillLevels[remId][index] = rs.getInt("level_" + (remId + 1) + "_" + (index + 1));
            }
        }

    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "pvp", "fastpvp", "pve", "gather_f", "gather_o", "gather_r",
                "gather_i", "gather_g", "gather_h", "ruins", "challenge",
                "rebel", "terri_def", "elite_war", "elite_advt", "realm_war", "cross_rw", "void_war", "legend_war", "chapion_war", "chapion_war_bet", "level_1_1", "level_1_2", "level_2_1", "level_2_2",
                "level_3_1", "level_3_2" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, this.pvp, this.fastPvp, this.pve, this.gatherFood, this.gatherOil,
                this.gatherRareEarth, this.gatherIron, this.gatherMojo, this.gatherHighEnergeOre,
                this.ruins, this.challenge, this.rebel, this.territoryDef, this.eliteWar, this.eliteAdvanture, this.kingdomWar, this.crossKingdomWar, this.spaceWar, this.legendWar, this.allivs,
                this.allivsBet, remKillLevels[0][0], remKillLevels[0][1], remKillLevels[1][0], remKillLevels[1][1], remKillLevels[2][0], remKillLevels[2][1] };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getPvp() {
        return pvp;
    }

    public int getFastPvp() {
        return fastPvp;
    }

    public int getPve() {
        return pve;
    }

    public int getGatherFood() {
        return gatherFood;
    }

    public int getGatherIron() {
        return gatherIron;
    }

    public int getGatherMojo() {
        return gatherMojo;
    }

    public int getRuins() {
        return ruins;
    }

    public int getChallenge() {
        return challenge;
    }

    public int getRebel() {
        return rebel;
    }

    public int getTerritoryDef() {
        return territoryDef;
    }

    public boolean isEliteWar() {
        return eliteWar;
    }

    public boolean isEliteAdvanture() {
        return eliteAdvanture;
    }

    public boolean isKingdomWar() {
        return kingdomWar;
    }

    public boolean isCrossKingdomWar() {
        return crossKingdomWar;
    }

    public boolean isSpaceWar() {
        return spaceWar;
    }

    public boolean isLegendWar() {
        return legendWar;
    }

    public boolean isAllivs() {
        return allivs;
    }

    public void setPvp(int pvp) {
        this.pvp = pvp;
    }

    public void setFastPvp(int fastPvp) {
        this.fastPvp = fastPvp;
    }

    public void setPve(int pve) {
        this.pve = pve;

    }

    public void setGatherFood(int gatherFood) {
        this.gatherFood = gatherFood;
    }

    public void setGatherIron(int gatherIron) {
        this.gatherIron = gatherIron;
    }

    public void setGatherMojo(int gatherMojo) {
        this.gatherMojo = gatherMojo;
    }

    public void setRuins(int ruins) {
        this.ruins = ruins;
    }

    public void setChallenge(int challenge) {
        this.challenge = challenge;
    }

    public void setRebel(int rebel) {
        this.rebel = rebel;
    }

    public void setTerritoryDef(int territoryDef) {
        this.territoryDef = territoryDef;
    }

    public void setEliteWar(boolean eliteWar) {
        this.eliteWar = eliteWar;
    }

    public void setEliteAdvanture(boolean eliteAdvanture) {
        this.eliteAdvanture = eliteAdvanture;
    }

    public void setKingdomWar(boolean kingdomWar) {
        this.kingdomWar = kingdomWar;
    }

    public void setCrossKingdomWar(boolean crossKingdomWar) {
        this.crossKingdomWar = crossKingdomWar;
    }

    public void setSpaceWar(boolean spaceWar) {
        this.spaceWar = spaceWar;
    }

    public void setLegendWar(boolean legendWar) {
        this.legendWar = legendWar;
    }

    public void setAllivs(boolean allivs) {
        this.allivs = allivs;
    }

    public boolean isAllivsBet() {
        return allivsBet;
    }

    public void setAllivsBet(boolean allivsBet) {
        this.allivsBet = allivsBet;
    }

    public int getGatherOil() {
        return gatherOil;
    }

    public void setGatherOil(int gatherOil) {
        this.gatherOil = gatherOil;
    }

    public int getGatherRareEarth() {
        return gatherRareEarth;
    }

    public void setGatherRareEarth(int gatherRareEarth) {
        this.gatherRareEarth = gatherRareEarth;
    }

    public int getGatherHighEnergeOre() {
        return gatherHighEnergeOre;
    }

    public void setGatherHighEnergeOre(int gatherHighEnergeOre) {
        this.gatherHighEnergeOre = gatherHighEnergeOre;
    }

    public void change(int gt, int current, int cityLevel) {
        OperateBattleType bt = IdEnum.get(OperateBattleType.class, gt);
        switch (bt) {
        case Pvp:
            this.pvp++;
            break;
        case FastPvp:
            this.fastPvp++;
            break;
        case Pve:
            this.pve++;
            break;
        case GatherFood:
            this.gatherFood++;
            break;
        case GatherOil:
            this.gatherOil++;
            break;
        case GatherRareEarth:
            this.gatherRareEarth++;
            break;
        case GatherIron:
            this.gatherIron++;
            break;
        case GatherMojo:
            this.gatherMojo++;
            break;
        case Ruins:
            this.ruins++;
            break;
        case Challenge:
            this.challenge++;
            break;
        case Rebel:
            this.rebel++;
            break;
        case GatherHighEnergeOre:
            this.gatherHighEnergeOre++;
            break;
        case territoryDef:
            this.territoryDef++;
            break;
        case EliteWar:
            this.eliteWar = true;
            break;
        case EliteAdvanture:
            this.eliteAdvanture = true;
            break;
        case KingdomWar:
            this.kingdomWar = true;
            break;
        case CrossKingdomWar:
            this.crossKingdomWar = true;
            break;
        case SpaceWar:
            this.spaceWar = true;
            break;
        case LegendWar:
            this.legendWar = true;
            break;
        case Allivs:
            this.allivs = true;
            break;
        case AllivsBet:
            this.allivsBet = true;
            break;
        default:
            break;
        }
        lastTime = Time.nowInt();
        this.cityLevel = cityLevel;
    }

    public void addRemKill(int id, int level) {
        id--;
        if (id >= 0 && id < remKillLevels.length) {
            if (remKillLevels[id][0] < 0) {
                remKillLevels[id][0] = level;
            } else if (remKillLevels[id][1] < 0) {
                remKillLevels[id][1] = level;
            }
        }
    }

}