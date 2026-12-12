package com.camelgames.doomsdayserver.antibot.rpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RPCMethodAnnotation {

    boolean auth() default true;

    boolean internal() default false;

    boolean transaction() default true;

    boolean isWaring() default false;

}
