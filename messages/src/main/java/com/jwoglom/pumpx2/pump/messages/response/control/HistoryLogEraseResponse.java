package com.jwoglom.pumpx2.pump.messages.response.control;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.request.control.HistoryLogEraseRequest;

/**
 * Acknowledgement of {@link HistoryLogEraseRequest}.
 *
 * <p>Discovered in the Tandem Mobi / t:slim X2 apps (TDCBleKit name {@code HistoryLogErase}). Opcode
 * 235 (CONTROL) is firm. TODO (needs packet capture to confirm): modelled as a one-byte status
 * response; confirm its size/meaning before relying on it.
 */
// Tandem app (TDCBleKit) name: HistoryLogEraseResponse
@MessageProps(
    opCode=-21, // 235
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
