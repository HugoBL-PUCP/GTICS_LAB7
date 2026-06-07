package sdn;

import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.javadsl.AbstractBehavior;
import org.apache.pekko.actor.typed.javadsl.ActorContext;
import org.apache.pekko.actor.typed.javadsl.Behaviors;
import org.apache.pekko.actor.typed.javadsl.Receive;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Actor Controlador Central SDN en Pekko Typed.
 * Se encarga de centralizar, procesar y mostrar las métricas de red distribuidas.
 */
public class SDNControllerActor extends AbstractBehavior<NetworkEvent> {

    // Formateador de fecha para presentar los timestamps de forma legible
    private final DateTimeFormatter timeFormatter = DateTimeFormatter
            .ofPattern("HH:mm:ss.SSS")
            .withZone(ZoneId.systemDefault());

    /**
     * Método de fábrica estático para la creación del comportamiento del Actor.
     */
    public static Behavior<NetworkEvent> create() {
        return Behaviors.setup(SDNControllerActor::new);
    }

    // Constructor privado invocado por el método de fábrica
    private SDNControllerActor(ActorContext<NetworkEvent> context) {
        super(context);
        context.getLog().info("SDN Controller Actor iniciado correctamente y escuchando en el clúster.");
    }

    /**
     * Define cómo reacciona el actor ante la llegada de mensajes tipo NetworkEvent.
     */
    @Override
    public Receive<NetworkEvent> createReceive() {
        return newReceiveBuilder()
                .onMessage(NetworkEvent.class, this::onNetworkEvent)
                .build();
    }

    /**
     * Manejador del mensaje de telemetría.
     * Se ejecuta de forma segura e hilo-asíncrona cada vez que un switch remoto hace un .tell()
     */
    private Behavior<NetworkEvent> onNetworkEvent(NetworkEvent event) {
        String formattedTime = timeFormatter.format(Instant.ofEpochMilli(event.getTimestamp()));

        // Imprime en la consola del controlador los datos consolidados de la red de manera limpia
        System.out.println("=================================================");
        System.out.println("[TELEMETRÍA SDN RECIBIDA] - Hora: " + formattedTime);
        System.out.println(" -> Origen Switch ID : " + event.getSwitchId());
        System.out.println(" -> Conteo Paquetes  : " + event.getPacketCount());
        System.out.println("=================================================");

        // Retornamos 'this' para mantener el mismo comportamiento y seguir procesando más mensajes
        return this;
    }
}