package com.camelgames.doomsdayserver.rpc;

import com.camelgames.Constants;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerProtocol;
import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ErrorTextConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossForward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.mchange.v2.resourcepool.TimeoutException;
import org.apache.commons.lang.StringUtils;
import org.msgpack.util.json.JSONUnpacker;
import org.reflections.Reflections;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.core.type.filter.RegexPatternTypeFilter;

import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

public class RequestProcessor {
    protected Map<RPCAction, RPCMethod> methodMap;
    protected List<String> handlerPackages;
    protected List<RPCFilter> filters;
    protected Map<RPCAction, Class<RequestMessage>> requestMessages;
    protected Map<RPCAction, Class<ResponseMessage>> responseMessages;

    protected RPCTokenManager tokenManager = null;
    private static RequestProcessor instance;

    public static RequestProcessor getInstance() {
        return instance;
    }

    private List<String> searchHandlerBySpring(String basePackage) {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
        scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*Handler")));
        List<String> list = new ArrayList<String>();
        for (BeanDefinition bd: scanner.findCandidateComponents(basePackage)) {
            list.add(bd.getBeanClassName());
        }
        return list;
    }

    private List<String> searchHandlerByReflections(String basePackage) {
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
        methodMap = new ConcurrentHashMap<RPCAction, RPCMethod>();

        if (handlerPackages != null) {
            for (String basePackage : handlerPackages) {
                String[] packageArr = basePackage.split("\\.");
                if (!ConstantConfig.is_allow_test_api && packageArr[packageArr.length - 1].equalsIgnoreCase("test")) {
                    continue;
                }
                List<String> handlerClassNames = ConstantConfig.useNewReflectLib ? searchHandlerByReflections(basePackage) : searchHandlerBySpring(basePackage);
                for (String className : handlerClassNames) {
                    if (!ConstantConfig.is_allow_test_api && className.toLowerCase().startsWith("test")) {
                        continue;
                    }
                    LoggerService.debug("requestHandlerName:{}", className);
                    addRPCMethodFromHandler(Class.forName(className).newInstance());
                }
            }
        }
        loadMessages();
    }

    private List<String> searchMessageClassBySpring(String packageName) {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
        scanner.addIncludeFilter(new AssignableTypeFilter(RequestMessage.class));
        scanner.addIncludeFilter(new AssignableTypeFilter(ResponseMessage.class));
        Set<BeanDefinition> beans = scanner.findCandidateComponents(packageName);
        List<String> list = new ArrayList<>();
        for (BeanDefinition bd : beans) {
            list.add(bd.getBeanClassName());
        }
        return list;
    }

    private List<String> searchMessageClassByReflections(String packageName) {
        Reflections reflections = new Reflections(packageName);
        Set<String> result = new TreeSet<>();

        for (Class<? extends RequestMessage> requestMessageClass : reflections.getSubTypesOf(RequestMessage.class)) {
            if (GameUtility.isSpringComponent(requestMessageClass) && GameUtility.isInPackage(requestMessageClass.getName(), packageName)) {
                result.add(requestMessageClass.getName());
            }
        }

        for (Class<? extends ResponseMessage> responseMessageClass : reflections.getSubTypesOf(ResponseMessage.class)) {
            if (GameUtility.isSpringComponent(responseMessageClass) && GameUtility.isInPackage(responseMessageClass.getName(), packageName)) {
                result.add(responseMessageClass.getName());
            }
        }
        return new ArrayList<>(result);
    }

    private void loadMessages() throws ClassNotFoundException {
        requestMessages = new ConcurrentHashMap<RPCAction, Class<RequestMessage>>();
        responseMessages = new ConcurrentHashMap<RPCAction, Class<ResponseMessage>>();
        String packageName = "com.camelgames.doomsdayserver";
        List<String> messageClassNames = ConstantConfig.useNewReflectLib ? searchMessageClassByReflections(packageName)
                : searchMessageClassBySpring(packageName);
        for (String className : messageClassNames) {
            Class clazz = Class.forName(className, true, Thread.currentThread().getContextClassLoader());
            MessageAction methodAction = (MessageAction) clazz.getAnnotation(MessageAction.class);
            if (methodAction != null) {
                if (RequestMessage.class.isAssignableFrom(clazz)) {
                    requestMessages.put(methodAction.action(), clazz);
                }
                if (ResponseMessage.class.isAssignableFrom(clazz)) {
                    responseMessages.put(methodAction.action(), clazz);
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
                    throw RPCExceptions.unknow("rpcAction duplicated %s", rpcMethod.getAction());
                }
            }
            handerClazz = handerClazz.getSuperclass();
        }

    }

