package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.tdu.TduCommand;

import java.util.Arrays;

import org.apache.commons.lang3.Validate;

/**
 * Written when the pump answers {@link TduCommand#BEGIN_SOFTWARE_UPDATE}, about 3 s after the
 * request. It is the last update record the old firmware writes: the pump then logs its shutdown
 * and reboots into the new firmware.
 *
 * <p>The class name is provisional: opcode 388 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi, during the three
 * phone-driven software updates in the captures. Fields not named here are exposed raw.
 */
@HistoryLogProps(
    opCode = 388,
    displayName = "Software Update Begin"
)
public class SoftwareUpdateBeginHistoryLog extends HistoryLog {

    private byte[] unknown10;

    public SoftwareUpdateBeginHistoryLog() {}
    public SoftwareUpdateBeginHistoryLog(long pumpTimeSec, long sequenceNum, byte[] unknown10) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, unknown10);
        parse(this.cargo);
    }

    public int typeId() {
        return 388;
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
            HistoryLog.typeIdBytes(388, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            unknown10));
    }

    /**
     * Always zero so far.
     *
     * @return 16 raw bytes at offsets 10-25
     */
    public byte[] getUnknown10() {
        return unknown10;
    }
}
