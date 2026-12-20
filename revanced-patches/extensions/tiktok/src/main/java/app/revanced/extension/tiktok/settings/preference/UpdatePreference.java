package app.revanced.extension.tiktok.settings.preference;

import static app.revanced.extension.tiktok.Utils.text;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.view.View;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import javax.net.ssl.HttpsURLConnection;

import app.revanced.extension.tiktok.Utils;

@SuppressWarnings("deprecation")
public final class UpdatePreference extends Preference {
    private String available;

    public UpdatePreference(Context context) {
        super(context);
        setTitle(text(context, "Проверить обновления", "Check for updates"));
        setSummary(text(context, "По запросу через GitHub", "Checks GitHub only when tapped"));
    }

    @Override
    protected void onClick() {
        if (available != null) {
            app.revanced.extension.shared.Utils.openLink(ForkRelease.URL + "/releases/tag/" + available);
            return;
        }
        if (!isEnabled()) return;
        setEnabled(false);
        setSummary(text(getContext(), "Проверяю релизы…", "Checking releases…"));
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            try {
                String latest = latestTag();
                boolean newer = ForkRelease.newer(latest, ForkRelease.TAG);
                main.post(() -> {
                    if (newer) {
                        available = latest;
                        setTitle(text(getContext(), "Открыть релиз ", "Open release ") + latest);
                        setSummary(text(getContext(), "Скачать APK с GitHub", "Download the APK from GitHub"));
                    } else {
                        setSummary(text(getContext(), "Обновлений нет", "You’re up to date"));
                    }
                    setEnabled(true);
                });
            } catch (Exception e) {
                main.post(() -> {
                    setSummary(text(getContext(), "Не удалось проверить. Нажмите, чтобы повторить.",
                            "Couldn’t check GitHub. Tap to retry."));
                    setEnabled(true);
                });
            }
        }, "TikTok-RV update check").start();
    }

    private static String latestTag() throws Exception {
        URL url = new URL("https://api.github.com/repos/" + ForkRelease.REPO + "/releases/latest");
        HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
        connection.setConnectTimeout(6000);
        connection.setReadTimeout(8000);
        connection.setInstanceFollowRedirects(false);
        connection.setUseCaches(false);
        connection.setRequestProperty("User-Agent", "TikTok-RV");
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        try {
            if (connection.getResponseCode() != 200) throw new java.io.IOException("GitHub unavailable");
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder body = new StringBuilder();
                char[] buffer = new char[4096];
                int count;
                while ((count = reader.read(buffer)) != -1) {
                    if (body.length() + count > 512 * 1024) throw new java.io.IOException("Response too large");
                    body.append(buffer, 0, count);
                }
                return new JSONObject(body.toString()).getString("tag_name");
            }
        } finally {
            connection.disconnect();
        }
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        Utils.setTitleAndSummaryColor(view);
    }
}
