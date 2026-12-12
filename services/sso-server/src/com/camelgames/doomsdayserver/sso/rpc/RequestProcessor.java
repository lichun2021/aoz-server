package com.camelgames.doomsdayserver.sso.rpc;

import com.camelgames.doomsdayserver.sso.Bootstrap;
import com.camelgames.doomsdayserver.sso.ConstantConfig;
import com.camelgames.doomsdayserver.sso.Time;
import com.camelgames.doomsdayserver.sso.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.doomsdayserver.sso.service.LoggerService;
import com.camelgames.doomsdayserver.sso.service.ServerManager;
import com.camelgames.doomsdayserver.sso.service.SystemConfigService;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import org.msgpack.MessagePack;
import org.msgpack.util.json.JSONUnpacker;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.RegexPatternTypeFilter;

import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;

public class RequestProcessor {
    protected Map<RPCAction, RPCMethod> methodMap;
    protected List<String> handlerPackages;
    protected List<RPCFilter> filters;

    private static RequestProcessor instance;
    private MyMessagePack msgpack = new MyMessagePack();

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

    public BaseResponseMessage processRequest(RequestContext context) {
        long time = Time.nowLong();
        BaseResponseMessage responseMessage = null;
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
            Object invokeResult = null;
            if (context.getRpcMethod().isStatic()) {
                invokeResult = context.getRpcMethod().getMethod().invoke(null, context, context.getRequest());
            } else {
                invokeResult = context.getRpcMethod().getMethod().invoke(context.getRpcMethod().getDeclaringClassInstance(), context, context.getRequest());
            }
            LoggerService.trace("time 3 = " + (Time.nowLong() - time));
            time = Time.nowLong();
            if (filters != null) {
                for (int i = filters.size() - 1; i >= 0; i--) {
                    filters.get(i).after(context);
                }
            }
            if (context.getRpcMethod().isReturnVoid()) {
                responseMessage = context.getRpcMethod().getResponseMessageClass().newInstance();
                ((RPCVoidResponse) responseMessage).setAction(context.getRpcMethod().getAction().id());
            } else {
                responseMessage = (BaseResponseMessage) invokeResult;
            }
            responseMessage.success = true;

        } catch (Throwable e) {
            Throwable exception = e;
            while (exception.getCause() != null) {
                exception = exception.getCause();
            }
            RPCError rpcError = null;
            if (exception instanceof RPCError) {
                rpcError = ((RPCError) exception);
            } else {
                rpcError = RPCExceptions.error(RPCErrorType.ErrorInvokeError, exception.getMessage());
                rpcError.initCause(exception);
            }
            responseMessage = getErrorResponse(context, rpcError);
            LoggerService.error(rpcError);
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
                if (context.getIoSession() != null) {
                    context.getIoSession().write(responseMessage);
                }
                LoggerService.logRequest(context);
            }
        } catch (Exception exception) {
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

        LoggerService.trace("time 4 = " + (Time.nowLong() - time));
        String method = context.rpcMethod.getAction().toString();
        LoggerService.trace("method={}, request={}, output={}", new Object[] { method, context.getRequest(), responseMessage });

        return responseMessage;
    }

    public BaseResponseMessage getErrorResponse(RequestContext context, RPCError rpcError) {
        try {
            BaseResponseMessage ret = rpcError.getResponseMessage();
            if (ret == null) {
                ret = context.getRpcMethod().getResponseMessageClass().newInstance();
            }
            if (ret instanceof RPCVoidResponse) {
                ((RPCVoidResponse) ret).setAction(context.getRpcMethod().getAction().id());
            }
            if (rpcError.getCode() == RPCErrorType.ErrorCloseServer.id()) {
                ret.errorTime = ServerManager.instance.maintaimTime - Time.nowInt() > 0 ? ServerManager.instance.maintaimTime - Time.nowInt() : 0;
            }
            if (rpcError.getCode() == RPCErrorType.ErrorInvalidServer.id()) {
                ret.errorTime = SystemConfigService.instance.getTaiqiMaintainTime() - Time.nowInt() > 0 ? SystemConfigService.instance.getTaiqiMaintainTime() - Time.nowInt() : 0;
            } else if (rpcError.getCode() == RPCErrorType.ErrorSSODecryptFailed.id()) {
                ret.errorText = rpcError.getDetails();
            }
            ret.error = rpcError.getCode();
            ret.success = false;
            return ret;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public RequestContext generateRequest(byte[] data) throws Exception {
        BaseRequestMessage message = parseMessage(data);
        return generateRequest(message);
    }

    private BaseRequestMessage parseMessage(byte[] data) {
        try {
            int action = MessageBase.parseAction(msgpack, data);
            RPCMethod method = methodMap.get(RPCAction.get(action));
            if (method == null)
                throw RPCExceptions.error(RPCErrorType.ErrorNoSuchMethod, " action name:" + action);
            return msgpack.read(data, method.getRequestMessageClass());
        } catch (IOException e) {
            if (data == null) {
                throw new RuntimeException("data is null!", e);
            } else {
                throw new RuntimeException("data length is " + data.length, e);
            }
        }
    }

    public RequestContext generateRequest(BaseRequestMessage message) throws Exception {
        RPCMethod method = methodMap.get(RPCAction.get(message.getAction()));
        RequestContext requestContext = RequestContext.newInstance();
        requestContext.setRpcMethod(method);
        requestContext.setRequest(message);
        return requestContext;
    }

    public RequestContext generateRequest(String methodName, Map<String, Object> data, HttpServletRequest request) throws Exception {
        RPCMethod method = methodMap.get(RPCAction.valueOf(methodName));
        JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(JsonUtils.toString(data).getBytes()));
        BaseRequestMessage requestMessage = unpacker.read(method.getRequestMessageClass());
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

    public MessagePack getMsgpack() {
        return msgpack;
    }
}
