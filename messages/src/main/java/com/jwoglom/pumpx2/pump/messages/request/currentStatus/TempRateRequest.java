package com.jwoglom.pumpx2.pump.messages.request.currentStatus;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.response.currentStatus.TempRateResponse;

/**
 * <p>Named {@code TempRateStatusRequest} in the Tandem Mobi and t:slim X2 apps (TDCBleKit).
 */
@MessageProps(
    opCode=42,
    size=0,
    type=MessageType.REQUEST,
    response=TempRateResponse.class
)
public class TempRateRequest extends Message { 
    public TempRateRequest() {
        this.cargo = EMPTY;
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == props().size());
        this.cargo = raw;
        
    }

    
}