    public ResponseMessage processRequest(RequestContext context) {
        long time = Time.nowLong();
        ResponseMessage responseMessage = null;
        boolean failed = false;
        boolean dropRequest = false;

        if (!Bootstrap.started) {
            return getErrorResponse(context, RPCExceptions.error(RPCErrorType.ErrorCloseServer));
        }
        long requestTime = System.currentTimeMillis();
        try {
            context.begin();
            if (filters != null) {
                for (int i = 0; i < filters.size(); i++) {
                    filters.get(i).before(context);
                }
            }
            if (context.getHttpRequest() == null) {
                LoggerService.logIOInfo(context.getUser() != null ? context.getUser().getId() : 0, context.getCurrentRequest(), requestTime);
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
                responseMessage = context.getRpcMethod().getResponseMessageClass().newInstance();
                ((RPCVoidResponse) responseMessage).setAction(context.getRpcMethod().getAction().id());
            } else {
                responseMessage = (ResponseMessage) invokeResult;
            }

            if (responseMessage.dropResp != null && responseMessage.dropResp) {
                dropRequest = true;
            } else if (context.getRpcMethod().getRpcAnnotation().noReturn()) {
                dropRequest = true;
            } else {
                responseMessage.commonResponse = context.getDefaultCommonResponse().getMessage();
                responseMessage.success = true;
                responseMessage.sid = context.getCurrentRequest().commonRequest.sid;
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
            } else {
                if (exception instanceof TimeoutException) {
                    // 跨服战db的链接获取失败,可能抛出这个错误,这时服务器吞掉该错误
                    rpcError = RPCExceptions.error(RPCErrorType.ErrorDataError, exception.getMessage());
                    rpcError.initCause(exception);
                } else {
                    rpcError = RPCExceptions.error(RPCErrorType.ErrorInvokeError, exception.getMessage());
                    rpcError.initCause(exception);
                }
            }
            responseMessage = getErrorResponse(context, rpcError);
            dropRequest = rpcError.getCode() == RPCErrorType.ErrorDropRequest.id();
            if (!dropRequest) {
                failed = true;
                LoggerService.error(rpcError);
            }
        }
        try {
            if (failed) {
                context.fail();
                if (context.getIoSession() != null && !dropRequest) {
                    writeRequest(context, responseMessage);
                }
            } else {
                context.end();
                LoggerService.trace("time 5 = " + (Time.nowLong() - time));
                time = Time.nowLong();
                if (context.getIoSession() != null && !dropRequest) {
                    writeRequest(context, responseMessage);
                }
                LoggerService.logRequest();
                context.sendAllMessages();
                if (!dropRequest) {
                    context.syncViewData();
                } else {
                    context.syncAllViewData();
                }
                context.syncCrossViewData();
            }
        } catch (Throwable exception) {
            RPCError rpcError = RPCExceptions.error(RPCErrorType.ErrorInvokeError, exception.getMessage());
            rpcError.initCause(exception);
            responseMessage = getErrorResponse(context, rpcError);
            LoggerService.error(exception.getMessage(), exception);
            if (context.getIoSession() != null && !dropRequest) {
                writeRequest(context, responseMessage);
            }
        } finally {
            UserInfo uInfo = context.getUser();
            if (context.rpcMethod.getAction() == RPCAction.login && context.getHttpRequest() == null && uInfo != null) {
                // 把用户认证的请求再记录一次，可以加上userId的信息，方便进行查询操作
                LoggerService.logIOInfo(uInfo.getId(), context.getCurrentRequest(), requestTime);
            }

            if (responseMessage.commonResponse.conf == null) {
                switch (context.rpcMethod.getAction()) {
                case getNoticeMsg:
                case syncMapData:
                case getTopicList:
                case login:
                case relogin:
                case getConf:
                case createTopic:
                case commentTopic:
                    break;
                case watchBattle:
                    if (LoggerService.isTraceEnabled()) {
                        LoggerService.trace("uid={}, method={}, request={}, output={} ", new Object[] { uInfo == null ? "null" : uInfo.getId() + "",
                                context.rpcMethod.getAction().toString(), context.getCurrentRequest(), responseMessage.getClass().getSimpleName() });
                    }
                    break;
                default:
                    if (LoggerService.isTraceEnabled()) {
                        LoggerService.trace("uid={}, method={}, request={}, output={} {}",
                                new Object[] { uInfo == null ? "null" : uInfo.getId() + "", context.rpcMethod.getAction().toString(),
                                        context.getCurrentRequest(), responseMessage.getClass().getSimpleName(), responseMessage });
                    }
                }
            }
            context.clear();
        }

        LoggerService.trace("time 6 = " + (Time.nowLong() - time));

        return responseMessage;
    }

