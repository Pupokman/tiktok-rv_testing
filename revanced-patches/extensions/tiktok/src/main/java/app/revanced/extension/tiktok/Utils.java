package app.revanced.extension.tiktok;

import static app.revanced.extension.shared.Utils.isDarkModeEnabled;

import android.content.Context;
import android.graphics.Color;
import java.util.Locale;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.ColorInt;

public class Utils {

    // Colors picked by hand. These should be replaced with the styled resources TikTok uses.
    private static final @ColorInt int TEXT_DARK_MODE_TITLE = Color.WHITE;
    private static final @ColorInt int TEXT_DARK_MODE_SUMMARY
            = Color.argb(255, 170, 170, 170);

    private static final @ColorInt int TEXT_LIGHT_MODE_TITLE = Color.BLACK;
    private static final @ColorInt int TEXT_LIGHT_MODE_SUMMARY
            = Color.argb(255, 80, 80, 80);

    // TikTok's stripped resources cannot be rebuilt with aapt.
    @SuppressWarnings("deprecation")
    public static String text(Context context, String ru, String en) {
        Locale locale = context == null ? null : context.getResources().getConfiguration().locale;
        if (locale == null) locale = Locale.getDefault();
        return "ru".equals(locale.getLanguage()) ? ru : en;
    }

    public static void setTitleAndSummaryColor(View view) {
        final boolean darkModeEnabled = isDarkModeEnabled();

        TextView title = view.findViewById(android.R.id.title);
        if (title != null) title.setTextColor(darkModeEnabled
                ? TEXT_DARK_MODE_TITLE
                : TEXT_LIGHT_MODE_TITLE);

        TextView summary = view.findViewById(android.R.id.summary);
        if (summary != null) summary.setTextColor(darkModeEnabled
                ? TEXT_DARK_MODE_SUMMARY
                : TEXT_LIGHT_MODE_SUMMARY);
    }
}