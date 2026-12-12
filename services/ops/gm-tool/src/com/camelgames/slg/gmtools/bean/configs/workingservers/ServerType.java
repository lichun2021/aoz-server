package com.camelgames.slg.gmtools.bean.configs.workingservers;

public enum ServerType {
    gameServer("gs",false),
    allianceWarServer("allianceWar",false),
    ssoServer("sso",true),
    paymentServer("payment",true),
    activityServer("activity",true),
    iconServer("icon",true),
    championServer("champion",true),
    kingdomwarServer("kingdomwar",true);
    private String type;
    private boolean isTheOnly;

    ServerType(String type,boolean isTheOnly){
        this.type = type;
        this.isTheOnly = isTheOnly;
    }
    
    public String getType(){
        return type;
    }
    
    public boolean isTheOnly() {
        return isTheOnly;
    }
}
