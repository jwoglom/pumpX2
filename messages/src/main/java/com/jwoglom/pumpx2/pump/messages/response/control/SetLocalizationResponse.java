package com.jwoglom.pumpx2.pump.messages.response.control;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.request.control.SetLocalizationRequest;

/**
 * Acknowledgement of {@link SetLocalizationRequest}.
 *
 * <p>Discovered in the Tandem Mobi / t:slim X2 apps (TDCBleKit name {@code SetLocalization}). Opcode
 * 139 (CONTROL) is firm. TODO (needs packet capture to confirm): modelled as the usual one-byte
 * control status response; confirm the status byte's size/meaning before relying on it.
 */
// Tandem app (TDCBleKit) name: SetLocalizationResponse
@MessageProps(
    opCode=-117, // 139
    size=1,
    variableSize=true,
    type=MessageType.RESPONSE,
    characteristic=Characteristic.CONTROL,
    request=SetLocalizationRequest.class
)
public class SetLocalizationResponse extends Message {
    private int status;

    public SetLocalizationResponse() {}

    public SetLocalizationResponse(byte[] raw) {
        parse(raw);
    }

    public void parse(byte[] raw) {
        this.cargo = raw;
        if (raw.length >= 1) this.status = raw[0];
    }

    public int getStatus() {
        return status;
    }
}
