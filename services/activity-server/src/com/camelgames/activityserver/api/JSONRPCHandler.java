package com.camelgames.activityserver.api;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.RegexPatternTypeFilter;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCError;
import com.camelgames.api.RPCMethod;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.api.protocol.Encoder;
import com.camelgames.api.protocol.Encoder.Buffer;
import com.camelgames.activityserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;

public class JSONRPCHandler {
    protected String apiPrefixUri = "/api2/";

    protected Map<String, RPCMethod> methodMap;
    protected List<Object> handlers;
    protected List<JSONRPCFilter> filters;
    protected List<String> handlerPackages;

    public void init() {
        methodMap = new TreeMap<String, RPCMethod>();
        for (Object hander : handlers) {
            addRPCMethodFromHandler(hander);
        }

        if (handlerPackages != null) {
            for (String basePackage : handlerPackages) {
                LoggerService.debug("--------------------fand class " + basePackage + " ");

                ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(true);
                scanner.addIncludeFilter(new RegexPatternTypeFilter(Pattern.compile(".*Handler")));
                for (BeanDefinition bd : scanner.findCandidateComponents(basePackage)) {
                    String className = bd.getBeanClassName();
                    try {
                        addRPCMethodFromHandler(Class.forName(className).newInstance());
                    } catch (Exception e) {
                        LoggerService.logError("addRPCMethodFromHandler class " + className + " error!", e);
                    }
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void addRPCMethodFromHandler(Object handler) {
        Class handerClazz = handler.getClass();
        LoggerService.debug("addJSONMethodFromHander class " + handerClazz.getName());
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
                if (!methodMap.containsKey(rpcMethod.getName())) {
                    methodMap.put(rpcMethod.getName(), rpcMethod);
                    if (handlerAnnotation.internal()) {
                        rpcMethod.setInternal(true);
                        rpcMethod.setInternalToken(handlerAnnotation.internalToken());
                    }
                }
            }
            handerClazz = handerClazz.getSuperclass();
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
        return true;
    }

    /**
     * convert request parameter from String type to desired type
     * 
     * @param param
     * @param clazz
     * @return
     */
    private Object convertRequestParam(String param, Class clazz) {

        boolean isNull = param == null || param.intern() == "null";
        boolean isEmpty = param == null || param.length() == 0;
        if (clazz == String.class) {
            if (isNull) {
                return null;
            } else {
                return param;
            }
        } else if (clazz == Integer.class || clazz == int.class) {
            if (isNull || isEmpty) {
                return -1;
            } else {
                return Integer.parseInt(param);
            }
        } else if (clazz == Integer[].class || clazz == int[].class) {
            if (isNull || isEmpty) {
                return null;
            } else {
                String[] params = param.split(";");
                if (clazz == Integer[].class) {
                    Integer[] ret = new Integer[params.length];
                    for (int i = 0; i < params.length; i++) {
                        ret[i] = Integer.parseInt(params[i]);
                    }
                    return ret;
                } else {
                    int[] ret = new int[params.length];
                    for (int i = 0; i < params.length; i++) {
                        ret[i] = Integer.parseInt(params[i]);
                    }
                    return ret;
                }
            }
        } else if (clazz == Long.class || clazz == long.class) {
            if (isNull || isEmpty) {
                return -1L;
            } else {
                return Long.parseLong(param);
            }
        } else if (clazz == Long[].class || clazz == long[].class) {
            if (isNull || isEmpty) {
                return null;
            } else {
                String[] params = param.split(";");
                if (clazz == Long[].class) {
                    Long[] ret = new Long[params.length];
                    for (int i = 0; i < params.length; i++) {
                        ret[i] = Long.parseLong(params[i]);
                    }
                    return ret;
                } else {
                    long[] ret = new long[params.length];
                    for (int i = 0; i < params.length; i++) {
                        ret[i] = Long.parseLong(params[i]);
                    }
                    return ret;
                }
            }
        } else if (clazz == Boolean.class || clazz == boolean.class) {
            if (isNull || isEmpty) {
                return false;
            } else {
                return Boolean.parseBoolean(param);
            }
        } else if (clazz == Boolean[].class || clazz == boolean[].class) {
            if (isNull || isEmpty) {
                return null;
            } else {
                String[] params = param.split(";");
                if (clazz == Boolean[].class) {
                    Boolean[] ret = new Boolean[params.length];
                    for (int i = 0; i < params.length; i++) {
                        ret[i] = Boolean.parseBoolean(params[i]);
                    }
                    return ret;
                } else {
                    boolean[] ret = new boolean[params.length];
                    for (int i = 0; i < params.length; i++) {
                        ret[i] = Boolean.parseBoolean(params[i]);
                    }
                    return ret;
                }
            }
        } else if (clazz == Float.class || clazz == float.class) {
            if (isNull || isEmpty) {
                return -1F;
            } else {
                return Float.parseFloat(param);
            }
        } else if (clazz == Float[].class || clazz == float[].class) {
            if (isNull || isEmpty) {
                return null;
            } else {
                String[] params = param.split(";");

                if (clazz == Float[].class) {
                    Float[] ret = new Float[params.length];
                    for (int i = 0; i < params.length; i++) {
                        ret[i] = Float.parseFloat(params[i]);
                    }
                    return ret;
                } else {
                    float[] ret = new float[params.length];
                    for (int i = 0; i < params.length; i++) {
                        ret[i] = Float.parseFloat(params[i]);
                    }
                    return ret;
                }
            }
        } else if (clazz == Double.class || clazz == double.class) {
            if (isNull || isEmpty) {
                return -1D;
            } else {
                return Double.parseDouble(param);
            }
        } else if (clazz == Double[].class || clazz == double[].class) {
            if (isNull || isEmpty) {
                return null;
            } else {
                String[] params = param.split(";");
                if (clazz == Double[].class) {
                    Double[] ret = new Double[params.length];
                    for (int i = 0; i < params.length; i++) {
                        ret[i] = Double.parseDouble(params[i]);
                    }
                    return ret;
                } else {
                    double[] ret = new double[params.length];
                    for (int i = 0; i < params.length; i++) {
                        ret[i] = Double.parseDouble(params[i]);
                    }
                    return ret;
                }
            }
        } else if (clazz == Date.class) {
            if (isNull || isEmpty) {
                return null;
            } else {
                return new Date(Long.parseLong(param));
            }
        } else {
            return null;
        }

    }

    protected String getAction(String uri, Map<String, Object> params) {
        int startIndex = uri.indexOf(apiPrefixUri);
        if (startIndex == -1) {
            return null;
        }
        String methodName = uri.substring(startIndex + apiPrefixUri.length());
        if (params.get("a") != null) {
            methodName = methodName + "/" + params.get("a");
        }

        return methodName;
    }

    public RPCMethod findMethod(String uri, Map<String, Object> params) {
        String methodName = getAction(uri, params);
        RPCMethod method = methodMap.get(methodName.toLowerCase());
        return method;
    }

    public Object[] getMethodArgs(RPCMethod method, Map<String, Object> params, JSONRequestContext request) {

        Class[] argTypesOrg = method.getMethod().getParameterTypes();
        List<Object> argList = new ArrayList<Object>();
        argList.add(request);

        Class[] argTypes = null;
        if (method.getParams().length < argTypesOrg.length) {
            argTypes = Arrays.copyOfRange(argTypesOrg, argTypesOrg.length - method.getParams().length, argTypesOrg.length);
        }
        // convert parameters
        for (int j = 0; j < method.getParams().length; j++) {
            String paramName = method.getParams()[j];
            boolean isOptional = false;
            if (paramName.endsWith("?")) {
                isOptional = true;
                paramName = paramName.substring(0, paramName.length() - 1);
            }
            String paramValue = params.containsKey(paramName) ? String.valueOf(params.get(paramName)) : null;

            if (paramValue == null) {
                if (!isOptional) {
                    RPCError error = RPCError.UNSUFFICIENT_PARAMETERS.clone();
                    error.setDetails(error.getDetails() + ", need " + method.getParams()[j]);
                    throw error;
                }
            }
            try {
                argList.add(convertRequestParam(paramValue, argTypes[j]));
            } catch (Exception e) {
                StringBuilder errorDetails = new StringBuilder();
                errorDetails.append("name:").append(paramName).append(" value:").append(paramValue).append(" need type:").append(argTypes[j]);
                RPCError error = RPCError.ILLEGAL_PARAMETERS.clone();
                error.setDetails(errorDetails.toString());
                throw error;
            }
        }
        return argList.toArray(new Object[0]);
    }

    protected Map<String, Object> convertParameterMap(Map<String, String[]> parameterMap) {
        Map<String, Object> convertMap = new HashMap<String, Object>();
        for (Entry<String, String[]> entry : parameterMap.entrySet()) {
            if (entry.getValue() == null || entry.getValue().length == 0) {
                convertMap.put(entry.getKey(), null);
            } else {
                convertMap.put(entry.getKey(), entry.getValue()[0]);
            }
        }
        return convertMap;
    }

    public void execute(HttpServletRequest request, HttpServletResponse response) {
        response.setContentType("text/plain;charset=UTF-8");

        RPCMethod method = null;
        Object[] methodArgs = null;
        byte[] payload = null;
        Map<String, Object> parameterMap = this.convertParameterMap(request.getParameterMap());

        JSONRequestContext requestContext = JSONRequestContext.newInstance();
        requestContext.setHttpRequest(request);
        PrintWriter out = null;
        try {
            out = response.getWriter();
            payload = ServerUtility.convertStreamToByteArray(requestContext.getHttpRequest().getInputStream());
            if (payload != null && payload.length > 0) {
                Map jo = JsonUtils.fromStringToMap(new String(payload, "utf-8"));
                if (jo != null) {
                    parameterMap.putAll(jo);
                }
            }

            method = this.findMethod(request.getRequestURI(), parameterMap);
            if (method == null) {
                RPCError error = RPCError.NO_SUCH_METHOD.clone();
                error.setDetails(error.getDetails() + " url:" + request.getRequestURI());
                throw error;
            }
            requestContext.setRpcMethod(method);

            methodArgs = getMethodArgs(method, parameterMap, requestContext);

            requestContext.setRequestParameters(parameterMap);
        } catch (Exception e1) {
            // it should be unreachable
            LoggerService.logError(e1.getMessage(), e1);
            this.outputRPCError(out, RPCError.INVOKE_ERROR);
            return;
        } finally {

        }
        requestContext.setRequestParameters(parameterMap);

        Object invokeResult = null;

        // invoke
        boolean failed = false;
        RPCError outErr = null;
        try {
            requestContext.begin();
            int filterSize = 0;
            if (filters != null) {
                filterSize = filters.size();
                for (int i = 0; i < filterSize; i++) {
                    filters.get(i).before(requestContext);
                }
            }
            if (method.isStatic()) {
                invokeResult = method.getMethod().invoke(null, methodArgs);
            } else {
                invokeResult = method.getMethod().invoke(method.getDeclaringClassInstance(), methodArgs);
            }
            if (invokeResult == null) {
                invokeResult = new HashMap();
            }
            if (!method.isReturnRaw()) {
                if (!(invokeResult instanceof Map)) {
                    Map mapResult = new HashMap();
                    mapResult.put("result", invokeResult);
                    invokeResult = mapResult;
                }
                if (filters != null) {
                    for (int i = 0; i < filterSize; i++) {
                        filters.get(filterSize - 1 - i).after(requestContext);
                    }
                }
            }
        } catch (RPCError err) {
            err.printStackTrace();
            failed = true;
            LoggerService.logError(err);
            outErr = err;
        } catch (Exception e) {
            e.printStackTrace();
            failed = true;
            Throwable exception = e;
            while (exception.getCause() != null) {
                exception = exception.getCause();
            }
            RPCError rpcError = null;
            if (exception instanceof RPCError) {
                rpcError = ((RPCError) exception);
                LoggerService.logError(rpcError);
            } else {
                rpcError = RPCError.INVOKE_ERROR.clone();
                rpcError.setDetails(exception.getMessage());
                LoggerService.logError(e.getMessage(), e);
            }
            outErr = rpcError;
        } finally {
            try {
                if (!failed) {
                    requestContext.end();
                } else {
                    requestContext.fail();
                }
            } catch (Exception exception) {
                exception.printStackTrace();
                RPCError rpcError = null;
                rpcError = RPCError.INVOKE_ERROR.clone();
                rpcError.setDetails(exception.getMessage());
                LoggerService.logError(rpcError);
                outErr = rpcError;
            }
        }

        if (!failed) {
            String resultString = null;
            if (!method.isReturnRaw()) {
                Map result = (Map) invokeResult;
                result.put("succ", true);
                resultString = JsonUtils.toString(result);
            } else {
                resultString = invokeResult.toString();
            }
            response.setContentType(requestContext.getRpcMethod().getReturnRawContentType());
            out.write(resultString);
            out.flush();
        } else {
            if (outErr == null) {
                outErr = RPCError.INVOKE_ERROR.clone();
            }
            LoggerService.logError(" url:" + request.getRequestURI() + ",data:" + JsonUtils.toString(parameterMap));
            outputRPCError(out, outErr);
        }
        return;
    }

    public List<Object> getHandlers() {
        return handlers;
    }

    public void setHandlers(List<Object> handlers) {
        this.handlers = handlers;
    }

    public List<String> getHandlerPackages() {
        return handlerPackages;
    }

    public void setHandlerPackages(List<String> handlerPackages) {
        this.handlerPackages = handlerPackages;
    }

    public List<JSONRPCFilter> getFilters() {
        return filters;
    }

    public void setFilters(List<JSONRPCFilter> filters) {
        this.filters = filters;
    }

    /**
     * @return the methodMap
     */
    public Map<String, RPCMethod> getMethodMap() {
        return methodMap;
    }

    public void output(HttpServletRequest request, HttpServletResponse response, Object obj, boolean retureRaw) {
        try {
            if (StringUtils.equals(request.getParameter("fm"), "bin")) {
                Encoder encoder = new Encoder();
                encoder.encode(obj);
                Buffer buf = encoder.getBuffer();
                response.setContentType("bin/camelgames");
                response.getOutputStream().write(buf.getBytes(), 0, buf.getPos());
                response.getOutputStream().flush();

            } else {
                response.getWriter().write(retureRaw ? obj.toString() : JsonUtils.toString(obj));
                response.getWriter().flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * output rpc error string
     * 
     * @param out
     * @param error
     */
    @SuppressWarnings("unchecked")
    public void outputRPCError(PrintWriter out, RPCError error) {
        Map<String, Object> result = error.getData() == null ? new HashMap<String, Object>() : error.getData();
        result.put("succ", false);
        result.put("err", error.getCode());
        result.put("detail", error.getDetails());
        out.write(JsonUtils.toString(result));
        out.flush();
    }

}
