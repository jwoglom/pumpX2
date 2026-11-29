package com.jwoglom.pumpx2.pump.messages.request.control;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.response.control.HistoryLogEraseResponse;

/**
 * Erases the pump's history logs.
 *
 * <p>Discovered in the Tandem Mobi / t:slim X2 apps (TDCBleKit name {@code HistoryLogErase}). This
 * appears to be a service/factory command and is <b>destructive</b> (it clears stored history logs);
 * it is not part of any normal user flow. Not previously modelled by pumpx2.
 *
 * <p>Opcode 234 request / 235 response (CONTROL) is firm. TODO (needs packet capture to confirm):
 * the app's Swift type metadata showed no stored request fields, so this is modelled as an empty
 * (erase-all) command — confirm whether it instead takes a log range/selector before use.
 * {@code variableSize=true} keeps parsing lenient if it does carry cargo.
 */
// Tandem app (TDCBleKit) name: HistoryLogEraseRequest
@MessageProps(
    opCode=-22, // 234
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
        this.cargo = raw;
    }
}
