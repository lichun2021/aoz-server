package com.camelgames.doomsdayserver.payment.rpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * rpc handler annotation
 * 
 * @author elvis
 * 
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface RPCAnnotation {

    boolean internal() default false;

    String internalToken() default "1234abcd";
    
    boolean isWarning() default false;
}
