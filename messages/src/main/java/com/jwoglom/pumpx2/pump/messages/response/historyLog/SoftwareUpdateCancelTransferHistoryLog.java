package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.tdu.TduCommand;

import java.util.Arrays;

import org.apache.commons.lang3.Validate;

/**
 * Written when the pump answers {@link TduCommand#CANCEL_TRANSFER}, which Tandem's app sends
 * whenever it starts, to clear any interrupted transfer. Every one of the six CancelTransfer
 * requests in the captured TDU traffic has one, and the record also appears at times with no TDU
 * capture, consistent with app starts.
 *
 * <p>The class name is provisional: opcode 469 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi: 16 records on
 * three pumps. Fields not named here are exposed raw. Also not seen with an update in progress,
 * so whether a real cancellation logs the same value is unknown.
 */
@HistoryLogProps(
    opCode = 469,
    displayName = "Software Update Cancel Transfer"
)
public class SoftwareUpdateCancelTransferHistoryLog extends HistoryLog {

    private long unknown10;
    private byte[] unknown14;

    public SoftwareUpdateCancelTransferHistoryLog() {}
    public SoftwareUpdateCancelTransferHistoryLog(long pumpTimeSec, long sequenceNum, long unknown10, byte[] unknown14) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, unknown10, unknown14);
        parse(this.cargo);
    }

    public int typeId() {
        return 469;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.unknown10 = Bytes.readUint32(raw, 10);
        this.unknown14 = Arrays.copyOfRange(raw, 14, 26);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, long unknown10, byte[] unknown14) {
        Validate.isTrue(unknown14.length == 12, "unknown14 must be 12 bytes");
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(469, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            Bytes.toUint32(unknown10),
            unknown14));
    }

    /**
     * Always 0x11 so far. What it encodes is unknown.
     *
     * @return uint32 at offset 10
     */
    public long getUnknown10() {
        return unknown10;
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
