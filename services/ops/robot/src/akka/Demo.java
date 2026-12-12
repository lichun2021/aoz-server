package akka;

import akka.actor.typed.ActorSystem;
import akka.actor.typed.Behavior;
import akka.actor.typed.javadsl.AbstractBehavior;
import akka.actor.typed.javadsl.ActorContext;
import akka.actor.typed.javadsl.Behaviors;
import akka.actor.typed.javadsl.Receive;
import akka.actor.typed.receptionist.Receptionist;
import akka.actor.typed.receptionist.ServiceKey;

import java.io.IOException;

public class Demo {
    public static class ActorA extends AbstractBehavior<String> {

        public static final ServiceKey<String> pingServiceKey = ServiceKey.create(String.class, "ActorA_Key");

        public static Behavior<String> create() {
            return Behaviors.setup(context -> {
                context.getSystem().receptionist().tell(Receptionist.register(pingServiceKey, context.getSelf()));
                return new ActorA(context);
            });
        }

        public ActorA(ActorContext<String> context) {
            super(context);
        }

        @Override
        public Receive<String> createReceive() {
            return newReceiveBuilder().onMessage(String.class, this::onString).build();
        }

        private Behavior<String> onString(String msg) throws Exception {
            System.out.println("A get msg :" + msg);
            return this;
        }

    }

    public static class ActorB extends AbstractBehavior<Integer> {

        public static final ServiceKey<Integer> pingServiceKey = ServiceKey.create(Integer.class, "ActorB_Key");

        public static Behavior<Integer> create() {
            return Behaviors.setup(context -> {
                context.getSystem().receptionist().tell(Receptionist.register(pingServiceKey, context.getSelf()));
                return new ActorB(context);
            });
        }

        public ActorB(ActorContext<Integer> context) {
            super(context);
        }

        @Override
        public Receive<Integer> createReceive() {
            return newReceiveBuilder().onMessage(Integer.class, this::onString).build();
        }

        private Behavior<Integer> onString(Integer msg) throws Exception {
            System.out.println("B get msg :" + msg);
            return this;
        }

    }

    public static class Guardian extends AbstractBehavior<Receptionist.Listing> {

        public static Behavior<Receptionist.Listing> create() {
            return Behaviors.setup((ActorContext<Receptionist.Listing> context) -> {
                context.getSystem().receptionist().tell(Receptionist.subscribe(ActorA.pingServiceKey, context.getSelf().narrow()));
                context.getSystem().receptionist().tell(Receptionist.subscribe(ActorB.pingServiceKey, context.getSelf().narrow()));
                return new Guardian(context);
            });
        }

        public Guardian(ActorContext<Receptionist.Listing> context) {
            super(context);
        }

        // private final ActorContext<Receptionist.Listing> context;
        //
        // private Guardian(ActorContext<Receptionist.Listing> context) {
        // this.context = context;
        // }
        //
        private Behavior<Receptionist.Listing> behavior() {
            return Behaviors.receive(Receptionist.Listing.class).onMessage(Receptionist.Listing.class, this::onListing).build();
        }

        // private Behavior<Receptionist.Listing> onListing(Receptionist.Listing msg) {
        // for (ActorRef<String> refA : msg.getServiceInstances(ActorA.pingServiceKey))
        // {
        // System.out.println("refA " + refA.path().toString());
        // }
        // for (ActorRef<Integer> refA : msg.getServiceInstances(ActorB.pingServiceKey))
        // {
        // System.out.println("refB " + refA.path().toString());
        // }
        //
        // //
        // msg.getServiceInstances(ReceptionistExample.PingService.pingServiceKey).forEach(pingService
        // // ->
        // context.spawnAnonymous(ReceptionistExample.Pinger.create(pingService)));
        // return Behaviors.same();
        // }

        @Override
        public Receive<Receptionist.Listing> createReceive() {
            return newReceiveBuilder().onMessage(Receptionist.Listing.class, this::onListing).build();
        }

        private Behavior<Receptionist.Listing> onListing(Receptionist.Listing msg) throws Exception {
            for (Object refA : msg.getServiceInstances(ActorA.pingServiceKey)) {
                System.out.println("refA " + refA);
            }
            // for (ActorRef<Integer> refA : msg.getServiceInstances(ActorB.pingServiceKey))
            // {
            // System.out.println("refB " + refA.path().toString());
            // }
            return this;
        }
    }

    public static class DemoSys extends AbstractBehavior<DemoSys.DemoMsg> {

        public static class DemoMsg {

        }

        public static class RegisterA extends DemoMsg {

            public final long userId;

            public RegisterA(long userId) {
                this.userId = userId;
            }

        }

        public static class RegisterB extends DemoMsg {

            public final long allianceId;

            public RegisterB(long allianceId) {
                this.allianceId = allianceId;
            }

        }

        public static class RegisterC extends DemoMsg {

        }

        public static Behavior<DemoMsg> create() {
            return Behaviors.setup(context -> {

                context.spawn(Guardian.create(), "xx");

                return new DemoSys(context);
            });
        }

        private DemoSys(ActorContext<DemoMsg> context) {
            super(context);
        }

        @Override
        public Receive<DemoMsg> createReceive() {
            return newReceiveBuilder().onMessage(RegisterA.class, this::onRegisterA).onMessage(RegisterB.class, this::onRegisterB).onMessage(RegisterC.class, this::onRegisterC).build();
        }

        private Behavior<DemoMsg> onRegisterA(RegisterA command) {
            this.getContext().spawn(ActorA.create(), "ActorA" + command.userId);
            return this;
        }

        private Behavior<DemoMsg> onRegisterB(RegisterB command) {
            this.getContext().spawn(ActorB.create(), "ActorB" + command.allianceId);
            return this;
        }

        private Behavior<DemoMsg> onRegisterC(RegisterC command) {
            this.getContext().spawn(Guardian.create(), "Guardian");
            return this;
        }

    }

    public static void main(String[] args) throws Exception {
        final ActorSystem<DemoSys.DemoMsg> sys = ActorSystem.create(DemoSys.create(), "robot-system");
        sys.tell(new DemoSys.RegisterC());

        sys.tell(new DemoSys.RegisterA(100L));
        sys.tell(new DemoSys.RegisterB(201L));
        sys.tell(new DemoSys.RegisterB(202L));

        try {
            System.out.println(">>> Press ENTER to exit <<<");
            System.in.read();
        } catch (IOException ignored) {
        } finally {
            sys.terminate();
        }

    }
}
