package sdn;

import java.io.Serializable;

/**
 * Clase que representa el evento de telemetría enviado por los switches.
 * Implementa MySerializableMarker para cumplir con las políticas de seguridad de Pekko.
 */
public class NetworkEvent implements MySerializableMarker {

    private String switchId;
    private long timestamp;
    private long packetCount;

    // Constructor vacío obligatorio para la deserialización de Jackson JSON
    public NetworkEvent() {
    }

    public NetworkEvent(String switchId, long timestamp, long packetCount) {
        this.switchId = switchId;
        this.timestamp = timestamp;
        this.packetCount = packetCount;
    }

    // Getters y Setters
    public String getSwitchId() {
        return switchId;
    }

    public void setSwitchId(String switchId) {
        this.switchId = switchId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getPacketCount() {
        return packetCount;
    }

    public void setPacketCount(long packetCount) {
        this.packetCount = packetCount;
    }
}