package com.jwoglom.pumpx2.pump.messages.request.control;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.response.control.SetLocalizationResponse;

/**
 * Sets the pump's localization (glucose unit of measure, language and region). The control-side
 * setter counterpart of the read-only {@link com.jwoglom.pumpx2.pump.messages.request.currentStatus.LocalizationRequest}.
 *
 * <p>Named {@code SetLocalizationRequest} in the Tandem Mobi and t:slim X2 apps (TDCBleKit); not
 * previously modelled by pumpx2.
 *
 * Cargo layout is inferred from the read-side LocalizationResponse (glucoseUOM, languageSelected,
 * regionSetting, each uint8) and is not yet confirmed against a packet capture.
 */
@MessageProps(
    opCode=-118,
    size=3,
    variableSize=true,
    type=MessageType.REQUEST,
    characteristic=Characteristic.CONTROL,
    response=SetLocalizationResponse.class,
    signed=true
)
public class SetLocalizationRequest extends Message {
    private int glucoseUOM;
    private int languageSelected;
    private int regionSetting;

    public SetLocalizationRequest() {}

    public SetLocalizationRequest(int glucoseUOM, int languageSelected, int regionSetting) {
        this.glucoseUOM = glucoseUOM;
        this.languageSelected = languageSelected;
        this.regionSetting = regionSetting;
        this.cargo = buildCargo(glucoseUOM, languageSelected, regionSetting);
    }

    public static byte[] buildCargo(int glucoseUOM, int languageSelected, int regionSetting) {
        return new byte[]{ (byte) glucoseUOM, (byte) languageSelected, (byte) regionSetting };
    }

    public void parse(byte[] raw) {
        raw = removeSignedRequestHmacBytes(raw);
        this.cargo = raw;
        if (raw.length >= 1) this.glucoseUOM = raw[0];
        if (raw.length >= 2) this.languageSelected = raw[1];
        if (raw.length >= 3) this.regionSetting = raw[2];
    }

    public int getGlucoseUOM() {
        return glucoseUOM;
    }

    public int getLanguageSelected() {
        return languageSelected;
    }

    public int getRegionSetting() {
        return regionSetting;
    }
}
