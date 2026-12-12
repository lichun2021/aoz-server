package com.camelgames.doomsdayserver.googlecloudtranslate.schedule;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class CamelCloudTranslatorNameFactory implements ThreadFactory {

    private static AtomicInteger tag = new AtomicInteger(10000);

    @Override
    public Thread newThread(Runnable arg0) {
        Thread thread = new Thread(arg0);
        thread.setName("CamelCloudTranslatorEvt" + tag.getAndIncrement());
        return thread;
    }

}
