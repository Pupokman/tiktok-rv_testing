package app.revanced.extension.tiktok.share;

import android.content.ClipData;
import android.content.Intent;

import app.revanced.extension.shared.settings.BaseSettings;

@SuppressWarnings("unused")
public final class ShareUrlSanitizer {
    private static String clean(String text) {
        if (text == null || text.indexOf('?') < 0 || !BaseSettings.SANITIZE_SHARING_LINKS.get()) {
            return text;
        }
        return TikTokLinks.clean(text);
    }

    public static ClipData newPlainText(CharSequence label, CharSequence text) {
        return ClipData.newPlainText(label, text instanceof String ? clean((String) text) : text);
    }

    public static Intent putExtra(Intent intent, String key, String value) {
        return intent.putExtra(key, Intent.EXTRA_TEXT.equals(key) ? clean(value) : value);
    }

    public static Intent putExtra(Intent intent, String key, CharSequence value) {
        return intent.putExtra(key, Intent.EXTRA_TEXT.equals(key) && value instanceof String
                ? clean((String) value) : value);
    }

    private ShareUrlSanitizer() {}
}
