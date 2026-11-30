package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.tdu.TduCommand;

import java.util.Arrays;

import org.apache.commons.lang3.Validate;

/**
 * Written when the pump answers {@link TduCommand#END_BINARY_TRANSFER}, the first of four
 * records in the same second: this, {@link SoftwareUpdateBinaryVerifiedPart2HistoryLog},
 * {@link SoftwareUpdateBinaryDigestHistoryLog} and
 * {@link SoftwareUpdateBinaryDigestPart2HistoryLog}. This record and the next one form a single
 * 32-byte structure.
 *
 * <p>The class name is provisional: opcode 382 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi, during the three
 * phone-driven software updates in the captures. Fields not named here are exposed raw.
 */
@HistoryLogProps(
    opCode = 382,
    displayName = "Software Update Binary Verified"
)
public class SoftwareUpdateBinaryVerifiedHistoryLog extends HistoryLog {

    private int unknown10;
    private int segmentIndex;
    private long flashAddress;
    private long length;
    private byte[] expectedDigestStart;

    public SoftwareUpdateBinaryVerifiedHistoryLog() {}
    public SoftwareUpdateBinaryVerifiedHistoryLog(long pumpTimeSec, long sequenceNum, int unknown10, int segmentIndex, long flashAddress, long length, byte[] expectedDigestStart) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, unknown10, segmentIndex, flashAddress, length, expectedDigestStart);
        parse(this.cargo);
    }

    public int typeId() {
        return 382;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.unknown10 = Bytes.readShort(raw, 10);
        this.segmentIndex = Bytes.readShort(raw, 12);
        this.flashAddress = Bytes.readUint32(raw, 14);
        this.length = Bytes.readUint32(raw, 18);
        this.expectedDigestStart = Arrays.copyOfRange(raw, 22, 26);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, int unknown10, int segmentIndex, long flashAddress, long length, byte[] expectedDigestStart) {
        Validate.isTrue(expectedDigestStart.length == 4, "expectedDigestStart must be 4 bytes");
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(382, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            Bytes.firstTwoBytesLittleEndian(unknown10),
            Bytes.firstTwoBytesLittleEndian(segmentIndex),
            Bytes.toUint32(flashAddress),
            Bytes.toUint32(length),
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
     * Index of the binary within the update: 2, 3, 4, 5 and 7 so far, the same for a given
     * binary on every pump, though binaries were sent in a different order on each pump.
     * What the index names is unknown.
     *
     * @return uint16 at offset 12
     */
    public int getSegmentIndex() {
        return segmentIndex;
    }

    /**
     * Fixed per segment index across pumps and firmware versions (for example 0xA41000 for
     * index 2). The five regions are contiguous, probably a staging area in external flash.
     *
     * @return uint32 at offset 14
     */
    public long getFlashAddress() {
        return flashAddress;
    }

    /**
     * The binary's length in bytes, which equals the data sent for it on the file point.
     *
     * @return uint32 at offset 18
     */
    public long getLength() {
        return length;
    }

    /**
     * The first 4 bytes of the binary's expected digest. The other 6 are in
     * {@link SoftwareUpdateBinaryVerifiedPart2HistoryLog#getExpectedDigestEnd()}.
     *
     * @return 4 raw bytes at offsets 22-25
     */
    public byte[] getExpectedDigestStart() {
        return expectedDigestStart;
    }

    /**
     * @param part2 the {@link SoftwareUpdateBinaryVerifiedPart2HistoryLog} written right after this record
     * @return the 10-byte expected digest, as logged in {@link SoftwareUpdateBinaryStartedHistoryLog}
     */
    public byte[] getExpectedDigest(SoftwareUpdateBinaryVerifiedPart2HistoryLog part2) {
        return Bytes.combine(expectedDigestStart, part2.getExpectedDigestEnd());
    }
}
