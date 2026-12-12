package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.ChannelUtil;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ManualAuditType;
import com.camelgames.doomsdayserver.GameEnums.MessageAuditCheckType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceGroup;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.ManualAudit;
import com.camelgames.doomsdayserver.bean.ManualAuditCache;
import com.camelgames.doomsdayserver.bean.MessageAuditCheckLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.AllianceChatAudit;
import com.camelgames.doomsdayserver.bean.mail.GroupChatAuditMail;
import com.camelgames.doomsdayserver.bean.mail.GroupChatMail;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.SingleChatAuditMail;
import com.camelgames.doomsdayserver.bean.mail.SingleChatMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceChatMail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreateAllianceAgenda;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendAllianceGroup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateAllianceAgenda;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateAllianceInfo;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.io.IOUtil;
import org.apache.commons.lang.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class MessageAuditService {

    public static MessageAuditService instance;

    protected GameStorageManager storageManager;
    protected JdbcDBTool dbTool;
    protected JdbcDBTool activityDBTool = GameStorageManager.getInstance().getActivityDBTool();
    private static String sql = "select open_time from server_loop_open_time where server_id=?";
    
    protected static final int BATCH_SIZE = 30;
    private static double threshold = 0.5;
    private static String zlbToken = "Age-of-Z_ebb29d46"; 
    private static String zlbUrl = "https://dispelspam.com/message";
    private static int timeoutSecond = 30;
    private static MessageAuditCheckType currentCheckType = MessageAuditCheckType.ZlbClever; // 默认使用智滤宝
    private static boolean manualAuditOpen = false; // 默认关闭人工审核
    private static Set<String> needAuditChannels = new HashSet<String>();
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private static ConcurrentLinkedQueue<Long> slowCountQueue = new ConcurrentLinkedQueue<Long>();
    private static AtomicLong closeAuditTimestamp = new AtomicLong(0L);
    private static int checkSecond = 300; // 5分钟内，时长超过3秒的请求达到10条，暂停过滤10分钟
    private static int restartSecond = 600; // 暂停过滤10分钟
    private static int slowCount = 10; // 时长超过3秒的请求达到10条
    private static long debugMilliSecond = 1000; // 超过1秒的请求，输出debug
    private static long errorMilliSecond = 3000; // 超过3秒的请求，输出error
    
    private static boolean newServer = false;
    private static long serverOpenTime = 0;
    private static int newServerDays = 7; // CN服，限制开服7天内新服的创建群聊数
    private static int userGroupChatLimit = 2; // CN服，限制开服7天内新服的创建群聊数
    private static int userGroupChatSeconds = 60 * 60; // CN服，限制开服7天内新服的创建群聊数
    private static int allianceDailyGroupChatLimit = 4; // CN服，限制开服7天内新服的创建群聊数
    private static int userSingleChatSeconds = 30 * 60;
    private static int userSingleChatLimit = 10;
    private static int userSingleChatBanSeconds = 24 * 60 * 60;
    
    public MessageAuditService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public void onBootstrap() {
        /*
         * 以下包体发出的消息都要走智滤宝审核
            camel_ios_cn
            camel_google_cn_tencent
            camel_google_cn_taptap
            camel_google_cn_baidu
            camel_google_cn_3839
            camel_google_cn
            camel_google_zhaoz
            camel_google_cn_wenming
        */
        needAuditChannels.addAll(ChannelUtil.getCNIOSChannel());
        needAuditChannels.addAll(ChannelUtil.getCNGoogleChannel());
        needAuditChannels.addAll(ChannelUtil.getMajiaChannel());
        executor.scheduleAtFixedRate(new ScheduleEvent() {

            @Override
            public void exec() {
                refreshCheckType();
                refreshManualaudit();
                checkNewServer();
                refreshCNServerAuditConfigs();
            }
        }, 60, 60, TimeUnit.SECONDS);

        executor.scheduleWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                doAudit();
            }
        }, 60, 1, TimeUnit.SECONDS);

    }
    
    private void checkNewServer() {
        activityDBTool.getJdbcTemplate().query(sql, new Object[] { ConstantConfig.server_id }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    serverOpenTime = rs.getLong("open_time");
                }
                return null;
            }
        });
        if ((Time.nowLong() - serverOpenTime) / Time.Day <= newServerDays) {
            newServer = true;
        }
        else {
            newServer = false;
        }
    }
    
    private void refreshCNServerAuditConfigs() {
        newServerDays =  SystemConfigService.instance.getNewServerDays();
        userGroupChatLimit = SystemConfigService.instance.getUserGroupChatLimit();
        userGroupChatSeconds = SystemConfigService.instance.getUserGroupChatSeconds();
        allianceDailyGroupChatLimit = SystemConfigService.instance.getAllianceDailyGroupChatLimit();
        userSingleChatSeconds = SystemConfigService.instance.getUserSingleChatSeconds();
        userSingleChatLimit = SystemConfigService.instance.getUserSingleChatLimit();
        userSingleChatBanSeconds = SystemConfigService.instance.getUserSingleChatBanSeconds();
    }
    
    public void checkGroupChatRestricted(long userId, long allianceId) {
        if (newServer) {
            int now = Time.nowInt();
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
            List<Integer> createTime = ext.getCreateGroupChatTime();
            List<Integer> toRemove = new ArrayList<>();
            for (Integer ct : createTime) {
                if (now - ct > userGroupChatSeconds)
                    toRemove.add(ct);
            }
            createTime.removeAll(toRemove);
            
            boolean permitUser = createTime.size() < userGroupChatLimit;
            Assertion.isTrue(permitUser, RPCErrorType.ErrorNewServerGroupChatLimit, "user="+userId+" alliance="+allianceId+" create too much group chat");
            
            AllianceInfo aInfo = AllianceService.instance.getAllianceInfo(allianceId);
            int lastGroupChat = aInfo.getLastCreateGroupChatTime();
            boolean permitAlliance = !Time.isSameDay(lastGroupChat * Time.Second, now * Time.Second) || aInfo.getDailyCreateGroupChatCount() < allianceDailyGroupChatLimit;
            Assertion.isTrue(permitAlliance, RPCErrorType.ErrorDailyGroupChatLimit, "user="+userId+" alliance="+allianceId+" create too much group chat");
            
            ext.addCreateGroupChatTime(now);
            
            aInfo.setDailyCreateGroupChatCount(Time.isSameDay(lastGroupChat * Time.Second, now * Time.Second) ? aInfo.getDailyCreateGroupChatCount()+1 : 1);
            aInfo.setLastCreateGroupChatTime(now);
            
            AccountExtService.instance.update(ext);
            AllianceService.instance.update(aInfo);
        }
    }
    
    // CN服 30分钟内私聊10个以上用户，自动禁言24小时
    public boolean isSingleChatRestricted(long userId) {
        if (newServer) {
            int now = Time.nowInt();
            Map<Long, Long> uids = new HashMap<>();
            List<SingleChatMail> mails = storageManager.query(SingleChatMail.class, userId);
            for (SingleChatMail mail : mails) {
                if (mail.getSender() == userId) {
                    if (uids.containsKey(mail.getReceiver())) {
                        uids.put(mail.getReceiver(), Math.max(uids.get(mail.getReceiver()), mail.getSendTime()));
                    } else {
                        uids.put(mail.getReceiver(), mail.getSendTime());
                    }
                }
            }
            if (uids.size() < userSingleChatLimit || userSingleChatLimit <= 0 || uids.isEmpty()) {
                return false;
            }
            int count = 0;
            for (long sendTime : uids.values()) {
                if (now - sendTime <= userSingleChatSeconds) {
                    count++;
                }
            }
            if (count >= userSingleChatLimit) {
                int endTime = now + userSingleChatBanSeconds;
                BanService.instance.SystemBanChat(userId, endTime, GameEnums.BanChatType.All);
                CommonResponse.getUpdate(userId).banChatEndTime = endTime;
                CommonResponse.getUpdate(userId).banChatType = GameEnums.BanChatType.All.id();
            }
            return count >= userSingleChatLimit;
        }
        return false;
    }
    
    public void refreshCheckType() {
        if (Bootstrap.isStarted()) {
            int methodId = SystemConfigService.instance.getMessageAuditMethod();
            checkSecond = SystemConfigService.instance.getMessageAuditTimeoutDuration();
            restartSecond = SystemConfigService.instance.getMessageAuditTimeoutRestart();
            slowCount = SystemConfigService.instance.getMessageAuditTimeoutCount();
            debugMilliSecond = SystemConfigService.instance.getMessageAuditSlowMilliSecond();
            errorMilliSecond = SystemConfigService.instance.getMessageAuditErrorMilliSecond();
            try {
                currentCheckType = IdEnum.get(MessageAuditCheckType.class, methodId);
                if (currentCheckType.equals(MessageAuditCheckType.NoCheck)) {
                    long close = closeAuditTimestamp.get();
                    if (close != 0) { // 由于智滤宝卡顿而关闭的，关闭超过10分钟则重新打开 TODO:出现过卡顿关闭，而之后不想重新打开智滤宝，则需要重启服务器
                        if (Time.nowLong() - close >= restartSecond * Time.Second) {
                            openMessageAudit();
                        }
                    }
                }
            } catch (Exception e) {
                currentCheckType = MessageAuditCheckType.NoCheck;
            }
        }
    }
    
    public static void closeMessageAudit(long timestamp) {
        int value = MessageAuditCheckType.NoCheck.id();
        SystemConfigService.instance.setMessageAuditMethod(value);
        closeAuditTimestamp.set(timestamp);
        currentCheckType = MessageAuditCheckType.NoCheck;
    }
    
    public static void openMessageAudit() {
        int value = MessageAuditCheckType.ZlbClever.id();
        SystemConfigService.instance.setMessageAuditMethod(value);
        currentCheckType = MessageAuditCheckType.ZlbClever;
    }
    
    public void refreshManualaudit() {
        if (Bootstrap.isStarted()) {
            manualAuditOpen = SystemConfigService.instance.isManualAuditOpen();
        }
    }
    
    public void doAudit() {
        if (Bootstrap.isStarted()) {
            doSingleChatMailAudit();
            doAllianceChatMailAudit();
            doAllianceChatMessageAudit();
            if (manualAuditOpen) doManualAudit();
        }
    }
    
    public boolean needAudit(String registerChannel, String loginChannel, String content) {
        if (content == null) return false;
        MessageAuditCheckType checkType = this.getMessageAuditCheckType();
        if (checkType == MessageAuditCheckType.NoCheck) return false;
        if (needAuditChannels.contains(registerChannel) || needAuditChannels.contains(loginChannel)) return true; // 国内渠道的需要过滤
        return false;
    }
    
    public boolean needManualAudit() {
        return manualAuditOpen;
    }
    
    public boolean checkContent(long userId, String messageType, String content) {
        if (StringUtils.isEmpty(content)) {
            return true;
        }
        MessageAuditCheckType checkType = this.getMessageAuditCheckType();
        switch (checkType) {
        case NoCheck:
        case AllPass:
            return true;
        case AllForbidden:
            addAuditLog(userId, messageType, content, checkType.toString(), "");
            return false;
        case ZlbClever:
            if (!newServer) { // 7天以上的老服不再使用智滤宝
                return true;
            }
        	String result = zlbAudit(userId, messageType, content);
        	if (result.contains("exception")) {
        		// if exception occurred, we block the message
        		addAuditLog(userId, messageType, content, checkType.toString(), result);
        		return false;
        	}
        	try {
        		JSONObject ret = new JSONObject(result);
				double ad = ret.getDouble("ad");
				double ex = ret.getDouble("external_sns");
				if (ad > threshold || ex > threshold) {
					ret.put("blocked:","true");
					addAuditLog(userId, messageType, content, checkType.toString(), ret.toString());
					return false;
				} else {
				    ret.put("blocked:","false");
				    addAuditLog(userId, messageType, content, checkType.toString(), ret.toString());
				    return true;
				}
        	} catch (JSONException e) {
        		// not gonna happen
        	}
        default:
            return true;
        }
    }
    
    public MessageAuditCheckType getMessageAuditCheckType() {
        return currentCheckType;
    }

    public void addAuditLog(long userId, String messageType, String message, String checkMethod, String result) {
        MessageAuditCheckLog log = new MessageAuditCheckLog();
        log.setUserId(userId);
        log.setMessageType(messageType);
        log.setMessage(message);
        log.setCheckType(checkMethod);
        log.setCheckResult(result);
        log.setCreateTime(Time.nowLong());
        this.storageManager.create(log);
    }
    
    private String zlbAudit(long userId, String messageType, String content) {
    	try {
    		ByteArrayOutputStream bos = new ByteArrayOutputStream();
			bos.write(content.getBytes());
			String utf8Str = bos.toString("UTF-8");
			JSONObject obj = new JSONObject();
			try {
				obj.put("product", zlbToken);
				obj.put("user_id", String.valueOf(userId));
				obj.put("message_type", messageType);
				obj.put("text", utf8Str);
				
				String jsonRet = zlbPost(userId, messageType, obj.toString());
				if (jsonRet.contains("error") || jsonRet.contains("exception")) {
					LoggerService.error("zlb exception occured:"+jsonRet);
					return "exception:"+jsonRet;
				}
				return jsonRet;
			} catch (JSONException e) {
				LoggerService.error("JSONexception:"+e.toString());
				return "JSONexception:"+e.toString();
			}	
		} catch (IOException e) {
			LoggerService.error("IOexception:"+e.toString());
			return "IOexception:"+e.toString();
		}
    }
    
	private static String zlbPost(long userId, String messageType, String jsonInputString) {
		String exception = "";
		HttpURLConnection conn = null;
		try {
			URL url = new URL(zlbUrl);
			conn = (HttpURLConnection)url.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/json; utf-8");
			conn.setRequestProperty("Accept", "application/json");
			conn.setConnectTimeout(timeoutSecond * 1000);
            conn.setReadTimeout(timeoutSecond * 1000);
			conn.setDoOutput(true);
			try(OutputStream os = conn.getOutputStream()) {
			    byte[] input = jsonInputString.getBytes("utf-8");
			    os.write(input);
			    os.flush();
	            os.close();
	            
	            long before = Time.nowLong();
	            int responseCode = conn.getResponseCode();
	            long after = Time.nowLong();
	            if (after - before >= debugMilliSecond) {
	                if (after - before >= errorMilliSecond) {
	                    recordSlowResponse(after);
	                    LoggerService.error("user {} messageType {} zlb cost milliseconds {} ms", userId, messageType, after-before);
	                } else {
	                    LoggerService.debug("user {} messageType {} zlb cost milliseconds {} ms", userId, messageType, after-before);
	                }
	            }
	            if (responseCode == 200) {
	                String responseStr = IOUtil.toString(conn.getInputStream(), "utf-8");
	                return responseStr;
	            } else {
	            	return "zlb return error:"+String.valueOf(responseCode);
	            }
			}
		} catch (IOException e) {
			exception = "exception:"+e.toString();
			LoggerService.error("IOexception:"+e.toString());
		}
		return exception;
	}
	
	private static void recordSlowResponse(long now) {
	    slowCountQueue.offer(now);
	    long first = slowCountQueue.peek();
	    while (now - first > checkSecond * Time.Second && !slowCountQueue.isEmpty()) {
	        first = slowCountQueue.poll();
	    }
	    if (now - first <= checkSecond * Time.Second && slowCountQueue.size() >= slowCount) {
	        closeMessageAudit(now);
	    }
	}
	
    private void doSingleChatMailAudit() {
        List<SingleChatAuditMail> list = dbTool.getList("select * from " + SingleChatAuditMail.EntryTableName + " limit " + BATCH_SIZE, new Object[] {},
                SingleChatAuditMail.class);
        if (list.size() > 0) {
            List<MailBasic> localList = Lists.newArrayList();
            for (SingleChatAuditMail m : list) {
                if (checkContent(m.getSender(), "singleChatMail", m.getContentStr())) {
                    localList.add(m.createSingleChatMail());
                }
                dbTool.delete(m);
            }
            if (localList.size() > 0) {
                MailService.instance.createLocalMails(localList, false);
            }
        }
    }
    
    private void doAllianceChatMailAudit() {
        List<GroupChatAuditMail> list = dbTool.getList("select * from " + GroupChatAuditMail.EntryTableName + " limit " + BATCH_SIZE, new Object[] {},
                GroupChatAuditMail.class);
        if (list.size() > 0) {
            List<MailBasic> localList = Lists.newArrayList();
            for (GroupChatAuditMail m : list) {
                Long userId = m.getUserId();
                Long groupId = m.getGroupId();
                if (groupId == 0) { // 全联盟邮件
                    if (checkContent(userId, "allianceChatMail", m.getContentStr())) {
                        long topicId = m.getTopicId();
                        Set<Long> notifyUsers = Sets.newHashSet();
                        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(m.getAllianceId());
                        for (AllianceMember member : members) {
                            notifyUsers.add(member.getUserId());
                        }
                        if (topicId == 0) { // 新发起的全联盟邮件，新邮件id就是后续的topicId
                            topicId = m.getId();
                        }
                        if (!m.getContentStr().isEmpty()) {
                            for (long receiverId : notifyUsers) {
                                localList.add(m.createGroupChatMail(receiverId, topicId));
                            }
                        }
                    }
                }
                else { // group mail
                    if (checkContent(userId, "groupChatMail", m.getContentStr())) {
                        AllianceGroup group = AllianceGroupService.instance.findById(m.getAllianceId(), m.getGroupId());
                        if (group != null ) {
                            for (long member : group.getMembers()) {
                                GroupChatMail mail = new GroupChatMail();
                                mail.setSender(userId);
                                mail.setAllianceId(group.getAllianceId());
                                mail.setReceiver(member);
                                mail.setUserId(member);
                                mail.setMailType(m.getMailType());
                                mail.setContent(m.getContent());
                                mail.setGroupId(group.getId());
                                mail.setAtUserId(m.getAtUserId());
                                localList.add(mail);
                            } 
                        }
                    }
                }
                dbTool.delete(m);
            }
            if (localList.size() > 0) {
                MailService.instance.createLocalMails(localList, false);
            }
        }
    }
    
    private void doAllianceChatMessageAudit() {
        List<AllianceChatAudit> list = dbTool.getList("select * from " + AllianceChatAudit.EntryTableName + " limit " + BATCH_SIZE, new Object[] {},
                AllianceChatAudit.class);
        if (!list.isEmpty()) {
            for (AllianceChatAudit entry : list) {
                UserInfo user = AccountService.instance.getUserInfo(entry.getUserId());
                if (user != null && user.getAllianceId() == entry.getAllianceId()) {
                    if (checkContent(entry.getUserId(), "allianceChatMessage", entry.getMessage())) {        
                        AllianceChat chatMsg = ChatService.instance.addAllianceMessage(user, entry.getMessage(), entry.getAtUserId());
                        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
                    }
                }
                dbTool.delete(entry);
            }
        }
    }
    
    private void doManualAudit() {
        List<ManualAuditCache> rows = dbTool.getList("select * from "+ManualAuditCache.EntryTableName
                +" where processed=false"
                +" limit "+BATCH_SIZE, 
                new Object[] {}, ManualAuditCache.class);
        for (ManualAuditCache mac : rows) {
            int auditType = mac.getAuditType();
            if (auditType == ManualAuditType.Signature.id()) processSignature(mac);
            else if (auditType == ManualAuditType.AllianceInfo.id()) processAllianceAnnouncement(mac);
        }
    }
    
    private void processSignature(ManualAuditCache mac) {
        // 按照send_time降序排列
        long userId = mac.getUserId();
        List<ManualAuditCache> rows = dbTool.getList("select * from "+ManualAuditCache.EntryTableName
                +" where user_id="+userId
                +" and audit_type="+ManualAuditType.Signature.id()
                +" order by send_time desc", 
                new Object[] {}, ManualAuditCache.class);
        JdbcDBTool activityTool = GameStorageManager.getInstance().getActivityDBTool();
        for (int i = 0; i < rows.size(); i++) {
            ManualAuditCache tmp = rows.get(i);
            if (i == 0) { //处理最新的条目
                List<ManualAudit> ma = activityTool.getList("select * from "+ManualAudit.EntryTableName
                        +" where user_id="+userId
                        +" and audit_type="+ManualAuditType.Signature.id(), 
                        new Object[] {}, ManualAudit.class);
                for (ManualAudit m : ma) activityTool.delete(m); // 删掉人工审核表中的旧数据
                boolean blocked = tmp.getBlocked();
                if (!blocked) { // 最新的条目通过了, 则删掉缓存表的该行
                    dbTool.delete(tmp);
                }
                else { //最新的条目未通过
                    tmp.setProcessed(true);
                    dbTool.update(tmp); // processed=true, 下次循环时select会跳过不处理
                    activityTool.save(tmp.correspondManualAuditObject(tmp)); // 插入最新的条目
                }
            }
            else dbTool.delete(tmp); //按send_time降序排列，删掉旧的条目
        }
    }
    
    private void processAllianceAnnouncement(ManualAuditCache mac) {
        // 按照send_time降序排列
        long allianceId = mac.getAllianceId();
        List<ManualAuditCache> rows = dbTool.getList("select * from "+ManualAuditCache.EntryTableName
                +" where alliance_id="+allianceId
                +" and audit_type="+ManualAuditType.AllianceInfo.id()
                +" order by send_time desc", 
                new Object[] {}, ManualAuditCache.class);
        JdbcDBTool activityTool = GameStorageManager.getInstance().getActivityDBTool();
        for (int i = 0; i < rows.size(); i++) {
            ManualAuditCache tmp = rows.get(i);
            if (i == 0) { //处理最新的条目
                List<ManualAudit> ma = activityTool.getList("select * from "+ManualAudit.EntryTableName
                        +" where alliance_id="+allianceId
                        +" and audit_type="+ManualAuditType.AllianceInfo.id(), 
                        new Object[] {}, ManualAudit.class); 
                for (ManualAudit m : ma) activityTool.delete(m); // 删掉人工审核表中的旧数据
                boolean blocked = tmp.getBlocked();
                if (!blocked) { // 最新的条目通过了, 则删掉缓存表的该行    
                    dbTool.delete(tmp);
                }
                else { //最新的条目未通过
                    tmp.setProcessed(true);
                    dbTool.update(tmp); // processed=true, 下次循环时select会跳过不处理
                    activityTool.save(tmp.correspondManualAuditObject(tmp)); // 插入最新的条目
                }
            }
            else dbTool.delete(tmp); //按send_time降序排列，删掉旧的条目
        }
    }

    public ManualAuditCache getManualAuditCacheByUserId(long userId, int auditType) {
        ManualAuditCache res = null;
        List<ManualAuditCache> mac = dbTool.getList("select * from "+ManualAuditCache.EntryTableName
                +" where user_id="+userId
                +" and audit_type="+auditType,
                new Object[] {}, ManualAuditCache.class);
        for (ManualAuditCache m : mac) {
            res = m; // 表中只保留了最新的一条
            break;
        }
        return res; // 可能存在人工审核时同一玩家又提交了更新的需审核内容
    }
    
    public void addSingleChatMail(SingleChatMail recvMail, String contentStr) {
        SingleChatAuditMail mail = new SingleChatAuditMail(recvMail, contentStr);
        this.storageManager.create(mail);
    }
    
    public RPCAllianceChatMail.Response addAllianceChatMail(UserInfo user, RPCAllianceChatMail.Request request) {
        long topicId = 0L; 
        if (request.topicId == null || (request.topicId != null && request.topicId == 0)) { // 新的联盟邮件
            GroupChatAuditMail auditMail = new GroupChatAuditMail(user, request);
            topicId = MailService.instance.prepareNewMail(auditMail); //不需要再用storageManager.create了，prepare包含了create
        }
        else {
            GroupChatAuditMail auditMail = new GroupChatAuditMail(user, request);
            Mails.prepareGroupChatAuditMail(auditMail, request.topicId); //不需要再用storageManager.create了，prepare包含了create
            topicId = request.topicId;
        }
        RPCAllianceChatMail.Response resp = new RPCAllianceChatMail.Response();
        resp.topicId = topicId; // 此处就要确定mail_co的id以作为topicId返回给客户端，而不是在发送的时候再创建mail_co
        return resp;
    }
    
    public void addAllianceChatMessage(UserInfo user, Long atUserId, String message) {
        AllianceChatAudit audit = new AllianceChatAudit();
        audit.setUserId(user.getId());
        audit.setAtUserId(atUserId == null ? -1 : atUserId);
        audit.setAllianceId(user.getAllianceId());
        audit.setSendTime(Time.nowLong());
        audit.setMessage(message);
        this.storageManager.create(audit);
    }
    
    public void addGroupChatMail(UserInfo user, AllianceGroup group, RPCSendAllianceGroup.Request request) {
        GroupChatAuditMail auditMail = new GroupChatAuditMail(user, group, request);
        this.storageManager.create(auditMail);
    }
    
    public void addSignatureAudit(UserInfo user, String signature, boolean isBlocked) {
        ManualAuditCache cache = new ManualAuditCache(user, signature, Time.nowInt(), isBlocked);
        this.storageManager.create(cache);
    }
    
    public void addAllianceInfoAudit(UserInfo user, RPCUpdateAllianceInfo.Request request, boolean isBlocked) {
        ManualAuditCache cache = new ManualAuditCache(user, request, Time.nowInt(), isBlocked);
        this.storageManager.create(cache);
    }
    
    public void addCreateAllianceAgendaAudit(UserInfo user, RPCCreateAllianceAgenda.Request request, int timeNow, boolean isBlocked) {
        ManualAuditCache cache = new ManualAuditCache(user, request, timeNow, isBlocked);
        this.storageManager.create(cache);
    }
    
    public void addUpdateAllianceAgendaAudit(UserInfo user, RPCUpdateAllianceAgenda.Request request, int timeNow, boolean isBlocked) {
        ManualAuditCache cache = new ManualAuditCache(user, request, timeNow, isBlocked);
        this.storageManager.create(cache);
    }
    
    public static void main(String[] argv) {
        List<Integer> createTime = new ArrayList<>();
        createTime.add(1639808020);
        createTime.add(1639808020);
        createTime.add(1639808020);
        createTime.add(1639808020);
        createTime.add(1639808021);
        createTime.add(1639808022);
        int now = 1639808020;
        List<Integer> toRemove = new ArrayList<>();
        for (Integer ct : createTime) {
            if (now - ct == 0)
                toRemove.add(ct);
        }
        createTime.removeAll(toRemove);
        System.out.print(createTime.toString());
    }
    
}
