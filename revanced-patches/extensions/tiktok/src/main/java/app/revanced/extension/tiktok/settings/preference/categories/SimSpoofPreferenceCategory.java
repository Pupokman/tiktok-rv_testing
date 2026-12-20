package app.revanced.extension.tiktok.settings.preference.categories;

import static app.revanced.extension.tiktok.Utils.text;

import android.content.Context;
import android.preference.PreferenceScreen;
import app.revanced.extension.tiktok.settings.Settings;
import app.revanced.extension.tiktok.settings.SettingsStatus;
import app.revanced.extension.tiktok.settings.preference.InputTextPreference;
import app.revanced.extension.tiktok.settings.preference.TogglePreference;

@SuppressWarnings("deprecation")
public class SimSpoofPreferenceCategory extends ConditionalPreferenceCategory {
    public SimSpoofPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle(text(context, "Регион SIM-карты", "Bypass regional restriction"));
    }


    @Override
    public boolean getSettingsStatus() {
        return SettingsStatus.simSpoofEnabled;
    }

    @Override
    public void addPreferences(Context context) {
        addPreference(new TogglePreference(
                context,
                text(context, "Подменять данные SIM-карты", "Fake sim card info"),
                text(context, "TikTok увидит указанные ниже страну и оператора.", "Bypass regional restriction by fake sim card information."),
                Settings.SIM_SPOOF
        ));
        addPreference(new InputTextPreference(
                context,
                text(context, "Код страны", "Country ISO"), text(context, "Две буквы, например lv или jp", "us, uk, jp, ..."),
                Settings.SIM_SPOOF_ISO
        ));
        addPreference(new InputTextPreference(
                context,
                text(context, "Код оператора", "Operator mcc+mnc"), text(context, "MCC и MNC вместе, например 24701", "mcc+mnc"),
                Settings.SIMSPOOF_MCCMNC
        ));
        addPreference(new InputTextPreference(
                context,
                text(context, "Название оператора", "Operator name"), text(context, "Например, LMT", "Name of the operator."),
                Settings.SIMSPOOF_OP_NAME
        ));
    }
}