    private void writeRequest(RequestContext context, ResponseMessage responseMessage) {
        try {
            if (context.getCrossForwardRequest() != null) {
                RPCCrossForward.Response crossResponse = new RPCCrossForward.Response();
                crossResponse.responseData = MyMessagePack.getInstance().write(responseMessage);
                crossResponse.action = responseMessage.getAction();
                crossResponse.success = true;
                crossResponse.userId = context.getCrossForwardRequest().userId;
                crossResponse.requestSendTimestamp = context.getCrossForwardRequest().sendTimestamp;
                responseMessage = crossResponse;
            }
            context.getIoSession().write(responseMessage);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ResponseMessage getErrorResponse(RequestContext context, RPCError rpcError) {
        try {
            ResponseMessage ret = rpcError.getResponseMessage();
            if (ret == null) {
                if (context.getRpcMethod().getResponseMessageClass() == ResponseMessage.class) {
                    ret = new RPCSync.Response();
                } else {
                    ret = context.getRpcMethod().getResponseMessageClass().newInstance();
                }
            }
            if (ret instanceof RPCVoidResponse) {
                ((RPCVoidResponse) ret).setAction(context.getRpcMethod().getAction().id());
            }
            // globalConf errorText
            if (context.getRpcMethod().getAction() == RPCAction.startMarch && rpcError.getCode() == RPCErrorType.ErrorLimitedAttack.id()) {
                ret.error = RPCErrorType.ErrorLimitedAttack.id();
                ret.errorText = String.valueOf(GlobalConf.instance.getMiniPowerCanAttackBuilding());
            } else if (context.getRpcMethod().getAction() == RPCAction.startMarch && rpcError.getCode() == RPCErrorType.ErrorLimitedCityLvAttack.id()) {
                ret.error = RPCErrorType.ErrorLimitedCityLvAttack.id();
                ret.errorText = String.valueOf(GlobalConf.instance.getMiniCityLvCanAttackBuilding()+1);
            } else if (context.getRpcMethod().getAction() == RPCAction.startMarch && rpcError.getCode() == RPCErrorType.ErrorSpyLevelLimit.id()) {
                WorldUser worldUser = WorldUserManager.getInstance().get(context.getUser().getId());
                ret.error = RPCErrorType.ErrorSpyLevelLimit.id();
                ret.errorText = String.valueOf(ConfigManager.getInstance().getSpyLimitConf(worldUser.getCityLevel()).getSpyCityLevel()+1);
            } else if (context.getRpcMethod().getAction() == RPCAction.createBattleChatTopic && rpcError.getCode() == RPCErrorType.ErrorActivityGiveFlowerChat.id()) {
                ret.error = RPCErrorType.ErrorActivityGiveFlowerChat.id();
                ret.errorText = String.valueOf(BattleChatService.instance.getGiveFlowerNextChatTime(context.getUser().getId()));
            } else if (context.getRpcMethod().getAction() == RPCAction.createBattleChatComment && rpcError.getCode() == RPCErrorType.ErrorActivityGiveFlowerChat.id()) {
                ret.error = RPCErrorType.ErrorActivityGiveFlowerChat.id();
                ret.errorText = String.valueOf(BattleChatService.instance.getGiveFlowerNextCommentTime(context.getUser().getId()));
            } else if (context.getRpcMethod().getAction() == RPCAction.shareBattleChatGiveFlower && rpcError.getCode() == RPCErrorType.ErrorActivityGiveFlowerChat.id()) {
                ret.error = RPCErrorType.ErrorActivityGiveFlowerChat.id();
                ret.errorText = String.valueOf(BattleChatService.instance.getGiveFlowerNextShareTime(context.getUser().getId()));
            } else if (rpcError.getCode() == RPCErrorType.ErrorSignatureChangeInCD.id()) {
                ret.error = RPCErrorType.ErrorSignatureChangeInCD.id();
                ret.errorText = String.valueOf(AccountExtService.instance.getNextUpdateSignatureTime(context.getUser().getId()));
            } else if (rpcError.getCode() == RPCErrorType.ErrorActivityGiveFlowerSendFlowerShowLeftCount.id()) {
                ret.error = RPCErrorType.ErrorActivityGiveFlowerSendFlowerShowLeftCount.id();
                ret.errorText = rpcError.getDetails();
            } else {
                // error_text.xml errorText
                if (rpcError.getCode() == RPCErrorType.ErrorCloseServer.id()) {
                    ret.errorTime = SSOService.instance.maintaimTime - Time.nowInt() > 0 ? SSOService.instance.maintaimTime - Time.nowInt() : 0;
                    ret.error = rpcError.getCode();
                } else if (rpcError.getCode() == RPCErrorType.ErrorBanUser.id()) {
                    ret.error = rpcError.getCode();
                } else if (context.getRpcMethod().getAction() == RPCAction.login && rpcError.getCode() != RPCErrorType.ErrorDownloadResource.id()
                        && rpcError.getCode() != RPCErrorType.ErrorWelfareUserDeviceChange.id() && rpcError.getCode() != RPCErrorType.ErrorCustomCommon3012.id()) {
                    ret.error = RPCErrorType.ErrorLoginFailed.id();
                } else {
                    ret.error = rpcError.getCode();
                }
                ErrorTextConf errorText = ConfigManager.getInstance().getErrorTextConfMap().get(ret.error);
                if (errorText != null) {
                    String tl = "";
                    if (ret.error == RPCErrorType.ErrorCustomCommon3012.id()) {
                        tl = ValveManager.instance.getNcovLeftTime();
                    } else {
                        ret.error = RPCErrorType.ErrorCustomCommon.id();
                    }
                    ret.errorText = MessageFormat.format(errorText.getText(context.getUser() == null ? context.errorTextLang : context.getUser().getLanguage()), tl);
                    ret.antiIndulged = errorText.getAntiIndulged();
                }
            }

            ret.success = false;
            ret.sid = context.getCurrentRequest().commonRequest.sid;
            return ret;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public RequestContext generateRequest(byte[] data) throws Exception {
        RequestMessage message = parseMessage(data);
        return generateRequest(message);
    }

    protected RequestMessage parseMessage(byte[] data) {
        try {
            int action = MessageBase.parseAction(MyMessagePack.getInstance(), data);
            Class<RequestMessage> clazz = this.getRequestClass(RPCAction.get(action));
            if (clazz == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorNoSuchMethod, " action name:" + action);
            }
            return MyMessagePack.getInstance().read(data, clazz);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (NullPointerException e) {
            throw new RuntimeException(e);
        }
    }

    public RequestContext generateRequest(RequestMessage message) throws Exception {
        RequestContext requestContext = RequestContext.newInstance();
        boolean isForwardRequest = message instanceof RPCCrossForward.Request;
        if (isForwardRequest) {
            RequestMessage forwardRequest = parseMessage(((RPCCrossForward.Request) message).requestData);
            requestContext.setCurrentRequest(forwardRequest);
            requestContext.setCrossForwardRequest((RPCCrossForward.Request) message);
        } else {
            requestContext.setCurrentRequest(message);
        }
        RPCMethod method = methodMap.get(RPCAction.get(requestContext.getCurrentRequest().getAction()));
        requestContext.setRpcMethod(method);
        return requestContext;
    }

    public RequestContext generateRequest(String methodName, Map<String, Object> data, HttpServletRequest request) throws Exception {
        RPCMethod method = methodMap.get(RPCAction.valueOf(methodName));
        Class clazz = method.getRequestMessageClass();
        MessageBase base = (MessageBase) clazz.newInstance();
        for (String fieldName : new HashSet<String>(data.keySet())) {
            Field field = base.getMessageFieldByName(fieldName);
            if (field != null && List.class.isAssignableFrom(field.getType())) {
                Object value = data.get(fieldName);
                ParameterizedType stringListType = (ParameterizedType) field.getGenericType();
                Class<?> typeClass = (Class<?>) stringListType.getActualTypeArguments()[0];
                if (value != null && value instanceof String) {
                    if (java.lang.Number.class.isAssignableFrom(typeClass)) {
                        data.put(fieldName, GameUtility.convertStringToList(value.toString(), (Class<java.lang.Number>) typeClass));
                    } else {
                        List hehe = JsonUtils.fromStringToList(value.toString());
                        data.put(fieldName, hehe);
                    }
                }
            }
        }
        ByteArrayInputStream in = new ByteArrayInputStream(JsonUtils.toString(data).getBytes());
        JSONUnpacker unpacker = new JSONUnpacker(in);

        Object result = unpacker.read(method.getRequestMessageClass());
        RequestMessage requestMessage = (RequestMessage) result;
        unpacker.close();
        in.close();

        ByteArrayInputStream in2 = new ByteArrayInputStream(JsonUtils.toString(data).getBytes());
        JSONUnpacker unpacker2 = new JSONUnpacker(in2);
        requestMessage.commonRequest = unpacker2.read(requestMessage.commonRequest.getClass());
        in2.close();
        unpacker2.close();
        RequestContext rpcContext = generateRequest(requestMessage);
        if (StringUtils.equals(request.getServletPath(), Constants.http_test_uri_prefix) && ConstantConfig.is_allow_gm_api) {
            setTestToken(rpcContext, data);
        }

        rpcContext.setHttpRequest(request);

        return rpcContext;
    }

    private void setTestToken(RequestContext rpcContext, Map<String, Object> data) {
        if (data.containsKey("user_id") || data.containsKey("user_name")) {
            UserInfo user = null;
            RPCToken token = null;
            String username = data.containsKey("user_id") ? data.get("user_id").toString() : data.get("user_name").toString();
            long userid = 0;
            try {
                userid = Long.parseLong(username);
            } catch (Exception e) {
            }
            if (userid > 0) {
                user = AccountService.instance.searchUserByDbtool(userid);
            } else {
                user = AccountService.instance.getUserByName(username);
            }
            if (user == null) {
                return;
            }
            token = this.getTokenManager().getToken(user.getToken());
            if (token == null) {
                token = new RPCToken();
                token.setId(user.getToken());
                token.setLastTime(System.currentTimeMillis());
                token.setProperty(ServerProtocol.key, user.getId());
            }

            rpcContext.setToken(token);
            rpcContext.setTestRequest(true);
        }

    }

    public List<RPCFilter> getFilters() {
        return filters;
    }

    public void setFilters(List<RPCFilter> filters) {
        this.filters = filters;
    }

    public RPCTokenManager getTokenManager() {
        return tokenManager;
    }

    public void setTokenManager(RPCTokenManager tokenManager) {
        this.tokenManager = tokenManager;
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

    public Class<ResponseMessage> getResponseClass(RPCAction rpcAction) {
        return responseMessages.get(rpcAction);
    }

    public Class<RequestMessage> getRequestClass(RPCAction rpcAction) {
        return requestMessages.get(rpcAction);
    }

}
