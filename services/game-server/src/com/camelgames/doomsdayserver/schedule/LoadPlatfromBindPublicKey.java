package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.platformbind.channel.PlatformBindAPPSI;
import com.camelgames.doomsdayserver.platformbind.channel.PlatformBindAppGallery;
import com.camelgames.doomsdayserver.platformbind.channel.PlatformBindGameCenter;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LoadPlatfromBindPublicKey extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            loadKey();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadKey() {
        StringBuilder log = new StringBuilder();
        PlatformBindGameCenter.loadAppgcKey(null, log);
        LoggerService.debug(log.toString());

        log = new StringBuilder();
        PlatformBindAPPSI.loadAppsiKey(log);
        LoggerService.debug(log.toString());

        log = new StringBuilder();
        PlatformBindAppGallery.loadAppGalleryKey(log);
        LoggerService.debug(log.toString());
    }

    @Override
    public String getId() {
        return "LoadPlatfromBindPublicKey";
    }

}
