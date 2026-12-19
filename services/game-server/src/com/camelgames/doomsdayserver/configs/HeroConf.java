package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class HeroConf extends MessageBase {
    int gid;
    int type;
    int rank;
    int maxLevel;
    int maxStar;
    int pieceId;
    int universalPieceId;
    float growthRate;
    int basicSkillGid;
    int pieces;
    int activeSkillGid;
    int unlockCost;

    List<HeroStarConf> starConfs;
    Set<Integer> powerGroups;
    Map<Integer, Integer> pieceNumbers;
    List<Integer> pieceStage;
    
    List<Integer> unlockSkillID;
    
    public static class HeroStarConf extends MessageBase {
        int pieceCount;
        List<Integer> ability;

        @MessageField(name = "c")
        public int getPieceCount() {
            return pieceCount;
        }

        @MessageField(name = "abi")
        public List<Integer> getAbility() {
            return ability;
        }

        public HeroStarConf() {

        }

        public HeroStarConf(int pieceCount, String abilityStr) {
            this.pieceCount = pieceCount;
            abilityStr = abilityStr.trim();
            if (abilityStr.equals("0") || StringUtils.isEmpty(abilityStr)) {
                this.ability = new ArrayList<Integer>();
            } else {
                this.ability = GameUtility.splitAsIntegerList(abilityStr, ",");
            }
        }
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        type = row.getCellByName("type").getInt();
        rank = row.getCellByName("rank").getInt();
        maxLevel = ConfUtil.getDataLevel(row.getCellByName("maxLevel").getInt());
        maxStar = row.getCellByName("maxStar").getInt();
        pieces = row.getCellByName("pieces0").getInt();
        this.pieceId = row.getCellByName("piecesID1").getInt();
        this.universalPieceId = row.getCellByName("piecesID2").getInt();
        this.starConfs = new ArrayList<HeroConf.HeroStarConf>();
        for (int i = 0; i < maxStar; ++i) {
            starConfs.add(new HeroStarConf(row.getInt("pieces" + i), row.getString("ability" + (i+1))));
        }
        powerGroups = new HashSet<>();
        for (String s : row.getCellByName("superpowerGroup").getString().split(",")) {
            if (s != null && !s.isEmpty()) powerGroups.add(Integer.parseInt(s));
        }
        pieceNumbers = new TreeMap<>();
        for  (String s : row.getCellByName("superpowerNumber").getString().split(";")) {
            if (s != null && !s.isEmpty()) {
                String[] kv = s.split(",");
                if (kv.length != 2) continue;
                pieceNumbers.put(Integer.parseInt(kv[1]), Integer.parseInt(kv[0]));
            }
        }
        pieceStage = GameUtility.convertStringToList(row.getCellByName("pieceStage").getString(), Integer.class);
        basicSkillGid = row.getInt("basicSkillID");
        activeSkillGid = row.getInt("activeSkillGid");
        unlockCost = row.getInt("unlockCost");
        if (row.getCellByName("unlockSkillID") != null) {
            unlockSkillID = GameUtility.splitAsIntegerList(row.getCellByName("unlockSkillID").getString(), ",");
        }
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }
    
    @MessageField(name = "pi")
    public int getPieces(){
        return pieces;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "rank")
    public int getRank() {
        return rank;
    }

    @MessageField(name = "m_lv")
    public int getMaxLevel() {
        return maxLevel;
    }

    @MessageField(name = "m_star")
    public int getMaxStar() {
        return maxStar;
    }

    @MessageField(name = "p_id")
    public int getPieceId() {
        return pieceId;
    }

    @MessageField(name = "up_id")
    public int getUniversalPieceId() {
        return universalPieceId;
    }

    @MessageField(name = "s_lvs")
    public List<HeroStarConf> getStarConfs() {
        return starConfs;
    }

    @MessageField(name = "g_r")
    public float getGrowthRate() {
        return growthRate;
    }
    
    @MessageField(name = "b_s_g")
    public int getBasicSkillGid(){
        return basicSkillGid;
    }
    
    @MessageField(name = "a_s_g")
    public int getActiveSkillGid() {
        return activeSkillGid;
    }
    
    @MessageField(name = "unl_c")
    public int getUnlockCost(){
        return unlockCost;
    }
    
    @MessageField(name="sp_g")
    public Set<Integer> getPowerGroups() {
        return powerGroups;
    }
    
    public Map<Integer, Integer> getPowerNumbers() {
        return pieceNumbers;
    }
    
    public HeroStarConf getStarConf(int star) {
        return star > 0 && star <= starConfs.size() ? starConfs.get(star-1) : null;
    }

    @MessageField(name = "ul_sk_id")
    public List<Integer> getUnlockSkillID() {
        return unlockSkillID;
    }
    
    public List<Integer> getPieceStages() {
        return pieceStage;
    }
    
    public int getPieceStage(int piece) {
        if (pieceStage == null || pieceStage.isEmpty() || piece < pieceStage.get(0)) {
            return 0;
        }
        for (int i = 0; i < pieceStage.size()-1; i++) {
            if (piece >= pieceStage.get(i) && piece < pieceStage.get(i+1)) {
                return i+1;
            }
        }
        return pieceStage.size();
    }

    @MessageField(name = "eq")
    public List<Integer> getEquipmentGids() {
        return com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.getHeroEquipmentGids(gid);
    }

    @MessageField(name = "eq_ul")
    public boolean isEquipmentUnlock() {
        return com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.isHeroEquipmentUnlocked(gid);
    }

    private List<Integer> tlozHeroSkill = new java.util.ArrayList<Integer>();

    @MessageField(name = "tloz_sk")
    public List<Integer> getTlozHeroSkill() {
        return tlozHeroSkill;
    }

    public void setTlozHeroSkill(List<Integer> skills) {
        this.tlozHeroSkill = (skills != null) ? skills : new java.util.ArrayList<Integer>();
    }
}
