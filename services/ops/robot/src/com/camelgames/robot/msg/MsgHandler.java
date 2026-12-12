package com.camelgames.robot.msg;

import akka.actor.typed.javadsl.AbstractBehavior;
import com.camelgames.robot.player.PlayerActor;

public interface MsgHandler<R extends AbstractBehavior, M extends Msg> {
    default void handle(final R related, final M recved) throws Exception {
        if (related instanceof PlayerActor) {
            PlayerActor actor = (PlayerActor) related;
            switch (actor.getPlayer().getStrategy().scene) {
                case LOCAL:
                    doLocal(actor, recved);
                    break;
                case STWAR:
                    doSpace(actor, recved);
                    break;
            }
        }

    }

    default void doLocal(PlayerActor related, M recved) throws Exception {

    }

    default void doSpace(PlayerActor related, M recved) throws Exception {

    }

}
