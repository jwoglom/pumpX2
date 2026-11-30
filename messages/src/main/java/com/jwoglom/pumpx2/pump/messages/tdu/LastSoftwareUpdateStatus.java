package com.jwoglom.pumpx2.pump.messages.tdu;

import com.jwoglom.pumpx2.shared.Hex;

import org.apache.commons.lang3.Validate;

import java.util.Arrays;

/**
 * The response to {@link TduCommand#GET_LAST_SOFTWARE_UPDATE_STATUS}: the outcome of the last
 * software update and whether it has been acknowledged. Tandem's app asks for it on every start.
 * Before an update it reports the previous update; after the pump reboots into new firmware it
 * reports the new one with both acknowledgements false, until the app sends
 * {@link TduCommand#ACKNOWLEDGE_SOFTWARE_UPDATE} for each.
 *
 * <p>Payload: status u8, software update hash (20 bytes), user acknowledged u8, cloud
 * acknowledged u8.
 */
public final class LastSoftwareUpdateStatus {
    public static final int PAYLOAD_LENGTH = 23;

    private final int statusId;
    private final byte[] softwareUpdateHash;
    private final boolean userAcked;
    private final boolean cloudAcked;

    public LastSoftwareUpdateStatus(int statusId, byte[] softwareUpdateHash, boolean userAcked, boolean cloudAcked) {
        Validate.isTrue(softwareUpdateHash.length == 20, "softwareUpdateHash must be 20 bytes");
        this.statusId = statusId;
        this.softwareUpdateHash = softwareUpdateHash.clone();
        this.userAcked = userAcked;
        this.cloudAcked = cloudAcked;
    }

    /**
     * @throws IllegalArgumentException if the message is not this response or has the wrong length
     */
    public static LastSoftwareUpdateStatus parse(TduControlPointMessage message) {
        Validate.isTrue(message.getOpCode() == TduCommand.GET_LAST_SOFTWARE_UPDATE_STATUS.responseOpCode(),
                "opcode %d is not GET_LAST_SOFTWARE_UPDATE_STATUS_RESPONSE", message.getOpCode());
        return parsePayload(message.getPayload());
    }

    public static LastSoftwareUpdateStatus parsePayload(byte[] payload) {
        Validate.isTrue(payload.length == PAYLOAD_LENGTH, "payload is %d bytes, expected %d", payload.length, PAYLOAD_LENGTH);
        return new LastSoftwareUpdateStatus(
                payload[0] & 0xFF,
                Arrays.copyOfRange(payload, 1, 21),
                payload[21] != 0,
                payload[22] != 0);
    }

    public byte[] toPayload() {
        byte[] p = new byte[PAYLOAD_LENGTH];
        p[0] = (byte) statusId;
        System.arraycopy(softwareUpdateHash, 0, p, 1, 20);
        p[21] = (byte) (userAcked ? 1 : 0);
        p[22] = (byte) (cloudAcked ? 1 : 0);
        return p;
    }

    public int getStatusId() {
        return statusId;
    }

    public TduStatus getStatus() {
        return TduStatus.fromId(statusId);
    }

    /**
     * The 20-byte identifier of the last update package (Tandem's status codes suggest a SHA-1), as
     * sent in {@link TduCommand#INITIALIZE_SOFTWARE_UPDATE}. Its first 10 bytes are logged in
     * {@code SoftwareUpdateInitializedHistoryLog} and {@code SoftwareUpdateConfirmedHistoryLog}.
     */
    public byte[] getSoftwareUpdateHash() {
        return softwareUpdateHash.clone();
    }

    public boolean isUserAcked() {
        return userAcked;
    }

    public boolean isCloudAcked() {
        return cloudAcked;
    }

    @Override
    public String toString() {
        return "LastSoftwareUpdateStatus[status=" + getStatus() + ",softwareUpdateHash=" + Hex.encodeHexString(softwareUpdateHash)
                + ",userAcked=" + userAcked + ",cloudAcked=" + cloudAcked + "]";
    }
}
