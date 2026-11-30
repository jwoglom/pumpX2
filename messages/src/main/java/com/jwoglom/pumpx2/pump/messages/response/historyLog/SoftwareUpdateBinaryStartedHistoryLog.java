package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.tdu.TduCommand;

import java.util.Arrays;

import org.apache.commons.lang3.Validate;

/**
 * Written when the pump accepts {@link TduCommand#INITIATE_BINARY_TRANSFER}, once for each
 * binary of a software update (five per update so far), and immediately followed by
 * {@link SoftwareUpdateStartSliceHistoryLog}.
 *
 * <p>The class name is provisional: opcode 380 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi, during the three
 * phone-driven software updates in the captures. Fields not named here are exposed raw.
 */
@HistoryLogProps(
    opCode = 380,
    displayName = "Software Update Binary Started"
)
public class SoftwareUpdateBinaryStartedHistoryLog extends HistoryLog {

    private long unknown10;
    private byte[] expectedDigest;
    private int unknown24;

    public SoftwareUpdateBinaryStartedHistoryLog() {}
    public SoftwareUpdateBinaryStartedHistoryLog(long pumpTimeSec, long sequenceNum, long unknown10, byte[] expectedDigest, int unknown24) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, unknown10, expectedDigest, unknown24);
        parse(this.cargo);
    }

    public int typeId() {
        return 380;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.unknown10 = Bytes.readUint32(raw, 10);
        this.expectedDigest = Arrays.copyOfRange(raw, 14, 24);
        this.unknown24 = Bytes.readShort(raw, 24);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, long unknown10, byte[] expectedDigest, int unknown24) {
        Validate.isTrue(expectedDigest.length == 10, "expectedDigest must be 10 bytes");
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(380, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            Bytes.toUint32(unknown10),
            expectedDigest,
            Bytes.firstTwoBytesLittleEndian(unknown24)));
    }

    /**
     * Always 0 so far.
     *
     * @return uint32 at offset 10
     */
    public long getUnknown10() {
        return unknown10;
    }

    /**
     * 10-byte digest or identifier of the binary. It differs per binary and per update
     * session (two pumps installing the same firmware logged different values), and is not
     * in plaintext in the request, whose metadata is encrypted. The same value is logged as
     * the expected digest in {@link SoftwareUpdateBinaryVerifiedHistoryLog} and
     * {@link SoftwareUpdateBinaryDigestHistoryLog} when the binary ends.
     *
     * @return 10 raw bytes at offsets 14-23
     */
    public byte[] getExpectedDigest() {
        return expectedDigest;
    }

    /**
     * Always 0 so far.
     *
     * @return uint16 at offset 24
     */
    public int getUnknown24() {
        return unknown24;
    }
}
