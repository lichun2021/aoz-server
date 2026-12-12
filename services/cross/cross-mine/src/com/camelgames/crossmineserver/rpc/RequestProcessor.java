package com.camelgames.crossmineserver.rpc;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import org.msgpack.util.json.JSONUnpacker;
import org.reflections.Reflections;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.RegexPatternTypeFilter;

import com.camelgames.ServerProtocol;
import com.camelgames.crossmineserver.Bootstrap;
import com.camelgames.crossmineserver.service.CrossMineLoggerService;
import com.camelgames.crossmineserver.service.CrossMineMessageService;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleVoidResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine.RPCCrossMineServerError;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class RequestProcessor {
    protected Map<RPCAction, RPCMethod> methodMap;
    protected List<String> handlerPackages;
    protected List<RPCFilter> filters;

    private static RequestProcessor instance;

    public static RequestProcessor getInstance() {
        return instance;
    }

    public List<String> searchHandlerBySpring(String basePackage) {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*Handler")));
        List<String> list = new ArrayList<String>();
        for (BeanDefinition bd : scanner.findCandidateComponents(basePackage)) {
            list.add(bd.getBeanClassName());
        }
        return list;
    }

    public List<String> searchHandlerByReflections(String basePackage) {
        CrossMineLoggerService.debug("use Reflections search handler!package={}", basePackage);
        Reflections reflections = new Reflections(basePackage);
        List<String> list = new ArrayList<String>();
        for (Class<? extends Object> handlerClass : reflections.getTypesAnnotatedWith(RPCAnnotation.class)) {
            if (GameUtility.isSpringComponent(handlerClass)) {
                if (handlerClass.getSimpleName().matches(".*Handler")) {
                    list.add(handlerClass.getName());
                }
            }
        }
        return list;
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
                List<String> handlerClassNames = ConstantConfig.useNewReflectLib ? searchHandlerByReflections(basePackage) : searchHandlerBySpring(basePackage);
                for (String className : handlerClassNames) {
                    if (!ConstantConfig.is_allow_test_api && className.toLowerCase().indexOf(".test") != -1) {
                        CrossMineLoggerService.error("addRPCMethodFromHandler not allow test !class=" + className);
                        continue;
                    }
                    try {
                        addRPCMethodFromHandler(Class.forName(className).newInstance());
                    } catch (Exception e) {
                        CrossMineLoggerService.error("addRPCMethodFromHandler class " + className + " error!", e);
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
        CrossMineLoggerService.debug("addRPCMethodFromHander class " + handerClazz.getName());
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
        CrossResponseMessage responseMessage = null;
        boolean failed = false;
        boolean dropRequest = false;
        if (!Bootstrap.isStarted()) {
            return getErrorResponse(context, RPCExceptions.error(RPCErrorType.ErrorCloseServer));
        }
        try {
            context.begin();
            if (filters != null) {
                for (int i = 0; i < filters.size(); i++) {
                    filters.get(i).before(context);
                }
            }
            CrossMineLoggerService.trace("time 2 = " + (Time.nowLong() - time));
            time = Time.nowLong();
            ResponseMessage invokeResult = null;

            if (context.getRpcMethod().isStatic()) {
                invokeResult = (ResponseMessage) context.getRpcMethod().getMethod().invoke(null, context, context.getCurrentRequest());
            } else {
                invokeResult = (ResponseMessage) context.getRpcMethod().getMethod().invoke(context.getRpcMethod().getDeclaringClassInstance(), context, context.getCurrentRequest());
            }
            CrossMineLoggerService.trace("time 3 = " + (Time.nowLong() - time));
            time = Time.nowLong();
            if (filters != null) {
                for (int i = filters.size() - 1; i >= 0; i--) {
                    filters.get(i).after(context);
                }
            }
            if (context.getRpcMethod().isReturnVoid()) {
                responseMessage = (CrossResponseMessage) context.getRpcMethod().getResponseMessageClass().newInstance();
                ((AlliBattleVoidResponseMessage) responseMessage).setAction(context.getRpcMethod().getAction().id());
            } else {
                responseMessage = (CrossResponseMessage) invokeResult;
            }
            responseMessage.success = true;
            responseMessage.sid = context.getCurrentRequest().commonRequest.sid;
            responseMessage.userId = ((CrossRequestMessage) context.getCurrentRequest()).userId;
            CrossRequestMessage currentRequest = (CrossRequestMessage) context.getCurrentRequest();
            if (currentRequest instanceof AlliBattleRequestMessage) {
                AlliBattleRequestMessage reqMsg = (AlliBattleRequestMessage) currentRequest;
                if (reqMsg.transactionId != null) {
                    ((AlliBattleResponseMessage) responseMessage).transactionId = reqMsg.transactionId;
                }
            }
            CrossMineLoggerService.trace("time 4 = " + (Time.nowLong() - time));

            if (context.getRpcMethod().getRpcAnnotation().noReturn()) {
                dropRequest = true;
            }

            if (context.getIoSession() != null && !dropRequest) {
                Integer serverId = (Integer) context.getIoSession().getAttribute(ServerProtocol.key);
                if (serverId != null) {
                    CrossMineMessageService.instance.addMessageLog(serverId, responseMessage);
                }
            }
            time = Time.nowLong();
        } catch (Throwable e) {
            Throwable exception = e;
            while (exception.getCause() != null) {
                exception = exception.getCause();
            }
            RPCError rpcError = null;
            if (exception instanceof RPCError) {
                rpcError = ((RPCError) exception);
                CrossMineLoggerService.error(rpcError);
            } else {
                CrossMineLoggerService.error("unknow exception ", e);
                rpcError = RPCExceptions.error(RPCErrorType.ErrorInvokeError, exception.getMessage());
                rpcError.initCause(exception);
            }
            responseMessage = getErrorResponse(context, rpcError);
            failed = true;
        }

        try {
            if (failed) {
                context.fail();
                if (context.getIoSession() != null) {
                    context.getIoSession().write(responseMessage);
                }
            } else {
                context.end();
                CrossMineLoggerService.trace("time 5 = " + (Time.nowLong() - time));
                time = Time.nowLong();
                if (context.getIoSession() != null && !dropRequest) {
                    context.getIoSession().write(responseMessage);
                }
                CrossMineLoggerService.logRequest();
                context.sendAllMessages();
            }
        } catch (Throwable exception) {
            RPCError rpcError = RPCExceptions.error(RPCErrorType.ErrorInvokeError, exception.getMessage());
            rpcError.initCause(exception);
            responseMessage = getErrorResponse(context, rpcError);
            CrossMineLoggerService.error(exception.getMessage(), exception);
            if (context.getIoSession() != null) {
                context.getIoSession().write(responseMessage);
            }
        } finally {
            context.clear();
        }

        CrossMineLoggerService.trace("time 6 = " + (Time.nowLong() - time));

        return responseMessage;
    }

    public CrossResponseMessage getErrorResponse(RequestContext context, RPCError rpcError) {
        try {
            CrossRequestMessage currentRequest = (CrossRequestMessage) context.getCurrentRequest();
            CrossResponseMessage ret = new RPCCrossMineServerError.Response();
            ret.error = rpcError.getCode();
            ret.success = false;
            ret.sid = currentRequest.commonRequest.sid;
            ret.userId = currentRequest.userId;
            ret.msgUUID = currentRequest.msgUUID;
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

        return rpcContext;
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
