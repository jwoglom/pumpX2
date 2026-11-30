package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.tdu.TduCommand;
import com.jwoglom.pumpx2.pump.messages.tdu.TduStatus;

import org.apache.commons.lang3.Validate;

/**
 * Written when the pump rejects {@link TduCommand#CONFIRM_SLICE} because the CRC-32 it computed
 * over a received slice differs from the one the app sent. One record has been seen: the app
 * then re-sent the slice and the update completed.
 *
 * <p>The class name is provisional: opcode 391 is not in Tandem's cloud event schema or the Mobi
 * app's history log list. It is named for the TDU command it is written with; see
 * {@link com.jwoglom.pumpx2.pump.messages.tdu}. Seen only on the Tandem Mobi, during the three
 * phone-driven software updates in the captures. Fields not named here are exposed raw.
 */
@HistoryLogProps(
    opCode = 391,
    displayName = "Software Update Slice CRC Error"
)
public class SoftwareUpdateSliceCrcErrorHistoryLog extends HistoryLog {

    private long statusId;
    private long sliceIndex;
    private long computedCrc32;
    private long expectedCrc32;

    public SoftwareUpdateSliceCrcErrorHistoryLog() {}
    public SoftwareUpdateSliceCrcErrorHistoryLog(long pumpTimeSec, long sequenceNum, long statusId, long sliceIndex, long computedCrc32, long expectedCrc32) {
        super(pumpTimeSec, sequenceNum);
        this.cargo = buildCargo(pumpTimeSec, sequenceNum, statusId, sliceIndex, computedCrc32, expectedCrc32);
        parse(this.cargo);
    }

    public int typeId() {
        return 391;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == 26);
        this.cargo = raw;
        parseBase(raw);
        this.statusId = Bytes.readUint32(raw, 10);
        this.sliceIndex = Bytes.readUint32(raw, 14);
        this.computedCrc32 = Bytes.readUint32(raw, 18);
        this.expectedCrc32 = Bytes.readUint32(raw, 22);
    }

    public static byte[] buildCargo(long pumpTimeSec, long sequenceNum, long statusId, long sliceIndex, long computedCrc32, long expectedCrc32) {
        return HistoryLog.fillCargo(Bytes.combine(
            HistoryLog.typeIdBytes(391, 0),
            Bytes.toUint32(pumpTimeSec),
            Bytes.toUint32(sequenceNum),
            Bytes.toUint32(statusId),
            Bytes.toUint32(sliceIndex),
            Bytes.toUint32(computedCrc32),
            Bytes.toUint32(expectedCrc32)));
    }

    /**
     * The {@link TduStatus} of the rejection: 52 ({@link TduStatus#BAD_SLICE_CRC32}) in the
     * one record seen.
     *
     * @return uint32 at offset 10
     */
    public long getStatusId() {
        return statusId;
    }

    /**
     * The index of the rejected 4096-byte slice within its binary.
     *
     * @return uint32 at offset 14
     */
    public long getSliceIndex() {
        return sliceIndex;
    }

    /**
     * The CRC-32 the pump computed over the slice it received.
     *
     * @return uint32 at offset 18
     */
    public long getComputedCrc32() {
        return computedCrc32;
    }

    /**
     * The CRC-32 the app sent in {@link TduCommand#CONFIRM_SLICE}.
     *
     * @return uint32 at offset 22
     */
    public long getExpectedCrc32() {
        return expectedCrc32;
    }

    public TduStatus getStatus() {
        return TduStatus.fromId((int) statusId);
    }
}
