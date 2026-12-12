package com.camelgames.doomsdayserver.cross.bean;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "cross_a_s_c")
public class CrossAlliBattleServerConfig extends CrossServerConfig  {
	//=====处理非战斗消息
    private static final long serialVersionUID = -2666886612595632246L;

    public static final String EntryTableName = "cross_allibattle_server_config";
 
    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
}