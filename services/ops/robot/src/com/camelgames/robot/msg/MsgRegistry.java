package com.camelgames.robot.msg;

import com.google.common.collect.Maps;
import org.reflections.Reflections;
import org.reflections.scanners.SubTypesScanner;
import org.reflections.util.ConfigurationBuilder;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

public class MsgRegistry<T> {
    public static <T> MsgRegistry<T> of(Class<T> relatedClass) {
        return new MsgRegistry<T>(relatedClass);
    }

    private Class<T> relatedClass;
    private ConcurrentMap<Class<? extends Msg>, MsgHandler> handlers = Maps.newConcurrentMap();

    private MsgRegistry(Class<T> relatedClass) {
        this.relatedClass = relatedClass;

        this.loadHandlers();
    }

    private void loadHandlers() {
        String scanPath = relatedClass.getPackage().getName() + ".handler";
        Reflections reflections = new Reflections(new ConfigurationBuilder()
                .setScanners(new SubTypesScanner(false))
                .forPackages(scanPath));
        Set<Class<? extends MsgHandler>> msgHandlerClasses = reflections.getSubTypesOf(MsgHandler.class);
        msgHandlerClasses.stream().forEach(h -> {
            Type[] genericInterfaces = h.getGenericInterfaces();
            for (Type genericInterface : genericInterfaces) {
                if (genericInterface instanceof ParameterizedType) {
                    ParameterizedType parameterizedType = (ParameterizedType) genericInterface;
                    if (parameterizedType.getRawType().equals(MsgHandler.class)) {
                        Type[] typeArguments = parameterizedType.getActualTypeArguments();
                        Class m = (Class) typeArguments[1];
                        try {
                            handlers.put(m, (MsgHandler) h.newInstance());
                        } catch (Exception e) {
                            e.printStackTrace();
                            throw new RuntimeException(e);
                        }
                    }
                }
            }
        });
    }

    public ConcurrentMap<Class<? extends Msg>, MsgHandler> getHandlers() {
        return this.handlers;
    }
}
