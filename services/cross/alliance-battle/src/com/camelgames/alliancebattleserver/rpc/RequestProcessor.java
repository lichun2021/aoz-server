package com.camelgames.alliancebattleserver.rpc;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang.StringUtils;
import org.msgpack.util.json.JSONUnpacker;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.RegexPatternTypeFilter;

import com.camelgames.Constants;
import com.camelgames.alliancebattleserver.Bootstrap;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleVoidResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;

public class RequestProcessor {
    protected Map<RPCAction, RPCMethod> methodMap;
    protected List<String> handlerPackages;
    protected List<RPCFilter> filters;

    private static RequestProcessor instance;

    public static RequestProcessor getInstance() {
        return instance;
    }

    public void init() throws Exception {
        instance = this;
        methodMap = new HashMap<RPCAction, RPCMethod>();

        if (handlerPackages != null) {
            for (String basePackage : handlerPackages) {
                String[] packageArr = basePackage.split("\\.");
                if (!ConstantConfig.is_allow_test_api && packageArr[packageArr.length - 1].equalsIgnoreCase("test")) {
                    continue;
                }
                ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
                scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*Handler")));
                for (BeanDefinition bd : scanner.findCandidateComponents(basePackage)) {
                    String className = bd.getBeanClassName();
                    try {
                        addRPCMethodFromHandler(Class.forName(className).newInstance());
                    } catch (Exception e) {
                        LoggerService.error("addRPCMethodFromHandler class " + className + " error!", e);
                    }
                }
            }
        }
    }

    private boolean isHandlerMethod(Method pMethod) {
        if (!Modifier.isPublic(pMethod.getModifiers())) {
            return false; // Ignore methods, which aren't public
        }
        if (pMethod.getDeclaringClass() == Object.class) {
            return false; // Ignore methods from Object.class
        }
        if (!pMethod.isAnnotationPresent(RPCMethodAnnotation.class)) {
            return false; // Ignore methods without RPCMethod annotation
        }
        if (pMethod.getParameterTypes().length != 2) {
            return false; // Ignore methods without RPCMethod annotation
        }
        if (pMethod.getParameterTypes()[0] != RequestContext.class) {
            return false;
        }
        if (!MessageBase.class.isAssignableFrom(pMethod.getParameterTypes()[1])) {
            return false;
        }
        if (pMethod.getParameterTypes()[1].getAnnotation(MessageAction.class) == null) {
            return false;
        }
        return true;
    }

    private void addRPCMethodFromHandler(Object handler) throws Exception {
        Class<?> handerClazz = handler.getClass();
        LoggerService.debug("addRPCMethodFromHander class " + handerClazz.getName());
        while (handerClazz != Object.class) {
            RPCAnnotation handlerAnnotation = (RPCAnnotation) handerClazz.getAnnotation(RPCAnnotation.class);
            if (handlerAnnotation == null) {
                handerClazz = handerClazz.getSuperclass();
                continue;
            }

            for (Method method : handerClazz.getMethods()) {
                if (!isHandlerMethod(method))
                    continue;
                RPCMethod rpcMethod = new RPCMethod(method, handler);
                if (!methodMap.containsKey(rpcMethod.getAction())) {
                    methodMap.put(rpcMethod.getAction(), rpcMethod);
                    rpcMethod.setWarning(handlerAnnotation.isWarning());
                    if (handlerAnnotation.internal()) {
                        rpcMethod.setInternal(true);
                        rpcMethod.setInternalToken(handlerAnnotation.internalToken());
                    }
                } else {
                    throw RPCExceptions.unknow();
                }
            }
            handerClazz = handerClazz.getSuperclass();
        }

    }

