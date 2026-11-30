package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;

import java.util.Arrays;

import org.apache.commons.lang3.Validate;

/**
 * Written in the boot sequence of the first boot after a software update, and in no other boot
 * seen.
 *
 * <p>The class name is provisional: opcode 412 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi, during the three
 * phone-driven software updates in the captures. Fields not named here are exposed raw.
 */
@HistoryLogProps(
    opCode = 412,
    displayName = "Software Update Boot Check"
)
public class SoftwareUpdateBootCheckHistoryLog extends HistoryLog {

    private int unknown10;
    private int unknown12;
    private byte[] unknown14;

    public SoftwareUpdateBootCheckHistoryLog() {}
    public SoftwareUpdateBootCheckHistoryLog(long pumpTimeSec, long sequenceNum, int unknown10, int unknown12, byte[] unknown14) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, unknown10, unknown12, unknown14);
        parse(this.cargo);
    }

    public int typeId() {
        return 412;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.unknown10 = Bytes.readShort(raw, 10);
        this.unknown12 = Bytes.readShort(raw, 12);
        this.unknown14 = Arrays.copyOfRange(raw, 14, 26);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, int unknown10, int unknown12, byte[] unknown14) {
        Validate.isTrue(unknown14.length == 12, "unknown14 must be 12 bytes");
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(412, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            Bytes.firstTwoBytesLittleEndian(unknown10),
            Bytes.firstTwoBytesLittleEndian(unknown12),
            unknown14));
    }

    /**
     * Always 188 so far, the value in
     * {@link SoftwareUpdateConfirmedHistoryLog#getUnknown12()}.
     *
     * @return uint16 at offset 10
     */
    public int getUnknown10() {
        return unknown10;
    }

    /**
     * Always 188 so far. Possibly an expected and an actual value.
     *
     * @return uint16 at offset 12
     */
    public int getUnknown12() {
        return unknown12;
    }

    /**
     * Always zero so far.
     *
     * @return 12 raw bytes at offsets 14-25
     */
    public byte[] getUnknown14() {
        return unknown14;
    }
}
