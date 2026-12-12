package akka.quickstart;

import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;

public class GreeterBot extends AbstractBehavior<Greeter.IGreeted> {

    public static Behavior<Greeter.IGreeted> create(int max) {
        return Behaviors.setup(context -> new GreeterBot(context, max));
    }

    private final int max;
    private int greetingCounter;

    private GreeterBot(ActorContext<Greeter.IGreeted> context, int max) {
        super(context);
        this.max = max;
    }

    @Override
    public Receive<Greeter.IGreeted> createReceive() {
        return newReceiveBuilder().onMessage(Greeter.IGreeted.class, this::onGreeted).build();
    }

    private Behavior<Greeter.IGreeted> onGreeted(Greeter.IGreeted message) {
        greetingCounter++;
        getContext().getLog().info("Greeting {} for {}", greetingCounter, message.whom);
        if (greetingCounter == max) {
            return Behaviors.stopped();
        } else {
            message.from.tell(new Greeter.IGreet(message.whom, getContext().getSelf()));
            return this;
        }
    }
}
