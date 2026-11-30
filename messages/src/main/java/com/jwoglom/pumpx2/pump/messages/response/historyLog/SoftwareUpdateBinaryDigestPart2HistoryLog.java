package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;

import java.util.Arrays;

import org.apache.commons.lang3.Validate;

/**
 * The second half of {@link SoftwareUpdateBinaryDigestHistoryLog}, always the next record.
 *
 * <p>The class name is provisional: opcode 386 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi, during the three
 * phone-driven software updates in the captures. Fields not named here are exposed raw.
 */
@HistoryLogProps(
    opCode = 386,
    displayName = "Software Update Binary Digest (2)"
)
public class SoftwareUpdateBinaryDigestPart2HistoryLog extends HistoryLog {

    private byte[] expectedDigestEnd;
    private byte[] unknownDigest;

    public SoftwareUpdateBinaryDigestPart2HistoryLog() {}
    public SoftwareUpdateBinaryDigestPart2HistoryLog(long pumpTimeSec, long sequenceNum, byte[] expectedDigestEnd, byte[] unknownDigest) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, expectedDigestEnd, unknownDigest);
        parse(this.cargo);
    }

    public int typeId() {
        return 386;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.expectedDigestEnd = Arrays.copyOfRange(raw, 10, 16);
        this.unknownDigest = Arrays.copyOfRange(raw, 16, 26);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, byte[] expectedDigestEnd, byte[] unknownDigest) {
        Validate.isTrue(expectedDigestEnd.length == 6, "expectedDigestEnd must be 6 bytes");
        Validate.isTrue(unknownDigest.length == 10, "unknownDigest must be 10 bytes");
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(386, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            expectedDigestEnd,
            unknownDigest));
    }

    /**
     * The last 6 bytes of the binary's expected digest.
     *
     * @return 6 raw bytes at offsets 10-15
     */
    public byte[] getExpectedDigestEnd() {
        return expectedDigestEnd;
    }

    /**
     * A second 10-byte value, different from the expected digest and unique per binary and
     * update. It is not seen on the Bluetooth link or elsewhere in the history.
     *
     * @return 10 raw bytes at offsets 16-25
     */
    public byte[] getUnknownDigest() {
        return unknownDigest;
    }
}
