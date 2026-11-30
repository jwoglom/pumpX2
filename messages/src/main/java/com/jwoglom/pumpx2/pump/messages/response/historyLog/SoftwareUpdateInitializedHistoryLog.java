package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.tdu.TduCommand;

import java.util.Arrays;

import org.apache.commons.lang3.Validate;

/**
 * Written when the pump accepts {@link TduCommand#INITIALIZE_SOFTWARE_UPDATE}, once per software
 * update, before the first {@link SoftwareUpdateBinaryStartedHistoryLog}.
 *
 * <p>The class name is provisional: opcode 384 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi, during the three
 * phone-driven software updates in the captures. Fields not named here are exposed raw.
 */
@HistoryLogProps(
    opCode = 384,
    displayName = "Software Update Initialized"
)
public class SoftwareUpdateInitializedHistoryLog extends HistoryLog {

    private int unknown10;
    private int unknown12;
    private byte[] softwareUpdateHashPrefix;
    private int unknown24;

    public SoftwareUpdateInitializedHistoryLog() {}
    public SoftwareUpdateInitializedHistoryLog(long pumpTimeSec, long sequenceNum, int unknown10, int unknown12, byte[] softwareUpdateHashPrefix, int unknown24) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, unknown10, unknown12, softwareUpdateHashPrefix, unknown24);
        parse(this.cargo);
    }

    public int typeId() {
        return 384;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.unknown10 = Bytes.readShort(raw, 10);
        this.unknown12 = Bytes.readShort(raw, 12);
        this.softwareUpdateHashPrefix = Arrays.copyOfRange(raw, 14, 24);
        this.unknown24 = Bytes.readShort(raw, 24);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, int unknown10, int unknown12, byte[] softwareUpdateHashPrefix, int unknown24) {
        Validate.isTrue(softwareUpdateHashPrefix.length == 10, "softwareUpdateHashPrefix must be 10 bytes");
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(384, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            Bytes.firstTwoBytesLittleEndian(unknown10),
            Bytes.firstTwoBytesLittleEndian(unknown12),
            softwareUpdateHashPrefix,
            Bytes.firstTwoBytesLittleEndian(unknown24)));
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
     * Always 0 so far. The same position holds 188 in
     * {@link SoftwareUpdateConfirmedHistoryLog}.
     *
     * @return uint16 at offset 12
     */
    public int getUnknown12() {
        return unknown12;
    }

    /**
     * The first 10 bytes of the 20-byte software update hash the app sent in
     * {@link TduCommand#INITIALIZE_SOFTWARE_UPDATE}, which
     * {@link com.jwoglom.pumpx2.pump.messages.tdu.LastSoftwareUpdateStatus#getSoftwareUpdateHash()}
     * reports once the update is installed.
     *
     * @return 10 raw bytes at offsets 14-23
     */
    public byte[] getSoftwareUpdateHashPrefix() {
        return softwareUpdateHashPrefix;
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
