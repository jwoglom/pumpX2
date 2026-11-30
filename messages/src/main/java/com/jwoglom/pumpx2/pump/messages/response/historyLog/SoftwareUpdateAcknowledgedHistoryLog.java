package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.tdu.SoftwareUpdateAcknowledgementType;
import com.jwoglom.pumpx2.pump.messages.tdu.TduCommand;

import java.util.Arrays;

import org.apache.commons.lang3.Validate;

/**
 * Written when the pump answers {@link TduCommand#ACKNOWLEDGE_SOFTWARE_UPDATE} after an update:
 * first for the cloud acknowledgement, then for the user acknowledgement.
 *
 * <p>The class name is provisional: opcode 389 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi, during the three
 * phone-driven software updates in the captures. Fields not named here are exposed raw.
 */
@HistoryLogProps(
    opCode = 389,
    displayName = "Software Update Acknowledged"
)
public class SoftwareUpdateAcknowledgedHistoryLog extends HistoryLog {

    private int unknown10;
    private int acknowledgementTypeId;
    private byte[] unknown12;

    public SoftwareUpdateAcknowledgedHistoryLog() {}
    public SoftwareUpdateAcknowledgedHistoryLog(long pumpTimeSec, long sequenceNum, int unknown10, int acknowledgementTypeId, byte[] unknown12) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, unknown10, acknowledgementTypeId, unknown12);
        parse(this.cargo);
    }

    public int typeId() {
        return 389;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.unknown10 = raw[10] & 0xFF;
        this.acknowledgementTypeId = raw[11] & 0xFF;
        this.unknown12 = Arrays.copyOfRange(raw, 12, 26);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, int unknown10, int acknowledgementTypeId, byte[] unknown12) {
        Validate.isTrue(unknown12.length == 14, "unknown12 must be 14 bytes");
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(389, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            new byte[]{(byte) unknown10},
            new byte[]{(byte) acknowledgementTypeId},
            unknown12));
    }

    /**
     * Always 0 so far.
     *
     * @return raw uint8 at offset 10
     */
    public int getUnknown10() {
        return unknown10;
    }

    /**
     * The acknowledgement type the app sent; see {@link #getAcknowledgementType()}.
     *
     * @return raw uint8 at offset 11
     */
    public int getAcknowledgementTypeId() {
        return acknowledgementTypeId;
    }

    /**
     * Always zero so far.
     *
     * @return 14 raw bytes at offsets 12-25
     */
    public byte[] getUnknown12() {
        return unknown12;
    }

    /**
     * @return the acknowledgement type, or null for a value Tandem's app does not define
     */
    public SoftwareUpdateAcknowledgementType getAcknowledgementType() {
        return SoftwareUpdateAcknowledgementType.fromId(acknowledgementTypeId);
    }
}