    public ResponseMessage processRequest(RequestContext context) {
        long time = Time.nowLong();
        long allStartTime = Time.nowLong();
        CrossResponseMessage responseMessage = null;
        boolean failed = false;
        if (!Bootstrap.started) {
            return getErrorResponse(context, RPCExceptions.error(RPCErrorType.ErrorCloseServer));
        }
        try {
            context.begin();
            if (filters != null) {
                for (int i = 0; i < filters.size(); i++) {
                    filters.get(i).before(context);
                }
            }
            LoggerService.trace("time 2 = " + (Time.nowLong() - time));
            time = Time.nowLong();
            ResponseMessage invokeResult = null;

            if (context.getRpcMethod().isStatic()) {
                invokeResult = (ResponseMessage) context.getRpcMethod().getMethod().invoke(null, context, context.getCurrentRequest());
            } else {
                invokeResult = (ResponseMessage) context.getRpcMethod().getMethod().invoke(context.getRpcMethod().getDeclaringClassInstance(), context, context.getCurrentRequest());
            }
            LoggerService.trace("time 3 = " + (Time.nowLong() - time));
            time = Time.nowLong();
            if (filters != null) {
                for (int i = filters.size() - 1; i >= 0; i--) {
                    filters.get(i).after(context);
                }
            }
            if (context.getRpcMethod().isReturnVoid()) {
                responseMessage = (AlliBattleResponseMessage) context.getRpcMethod().getResponseMessageClass().newInstance();
                ((AlliBattleVoidResponseMessage) responseMessage).setAction(context.getRpcMethod().getAction().id());
            } else {
                if (context.getCurrentRequest().getAction() == RPCAction.crossHeartBeat.id()) {
                    responseMessage = (CrossResponseMessage) invokeResult;
                } else {
                    responseMessage = (AlliBattleResponseMessage) invokeResult;
                }
            }
            responseMessage.success = true;
            responseMessage.sid = context.getCurrentRequest().commonRequest.sid;
            if (context.getCurrentRequest() instanceof AlliBattleRequestMessage) {
                responseMessage.userId = ((AlliBattleRequestMessage) context.getCurrentRequest()).userId;
            }
            if (context.getCurrentRequest() instanceof CrossRequestMessage) {
                responseMessage.requestSendTimestamp = ((CrossRequestMessage) context.getCurrentRequest()).sendTimestamp;
            }
            LoggerService.trace("time 4 = " + (Time.nowLong() - time));
            time = Time.nowLong();
        } catch (Throwable e) {
            Throwable exception = e;
            while (exception.getCause() != null) {
                exception = exception.getCause();
            }
            RPCError rpcError = null;
            if (exception instanceof RPCError) {
                rpcError = ((RPCError) exception);
                LoggerService.error(rpcError);
            } else {
                // if (exception instanceof UnknownException) {
                // rpcError = RPCExceptions.error(RPCErrorType.ErrorDataError);
                // } else {
                rpcError = RPCExceptions.error(RPCErrorType.ErrorInvokeError, exception.getMessage());
                // }
                rpcError.initCause(exception);
            }

            LoggerService.error(rpcError);
            responseMessage = getErrorResponse(context, rpcError);
            failed = true;
        }

        CrossUser requestUser = context.getUser();
        long currentWarId = context.getCurrentWarId();
        boolean isWatcher = context.isWatcher();
        long watcherUser = context.getWatchUser();
        int watchserver = context.getWatchServer();

        try {
            if (failed) {
                context.fail();
                if (context.getIoSession() != null) {
                    context.getIoSession().write(responseMessage);
                }
            } else {
                context.end();
                LoggerService.trace("time 5 = " + (Time.nowLong() - time));
                time = Time.nowLong();
                if (context.getIoSession() != null) {
                    responseMessage.alliBattleSendTime = Time.nowLong();
                    context.getIoSession().write(responseMessage);
                }
                LoggerService.logRequest();
                context.sendAllMessages();
                context.syncViewData();
            }
        } catch (Throwable exception) {
            RPCError rpcError = RPCExceptions.error(RPCErrorType.ErrorInvokeError, exception.getMessage());
            rpcError.initCause(exception);
            responseMessage = getErrorResponse(context, rpcError);
            LoggerService.error(exception.getMessage(), exception);
            if (context.getIoSession() != null) {
                context.getIoSession().write(responseMessage);
            }
        } finally {
            context.clear();
        }

        LoggerService.trace("time 6 = " + (Time.nowLong() - time));

        String method = context.rpcMethod.getAction().toString();
        String requestUserId = requestUser == null ? "null" : requestUser.getId() + "";
        Object requestServerId = requestUser == null ? "null" : requestUser.getServerId();
        if (isWatcher) {
            requestUserId = watcherUser + "";
            requestServerId = watchserver;

        }

        if (responseMessage.commonResponse.conf == null) {
            switch (context.rpcMethod.getAction()) {
            case watchAlliBattle:
            case crossWarReportInfo:
            case syncAlliBattle:
            case crossWarScoreRankBoard:
            case getKillEnemyRankBoard:
                LoggerService.debug("uid={},ttime={},watcher:{},warId:{},serverId={}, method={}, request={}, output={} ", new Object[] { requestUserId,Time.nowLong() - allStartTime, isWatcher,
                        currentWarId, requestServerId, method, context.getCurrentRequest(), responseMessage.getClass().getSimpleName() });
                break;

            default:
                LoggerService.debug("uid={},ttime={},isWatcher:{},warId:{},serverId={}, method={}, request={}, output={} {}", new Object[] { requestUserId, Time.nowLong() - allStartTime,  isWatcher,
                        currentWarId, requestServerId, method, context.getCurrentRequest(), responseMessage, responseMessage.getClass().getSimpleName(), responseMessage });
            }
        }

        return responseMessage;
    }

