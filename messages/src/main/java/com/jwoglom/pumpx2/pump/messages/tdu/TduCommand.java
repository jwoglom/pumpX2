package com.jwoglom.pumpx2.pump.messages.tdu;

/**
 * The commands of the TDU control point. Each has a request opcode (even) and a response opcode
 * one higher. Payload lengths exclude the 24-byte signature.
 */
public enum TduCommand {
    /** Response: status, then u16 packet size (110). */
    GET_TRANSFER_PACKET_SIZE(0, 0, 3),
    /** Response: status, then u16 slice size (4096). */
    GET_SLICE_SIZE(2, 0, 3),
    /**
     * Request: a binary's 16-byte init vector, 48 bytes of encrypted metadata and a 32-byte HMAC,
     * all supplied by Tandem's update server. Response: status.
     */
    INITIATE_BINARY_TRANSFER(4, 96, 1),
    /** Response: status, then the u32 slice index to resume the binary from. */
    GET_START_SLICE_INFO(6, 0, 5),
    /** Request: u32 slice index. Response: status. */
    INITIATE_NEXT_SLICE(8, 4, 1),
    /**
     * Request: u8 long-term key index, u8 update type (0 pump software, 1 CGM software) and the
     * 20-byte software update hash. Response: status. Tandem's opcode table calls this
     * INITIATE_SOFTWARE_UPDATE and its message class InitializeSoftwareUpdate.
     */
    INITIALIZE_SOFTWARE_UPDATE(10, 22, 1),
    /** Request: u32 CRC-32 (zlib) of the slice just sent on the file point. Response: status. */
    CONFIRM_SLICE(12, 4, 1),
    END_BINARY_TRANSFER(14, 0, 1),
    CONFIRM_SOFTWARE_UPDATE(16, 0, 1),
    /** The pump installs the update and reboots. */
    BEGIN_SOFTWARE_UPDATE(18, 0, 1),
    /** Response: see {@link LastSoftwareUpdateStatus}. */
    GET_LAST_SOFTWARE_UPDATE_STATUS(20, 0, 23),
    /** Request: u8 {@link SoftwareUpdateAcknowledgementType}. Response: status. */
    ACKNOWLEDGE_SOFTWARE_UPDATE(22, 1, 1),
    /**
     * Response: status. With no transfer in progress the pump answers
     * {@link TduStatus#UPDATE_ERROR}, which Tandem's app treats as success.
     */
    CANCEL_TRANSFER(24, 0, 1),
    ;

    private final int requestOpCode;
    private final int requestPayloadLength;
    private final int responsePayloadLength;

    TduCommand(int requestOpCode, int requestPayloadLength, int responsePayloadLength) {
        this.requestOpCode = requestOpCode;
        this.requestPayloadLength = requestPayloadLength;
        this.responsePayloadLength = responsePayloadLength;
    }

    public int requestOpCode() {
        return requestOpCode;
    }

    public int responseOpCode() {
        return requestOpCode + 1;
    }

    public int requestPayloadLength() {
        return requestPayloadLength;
    }

    public int responsePayloadLength() {
        return responsePayloadLength;
    }

    /**
     * @param opCode a request or response opcode
     * @return the command, or null if the opcode is not a TDU control point opcode
     */
    public static TduCommand ofOpCode(int opCode) {
        for (TduCommand c : values()) {
            if (c.requestOpCode == (opCode & ~1)) {
                return c;
            }
        }
        return null;
    }
}
