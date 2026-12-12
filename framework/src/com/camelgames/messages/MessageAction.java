package com.camelgames.messages;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.camelgames.rpc.RPCAction;

@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface MessageAction {
    RPCAction action() default RPCAction.none;

    boolean internal() default false;
    
    String comments() default "";
}