    public CrossResponseMessage getErrorResponse(RequestContext context, RPCError rpcError) {
        try {
            CrossResponseMessage ret = rpcError.getResponseMessage();
            if (ret == null) {
                if (context.getRpcMethod().getResponseMessageClass() == AlliBattleResponseMessage.class) {
                    ret = new RPCUpdateAlliBattle.Response();
                } else {
                    ret = (CrossResponseMessage) context.getRpcMethod().getResponseMessageClass().newInstance();
                }
            }

            ret.error = rpcError.getCode();
            ret.success = false;
            ret.sid = context.getCurrentRequest().commonRequest.sid;
            if (context.getCurrentRequest() instanceof AlliBattleRequestMessage) {
                AlliBattleRequestMessage currentRequest = (AlliBattleRequestMessage) context.getCurrentRequest();
                ret.userId = currentRequest.userId;
            }
            return ret;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public RequestContext generateRequest(byte[] data) throws Exception {
        RequestMessage message = parseMessage(data);
        return generateRequest(message);
    }

    private RequestMessage parseMessage(byte[] data) {
        try {
            int action = MessageBase.parseAction(MyMessagePack.getInstance(), data);
            RPCMethod method = methodMap.get(RPCAction.get(action));
            if (method == null)
                throw RPCExceptions.error(RPCErrorType.ErrorNoSuchMethod, " action name:" + action);
            return MyMessagePack.getInstance().read(data, method.getRequestMessageClass());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public RequestContext generateRequest(RequestMessage message) throws Exception {
        RPCMethod method = methodMap.get(RPCAction.get(message.getAction()));
        RequestContext requestContext = RequestContext.newInstance();
        requestContext.setRpcMethod(method);
        requestContext.setCurrentRequest(message);
        return requestContext;
    }

    @SuppressWarnings("resource")
    public RequestContext generateRequest(String methodName, Map<String, Object> data, HttpServletRequest request) throws Exception {
        RPCMethod method = methodMap.get(RPCAction.valueOf(methodName));
        JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(JsonUtils.toString(data).getBytes()));
        Object result = unpacker.read(method.getRequestMessageClass());
        RequestMessage requestMessage = (RequestMessage) result;
        RequestContext rpcContext = generateRequest(requestMessage);
        rpcContext.setHttpRequest(request);
        if (StringUtils.equals(request.getServletPath(), Constants.http_test_uri_prefix) && ConstantConfig.is_allow_test_api) {
            setTestToken(rpcContext, data);
        }

        return rpcContext;
    }

    private void setTestToken(RequestContext rpcContext, Map<String, Object> data) {
        if (data.containsKey("user_id")) {
            rpcContext.setCurrentUser(MathUtils.parseLong(data.get("user_id")));
        }
    }

    public List<RPCFilter> getFilters() {
        return filters;
    }

    public void setFilters(List<RPCFilter> filters) {
        this.filters = filters;
    }

    public List<String> getHandlerPackages() {
        return handlerPackages;
    }

    public void setHandlerPackages(List<String> handlerPackages) {
        this.handlerPackages = handlerPackages;
    }

    public Map<RPCAction, RPCMethod> getMethodMap() {
        return methodMap;
    }

    protected Map<String, String> convertParameterMap(Map<String, String[]> parameterMap) {
        Map<String, String> convertMap = new HashMap<String, String>();
        for (Entry<String, String[]> entry : parameterMap.entrySet()) {
            if (entry.getValue() == null || entry.getValue().length == 0) {
                convertMap.put(entry.getKey(), null);
            } else {
                convertMap.put(entry.getKey(), entry.getValue()[0]);
            }
        }
        return convertMap;
    }

}
