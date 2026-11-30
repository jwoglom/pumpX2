package com.jwoglom.pumpx2.pump.messages.tdu;

import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.shared.Hex;

import org.apache.commons.lang3.Validate;

import java.util.Arrays;

/**
 * One message on the TDU control point: {@code [opCode][txId][len][payload][signature][CRC16]},
 * where {@code len} covers the payload and the 24-byte signature, and the CRC16 (low byte first)
 * covers everything before it. The signature is the same trailer as on signed Tandem messages, a
 * u32 time followed by a 20-byte HMAC; it is exposed but not verified here.
 */
public final class TduControlPointMessage {
    public static final int SIGNATURE_LENGTH = 24;

    private final byte[] raw;
    private final int opCode;
    private final int txId;
    private final byte[] payload;
    private final byte[] signature;

    private TduControlPointMessage(byte[] raw) {
        this.raw = raw;
        this.opCode = raw[0] & 0xFF;
        this.txId = raw[1] & 0xFF;
        int len = raw[2] & 0xFF;
        this.payload = Arrays.copyOfRange(raw, 3, 3 + len - SIGNATURE_LENGTH);
        this.signature = Arrays.copyOfRange(raw, 3 + len - SIGNATURE_LENGTH, 3 + len);
    }

    /**
     * @param raw the bytes of one control point write or notification
     * @throws IllegalArgumentException if the length byte or the CRC16 does not match
     */
    public static TduControlPointMessage parse(byte[] raw) {
        Validate.isTrue(raw.length >= 5 + SIGNATURE_LENGTH, "TDU message is %d bytes, shorter than an empty signed message", raw.length);
        int len = raw[2] & 0xFF;
        Validate.isTrue(len >= SIGNATURE_LENGTH && raw.length == len + 5, "TDU length byte %d does not match %d bytes", len, raw.length);
        byte[] crc = Bytes.calculateCRC16(Arrays.copyOfRange(raw, 0, raw.length - 2));
        Validate.isTrue(crc[0] == raw[raw.length - 2] && crc[1] == raw[raw.length - 1], "TDU CRC16 does not match");
        return new TduControlPointMessage(raw.clone());
    }

    public int getOpCode() {
        return opCode;
    }

    public int getTxId() {
        return txId;
    }

    public boolean isResponse() {
        return (opCode & 1) == 1;
    }

    /**
     * @return the command, or null for an opcode Tandem's app does not define
     */
    public TduCommand getCommand() {
        return TduCommand.ofOpCode(opCode);
    }

    /**
     * @return whether the payload has the length Tandem's app expects for this opcode
     */
    public boolean hasExpectedPayloadLength() {
        TduCommand c = getCommand();
        if (c == null) {
            return false;
        }
        return payload.length == (isResponse() ? c.responsePayloadLength() : c.requestPayloadLength());
    }

    /**
     * @return the status byte of a response, or null for a request or an empty payload
     */
    public TduStatus getStatus() {
        if (!isResponse() || payload.length == 0) {
            return null;
        }
        return TduStatus.fromId(payload[0] & 0xFF);
    }

    public byte[] getPayload() {
        return payload.clone();
    }

    public byte[] getSignature() {
        return signature.clone();
    }

    public byte[] getRaw() {
        return raw.clone();
    }

    @Override
    public String toString() {
        TduCommand c = getCommand();
        String name = c == null ? "UNKNOWN_" + opCode : c.name() + (isResponse() ? "_RESPONSE" : "_REQUEST");
        TduStatus status = getStatus();
        return "TduControlPointMessage[" + name + ",txId=" + txId
                + (status == null ? "" : ",status=" + status)
                + ",payload=" + Hex.encodeHexString(payload) + "]";
    }
}
