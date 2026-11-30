package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import static com.jwoglom.pumpx2.pump.messages.MessageTester.assertHexEquals;
import static org.junit.Assert.assertEquals;

import com.jwoglom.pumpx2.pump.messages.tdu.SoftwareUpdateAcknowledgementType;
import com.jwoglom.pumpx2.pump.messages.tdu.TduStatus;
import com.jwoglom.pumpx2.shared.Hex;

import org.apache.commons.codec.DecoderException;
import org.junit.Test;

/**
 * The history records written during a Tandem Mobi software update. Records are synthetic: each
 * payload is written out byte by byte so that every field's offset is pinned, then the record is
 * parsed through {@link HistoryLogParser} and rebuilt from the typed constructor.
 */
public class SoftwareUpdateHistoryLogTest {
    private static final long PUMP_TIME = 0x11223344L;
    private static final long SEQ = 0x0102L;
    private static final String DIGEST = "a0a1a2a3a4a5a6a7a8a9";
    private static final String HASH_PREFIX = "00112233445566778899";

    // typeId (little endian, header high nibble 0), pumpTimeSec, sequenceNum, then the 16-byte payload
    private static String record(int typeId, String payload) {
        assertEquals(32, payload.length());
        return String.format("%02x%02x", typeId & 0xFF, typeId >> 8) + "44332211" + "02010000" + payload;
    }

    private static HistoryLog roundTrip(String rawHex, HistoryLog expected) throws DecoderException {
        HistoryLog parsed = HistoryLogMessageTester.testSingle(rawHex, expected);
        assertEquals(expected.getClass(), parsed.getClass());
        assertHexEquals(Hex.decodeHex(rawHex), expected.getCargo());
        assertEquals(PUMP_TIME, parsed.getPumpTimeSec());
        assertEquals(SEQ, parsed.getSequenceNum());
        return parsed;
    }

    private static byte[] hex(String s) throws DecoderException {
        return Hex.decodeHex(s);
    }

    @Test
    public void testCancelTransfer() throws DecoderException {
        SoftwareUpdateCancelTransferHistoryLog parsed = (SoftwareUpdateCancelTransferHistoryLog) roundTrip(
                record(469, "11000000" + "000000000000000000000000"),
                new SoftwareUpdateCancelTransferHistoryLog(PUMP_TIME, SEQ, 0x11, new byte[12]));
        assertEquals(0x11, parsed.getUnknown10());
    }

    @Test
    public void testInitialized() throws DecoderException {
        SoftwareUpdateInitializedHistoryLog parsed = (SoftwareUpdateInitializedHistoryLog) roundTrip(
                record(384, "0000" + "0000" + HASH_PREFIX + "0000"),
                new SoftwareUpdateInitializedHistoryLog(PUMP_TIME, SEQ, 0, 0, hex(HASH_PREFIX), 0));
        assertHexEquals(hex(HASH_PREFIX), parsed.getSoftwareUpdateHashPrefix());
    }

    @Test
    public void testBinaryStarted() throws DecoderException {
        SoftwareUpdateBinaryStartedHistoryLog parsed = (SoftwareUpdateBinaryStartedHistoryLog) roundTrip(
                record(380, "00000000" + DIGEST + "0000"),
                new SoftwareUpdateBinaryStartedHistoryLog(PUMP_TIME, SEQ, 0, hex(DIGEST), 0));
        assertHexEquals(hex(DIGEST), parsed.getExpectedDigest());
    }

    @Test
    public void testStartSlice() throws DecoderException {
        roundTrip(
                record(392, "00000000000000000000000000000000"),
                new SoftwareUpdateStartSliceHistoryLog(PUMP_TIME, SEQ, new byte[16]));
    }

    @Test
    public void testSliceCrcError() throws DecoderException {
        SoftwareUpdateSliceCrcErrorHistoryLog parsed = (SoftwareUpdateSliceCrcErrorHistoryLog) roundTrip(
                record(391, "34000000" + "07000000" + "44332211" + "88776655"),
                new SoftwareUpdateSliceCrcErrorHistoryLog(PUMP_TIME, SEQ, 52, 7, 0x11223344L, 0x55667788L));
        assertEquals(TduStatus.BAD_SLICE_CRC32, parsed.getStatus());
        assertEquals(7, parsed.getSliceIndex());
        assertEquals(0x11223344L, parsed.getComputedCrc32());
        assertEquals(0x55667788L, parsed.getExpectedCrc32());
    }

