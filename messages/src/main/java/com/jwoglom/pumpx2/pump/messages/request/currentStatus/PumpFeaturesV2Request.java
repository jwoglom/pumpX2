package com.jwoglom.pumpx2.pump.messages.request.currentStatus;

import org.apache.commons.lang3.Validate;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.ApiVersionDependent;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.models.KnownApiVersion;
import com.jwoglom.pumpx2.pump.messages.response.currentStatus.PumpFeaturesV2Response;

/**
 * <p>Named {@code PumpSupportedFeaturesRequest} in the Tandem Mobi and t:slim X2 apps (TDCBleKit).
 */
@MessageProps(
    opCode=-96,
    size=1,
    type=MessageType.REQUEST,
    response=PumpFeaturesV2Response.class,
    minApi=KnownApiVersion.API_V2_5
)
@ApiVersionDependent
public class PumpFeaturesV2Request extends Message {
    public PumpFeaturesV2Request(int input) {
        this.cargo = Bytes.firstByteLittleEndian(input);
    }

    public PumpFeaturesV2Request(PumpFeaturesV2Response.SupportedFeatureIndex supportedFeature) {
        this.cargo = Bytes.firstByteLittleEndian(supportedFeature.id());
    }

    public PumpFeaturesV2Request() {
        this(2);
    }

    public void parse(byte[] raw) {
        Validate.isTrue(raw.length == props().size());
        this.cargo = raw;
        
    }

    
}