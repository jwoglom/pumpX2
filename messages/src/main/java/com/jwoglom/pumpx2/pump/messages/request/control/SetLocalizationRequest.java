package com.jwoglom.pumpx2.pump.messages.request.control;

import com.jwoglom.pumpx2.pump.messages.bluetooth.Characteristic;
import com.jwoglom.pumpx2.pump.messages.helpers.Bytes;
import com.jwoglom.pumpx2.pump.messages.Message;
import com.jwoglom.pumpx2.pump.messages.MessageType;
import com.jwoglom.pumpx2.pump.messages.annotations.MessageProps;
import com.jwoglom.pumpx2.pump.messages.response.control.SetLocalizationResponse;

/**
 * Sets the pump's localization (glucose unit of measure, language and region).
 *
 * <p>Discovered in the Tandem Mobi / t:slim X2 apps (TDCBleKit name {@code SetLocalization}). This
 * is the CONTROL-characteristic setter counterpart of the existing read-only
 * {@code LocalizationRequest}/{@code LocalizationResponse} (currentStatus opcode 166).
 *
 * <p>The opcode (138 request / 139 response) was read directly from the app's control opcode table
 * and is firm. TODO (needs packet capture to confirm): the cargo layout below is inferred from the
 * read-side {@code LocalizationResponse} ({@code glucoseUOM}, {@code languageSelected},
 * {@code regionSetting}; the languages-available bitmask is read-only and assumed omitted here).
 * Confirm the exact settable fields before use. {@code variableSize=true} keeps parsing lenient.
 */
// Tandem app (TDCBleKit) name: SetLocalizationRequest
@MessageProps(
    opCode=-118, // 138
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
