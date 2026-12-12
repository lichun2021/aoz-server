package com.camelgames.robot.player;

import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;
import akka.actor.typed.javadsl.ReceiveBuilder;
import akka.actor.typed.receptionist.Receptionist;
import akka.actor.typed.receptionist.ServiceKey;
import com.camelgames.robot.msg.Msg;
import com.camelgames.robot.msg.MsgRegistry;
import com.camelgames.robot.sys.reqmsg.RegisterPlayer;

public class PlayerActor extends AbstractBehavior<Msg> {

    public static final ServiceKey<Msg> SERVICE_KEY = ServiceKey.create(Msg.class, "RobotPlayerServiceKey");
    private static final MsgRegistry<PlayerActor> registry = MsgRegistry.of(PlayerActor.class);
    private PlayerInfo player = null;

    public PlayerActor(ActorContext<Msg> context, RegisterPlayer command) {
        super(context);
        this.player = new PlayerInfo(this, command.strategy);

//        context.getSystem().scheduler().scheduleWithFixedDelay(Duration.ZERO, Duration.ofMillis(100), () -> this.getContext().getSelf().tell(new UpgradeCityLvlTick()), context.getExecutionContext());
//        context.getSystem().scheduler().scheduleWithFixedDelay(Duration.ZERO, Duration.ofMillis(100), () -> this.getContext().getSelf().tell(new UpgradeUserLvlTick()), context.getExecutionContext());
//        context.getSystem().scheduler().scheduleWithFixedDelay(Duration.ZERO, Duration.ofMillis(1000), () -> this.getContext().getSelf().tell(new SyncTick()), context.getExecutionContext());
//        context.getSystem().scheduler().scheduleWithFixedDelay(Duration.ZERO, Duration.ofMillis(1000), () -> this.getContext().getSelf().tell(new GracefulRelogin()), context.getExecutionContext());
    }

    public static String getUUID(long playerId) {
        return PlayerActor.class.getSimpleName() + "_" + playerId;
    }

    public static Behavior<Msg> create(RegisterPlayer command) {
        return Behaviors.setup(context -> {
            context.getSystem().receptionist().tell(Receptionist.register(PlayerActor.SERVICE_KEY, context.getSelf().narrow()));
            return new PlayerActor(context, command);
        });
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

    public PlayerInfo getPlayer() {
        return player;
    }
}
