package com.camelgames.survialwarserver.rpc;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleVoidResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.messages.MessageAction;
import com.camelgames.rpc.RPCAction;

public class RPCMethod {
    private RPCAction action;
    private boolean isStatic;
    private Object declaringClassInstance;
    private String[] params;
    private Method method;
    private RPCMethodAnnotation rpcAnnotation = null;
    private boolean internal;
    private String internalToken;
    private boolean needAuth;
    private boolean isWarning = false;
    private boolean returnVoid = false;
    private Class<? extends RequestMessage> requestMessageClass;
    private Class<? extends ResponseMessage> responseMessageClass;

    public RPCMethod(Method pmethod, Object handler) throws Exception {
        method = pmethod;
        isStatic = Modifier.isStatic(pmethod.getModifiers());
        declaringClassInstance = handler;
        rpcAnnotation = method.getAnnotation(RPCMethodAnnotation.class);
        needAuth = rpcAnnotation.auth();
        internal = rpcAnnotation.internal();
        requestMessageClass = (Class<RequestMessage>) pmethod.getParameterTypes()[1];
        if (pmethod.getReturnType() == void.class || pmethod.getReturnType() == Void.class) {
            responseMessageClass = AlliBattleVoidResponseMessage.class;
            returnVoid = true;
        } else {
            responseMessageClass = (Class<ResponseMessage>) pmethod.getReturnType();
        }
        action = ((MessageAction) requestMessageClass.getAnnotation(MessageAction.class)).action();
    }

    public boolean isStatic() {
        return isStatic;
    }

    public Object getDeclaringClassInstance() {
        return declaringClassInstance;
    }

    public String[] getParams() {
        return params;
    }

    public Method getMethod() {
        return method;
    }

    public boolean isReturnVoid() {
        return returnVoid;
    }

    public boolean isNeedAuth() {
        return needAuth;
    }

    public RPCMethodAnnotation getRpcAnnotation() {
        return rpcAnnotation;
    }

    public boolean isInternal() {
        return internal;
    }

    public String getInternalToken() {
        return internalToken;
    }

    public boolean isWarning() {
        return isWarning;
    }

    public RPCAction getAction() {
        return action;
    }

    public Class<? extends RequestMessage> getRequestMessageClass() {
        return requestMessageClass;
    }

    public void setAction(RPCAction action) {
        this.action = action;
    }

    public void setInternal(boolean internal) {
        this.internal = internal;
    }

    public void setInternalToken(String internalToken) {
        this.internalToken = internalToken;
    }

    public void setWarning(boolean isWarning) {
        this.isWarning = isWarning;
    }

    public Class<? extends ResponseMessage> getResponseMessageClass() {
        return responseMessageClass;
    }
}
