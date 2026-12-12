package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;

public class PortalService {
    public static PortalService instance;
    protected GameStorageManager storageManager;

    public PortalService() {
        instance = this;
    }
    
    
}
