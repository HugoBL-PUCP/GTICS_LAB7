package sdn;

import org.apache.pekko.actor.typed.ActorRef;
import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.javadsl.AbstractBehavior;
import org.apache.pekko.actor.typed.javadsl.ActorContext;
import org.apache.pekko.actor.typed.javadsl.Behaviors;
import org.apache.pekko.actor.typed.javadsl.Receive;
import org.apache.pekko.actor.typed.javadsl.TimerScheduler;

import java.time.Duration;

public class SDNSwitchActor extends AbstractBehavior<SDNSwitchActor.Command> {

    // Definición de comandos internos que el Switch entiende
    public interface Command {}

    // Comando interno para disparar el ciclo periódico del temporizador
    public static enum SendTelemetry implements Command {
        INSTANCE
    }

    private final String switchId;
    private final ActorRef<NetworkEvent> controllerRef;
    private long simulatedPackets = 0;

    /**
     * Método de fábrica para inicializar el actor con soporte de timers.
     * @param switchId Identificador único del switch (ej: "switch-1")
     * @param controllerRef Referencia remota del controlador central
     */
    public static Behavior<Command> create(String switchId, ActorRef<NetworkEvent> controllerRef) {
        return Behaviors.setup(context ->
                Behaviors.withTimers(timers ->
                        new SDNSwitchActor(context, timers, switchId, controllerRef)
                )
        );
    }

    private SDNSwitchActor(ActorContext<Command> context, TimerScheduler<Command> timers, String switchId, ActorRef<NetworkEvent> controllerRef) {
        super(context);
        this.switchId = switchId;
        this.controllerRef = controllerRef;

        context.getLog().info("=== Instancia de {} Iniciada e inyectando datos ===", switchId);
        context.getLog().info("Iniciando envío de telemetría para el switch: {}", switchId);

        // Inicia un temporizador periódico que envía un mensaje 'SendTelemetry' cada 5 segundos
        timers.startTimerWithFixedDelay("telemetry-timer", SendTelemetry.INSTANCE, Duration.ofSeconds(5));
    }

    @Override
    public Receive<Command> createReceive() {
        return newReceiveBuilder()
                .onMessage(SendTelemetry.class, message -> onSendTelemetry())
                .build();
    }

    private Behavior<Command> onSendTelemetry() {
        // Simulamos un incremento aleatorio en el tráfico de paquetes del switch
        this.simulatedPackets += (long) (Math.random() * 100);

        // Construimos el evento de telemetría con los datos actuales
        NetworkEvent event = new NetworkEvent(
                this.switchId,
                System.currentTimeMillis(),
                this.simulatedPackets
        );

        // Enviamos el mensaje de forma remota al controlador usando .tell()
        controllerRef.tell(event);

        System.out.println("Telemetría enviada al controlador central desde " + switchId + " (Paquetes: " + simulatedPackets + ")");

        return this;
    }
}