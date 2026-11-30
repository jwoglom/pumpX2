package com.jwoglom.pumpx2.pump.messages.tdu;

import static com.jwoglom.pumpx2.pump.messages.MessageTester.assertHexEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;

import org.junit.Test;

import java.util.Arrays;

/**
 * Decoding of TDU control point messages. Messages are synthetic, framed as on the wire: opcode,
 * txId, length, payload, a 24-byte signature (a fixed filler here, since it is not verified) and
 * the CRC16, low byte first.
 */
public class TduControlPointMessageTest {
    private static byte[] frame(int opCode, int txId, byte[] payload) {
        byte[] signature = new byte[TduControlPointMessage.SIGNATURE_LENGTH];
        Arrays.fill(signature, (byte) 0x5a);
        byte[] body = Bytes.combine(
                new byte[]{(byte) opCode, (byte) txId, (byte) (payload.length + TduControlPointMessage.SIGNATURE_LENGTH)},
                payload,
                signature);
        return Bytes.combine(body, Bytes.calculateCRC16(body));
    }

    private static byte[] hash() {
        byte[] h = new byte[20];
        for (int i = 0; i < 20; i++) {
            h[i] = (byte) i;
        }
        return h;
    }

    @Test
    public void testLastSoftwareUpdateStatusResponse() {
        byte[] payload = Bytes.combine(new byte[]{0}, hash(), new byte[]{1, 0});
        TduControlPointMessage m = TduControlPointMessage.parse(frame(21, 7, payload));

        assertEquals(TduCommand.GET_LAST_SOFTWARE_UPDATE_STATUS, m.getCommand());
        assertTrue(m.isResponse());
        assertTrue(m.hasExpectedPayloadLength());
        assertEquals(7, m.getTxId());
        assertEquals(TduStatus.SUCCESS, m.getStatus());
        assertHexEquals(payload, m.getPayload());
        assertEquals(TduControlPointMessage.SIGNATURE_LENGTH, m.getSignature().length);

        LastSoftwareUpdateStatus status = LastSoftwareUpdateStatus.parse(m);
        assertEquals(TduStatus.SUCCESS, status.getStatus());
        assertHexEquals(hash(), status.getSoftwareUpdateHash());
        assertTrue(status.isUserAcked());
        assertFalse(status.isCloudAcked());
        assertHexEquals(payload, status.toPayload());
    }

    @Test
    public void testEmptyRequest() {
        TduControlPointMessage m = TduControlPointMessage.parse(frame(20, 3, new byte[0]));

        assertEquals(TduCommand.GET_LAST_SOFTWARE_UPDATE_STATUS, m.getCommand());
        assertFalse(m.isResponse());
        assertTrue(m.hasExpectedPayloadLength());
        assertNull(m.getStatus());
    }

    @Test
    public void testCancelTransferWithNothingInProgress() {
        TduControlPointMessage m = TduControlPointMessage.parse(frame(25, 1, new byte[]{91}));

        assertEquals(TduCommand.CANCEL_TRANSFER, m.getCommand());
        assertEquals(TduStatus.UPDATE_ERROR, m.getStatus());
    }

    @Test
    public void testRejectedSlice() {
        TduControlPointMessage m = TduControlPointMessage.parse(frame(13, 9, new byte[]{52}));

        assertEquals(TduCommand.CONFIRM_SLICE, m.getCommand());
        assertEquals(TduStatus.BAD_SLICE_CRC32, m.getStatus());
    }

    @Test
    public void testBadCrcIsRejected() {
        byte[] raw = frame(21, 7, Bytes.combine(new byte[]{0}, hash(), new byte[]{1, 1}));
        raw[raw.length - 1] ^= 1;
        assertThrows(IllegalArgumentException.class, () -> TduControlPointMessage.parse(raw));
    }

    @Test
    public void testLengthMismatchIsRejected() {
        byte[] raw = frame(25, 1, new byte[]{0});
        assertThrows(IllegalArgumentException.class, () -> TduControlPointMessage.parse(Arrays.copyOf(raw, raw.length - 1)));
    }

    @Test
    public void testStatusOfAnotherResponseIsRejected() {
        TduControlPointMessage m = TduControlPointMessage.parse(frame(25, 1, new byte[]{0}));
        assertThrows(IllegalArgumentException.class, () -> LastSoftwareUpdateStatus.parse(m));
    }

    @Test
    public void testEveryOpCodeNamesItsCommand() {
        for (TduCommand c : TduCommand.values()) {
            assertEquals(c, TduCommand.ofOpCode(c.requestOpCode()));
            assertEquals(c, TduCommand.ofOpCode(c.responseOpCode()));
            assertEquals(c.requestOpCode() + 1, c.responseOpCode());
            assertEquals(0, c.requestOpCode() % 2);
        }
        assertEquals(13, TduCommand.values().length);
        assertNull(TduCommand.ofOpCode(26));
    }

    @Test
    public void testStatusIds() {
        assertEquals(TduStatus.SUCCESS, TduStatus.fromId(0));
        assertEquals(TduStatus.PUMP_NOT_SUSPENDED, TduStatus.fromId(25));
        assertEquals(TduStatus.BAD_SLICE_CRC32, TduStatus.fromId(52));
        assertEquals(TduStatus.UPDATE_ERROR, TduStatus.fromId(91));
        assertEquals(TduStatus.UNKNOWN, TduStatus.fromId(23));
    }
}
