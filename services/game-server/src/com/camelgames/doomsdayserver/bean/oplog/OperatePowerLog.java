package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "operate_power_log_")
public class OperatePowerLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_power_log";

    private long troop;
    private long building;
    private long academyTech;
    private long defence;
    private long equip;
    private long pure;
    private long pet;
    private long badge;
    private long hero; 
    private long zombieGene;
    private long decorate;
    private long fighter;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        troop = rs.getLong("troop");
        building = rs.getLong("building");
        academyTech = rs.getLong("academy_tech");
        defence = rs.getLong("defence");
        equip = rs.getLong("equip");
        pure = rs.getLong("pure");
        pet = rs.getLong("pet");
        badge = rs.getLong("badge");
        hero = rs.getLong("hero");
        zombieGene = rs.getLong("zombie_gene");
        decorate = rs.getLong("decorate");
        fighter = rs.getLong("fighter");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "troop", "building", "academy_tech", "defence", "equip", "pure", "pet",  "badge", "hero", "zombie_gene", "decorate", "fighter"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, troop, building, academyTech, defence, equip, pure, pet, badge, hero, zombieGene, decorate, fighter };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "troop", "building", "academy_tech", "defence", "equip", "pure", "pet", "badge", "hero", "zombie_gene", "decorate", "fighter" };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getTroop() {
        return troop;
    }

    public long getBuilding() {
        return building;
    }

    public long getAcademyTech() {
        return academyTech;
    }

    public long getDefence() {
        return defence;
    }

    public long getEquip() {
        return equip;
    }

    public long getPure() {
        return pure;
    }

    public long getPet() {
        return pet;
    }

    public long getBadge() {
        return badge;
    }

    public long getHero() {
        return hero;
    }

    public void setTroop(long troop) {
        this.troop = troop;
    }

    public void setBuilding(long building) {
        this.building = building;
    }

    public void setAcademyTech(long academyTech) {
        this.academyTech = academyTech;
    }

    public void setDefence(long defence) {
        this.defence = defence;
    }

    public void setEquip(long equip) {
        this.equip = equip;
    }

    public void setPure(long pure) {
        this.pure = pure;
    }

    public void setPet(long pet) {
        this.pet = pet;
    }

    public void setBadge(long badge) {
        this.badge = badge;
    }

    public void setHero(long hero) {
        this.hero = hero;
    }
    
    public long getZombieGene() {
        return zombieGene;
    }
    
    public void setZombieGene(long zombieGene) {
        this.zombieGene = zombieGene;
    }

    public long getDecorate() {
        return decorate;
    }

    public void setDecorate(long decorate) {
        this.decorate = decorate;
    }

    public long getFighter() {
        return fighter;
    }

    public void setFighter(long fighter) {
        this.fighter = fighter;
    }
}
