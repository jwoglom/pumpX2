package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.tdu.TduCommand;

import java.util.Arrays;

import org.apache.commons.lang3.Validate;

/**
 * Written when the pump answers {@link TduCommand#GET_START_SLICE_INFO}, once per binary, right
 * after {@link SoftwareUpdateBinaryStartedHistoryLog}. The first one in an update comes about
 * 0.9 s after the request, consistent with the pump erasing flash for the binary.
 *
 * <p>The class name is provisional: opcode 392 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi, during the three
 * phone-driven software updates in the captures. Fields not named here are exposed raw.
 */
@HistoryLogProps(
    opCode = 392,
    displayName = "Software Update Start Slice"
)
public class SoftwareUpdateStartSliceHistoryLog extends HistoryLog {

    private byte[] unknown10;

    public SoftwareUpdateStartSliceHistoryLog() {}
    public SoftwareUpdateStartSliceHistoryLog(long pumpTimeSec, long sequenceNum, byte[] unknown10) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, unknown10);
        parse(this.cargo);
    }

    public int typeId() {
        return 392;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.unknown10 = Arrays.copyOfRange(raw, 10, 26);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, byte[] unknown10) {
        Validate.isTrue(unknown10.length == 16, "unknown10 must be 16 bytes");
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(392, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            unknown10));
    }

    /**
     * Always zero so far, matching a response of SUCCESS with resume slice 0. Which bytes
     * would hold a status or slice index is unknown.
     *
     * @return 16 raw bytes at offsets 10-25
     */
    public byte[] getUnknown10() {
        return unknown10;
    }
}
