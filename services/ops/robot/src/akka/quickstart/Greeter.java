package akka.quickstart;

import java.util.Objects;

import akka.actor.typed.ActorRef;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;

// #greeter
public class Greeter extends AbstractBehavior<Greeter.IGreet> {

    /**
     * command sent to the Greeter actor to greet
     * 
     * 向Greeter Actor打招呼的命令
     * 
     */
    public static final class IGreet {
        public final String whom;
        public final ActorRef<IGreeted> replyTo;

        public IGreet(String whom, ActorRef<IGreeted> replyTo) {
            this.whom = whom;
            this.replyTo = replyTo;
        }
    }

    /**
     * reply from the Greeter actor to confirm the greeting has happened
     * 
     * 确认Greeter Actor已经打过招呼
     */
    public static final class IGreeted {
        public final String whom;
        public final ActorRef<IGreet> from;

        public IGreeted(String whom, ActorRef<IGreet> from) {
            this.whom = whom;
            this.from = from;
        }

        // #greeter
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o == null || getClass() != o.getClass())
                return false;
            IGreeted greeted = (IGreeted) o;
            return Objects.equals(whom, greeted.whom) && Objects.equals(from, greeted.from);
        }

        @Override
        public int hashCode() {
            return Objects.hash(whom, from);
        }

        @Override
        public String toString() {
            return "Greeted{" + "whom='" + whom + '\'' + ", from=" + from + '}';
        }
        // #greeter
    }

    public static Behavior<IGreet> create() {
        return Behaviors.setup(Greeter::new);
    }

    private Greeter(ActorContext<IGreet> context) {
        super(context);
    }

    @Override
    public Receive<IGreet> createReceive() {
        return newReceiveBuilder().onMessage(IGreet.class, this::onGreet).build();
    }

    private Behavior<IGreet> onGreet(IGreet command) {
        getContext().getLog().info("Hello {}!", command.whom);
        // #greeter-send-message
        command.replyTo.tell(new IGreeted(command.whom, getContext().getSelf()));
        // #greeter-send-message
        return this;
    }
}
// #greeter
