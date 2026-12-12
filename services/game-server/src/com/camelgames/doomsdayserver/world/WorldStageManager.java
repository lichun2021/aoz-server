package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.StageInfo;

public class WorldStageManager extends WorldEntityProcessor<WorldStage> {
    private WorldStage worldStage = new WorldStage();

    @Override
    protected WorldStage get(long id) {
        return worldStage;
    }


    @Override
    protected void add(WorldStage stage) {
        throw new RuntimeException("unsupported!");
    }

    @Override
    protected void update(WorldStage stage) {
        stage.getSource().copyFrom(stage);
    }

    @Override
    protected void delete(WorldStage stage) {
        throw new RuntimeException("unsupported!");
    }

    private WorldStage getStage(boolean readOnly) {
        WorldStage stage = WorldEntityManager.instance.getEntity(WorldStage.class, 0);
        if (stage == null) {
            return null;
        }
        return stage.begin(readOnly);
    }

    public WorldStage getStageRead() {
        return getStage(true);
    }

    public WorldStage getStageWrite() {
        return getStage(false);
    }

    public static WorldStageManager getInstance() {
        return WorldEntityManager.instance.getProcessor(WorldStage.class);
    }

    public void fillData(WorldStage worldStage, StageInfo stage) {
        worldStage.setStageId(stage.getId());
        worldStage.setStageLevel(stage.getStageLevel());
        worldStage.setStartTime(stage.getStartTime());
        worldStage.setBeginFinishTime(stage.getBeginFinishTime());
        worldStage.setForceFinishTime(stage.getForceFinishTime());
    }

}
