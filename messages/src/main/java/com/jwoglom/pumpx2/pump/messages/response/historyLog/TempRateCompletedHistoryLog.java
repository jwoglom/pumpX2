package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;

import java.math.BigInteger;

/**
 * Layout after the 10-byte header: the stop reason (little-endian short, bytes 10-11), the
 * tempRateId (bytes 12-13) and timeLeft in milliseconds (uint32, bytes 14-17). Bytes 18-25 are zero.
 *
 * <p>In 2,751 records from five pumps, the tempRateId matched the TempRateActivatedHistoryLog just
 * before it in every record with one in the data. The stop reason was 8 in 2,744 records and 3 in 7;
 * all seven 3s had a timeLeft of 0 and ran their full duration. That fits the stop reason codes of
 * TempAdjustmentCompleted (3 when the temp rate ran out, 8 when it was stopped over Bluetooth), but
 * the meaning is inferred, not confirmed.
 */
@HistoryLogProps(
    opCode = 15,
    displayName = "Temporary Basal Rate Completed",
    internalName = "LID_TEMP_RATE_COMPLETED",
    usedByTidepool = true
)
public class TempRateCompletedHistoryLog extends HistoryLog {
    
    private int stopReason;
    private int tempRateId;
    private long timeLeft;
    
    public TempRateCompletedHistoryLog() {}
    public TempRateCompletedHistoryLog(long pumpTimeSec, long sequenceNum, int stopReason, int tempRateId, long timeLeft) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, stopReason, tempRateId, timeLeft);
        this.stopReason = stopReason;
        this.tempRateId = tempRateId;
        this.timeLeft = timeLeft;
        
    }

    public TempRateCompletedHistoryLog(long pumpTimeSec, long sequenceNum, int tempRateId, long timeLeft) {
        this(pumpTimeSec, sequenceNum, 0, tempRateId, timeLeft);
    }

    public TempRateCompletedHistoryLog(int tempRateId, long timeLeft) {
        this(0, 0, tempRateId, timeLeft);
    }

    public int typeId() {
        return 15;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.stopReason = Bytes.readShort(raw, 10);
        this.tempRateId = Bytes.readShort(raw, 12);
        this.timeLeft = Bytes.readUint32(raw, 14);
        
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, int stopReason, int tempRateId, long timeLeft) {
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(15, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            Bytes.firstTwoBytesLittleEndian(stopReason),
            Bytes.firstTwoBytesLittleEndian(tempRateId), 
            Bytes.toUint32(timeLeft)));
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, int tempRateId, long timeLeft) {
        return buildCargo(pumpTimeSec, sequenceNum, 0, tempRateId, timeLeft);
    }

    /**
     * @return bytes 10-11, read as the stop reason: 8 (stopped over Bluetooth) or 3 (ran out) in
     *         every record observed; inferred, see the class javadoc
     */
    public int getStopReason() {
        return stopReason;
    }
    public int getTempRateId() {
        return tempRateId;
    }
    public long getTimeLeft() {
        return timeLeft;
    }
    
}
