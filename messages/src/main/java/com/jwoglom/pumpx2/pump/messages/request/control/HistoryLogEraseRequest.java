package com.jwoglom.pumpx2.pump.messages.request.control;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.response.control.HistoryLogEraseResponse;

/**
 * Erases the pump's history logs. Appears to be a service/factory command and is destructive; it is
 * not part of any normal user flow.
 *
 * <p>Named {@code HistoryLogEraseRequest} in the Tandem Mobi and t:slim X2 apps (TDCBleKit); not
 * previously modelled by pumpx2. The app exposes no request fields, so this is modelled as an empty
 * (erase-all) command; whether it instead takes a log range is not yet confirmed.
 */
@MessageProps(
    opCode=-22,
    size=0,
    variableSize=true,
    type=MessageType.REQUEST,
    characteristic=Characteristic.CONTROL,
    response=HistoryLogEraseResponse.class,
    signed=true
)
public class HistoryLogEraseRequest extends Message {
    public HistoryLogEraseRequest() {
        this.cargo = EMPTY;
    }

    public void parse(byte[] raw) {
        raw = removeSignedRequestHmacBytes(raw);
        this.cargo = raw;
    }
}
