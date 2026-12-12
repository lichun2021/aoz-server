package com.camelgames.slg.gmtools;

import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.camelgames.api.RPCError;
import com.camelgames.api.RPCErrorHandler;
import com.camelgames.api.RPCMethod;
import com.camelgames.api.RPCServer;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.ReportService;
import com.camelgames.slg.gmtools.service.ReportStatService;
import com.camelgames.tools.JsonUtils;

import com.camelgames.tools.ServerUtility;

public class RPCHandler extends RPCServer {

    public void execute(HttpServletRequest request, HttpServletResponse response) {
        response.setContentType("text/plain;charset=UTF-8");
        long startTime = System.currentTimeMillis();
        RPCMethod method = null;
        Object[] methodArgs = null;
        byte[] payload = null;
        Map<String, Object> parameterMap = this.convertParameterMap(request.getParameterMap());

        RequestContext requestContext = RequestContext.newInstance();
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
                RPCError error = RPCErrorHandler.NO_SUCH_METHOD.clone();
                error.setDetails(error.getDetails() + " url:" + request.getRequestURI());
                throw error;
            }
            
            /**
             * 来的请求时自动日报
             * 首先判断相关快照是否跑完
             * 跑完继续进行,否则就终端请求
             */
           /* List list = ReportService.instance.reportUrl();
            if(list.contains(method.getUrl())){
                //处理
                out = response.getWriter().printf("快照没有跑完");
                //this.outputRPCError(out, RPCErrorHandler.INVOKE_ERROR);
         
            }*/
            
            requestContext.setRpcMethod(method);

            methodArgs = getMethodArgs(method, parameterMap);
            requestContext.setRequestParameters(parameterMap);
        } catch (Exception e1) {
            // it should be unreachable
            LoggerService.logError(e1.getMessage(), e1);
            this.outputRPCError(out, RPCErrorHandler.INVOKE_ERROR);
            return;
        } finally {

        }
        LoggerService.debug("method start {} time {}", method.getName(),(System.currentTimeMillis()- startTime));
        requestContext.setRequestParameters(parameterMap);
        requestContext.begin();
        Object invokeResult = null;

        // invoke
        try {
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
                }else{
                    if(invokeResult!=null && method.getName().equals("login")){
                        ((Map)invokeResult).put("user", ViewService.instance.createCurrentUserView());
                    }    
                }
                if (filters != null) {
                    for (int i = 0; i < filterSize; i++) {
                        filters.get(filterSize - 1 - i).after(requestContext);
                    }
                }
            }
            requestContext.end();
        } catch (RPCError err) {
            requestContext.fail();
            this.outputRPCError(out, err);
            return;
        } catch (Exception e) {
            requestContext.fail();
            Throwable exception = e;
            while (exception.getCause() != null) {
                exception = exception.getCause();
            }
            RPCError rpcError = null;
            if (exception instanceof RPCError) {
                rpcError = ((RPCError) exception);

            } else {
                rpcError = RPCErrorHandler.INVOKE_ERROR.clone();
                rpcError.setDetails(exception.getMessage());
                LoggerService.logError(e.getMessage(), e);
            }
            this.outputRPCError(out, rpcError);

            return;
        } finally {

        }
        String resultString = null;
        if (!method.isReturnRaw()) {
            Map result = (Map) invokeResult;
            result.put("success", true);
            resultString = JsonUtils.toString(result);
        } else {
            resultString = invokeResult.toString();
        }
        GmOperationLogger.instance.log(requestContext, resultString);
//        if(method.getName().equals("login")){
//            LoggerService.debug("method end {} time {}", method.getName(),(System.currentTimeMillis()- startTime)+" result:"+resultString);
//
//        }else{
//            LoggerService.debug("method end {} time {}", method.getName(),(System.currentTimeMillis()- startTime));
//        }
        LoggerService.debug("method end {} time {}", method.getName(),(System.currentTimeMillis()- startTime));
        response.setContentType(requestContext.getRpcMethod().getReturnRawContentType());
        out.write(resultString);
        out.flush();
        LoggerService.debug("method {} finished client time {}", method.getName(),(System.currentTimeMillis()- startTime));
        return;
    }

}
