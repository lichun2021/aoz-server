package com.camelgames.robot.sys;

import akka.actor.typed.ActorRef;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;
import akka.actor.typed.javadsl.ReceiveBuilder;
import com.camelgames.robot.msg.Msg;
import com.camelgames.robot.msg.MsgRegistry;
import com.google.common.collect.Maps;

import java.util.Map;

public class SystemActor extends AbstractBehavior<Msg> {

    private static final MsgRegistry<SystemActor> registry = MsgRegistry.of(SystemActor.class);

    public static Behavior<Msg> create() {
        return Behaviors.setup(SystemActor::new);
    }

    private Map<String, ActorRef<Msg>> playerRefs = Maps.newHashMap();

    public SystemActor(ActorContext<Msg> context) {
        super(context);
    }

    @Override
    public Receive<Msg> createReceive() {
        ReceiveBuilder<Msg> msg = newReceiveBuilder();
        registry.getHandlers().forEach((k, v) -> {
            msg.onMessage(k, t -> {
                v.handle(this, t);
                return this;
            });
        });
        return msg.build();
    }

    public Map<String, ActorRef<Msg>> getPlayerRefs() {
        return playerRefs;
    }
}
