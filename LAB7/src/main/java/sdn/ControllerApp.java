package sdn;

import org.apache.pekko.actor.typed.ActorSystem;
import org.apache.pekko.actor.typed.Behavior;
import org.apache.pekko.actor.typed.javadsl.Behaviors;
import com.typesafe.config.ConfigFactory;

/**
 * Clase principal para arrancar el Servidor Controlador SDN en el clúster.
 * Utiliza Pekko Typed con un comportamiento Guardián para estructurar el árbol de actores.
 */
public class ControllerApp {

    /**
     * Define el comportamiento del actor guardián raíz (Main Guardian).
     * Su única responsabilidad es inicializar a los actores del sistema con nombres fijos
     * dentro de la jerarquía estándar de usuario (/user).
     */
    public static Behavior<Void> createGuardian() {
        return Behaviors.setup(context -> {
            // Spawnea el SDNControllerActor como un hijo directo.
            // Esto asigna de forma exacta la ruta: pekko://SDNSystem/user/sdn-controller
            context.spawn(SDNControllerActor.create(), "sdn-controller");

            // Retorna un comportamiento vacío ya que el guardián no necesita procesar más mensajes
            return Behaviors.empty();
        });
    }

    public static void main(String[] args) {
        // Inicializa el sistema de actores apuntando al Guardián raíz.
        // Pasa el nombre del sistema "SDNSystem" y carga las reglas del archivo application.conf
        ActorSystem<Void> system = ActorSystem.create(
                createGuardian(),
                "SDNSystem",
                ConfigFactory.load()
        );

        System.out.println("=== Servidor Controlador SDN Inicializado en el Cluster ===");
    }
}