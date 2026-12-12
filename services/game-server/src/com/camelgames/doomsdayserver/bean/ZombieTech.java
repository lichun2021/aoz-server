package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "zombie_tech")
public class ZombieTech extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732134060528L;

    private static final String EntryTableName = "zombie_tech";
    
    public final static int NOTOPEN = -1;
    public final static int DEFAULT_LEVEL = 0;
    
    private int useInCityDefence = 0;
    private List<Integer> storyStep = Lists.newArrayList();


    private long userId;

    /**
     * 科技 Map<GID, Level>
     */
    private Map<Integer, Integer> techs = Maps.newHashMap();


    private int gene = 0;

    private int geneTutorial = 0;


    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.techs = GameUtility.parseTypeCountStringToMap(rs.getString("techs"));
        this.useInCityDefence = rs.getInt("use_in_city_defence");
        this.storyStep = GameUtility.convertStringToList(rs.getString("story_step"), Integer.class);
        this.gene = rs.getInt("gene");
        this.geneTutorial = rs.getInt("gene_tutorial");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"user_id", "techs", "use_in_city_defence", "story_step", "gene", "gene_tutorial"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.userId, GameUtility.parseTypeCountMapToString(this.techs), this.useInCityDefence,
                GameUtility.convertListToString(this.storyStep), gene, geneTutorial};
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getTechs() {
        return techs;
    }

    public void setTechs(Map<Integer, Integer> techs) {
        this.techs = techs;
    }

 


    public int getTechLevel(int tech) {
        return this.techs.containsKey(tech) ? this.techs.get(tech) : NOTOPEN;
    }

    public void clearTech() {
        this.techs.clear();
    }
    
    public int getUseInCityDefence() {
        return useInCityDefence;
    }

    public void setUseInCityDefence(int useInCityDefence) {
        this.useInCityDefence = useInCityDefence;
    }
    
    public void addStoryStep(int step){
        storyStep.add(step);
    }
    
    public List<Integer> getStoryStep() {
        return storyStep;
    }

    public void setStoryStep(List<Integer> storyStep) {
        this.storyStep = storyStep;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }


    public Map<Integer, Integer> getDefaultTechs() {
        return getTechs();
    }

    public int getGene() {
        return gene;
    }

    public void setGene(int gene) {
        this.gene = gene;
    }

    public int getGeneTutorial() {
        return geneTutorial;
    }

    public void setGeneTutorial(int geneTutorial) {
        this.geneTutorial = geneTutorial;
    }
}