    @Test
    public void testBinaryVerified() throws DecoderException {
        SoftwareUpdateBinaryVerifiedHistoryLog part1 = (SoftwareUpdateBinaryVerifiedHistoryLog) roundTrip(
                record(382, "0000" + "0200" + "0010a400" + "00f00600" + "a0a1a2a3"),
                new SoftwareUpdateBinaryVerifiedHistoryLog(PUMP_TIME, SEQ, 0, 2, 0xA41000L, 454656L, hex("a0a1a2a3")));
        assertEquals(2, part1.getSegmentIndex());
        assertEquals(0xA41000L, part1.getFlashAddress());
        assertEquals(454656L, part1.getLength());

        SoftwareUpdateBinaryVerifiedPart2HistoryLog part2 = (SoftwareUpdateBinaryVerifiedPart2HistoryLog) roundTrip(
                record(383, "a4a5a6a7a8a9" + DIGEST),
                new SoftwareUpdateBinaryVerifiedPart2HistoryLog(PUMP_TIME, SEQ, hex("a4a5a6a7a8a9"), hex(DIGEST)));
        assertHexEquals(hex(DIGEST), part1.getExpectedDigest(part2));
        assertHexEquals(hex(DIGEST), part2.getComputedDigest());
    }

    @Test
    public void testBinaryDigest() throws DecoderException {
        SoftwareUpdateBinaryDigestHistoryLog part1 = (SoftwareUpdateBinaryDigestHistoryLog) roundTrip(
                record(385, "0000" + "0700" + "00000000" + "00000000" + "a0a1a2a3"),
                new SoftwareUpdateBinaryDigestHistoryLog(PUMP_TIME, SEQ, 0, 7, 0, 0, hex("a0a1a2a3")));
        assertEquals(7, part1.getSegmentIndex());

        SoftwareUpdateBinaryDigestPart2HistoryLog part2 = (SoftwareUpdateBinaryDigestPart2HistoryLog) roundTrip(
                record(386, "a4a5a6a7a8a9" + "b0b1b2b3b4b5b6b7b8b9"),
                new SoftwareUpdateBinaryDigestPart2HistoryLog(PUMP_TIME, SEQ, hex("a4a5a6a7a8a9"), hex("b0b1b2b3b4b5b6b7b8b9")));
        assertHexEquals(hex(DIGEST), part1.getExpectedDigest(part2));
        assertHexEquals(hex("b0b1b2b3b4b5b6b7b8b9"), part2.getUnknownDigest());
    }

    @Test
    public void testConfirmed() throws DecoderException {
        SoftwareUpdateConfirmedHistoryLog parsed = (SoftwareUpdateConfirmedHistoryLog) roundTrip(
                record(387, "0000" + "bc00" + HASH_PREFIX + "0000"),
                new SoftwareUpdateConfirmedHistoryLog(PUMP_TIME, SEQ, 0, 188, hex(HASH_PREFIX), 0));
        assertEquals(188, parsed.getUnknown12());
        assertHexEquals(hex(HASH_PREFIX), parsed.getSoftwareUpdateHashPrefix());
    }

    @Test
    public void testBegin() throws DecoderException {
        roundTrip(
                record(388, "00000000000000000000000000000000"),
                new SoftwareUpdateBeginHistoryLog(PUMP_TIME, SEQ, new byte[16]));
    }

    @Test
    public void testBootCheck() throws DecoderException {
        SoftwareUpdateBootCheckHistoryLog parsed = (SoftwareUpdateBootCheckHistoryLog) roundTrip(
                record(412, "bc00" + "bc00" + "000000000000000000000000"),
                new SoftwareUpdateBootCheckHistoryLog(PUMP_TIME, SEQ, 188, 188, new byte[12]));
        assertEquals(188, parsed.getUnknown10());
        assertEquals(188, parsed.getUnknown12());
    }

    @Test
    public void testAcknowledgedCloudThenUser() throws DecoderException {
        SoftwareUpdateAcknowledgedHistoryLog cloud = (SoftwareUpdateAcknowledgedHistoryLog) roundTrip(
                record(389, "00" + "01" + "0000000000000000000000000000"),
                new SoftwareUpdateAcknowledgedHistoryLog(PUMP_TIME, SEQ, 0, 1, new byte[14]));
        assertEquals(SoftwareUpdateAcknowledgementType.CLOUD, cloud.getAcknowledgementType());

        SoftwareUpdateAcknowledgedHistoryLog user = (SoftwareUpdateAcknowledgedHistoryLog) roundTrip(
                record(389, "00" + "00" + "0000000000000000000000000000"),
                new SoftwareUpdateAcknowledgedHistoryLog(PUMP_TIME, SEQ, 0, 0, new byte[14]));
        assertEquals(SoftwareUpdateAcknowledgementType.USER, user.getAcknowledgementType());
    }

    @Test
    public void testHeaderHighNibbleStillDispatches() throws DecoderException {
        String raw = record(380, "00000000" + DIGEST + "0000");
        byte[] withNibble = hex(raw);
        withNibble[1] |= 0x10;
        HistoryLog parsed = HistoryLogParser.parse(withNibble);
        assertEquals(SoftwareUpdateBinaryStartedHistoryLog.class, parsed.getClass());
        assertEquals(1, parsed.getHeaderHighNibble());
    }
}
