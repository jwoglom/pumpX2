package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.tdu.TduCommand;

import java.util.Arrays;

import org.apache.commons.lang3.Validate;

/**
 * Written right after {@link SoftwareUpdateBinaryVerifiedPart2HistoryLog} when the pump answers
 * {@link TduCommand#END_BINARY_TRANSFER}. It has the same layout as
 * {@link SoftwareUpdateBinaryVerifiedHistoryLog} with the address and length zero, and with the
 * next record pairs the expected digest with a second value whose meaning is unknown.
 *
 * <p>The class name is provisional: opcode 385 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi, during the three
 * phone-driven software updates in the captures. Fields not named here are exposed raw.
 */
@HistoryLogProps(
    opCode = 385,
    displayName = "Software Update Binary Digest"
)
public class SoftwareUpdateBinaryDigestHistoryLog extends HistoryLog {

    private int unknown10;
    private int segmentIndex;
    private long unknown14;
    private long unknown18;
    private byte[] expectedDigestStart;

    public SoftwareUpdateBinaryDigestHistoryLog() {}
    public SoftwareUpdateBinaryDigestHistoryLog(long pumpTimeSec, long sequenceNum, int unknown10, int segmentIndex, long unknown14, long unknown18, byte[] expectedDigestStart) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, unknown10, segmentIndex, unknown14, unknown18, expectedDigestStart);
        parse(this.cargo);
    }

    public int typeId() {
        return 385;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.unknown10 = Bytes.readShort(raw, 10);
        this.segmentIndex = Bytes.readShort(raw, 12);
        this.unknown14 = Bytes.readUint32(raw, 14);
        this.unknown18 = Bytes.readUint32(raw, 18);
        this.expectedDigestStart = Arrays.copyOfRange(raw, 22, 26);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, int unknown10, int segmentIndex, long unknown14, long unknown18, byte[] expectedDigestStart) {
        Validate.isTrue(expectedDigestStart.length == 4, "expectedDigestStart must be 4 bytes");
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(385, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            Bytes.firstTwoBytesLittleEndian(unknown10),
            Bytes.firstTwoBytesLittleEndian(segmentIndex),
            Bytes.toUint32(unknown14),
            Bytes.toUint32(unknown18),
            expectedDigestStart));
    }

    /**
     * Always 0 so far.
     *
     * @return uint16 at offset 10
     */
    public int getUnknown10() {
        return unknown10;
    }

    /**
     * The same index as in the preceding {@link SoftwareUpdateBinaryVerifiedHistoryLog}.
     *
     * @return uint16 at offset 12
     */
    public int getSegmentIndex() {
        return segmentIndex;
    }

    /**
     * Always 0 so far.
     *
     * @return uint32 at offset 14
     */
    public long getUnknown14() {
        return unknown14;
    }

    /**
     * Always 0 so far.
     *
     * @return uint32 at offset 18
     */
    public long getUnknown18() {
        return unknown18;
    }

    /**
     * The first 4 bytes of the binary's expected digest.
     *
     * @return 4 raw bytes at offsets 22-25
     */
    public byte[] getExpectedDigestStart() {
        return expectedDigestStart;
    }

    /**
     * @param part2 the {@link SoftwareUpdateBinaryDigestPart2HistoryLog} written right after this record
     * @return the 10-byte expected digest, as logged in {@link SoftwareUpdateBinaryStartedHistoryLog}
     */
    public byte[] getExpectedDigest(SoftwareUpdateBinaryDigestPart2HistoryLog part2) {
        return Bytes.combine(expectedDigestStart, part2.getExpectedDigestEnd());
    }
}
