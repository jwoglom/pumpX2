package com.jwoglom.pumpx2.pump.messages.response.historyLog;

import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.util.MessageHelpers;
import com.jwoglom.pumpx2.shared.L;

import com.jwoglom.pumpx2.shared.Hex;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class HistoryLogParser {
    private static final String TAG = "HistoryLogParser";

    public static final Set<Class<? extends HistoryLog>> LOG_MESSAGE_TYPES = Set.of(
        DateChangeHistoryLog.class,
        BGHistoryLog.class,
        DexcomG6CGMHistoryLog.class,
        BolusDeliveryHistoryLog.class,
        BolusCompletedHistoryLog.class,
        BolusIobEntryHistoryLog.class,
        IobSnapshotPreBolusHistoryLog.class,
        IobSnapshotPostBolusHistoryLog.class,
        BolusRequestedMsg1HistoryLog.class,
        BolusRequestedMsg2HistoryLog.class,
        BolusRequestedMsg3HistoryLog.class,
        InitiateBolusRequestMsg1HistoryLog.class,
        InitiateBolusRequestMsg2HistoryLog.class,
        BolusPermissionChangeHistoryLog.class,
        BolusPermissionResponseHistoryLog.class,
        InitiateBolusResponseHistoryLog.class,
        BolusPermissionRequestHistoryLog.class,
        InitiateBolusRequestMsg3HistoryLog.class,
        BolexCompletedHistoryLog.class,
        BasalRateChangeHistoryLog.class,
        BolexActivatedHistoryLog.class,
        BolusActivatedHistoryLog.class,
        CannulaFilledHistoryLog.class,
        CarbEnteredHistoryLog.class,
        CartridgeFilledHistoryLog.class,
        ReservoirEstimateHistoryLog.class,
        CartridgeFillResponseHistoryLog.class,
        PumpButtonHistoryLog.class,
        CorrectionDeclinedHistoryLog.class,
        DailyBasalHistoryLog.class,
        DataLogCorruptionHistoryLog.class,
        IdpActionHistoryLog.class,
        IdpBolusHistoryLog.class,
        IdpListHistoryLog.class,
        FactoryResetHistoryLog.class,
        IdpActionMsg2HistoryLog.class,
        IdpTimeDependentSegmentHistoryLog.class,
        LogErasedHistoryLog.class,
        NewDayHistoryLog.class,
        ParamChangeGlobalSettingsHistoryLog.class,
        ParamChangePumpSettingsHistoryLog.class,
        //ParamChangePumpSettingsHistoryLog.class,
        ParamChangeRemSettingsHistoryLog.class,
        ParamChangeReminderHistoryLog.class,
        PumpingResumedHistoryLog.class,
        PumpingSuspendedHistoryLog.class,
        TempRateActivatedHistoryLog.class,
        TempRateCompletedHistoryLog.class,
        ControlRequestHistoryLog.class,
        ControlResponseHistoryLog.class,
        SetTempRateResponseHistoryLog.class,
        TimeChangedHistoryLog.class,
        TubingFilledHistoryLog.class,
        UsbConnectedHistoryLog.class,
        //UsbConnectedHistoryLog.class,
        UsbDisconnectedHistoryLog.class,
        UsbEnumeratedHistoryLog.class,
        ChargingStartedHistoryLog.class,
        ChargingStoppedHistoryLog.class,
        BatteryHourlyHistoryLog.class,
        BatteryEstimateUpdateHistoryLog.class,
        AlarmActivatedHistoryLog.class,
        AlertActivatedHistoryLog.class,
        AlarmClearedHistoryLog.class,
        CgmDataSampleHistoryLog.class,
        CgmCalibrationHistoryLog.class,
        CgmDataGxHistoryLog.class,
        CgmCalibrationGxHistoryLog.class,
        CgmAlertAckDexHistoryLog.class,
        CgmAlertActivatedDexHistoryLog.class,
        CgmAlertActivatedFsl2HistoryLog.class,
        CgmAlertActivatedHistoryLog.class,
        CgmAlertClearedDexHistoryLog.class,
        CgmAlertClearedFsl2HistoryLog.class,
        CgmAlertClearedHistoryLog.class,
        CgmDataFsl2HistoryLog.class,
        CgmDataFsl3HistoryLog.class,
        HypoMinimizerSuspendHistoryLog.class,
        HypoMinimizerResumeHistoryLog.class,
        BolusDeliverySummaryHistoryLog.class,
        BasalDeliveryHistoryLog.class,
        PumpDriveEventHistoryLog.class,
        CgmJoinSessionFsl2HistoryLog.class,
        CgmJoinSessionFsl3HistoryLog.class,
        CgmJoinSessionG7HistoryLog.class,
        CgmJoinSessionHistoryLog.class,
        CgmStartSessionHistoryLog.class,
        CgmStartSessionFsl2HistoryLog.class,
        CgmStopSessionHistoryLog.class,
        CgmStopSessionFsl2HistoryLog.class,
        CgmStopSessionFsl3HistoryLog.class,
        CgmStopSessionG7HistoryLog.class,
        SoftwareIdHistoryLog.class,
        DailyStatusHistoryLog.class,
        ControlIQPcmChangeHistoryLog.class,
        ControlIQUserModeChangeHistoryLog.class,
        ControlIQCycleHistoryLog.class,
        DexcomG7CGMHistoryLog.class,
        MalfunctionHistoryLog.class,
        PlgsPeriodicHistoryLog.class,
        ShelfModeHistoryLog.class,
        ArmInitHistoryLog.class,
        AlertClearedHistoryLog.class,
        VersionInfoHistoryLog.class,
        UpdateStatusHistoryLog.class,
        MaxBasalLimitSetHistoryLog.class,
        VersionsAHistoryLog.class,
        MaxBolusLimitSetHistoryLog.class,
        ControlIQGlucoseModelHistoryLog.class,
        MalfunctionAckHistoryLog.class,
        ReminderSnoozedHistoryLog.class,
        CartridgeRemovedHistoryLog.class,
        CartridgeInsertedHistoryLog.class,
        ConfirmCartridgeFilledHistoryLog.class,
        FillEstimateFinalHistoryLog.class,
        BasalIqSettingsChangeHistoryLog.class,
        CgmTransmitterIdHistoryLog.class,
        CgmAnnuSettingsHistoryLog.class,
        CgmStopSessionMsg1HistoryLog.class,
        CgmStopSessionMsg2HistoryLog.class,
        CgmHgaSettingsHistoryLog.class,
        CgmLgaSettingsHistoryLog.class,
        CgmRraSettingsHistoryLog.class,
        CgmFraSettingsHistoryLog.class,
        CgmOorSettingsHistoryLog.class,
        CgmAlertAckHistoryLog.class,
        CgmUnexpectedGeAlertHistoryLog.class,
        CgmInactiveGxHistoryLog.class,
        CgmTransmitterIdGxHistoryLog.class,
        CgmStartSessionReqGxHistoryLog.class,
        CgmStopSessionReqGxHistoryLog.class,
        CgmStateChangeGxHistoryLog.class,
        CgmTransmitterVersionGxHistoryLog.class,
        AaSleepScheduleChangeHistoryLog.class,
        ControlIQAutomatedInsulinHistoryLog.class,
        AaDeliveryStatusChangeHistoryLog.class,
        AaEnableSettingChangeHistoryLog.class,
        AaTdiSettingChangeHistoryLog.class,
        AaWeightSettingChangeHistoryLog.class,
        CgmSessionTypeChangeHistoryLog.class,
        WumpOcclusionDebugHistoryLog.class,
        SnoozeActivatedHistoryLog.class,
        AaAutoBolusRejectedHistoryLog.class,
        TipscReqPrimeCannulaHistoryLog.class,
        WumpCartridgeFilledHistoryLog.class,
        WumpCartridgeRemovedHistoryLog.class,
        AAExerciseTimeChangeHistoryLog.class,
        AAExerciseChoiceChangeHistoryLog.class,
        AATdiEstChangeHistoryLog.class,
        ControlIQFeaturesHistoryLog.class,
        PrimeInprocessHistoryLog.class,
        CgmRejoinSessionHistoryLog.class,
        CgmSensorTypeChangeHistoryLog.class,
        CgmStartSensorReqG7HistoryLog.class,
        CgmCalibrationG7HistoryLog.class,
        CgmBleCalibrationEvtG7HistoryLog.class,
        CgmInactiveG7HistoryLog.class,
        CgmStopSessionReqG7HistoryLog.class,
        BleSoftDeviceVersionHistoryLog.class,
        AlarmAckHistoryLog.class,
        AlertAckHistoryLog.class,
        DismissNotificationResponseHistoryLog.class,
        AamAnnunciationHistoryLog.class,
        ReminderActivatedHistoryLog.class,
        ReminderDismissedHistoryLog.class,
        HistoryRequestCountersHistoryLog.class,
        HistoryRequestRangeHistoryLog.class,
        ControlRequestCountersHistoryLog.class,
        ControlStreamCountersHistoryLog.class,
        AuthorizationCountersHistoryLog.class,
        CgmPairingCodeG7HistoryLog.class,
        BleLinkStatsHistoryLog.class,
        BleDailyConnectionsHistoryLog.class,
        TipsErrorHistoryLog.class,
        SyncDoseStartHistoryLog.class,
        SyncDoseCompleteHistoryLog.class,
        AntDailyStatus1HistoryLog.class,
        AntDailyStatus2HistoryLog.class,
        TempAdjustmentCompletedHistoryLog.class,
        TempAdjustmentActivatedHistoryLog.class,
        AntSleepEatSchedSettingChangeHistoryLog.class,
        SoftwareUpdateCancelTransferHistoryLog.class,
        SoftwareUpdateInitializedHistoryLog.class,
        SoftwareUpdateBinaryStartedHistoryLog.class,
        SoftwareUpdateStartSliceHistoryLog.class,
        SoftwareUpdateSliceCrcErrorHistoryLog.class,
        SoftwareUpdateBinaryVerifiedHistoryLog.class,
        SoftwareUpdateBinaryVerifiedPart2HistoryLog.class,
        SoftwareUpdateBinaryDigestHistoryLog.class,
        SoftwareUpdateBinaryDigestPart2HistoryLog.class,
        SoftwareUpdateConfirmedHistoryLog.class,
        SoftwareUpdateBeginHistoryLog.class,
        SoftwareUpdateBootCheckHistoryLog.class,
        SoftwareUpdateAcknowledgedHistoryLog.class
        // MESSAGES_END
    );

    public static Map<Integer, Class<? extends HistoryLog>> LOG_MESSAGE_IDS = new HashMap<>();
    public static Map<Class<? extends HistoryLog>, Integer> LOG_MESSAGE_CLASS_TO_ID = new HashMap<>();

    static {
        for (Class<? extends HistoryLog> clazz : LOG_MESSAGE_TYPES) {
            try {
                LOG_MESSAGE_IDS.put(clazz.newInstance().typeId(), clazz);
                LOG_MESSAGE_CLASS_TO_ID.put(clazz, clazz.newInstance().typeId());
            } catch (IllegalAccessException|InstantiationException e) {
                L.e(TAG, String.format("could not instantiate %s", clazz), e);
                e.printStackTrace();
            }
        }
    }

    /**
     * Reads the typeId from the first two bytes of a raw history log.
     *
     * <p>Those bytes are a little-endian uint16 whose low 12 bits are the typeId. The top 4 bits
     * are not part of the id and their meaning is unknown, see
     * {@link HistoryLog#getHeaderHighNibble()}. This applies the same mask
     * {@link HistoryLog#parseBase} already used, and matches Tandem's own Mobi Android app, which
     * reads these two bytes little endian and masks with 4095 before resolving the log type.
     *
     * <p>Without the mask, a record carrying a nonzero high nibble produces an inflated typeId
     * (opCode 55 with a nibble of 1 reads as 4151) and misses {@link #LOG_MESSAGE_IDS}. The
     * masking also corrects dispatch for typeIds of 128-255, which the previous signed-byte
     * arithmetic resolved to typeId+256.
     */
    public static int typeIdOf(byte[] rawStream) {
        return Bytes.readShort(rawStream, 0) & 4095;
    }

    /**
     * Parses a raw 26-byte history log into the class registered for its typeId
     * ({@link #typeIdOf}), or into an {@link UnknownHistoryLog} when no class is registered for it.
     *
     * <p>An unregistered typeId is never retried under a different id. This method used to retry
     * with {@code (byte) typeId} and then {@code (byte) typeId + 512}, a workaround from before
     * {@link #typeIdOf} masked the header correctly. Once the mask was in place no registered log
     * needed the retry, and it made real but unparsed typeIds decode as unrelated logs: typeId 264
     * came back as {@link AlarmAckHistoryLog} (opCode 8), 311 as {@link BolusActivatedHistoryLog}
     * (55), 304 as {@link CarbEnteredHistoryLog} (48), 262 as {@link MalfunctionHistoryLog} (6),
     * and so on for 19 typeIds seen in captures, each with fields read from a layout that is not
     * its own.
     */
    public static HistoryLog parse(byte[] rawStream) {
        return parseWithTypeId(rawStream, typeIdOf(rawStream));
    }

    private static HistoryLog parseWithTypeId(byte[] rawStream, int typeId) {
        HistoryLog historyLog = null;
        if (!LOG_MESSAGE_IDS.containsKey(typeId)) {
            L.t(TAG, "unknown HistoryLog typeId "+typeId+": "+ Hex.encodeHexString(rawStream));
            historyLog = new UnknownHistoryLog();
            historyLog.parse(rawStream);
            L.i(TAG, String.format("PARSED-EMBEDDED-HISTORY-LOG(typeId=%-3d, UNKNOWN): %s", typeId, Hex.encodeHexString(rawStream)));
            return historyLog;
        }

        try {
            historyLog = LOG_MESSAGE_IDS.get(typeId).newInstance();
        } catch (IllegalAccessException|InstantiationException e) {
            L.e(TAG, "could not instantiate "+typeId, e);
            e.printStackTrace();
            return null;
        }

        String name = MessageHelpers.lastTwoParts(historyLog.getClass().getName());
        L.t(TAG, "found matching "+name+" HistoryLog typeId "+typeId+": "+ Hex.encodeHexString(rawStream));
        historyLog.parse(rawStream);
        L.i(TAG, String.format("PARSED-EMBEDDED-HISTORY-LOG(typeId=%-3d, %s): %s", typeId, name, historyLog.toString()));
        return historyLog;
    }
}
