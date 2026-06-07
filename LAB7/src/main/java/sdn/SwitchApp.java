package sdn;

import org.apache.pekko.actor.typed.ActorRef;
import org.apache.pekko.actor.typed.ActorSystem;
import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.javadsl.Behaviors;
import org.apache.pekko.actor.typed.javadsl.Adapter;
import com.typesafe.config.ConfigFactory;

/**
 * Clase principal para arrancar una instancia de Switch SDN en el clúster.
 * Se conecta de forma remota al nodo controlador central resolviendo su ruta.
 */
public class SwitchApp {

    /**
     * Define el comportamiento del guardián raíz para el Switch.
     * Localiza al controlador remoto en el clúster e inicializa el SDNSwitchActor local.
     */
    public static Behavior<Void> createGuardian(String switchId) {
        return Behaviors.setup(context -> {

            // Ruta absoluta del controlador en el clúster gracias al guardián de ControllerApp (Opción 2)
            String controllerUri = "pekko://SDNSystem@controller:2551/user/sdn-controller";
            context.getLog().info("Switch '{}' intentando conectar con el controlador en: {}", switchId, controllerUri);

            // 1. Resolvemos la dirección a través del proveedor clásico del sistema
            org.apache.pekko.actor.ActorRef classicRef = context.getSystem().classicSystem().provider()
                    .resolveActorRef(controllerUri);

            // 2. Convertimos la referencia clásica a la API Typed usando Adapter.
            // .narrow() adapta el tipo genérico para que sea estrictamente compatible con <NetworkEvent>
            ActorRef<NetworkEvent> controllerRef = Adapter.toTyped(classicRef).narrow();

            // 3. Spawneamos el SDNSwitchActor local inyectándole la dirección remota ya tipada
            context.spawn(SDNSwitchActor.create(switchId, controllerRef), switchId + "-actor");

            return Behaviors.empty();
        });
    }

    public static void main(String[] args) {
        // Leemos el identificador asignado al contenedor desde las variables de entorno de Docker
        String switchId = System.getenv("SWITCH_ID");
        if (switchId == null || switchId.isEmpty()) {
            switchId = "switch-default";
        }

        // Inicializamos el sistema de actores del Switch apuntando a su propio Guardián
        ActorSystem<Void> system = ActorSystem.create(
                createGuardian(switchId),
                "SDNSystem",
                ConfigFactory.load()
        );
    }
}