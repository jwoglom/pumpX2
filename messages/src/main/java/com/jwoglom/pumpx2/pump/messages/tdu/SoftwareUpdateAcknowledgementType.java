package com.jwoglom.pumpx2.pump.messages.tdu;

/**
 * Who acknowledged a completed software update. After the pump reboots into new firmware, Tandem's
 * app sends {@link #CLOUD} once Tandem's server has been told of the update, then {@link #USER}
 * once the user has seen the result.
 */
public enum SoftwareUpdateAcknowledgementType {
    USER(0),
    CLOUD(1),
    ;

    private final int id;

    SoftwareUpdateAcknowledgementType(int id) {
        this.id = id;
    }

    public int id() {
        return id;
    }

    /**
     * @return the type with this id, or null for any other value
     */
    public static SoftwareUpdateAcknowledgementType fromId(int id) {
        for (SoftwareUpdateAcknowledgementType t : values()) {
            if (t.id == id) {
                return t;
            }
        }
        return null;
    }
}
