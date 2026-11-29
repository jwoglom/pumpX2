package com.jwoglom.pumpx2.pump.messages.response.control;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.request.control.HistoryLogEraseRequest;

/**
 * Acknowledgement of {@link HistoryLogEraseRequest}.
 *
 * <p>Named {@code HistoryLogEraseResponse} in the Tandem Mobi and t:slim X2 apps (TDCBleKit); not
 * previously modelled by pumpx2. Modelled as a one-byte status acknowledgement; the exact size is
 * not yet confirmed against a packet capture.
 */
@MessageProps(
    opCode=-21,
    size=1,
    variableSize=true,
    type=MessageType.RESPONSE,
    characteristic=Characteristic.CONTROL,
    request=HistoryLogEraseRequest.class
)
public class HistoryLogEraseResponse extends Message {
    private int status;

    public HistoryLogEraseResponse() {}

    public HistoryLogEraseResponse(byte[] raw) {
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
