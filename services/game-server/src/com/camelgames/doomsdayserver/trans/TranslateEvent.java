package com.camelgames.doomsdayserver.trans;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TextService;

/**
 * 最老的一个版本自动翻译处理，现在已经不用了，用CamelCloudTranslate相关机制代替
 * 
 * @author ocean
 *
 * @param <T>
 */
@Deprecated
public class TranslateEvent<T extends TransBasic> implements Runnable {

    private TransBasic[] texts;
    private GameLanguage to;
    private List<Runnable> callbacks = new ArrayList<Runnable>();

    public String getEventId() {
        StringBuilder str = new StringBuilder();
        for (TransBasic text : texts) {
            str.append(text.getId()).append(text.getDefaultLan().toString());
        }
        return str.toString() + to.toString();
    }

    public TranslateEvent(TransBasic[] texts, GameLanguage to) {
        this.texts = texts;
        this.to = to;
    }

    public TranslateEvent(TransBasic text, GameLanguage to) {
        this(new TransBasic[] { text }, to);
    }

    public synchronized void addCallback(Runnable runnable) {
        callbacks.add(runnable);
    }

    public synchronized void addCallback(List<Runnable> runnables) {
        callbacks.addAll(runnables);
    }

    public List<Runnable> getCallbacks() {
        return callbacks;
    }

    @Override
    public void run() {
        boolean failed = false;
        int count = 0;
        String[] transStrs = new String[texts.length];
        for (int i = 0; i < texts.length; i++) {
            String str = texts[i].getText(texts[i].getDefaultLan());
            if (str != null) {
                count += str.length();
            }
            String transStr = TranslateManager.instance.doTranslate(str, texts[i].getDefaultLan(), to);
            if (transStr != null) {
                transStrs[i] = transStr;
            } else {
                failed = true;
            }
        }
        if (failed) {
            return;
        }
        RequestContext context = RequestContext.newInstance();
        try {
            context.begin();
            TranslateManager.instance.updateTransBytes(count);
            for (int i = 0; i < texts.length; i++) {
                LoggerService.debug("trans id {} type {} from {} to {}", texts[i].getId(), texts[i].getClass().getSimpleName(), texts[i].getDefaultLan(), to.toString());
                texts[i].setText(to, transStrs[i]);
                TextService.instance.update(texts[i]);
            }
            if (!failed) {
                synchronized (this) {
                    for (Runnable callback : callbacks) {
                        callback.run();
                    }
                }
            }
        } catch (Throwable e) {
            failed = true;
            LoggerService.error(e.getMessage(), e);
            e.printStackTrace();
        } finally {
            try {
                if (failed) {
                    context.fail();
                } else {
                    context.end();
                    context.sendAllMessages();
                    context.syncViewData();
                }
            } catch (Throwable e2) {
                e2.printStackTrace();
                LoggerService.error(e2.getMessage(), e2);
            } finally {
                context.clear();
            }

        }
    }
}
