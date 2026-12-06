package com.jwoglom.pumpx2.pump.messages.request.control;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.response.control.ExerciseControlResponse;

/**
 * Starts, stops or saves a Control-IQ exercise (activity) session. pumpx2 previously modelled only
 * the resulting history logs (AaExerciseChoiceChange, AaExerciseTimeChange), not this command.
 *
 * <p>Named {@code ExerciseControlRequest} in the Tandem Mobi and t:slim X2 apps (TDCBleKit). The
 * related app enums are ExerciseRequestType (start/stop/save) and ExerciseChoiceType
 * (continuous/duration). The exact cargo layout (field order and any duration value) is inferred and
 * not yet confirmed against a packet capture.
 */
@MessageProps(
    opCode=-10,
    size=2,
    variableSize=true,
    type=MessageType.REQUEST,
    characteristic=Characteristic.CONTROL,
    response=ExerciseControlResponse.class,
    signed=true
)
public class ExerciseControlRequest extends Message {
    public static final int REQUEST_TYPE_START = 0;
    public static final int REQUEST_TYPE_STOP = 1;
    public static final int REQUEST_TYPE_SAVE = 2;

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
        raw = removeSignedRequestHmacBytes(raw);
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
