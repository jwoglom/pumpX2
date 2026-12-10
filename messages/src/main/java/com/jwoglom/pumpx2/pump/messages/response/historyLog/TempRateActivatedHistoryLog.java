package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;

import java.math.BigInteger;

/**
 * Layout after the 10-byte header: percent (float, bytes 10-13), duration in milliseconds (float,
 * bytes 14-17), an unparsed little-endian short (bytes 18-19), the tempRateId (bytes 20-21) and an
 * unparsed float (bytes 22-25).
 *
 * <p>In 2,751 records from five pumps, bytes 18-19 were always 2, and bytes 20-21 equalled the
 * tempRateId of the SetTempRateResponseHistoryLog written after the record and of the following
 * TempRateCompletedHistoryLog. Bytes 22-25 were nonzero in most recent captures, reading as a float
 * between about 0.003 and 24; their meaning is unknown.
 */
@HistoryLogProps(
    opCode = 2,
    displayName = "Temp Basal Rate Activated",
    internalName = "LID_TEMP_RATE_ACTIVATED",
    usedByTidepool = true
)
public class TempRateActivatedHistoryLog extends HistoryLog {
    
    private float percent;
    private float duration;
    private int unknown18;
    private int tempRateId;
    private float unknown22;
    
    public TempRateActivatedHistoryLog() {}
    public TempRateActivatedHistoryLog(long pumpTimeSec, long sequenceNum, float percent, float duration, int unknown18, int tempRateId, float unknown22) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, percent, duration, unknown18, tempRateId, unknown22);
        this.percent = percent;
        this.duration = duration;
        this.unknown18 = unknown18;
        this.tempRateId = tempRateId;
        this.unknown22 = unknown22;
        
    }

    public TempRateActivatedHistoryLog(long pumpTimeSec, long sequenceNum, float percent, float duration, int unknown18, int tempRateId) {
        this(pumpTimeSec, sequenceNum, percent, duration, unknown18, tempRateId, 0);
    }

    public TempRateActivatedHistoryLog(long pumpTimeSec, long sequenceNum, float percent, float duration, int tempRateId) {
        this(pumpTimeSec, sequenceNum, percent, duration, 0, tempRateId);
    }

    public TempRateActivatedHistoryLog(float percent, float duration, int tempRateId) {
        this(0, 0, percent, duration, tempRateId);
    }

    public int typeId() {
        return 2;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.percent = Bytes.readFloat(raw, 10);
        this.duration = Bytes.readFloat(raw, 14);
        this.unknown18 = Bytes.readShort(raw, 18);
        this.tempRateId = Bytes.readShort(raw, 20);
        this.unknown22 = Bytes.readFloat(raw, 22);
        
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, float percent, float duration, int unknown18, int tempRateId, float unknown22) {
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(2, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            Bytes.toFloat(percent), 
            Bytes.toFloat(duration), 
            Bytes.firstTwoBytesLittleEndian(unknown18),
            Bytes.firstTwoBytesLittleEndian(tempRateId),
            Bytes.toFloat(unknown22)));
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, float percent, float duration, int unknown18, int tempRateId) {
        return buildCargo(pumpTimeSec, sequenceNum, percent, duration, unknown18, tempRateId, 0);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, float percent, float duration, int tempRateId) {
        return buildCargo(pumpTimeSec, sequenceNum, percent, duration, 0, tempRateId);
    }
    public float getPercent() {
        return percent;
    }
    public float getDuration() {
        return duration;
    }

    /**
     * @return bytes 18-19, which pumpX2 does not interpret; 2 in every record observed
     */
    public int getUnknown18() {
        return unknown18;
    }
    public int getTempRateId() {
        return tempRateId;
    }

    /**
     * @return bytes 22-25 read as a float, which pumpX2 does not interpret; zero in older
     *         captures and between about 0.003 and 24 in most recent ones
     */
    public float getUnknown22() {
        return unknown22;
    }
    
}
