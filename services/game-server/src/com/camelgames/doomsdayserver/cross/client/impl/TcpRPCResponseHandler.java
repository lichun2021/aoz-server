package com.camelgames.doomsdayserver.cross.client.impl;

import com.camelgames.doomsdayserver.CrossForwardOptimize;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.doomsdayserver.battlechat.callbacks.BCCallbackEvent;
import com.camelgames.doomsdayserver.buildActivity.callback.BuildActivityCallbackEvent;
import com.camelgames.doomsdayserver.catchfish.callback.CatchFishCallbackEvent;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.cross.client.callbacks.CrossCallbackEvent;
import com.camelgames.doomsdayserver.cross.client.callbacks.CrossForwardRequestCallback;
import com.camelgames.doomsdayserver.cross.schedule.CrossServerMaintainEvent;
import com.camelgames.doomsdayserver.crosskingdomwar.callbacks.CrossKingdomWarCallbackEvent;
import com.camelgames.doomsdayserver.crosslaba.callbacks.CLCallbackEvent;
import com.camelgames.doomsdayserver.crossmine.callbacks.CrossMineCallbackEvent;
import com.camelgames.doomsdayserver.expeditionwar.callbacks.EWCallbackEvent;
import com.camelgames.doomsdayserver.giveflower.callback.GiveFlowerCallBackEvent;
import com.camelgames.doomsdayserver.grouppurchasing.callback.GroupPurchasingCallbackEvent;
import com.camelgames.doomsdayserver.legendwar.callbacks.LWCallbackEvent;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossServerHeartBeat;
import com.camelgames.doomsdayserver.race.callback.AlliVsServerCallbackEvent;
import com.camelgames.doomsdayserver.royalwar.callback.RWCallbackEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.spacewar.callbacks.STWarCallbackEvent;
import com.camelgames.doomsdayserver.supercarnival.callback.SuperCarnivalWarCallbackEvent;
import com.camelgames.doomsdayserver.survivalwar.callback.SWCallbackEvent;
import com.camelgames.doomsdayserver.threekingdom.callbacks.TKCallbackEvent;
import com.camelgames.doomsdayserver.unrivaledMonthly.callback.UnrivaledMonthlyCallBackEvent;
import com.camelgames.doomsdayserver.valleywar.callbacks.ValleyWarCallbackEvent;
import com.camelgames.tools.Time;
import org.apache.mina.core.service.IoHandlerAdapter;
import org.apache.mina.core.session.IoSession;
import org.reflections.Reflections;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.RegexPatternTypeFilter;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public class TcpRPCResponseHandler extends IoHandlerAdapter {

    static ConcurrentHashMap<Class<? extends AlliBattleResponseMessage>, Class<? extends CrossCallbackEvent>> register = new ConcurrentHashMap<Class<? extends AlliBattleResponseMessage>, Class<? extends CrossCallbackEvent>>();

    static {
        addRegister(CrossCallbackEvent.class);
        addRegister(AlliVsServerCallbackEvent.class);
        addRegister(CrossForwardRequestCallback.class);
        addRegister(CrossKingdomWarCallbackEvent.class);
        addRegister(STWarCallbackEvent.class);
        addRegister(CLCallbackEvent.class);
        addRegister(LWCallbackEvent.class);
        addRegister(CrossMineCallbackEvent.class);
        addRegister(EWCallbackEvent.class);
        addRegister(BCCallbackEvent.class);
        addRegister(SuperCarnivalWarCallbackEvent.class);
        addRegister(ValleyWarCallbackEvent.class);
        addRegister(GroupPurchasingCallbackEvent.class);
        addRegister(TKCallbackEvent.class);
//        addRegister(CombineRealmCallbackEvent.class);
//        addRegister(RCCallbackEvent.class);
//        addRegister(EmpireWarCallbackEvent.class);
//        addRegister(SurvialWarCallbackEvent.class);
        addRegister(CatchFishCallbackEvent.class);
        addRegister(BuildActivityCallbackEvent.class);
        addRegister(RWCallbackEvent.class);
        addRegister(SWCallbackEvent.class);
        addRegister(GiveFlowerCallBackEvent.class);
        addRegister(UnrivaledMonthlyCallBackEvent.class);
    }

    private static List<String> searchClassBySpring(String packagename) {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*")));
        Set<BeanDefinition> classList = scanner.findCandidateComponents(packagename);
        List<String> list = new ArrayList<String>();
        for (BeanDefinition bd : classList) {
            list.add(bd.getBeanClassName());
        }
        return list;
    }

    private static List<String> searchCrossCallbackEventClassByReflection(String packageName) {
        Reflections reflections = new Reflections(packageName);
        List<String> list = new ArrayList<>();
        for (Class<? extends CrossCallbackEvent> callbackClass : reflections.getSubTypesOf(CrossCallbackEvent.class)) {
            if (GameUtility.isSpringComponent(callbackClass) && GameUtility.isInPackage(callbackClass.getName(), packageName)) {
                list.add(callbackClass.getName());
            }
        }
        return list;
    }

    private static void addRegister(Class<?> clazz) {
        String packageName = clazz.getPackage().getName();
        List<String> classNames = ConstantConfig.useNewReflectLib ? searchCrossCallbackEventClassByReflection(packageName) : searchClassBySpring(packageName);
        try {
            for (String className : classNames) {
                Class<?> beanClass = Class.forName(className);
                if (CrossCallbackEvent.class.isAssignableFrom(beanClass)) {
                    Field field = beanClass.getField("clazz");
                    Class<? extends AlliBattleResponseMessage> key = (Class<? extends AlliBattleResponseMessage>) field.get(null);
                    Class<? extends CrossCallbackEvent> value = (Class<? extends CrossCallbackEvent>) beanClass;
                    register.put(key, value);
                }
            }
        } catch (Exception e) {
            LoggerService.error("TcpRPCResponseHandler init error! clazz=" + clazz.getName(), e);
            throw new RuntimeException(e);
        }
    }

    public TcpRPCResponseHandler() {

    }

    @Override
    public void messageReceived(IoSession session, Object message) throws Exception {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("callback ==== {}  =  {}", message.getClass().getName(), message.toString());
        }
        if(message.getClass().getName().equals(RPCCrossServerHeartBeat.Response.class.getName())) {
        	LoggerService.trace("TcpRPCResponseHandler messageReceived calss:{},msg :{}",message.getClass().getName(),message.toString());
        }
        
        if (CrossForwardOptimize.needOptimizeInA(message)) {
            return;
        }

        if (message instanceof ResponseMessage) {
            try {
                Class<? extends CrossCallbackEvent> clazz = register.get(message.getClass());
                LoggerService.trace("receive response:{},msgClass:{},callbackClazz:{}", message, message.getClass(), clazz);
                if (clazz != null) {
                    CrossCallbackEvent event = clazz.newInstance();
                    event.init((ResponseMessage) message);
                    ScheduleEventManager.instance.exeuteEvent(event);
                }
            } catch (Exception e) {
                LoggerService.error(this.getClass().getSimpleName() + " error " + e.getMessage());
            }
        }
    }
    
    @Override
    public void exceptionCaught(IoSession session, Throwable cause) throws Exception {
        try {
            String causeStr = cause.getMessage();
            if (causeStr.length() > 1000) {
                causeStr = causeStr.substring(0, 1000);
            }
            //不直接记录call stack的原因是有时候call stack相关的内容太多，可能会把磁盘占满
            LoggerService.logCrossTcpError("TcpRPCResponseHandler tcp exception! info={}", causeStr);
        } catch (Exception e) {

        }
        super.exceptionCaught(session, cause);
    }

    @Override
    public void sessionClosed(IoSession session) throws Exception {
        Integer serverId = (Integer) session.getAttribute(ServerProtocol.server_id);
        Integer connectorId = (Integer) session.getAttribute(ServerProtocol.connecter_id);
        LoggerService.debug("cross server session close:{}, server_id:{} connector_id:{}", session, serverId, connectorId);
        ScheduleEventManager.instance.exeuteEvent(new CrossServerMaintainEvent(Time.nowLong(), serverId));
        CrossServerProxy.instance.closeConnection(serverId, connectorId);
    }

}