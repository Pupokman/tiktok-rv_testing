package app.revanced.extension.tiktok.settings.preference.categories;

import static app.revanced.extension.tiktok.Utils.text;

import android.content.Context;
import android.preference.PreferenceScreen;

import app.revanced.extension.shared.settings.BaseSettings;
import app.revanced.extension.tiktok.settings.preference.ReVancedTikTokAboutPreference;
import app.revanced.extension.tiktok.settings.preference.TogglePreference;
import app.revanced.extension.tiktok.settings.preference.UpdatePreference;

@SuppressWarnings("deprecation")
public class ExtensionPreferenceCategory extends ConditionalPreferenceCategory {
    public ExtensionPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle(text(context, "О приложении и другие настройки", "Miscellaneous"));
    }

    @Override
    public boolean getSettingsStatus() {
        return true;
    }

    @Override
    public void addPreferences(Context context) {
        addPreference(new ReVancedTikTokAboutPreference(context));
        addPreference(new UpdatePreference(context));

        addPreference(new TogglePreference(context,
                text(context, "Очищать ссылки TikTok", "Sanitize sharing links"),
                text(context, "Удаляет метки отслеживания при копировании и отправке ссылок.", "Remove tracking parameters from shared links."),
                BaseSettings.SANITIZE_SHARING_LINKS
        ));

        addPreference(new TogglePreference(context,
                text(context, "Журнал отладки", "Enable debug log"),
                text(context, "Записывает сообщения ReVanced в системный журнал.", "Show extension debug log."),
                BaseSettings.DEBUG
        ));
    }
}
