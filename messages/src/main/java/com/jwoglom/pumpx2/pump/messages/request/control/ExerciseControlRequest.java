package com.jwoglom.pumpx2.pump.messages.request.control;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.response.control.ExerciseControlResponse;

/**
 * Starts, stops or saves a Control-IQ exercise (activity) session.
 *
 * <p>Discovered in the Tandem Mobi / t:slim X2 apps (TDCBleKit name {@code ExerciseControl}). pumpx2
 * previously modelled only the resulting history logs ({@code AaExerciseChoiceChangeHistoryLog},
 * {@code AaExerciseTimeChangeHistoryLog}), not this control command.
 *
 * <p>Opcode 246 request / 247 response (CONTROL) is firm. The related Swift enums recovered from the
 * app are {@code ExerciseRequestType{start, stop, save}} and {@code ExerciseChoiceType{continuous,
 * duration}}. TODO (needs packet capture to confirm): the exact cargo layout (field order, the
 * presence/width of a duration value) is inferred — modelled here as requestType + choiceType +
 * optional uint16 duration. {@code variableSize=true} keeps parsing lenient until confirmed.
 */
// Tandem app (TDCBleKit) name: ExerciseControlRequest
@MessageProps(
    opCode=-10, // 246
    size=2,
    variableSize=true,
    type=MessageType.REQUEST,
    characteristic=Characteristic.CONTROL,
    response=ExerciseControlResponse.class,
    signed=true
)
public class ExerciseControlRequest extends Message {
    // ExerciseRequestType (from app metadata)
    public static final int REQUEST_TYPE_START = 0;
    public static final int REQUEST_TYPE_STOP = 1;
    public static final int REQUEST_TYPE_SAVE = 2;
    // ExerciseChoiceType (from app metadata)
    public static final int CHOICE_CONTINUOUS = 0;
    public static final int CHOICE_DURATION = 1;

    private int requestType;
    private int choiceType;

    public ExerciseControlRequest() {}

    public ExerciseControlRequest(int requestType, int choiceType) {
        this.requestType = requestType;
        this.choiceType = choiceType;
        this.cargo = new byte[]{ (byte) requestType, (byte) choiceType };
    }

    public void parse(byte[] raw) {
        this.cargo = raw;
        if (raw.length >= 1) this.requestType = raw[0];
        if (raw.length >= 2) this.choiceType = raw[1];
    }

    public int getRequestType() {
        return requestType;
    }

    public int getChoiceType() {
        return choiceType;
    }
}
