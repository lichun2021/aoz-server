package com.camelgames.doomsdayserver;

public interface ConnectionHandle {
	
	public void onDisconnected(int serverId);
	
	public void onConnected(int serverId);
	
}
