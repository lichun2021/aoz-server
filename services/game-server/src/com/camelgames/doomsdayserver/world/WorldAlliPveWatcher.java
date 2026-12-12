package com.camelgames.doomsdayserver.world;

public class WorldAlliPveWatcher extends MapNodeTroop {

    public WorldAlliPveWatcher(long id) {
        super(id);
    }
    

    @Override
    protected MapNodeTroop newInstance(long id) {
        return new WorldAlliPveWatcher(id);
    }
    
    @Override
    public void delete() {
        // TODO Auto-generated method stub
        super.delete();
    }
    
}
