package com.jwoglom.pumpx2.pump.messages.response.control;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.request.control.SetLocalizationRequest;

/**
 * Acknowledgement of {@link SetLocalizationRequest}.
 *
 * <p>Named {@code SetLocalizationResponse} in the Tandem Mobi and t:slim X2 apps (TDCBleKit); not
 * previously modelled by pumpx2. Modelled as a one-byte status acknowledgement; the exact size is
 * not yet confirmed against a packet capture.
 */
@MessageProps(
    opCode=-117,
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
