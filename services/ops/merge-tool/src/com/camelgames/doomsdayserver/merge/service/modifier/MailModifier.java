package com.camelgames.doomsdayserver.merge.service.modifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.MailCo;
import com.camelgames.doomsdayserver.bean.mail.MailLanguageText;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.storage.EntryObject;

public class MailModifier extends EntryModifier {
    Map<Long, Long> mailTextIdMap = new ConcurrentHashMap<Long, Long>();
    Map<Long, Long> mailIdMap = new ConcurrentHashMap<Long, Long>();

    private long lastMailTextId = 0;

    private AtomicLong lastMailId;

    @Override
    public EntryObject before(EntryObject entry) {
        if (entry == null) {
            LoggerService.debug("check class start: entry = null");
            return null;
        }
        //LoggerService.debug("check class start:" + entry.getClass().getSimpleName());
        if (entry instanceof MailText) {
            lastMailTextId = ((MailText) entry).getId();
        } else if (entry instanceof MailBasic) {
            if (((MailBasic) entry).getTitle() != 0 || ((MailBasic) entry).getContent() != 0) {
                if (!mailTextIdMap.containsKey(((MailBasic) entry).getTitle())
                        || !mailTextIdMap.containsKey(((MailBasic) entry).getContent())) {
                    LoggerService.debug("check class MailBasic mail title or content  is not maping class:" + entry.getClass() + " id:"
                            + ((MailBasic) entry).getTitle() + " content:" + ((MailBasic) entry).getContent());
                } else {
                    LoggerService.debug("check class MailBasic :" + entry.getClass().getSimpleName() + " set " + entry.getEntryObjectId() + " oldT:"
                            + ((MailBasic) entry).getTitle() + "  newT:" + mailTextIdMap.get(((MailBasic) entry).getTitle()) + " oldC:"
                            + ((MailBasic) entry).getContent() + " newC:" + mailTextIdMap.get(((MailBasic) entry).getContent()));
                }
            }
            if (mailTextIdMap.containsKey(((MailBasic) entry).getTitle())) {
                ((MailBasic) entry).setTitle(mailTextIdMap.get(((MailBasic) entry).getTitle()));

            }
            if (mailTextIdMap.containsKey(((MailBasic) entry).getContent())) {
                ((MailBasic) entry).setContent(mailTextIdMap.get(((MailBasic) entry).getContent()));
            }

            if (mailIdMap.containsKey(((MailBasic) entry).getId())) {
                ((MailBasic) entry).setId(mailIdMap.get(((MailBasic) entry).getId()));
            } else {
                LoggerService.debug("discard mail id is not maping class:" + entry.getClass() + " id:" + ((MailBasic) entry).getId());

                return null;
            }
        } else if (entry instanceof MailCo) {
            long oldMailId = ((MailCo) entry).getId();
            long newMailId = lastMailId.getAndIncrement();
            ((MailCo) entry).setId(newMailId);
            mailIdMap.put(oldMailId, newMailId);
        } else if (entry instanceof MailLanguageText) {
            LoggerService.debug("discard mail language id=" + entry.getEntryObjectId() + " oldtextId :" + ((MailLanguageText) entry).getTextId() + " new testId:"
                    + mailTextIdMap.get(((MailLanguageText) entry).getTextId()));
            if (mailTextIdMap.containsKey(((MailLanguageText) entry).getTextId())) {
                ((MailLanguageText) entry).setTextId(mailTextIdMap.get(((MailLanguageText) entry).getTextId()));
            }
        }
        return entry;
    }

    @Override
    public void after(EntryObject entry) {
        //LoggerService.debug("check class alter:" + entry.getClass().getSimpleName());
        if (lastMailTextId > 0 && entry instanceof MailText) {
            mailTextIdMap.put(lastMailTextId, ((MailText) entry).getId());
            LoggerService.debug("check class add mailTextid old :" + lastMailTextId + " set " + ((MailText) entry).getId() + " size:" + mailTextIdMap.size());
            lastMailTextId = 0;
        }
    }

    @Override
    public void init(MergeParams params) {
        lastMailId = new AtomicLong(params.targetResource.getJdbcTool().getJdbcTemplate().queryForLong("select max(id) + 10000 from mail_co"));
        LoggerService.debug("init mail modifier, lastMailId is " + lastMailId);
    }

}
