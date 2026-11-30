package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import static com.jwoglom.pumpx2.pump.messages.MessageTester.assertHexEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

import com.jwoglom.pumpx2.pump.messages.annotations.HistoryLogProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;

import org.junit.Test;

/**
 * A typeId with no registered class parses as {@link UnknownHistoryLog} and keeps its own typeId.
 *
 * <p>HistoryLogParser.parse used to retry an unregistered typeId as {@code (byte) typeId}, then as
 * {@code (byte) typeId + 512}, so these real but unparsed typeIds came back as unrelated logs with
 * fields read from the wrong layout. Each row below is a typeId seen in captures and the class the
 * retry turned it into. Records are synthetic (header only, zero payload): dispatch depends only on
 * the typeId.
 */
public class HistoryLogParserUnknownTypeIdTest {
    private static final Object[][] FORMERLY_MISDISPATCHED = {
        {134, CgmStartSensorReqG7HistoryLog.class},
        {149, CgmStopSessionFsl2HistoryLog.class},
        {183, CgmBleCalibrationEvtG7HistoryLog.class},
        {193, SoftwareIdHistoryLog.class},
        {258, TempRateActivatedHistoryLog.class},
        {259, BasalRateChangeHistoryLog.class},
        {262, MalfunctionHistoryLog.class},
        {263, MalfunctionAckHistoryLog.class},
        {264, AlarmAckHistoryLog.class},
        {282, AlertClearedHistoryLog.class},
        {285, ReminderDismissedHistoryLog.class},
        {289, CartridgeFilledHistoryLog.class},
        {304, CarbEnteredHistoryLog.class},
        {311, BolusActivatedHistoryLog.class},
        {316, DataLogCorruptionHistoryLog.class},
        {317, CannulaFilledHistoryLog.class},
        {329, ParamChangePumpSettingsHistoryLog.class},
        {352, ParamChangeReminderHistoryLog.class},
        {353, ParamChangeRemSettingsHistoryLog.class},
    };

    @Test
    public void testUnregisteredTypeIdsAreNotRetriedAsAnotherLog() {
        for (Object[] row : FORMERLY_MISDISPATCHED) {
            int typeId = (int) row[0];
            @SuppressWarnings("unchecked")
            Class<? extends HistoryLog> formerClass = (Class<? extends HistoryLog>) row[1];

            // The row describes a real misdispatch: the typeId is unregistered, and the class the
            // retry picked belongs to a different typeId.
            assertFalse("typeId " + typeId + " is registered", HistoryLogParser.LOG_MESSAGE_IDS.containsKey(typeId));
            assertNotEquals(typeId, formerClass.getAnnotation(HistoryLogProps.class).opCode());

            for (int nibble = 0; nibble < 2; nibble++) {
                byte[] raw = synthetic(typeId, nibble);
                HistoryLog parsed = HistoryLogParser.parse(raw);

                assertEquals("typeId " + typeId + " nibble " + nibble, UnknownHistoryLog.class, parsed.getClass());
                assertEquals(typeId, parsed.typeId());
                assertEquals(Bytes.readUint32(raw, 2), parsed.getPumpTimeSec());
                assertEquals(Bytes.readUint32(raw, 6), parsed.getSequenceNum());
                assertHexEquals(raw, parsed.getCargo());
            }
        }
    }

    /**
     * Every possible 12-bit typeId, with and without a header high nibble, resolves to exactly the
     * class registered under that typeId, or to UnknownHistoryLog when there is none.
     */
    @Test
    public void testEveryTypeIdDispatchesOnlyToItsOwnClass() {
        for (int typeId = 0; typeId < 4096; typeId++) {
            Class<? extends HistoryLog> expected = HistoryLogParser.LOG_MESSAGE_IDS.getOrDefault(typeId, UnknownHistoryLog.class);
            for (int nibble = 0; nibble < 2; nibble++) {
                HistoryLog parsed = HistoryLogParser.parse(synthetic(typeId, nibble));
                assertEquals("typeId " + typeId + " nibble " + nibble, expected, parsed.getClass());
                assertEquals("typeId " + typeId + " nibble " + nibble, typeId, parsed.typeId());
            }
        }
    }

    // Synthetic: header only (pumpTimeSec 500000000, sequenceNum 100000 + typeId), zero payload.
    private static byte[] synthetic(int typeId, int nibble) {
        return HistoryLog.fillCargo(Bytes.combine(
                HistoryLog.typeIdBytes(typeId, nibble),
                Bytes.toUint32(500000000L),
                Bytes.toUint32(100000L + typeId)));
    }
}
