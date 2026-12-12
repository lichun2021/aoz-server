package com.camelgames.doomsdayserver.googlecloudtranslate;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.googlecloudtranslate.bean.CamelCloudTranslateLog;
import com.camelgames.doomsdayserver.googlecloudtranslate.schedule.CamelCloudTranslatorEvent;
import com.camelgames.doomsdayserver.googlecloudtranslate.schedule.CamelCloudTranslatorNameFactory;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.storage.RamCache;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.MD5;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;

public class CamelCloudTranslator {

    public static CamelCloudTranslator instance = new CamelCloudTranslator();
    private static ExecutorService translatorScheduleExecutor = Executors.newScheduledThreadPool(4, new CamelCloudTranslatorNameFactory());

    private int apiType; // 0:关闭翻译 1:谷歌翻译 2:微软翻译 3:先谷歌后微软 4:先微软后谷歌 5: 谷歌高级翻译(带术语表)
    private int apiCount; // 每天翻译数量
    private RamCache cache = null; //onBootstrap会初始化

    private JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    private JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    private CamelCloudTranslateLog findTranslateText(String md5) {
        List<CamelCloudTranslateLog> list = this.getReadDbTool().queryList("select * from " + CamelCloudTranslateLog.EntryTableName + " where md5='" + md5 + "'", CamelCloudTranslateLog.class,
                new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public void onBootstrap() throws Exception {
        checkParams();
        cache = new RamCache("CamelCloudTranslator");
        cache.setDefaultxLifeTime(3600 * 24 * 1000l);

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                checkParams();
            }

            @Override
            public String getId() {
                return "CamelTranslator";
            }
        }, Time.Second * 120, Time.Second * 120);
    }

    private void checkParams() {
        int newApiType = 0;
        int newApiCount = 0;
        List<Map> rows = this.getReadDbTool().getList("select * from camel_cloud_translate_api where server_id=" + ConstantConfig.server_id, new Object[] {});
        for (Map row : rows) {
            newApiType = ((Number) row.get("new_api_type")).intValue();
            newApiCount = ((Number) row.get("new_api_count")).intValue();
            break;
        }
        this.apiType = newApiType;
        this.apiCount = newApiCount;
    }

    public int getApiType() {
        return apiType;
    }

    public int getApiCount() {
        return apiCount;
    }

    public void doTranslate(long userId, long chatType, long chatId, int sid) {
        translatorScheduleExecutor.submit(new CamelCloudTranslatorEvent(userId, chatType, chatId, sid));
    }

    public String doTranslate(long userId, GameLanguage language, int serverId, long chatId, long chatType, String originalContent,
            GameLanguage fromLan) {
        return doTranslate(userId, language, serverId, chatId, chatType, originalContent, fromLan, false);
    }
    
    public String doTranslate(long userId, GameLanguage language, int serverId, long chatId, long chatType, String originalContent,
            GameLanguage fromLan, boolean onlyCache) {
        String tranText = "";
        if (this.apiType == 0) {
            return tranText;
        }

        String defText = originalContent.replace("\"", " ");
        //String defText = transBasic.getText(transBasic.getDefaultLan()).replace("\"", " ");
        String md5 = MD5.Encoder(defText) + "_" + language.id();

        Object obj = cache.get(md5);
        if (obj != null) {
            tranText = obj.toString();
            LoggerService.debug("translate find from RamCache md5 {} originalContent {} tranText {}", md5, originalContent, tranText);
        } else {
            CamelCloudTranslateLog log = this.findTranslateText(md5);
            if (onlyCache && log == null) {
                return tranText;
            }
            if (log == null) {
                if (!SystemConfigService.instance.doGoogleCloudTranslate(userId)) {
                    return tranText;
                }
                if (apiType == 1) {
                    LoggerService.debug("CamelCloudTranslator, not support apiType!type={}", apiType);
//                    tranText = GoogleCloudTranslateManager.doTranslate(user.getId(), defText, user.getLanguage());
                } else if (apiType == 2) {
                    tranText = MicrosoftCloudTranslateManager.doTranslate(userId, defText, language);
                } else if (apiType == 3) {
                    LoggerService.debug("CamelCloudTranslator, not support apiType!type={}", apiType);
//                    tranText = GoogleCloudTranslateManager.doTranslate(user.getId(), defText, user.getLanguage());
//                    if (Strings.isNullOrEmpty(tranText)) {
//                        tranText = MicrosoftCloudTranslateManager.doTranslate(user.getId(), defText, user.getLanguage());
//                    }
                } else if (apiType == 4) {
                    LoggerService.debug("CamelCloudTranslator, not support apiType!type={}", apiType);
//                    tranText = MicrosoftCloudTranslateManager.doTranslate(user.getId(), defText, user.getLanguage());
//                    if (Strings.isNullOrEmpty(tranText)) {
//                        tranText = GoogleCloudTranslateManager.doTranslate(user.getId(), defText, user.getLanguage());
//                    }
                } else if (apiType == 5) {
                    tranText = GoogleCloudTranslateManager.doTranslate(userId, defText, language);
                } else {
                    LoggerService.debug("CamelCloudTranslator, not support apiType!type={}", apiType);
                }
                if (Strings.isNullOrEmpty(tranText)) {
                    return tranText;
                }
                log = new CamelCloudTranslateLog();
                log.setMd5(md5);
                log.setDefLan(fromLan.id());
                log.setDefText(defText);
                log.setTranLan(language.id());
                log.setTranText(tranText);
                log.setUserId(userId);
                log.setServerId(serverId);
                log.setDateId(OperateLogService.instance.getDateId(Time.nowLong()));
                log.setChatId(chatId);
                log.setChatType(chatType);
                log.setApiType(this.apiType);
                getWriteDbTool().save(log);
            } else {
                tranText = log.getTranText();
                LoggerService.debug("translate find from translate log md5 {} originalContent {} tranText {}", md5, originalContent, tranText);
            }
            cache.set(md5, tranText);
        }
        return tranText;
    }

    public synchronized String doTranslate(UserInfo user, long chatId, long chatType, TransBasic transBasic) {
        return doTranslate(user.getId(), user.getLanguage(), user.getServerId(), chatId, chatType, transBasic.getText(transBasic.getDefaultLan()),
                transBasic.getDefaultLan());
    }

}
