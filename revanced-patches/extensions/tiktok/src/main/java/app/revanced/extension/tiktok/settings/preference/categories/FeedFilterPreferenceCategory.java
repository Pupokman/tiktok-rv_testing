package app.revanced.extension.tiktok.settings.preference.categories;

import static app.revanced.extension.tiktok.Utils.text;

import android.content.Context;
import android.preference.PreferenceScreen;
import app.revanced.extension.tiktok.settings.Settings;
import app.revanced.extension.tiktok.settings.SettingsStatus;
import app.revanced.extension.tiktok.settings.preference.TogglePreference;

@SuppressWarnings("deprecation")
public class FeedFilterPreferenceCategory extends ConditionalPreferenceCategory {
    public FeedFilterPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle(text(context, "Лента", "Feed filter"));
    }

    @Override
    public boolean getSettingsStatus() {
        return SettingsStatus.feedFilterEnabled;
    }

    @Override
    public void addPreferences(Context context) {
        addPreference(new TogglePreference(
                context,
                text(context, "Убирать рекламу", "Remove feed ads"), text(context, "Скрывает рекламные ролики в ленте.", "Remove ads from feed."),
                Settings.REMOVE_ADS
        ));
        addPreference(new TogglePreference(
                context,
                text(context, "Пролистывать оставшуюся рекламу", "Skip ads at render"), text(context, "Если фильтр пропустил рекламу, TikTok сам перейдёт к следующему ролику. Работает при включённом фильтре рекламы.", "Auto-swipe past an ad that slips through the filter. Turn off to stop the feed from auto-advancing (ads may still appear)."),
                Settings.SKIP_ADS_AT_RENDER
        ));
        addPreference(new TogglePreference(
                context,
                text(context, "Скрывать TikTok Shop", "Hide TikTok Shop"), text(context, "Убирает товары из ленты.", "Hide TikTok shop from feed."),
                Settings.HIDE_SHOP
        ));
        addPreference(new TogglePreference(
                context,
                text(context, "Скрывать прямые эфиры", "Hide livestreams"), text(context, "Убирает трансляции из рекомендаций.", "Hide livestreams from feed."),
                Settings.HIDE_LIVE
        ));
        addPreference(new TogglePreference(
                context,
                text(context, "Скрывать истории", "Hide story"), text(context, "Убирает истории из ленты.", "Hide story from feed."),
                Settings.HIDE_STORY
        ));
        addPreference(new TogglePreference(
                context,
                text(context, "Скрывать фотоподборки", "Hide image video"), text(context, "Убирает публикации с фотографиями.", "Hide image video from feed."),
                Settings.HIDE_IMAGE
        ));
    }
}
