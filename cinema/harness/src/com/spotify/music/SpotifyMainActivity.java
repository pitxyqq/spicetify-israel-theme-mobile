package com.spotify.music;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** A home page of cards, laid out with the view IDs the patch looks for, in a Spicetify theme's colours. */
public class SpotifyMainActivity extends Activity {
    private float density;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        density = getResources().getDisplayMetrics().density;
        String palette = getIntent().getStringExtra("palette");
        saveTheme(palette == null ? "blue" : palette);

        FrameLayout root = new FrameLayout(this);
        FrameLayout main = new FrameLayout(this);
        main.setId(R.id.main_content);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(64), dp(16), 0);
        page.addView(text("Good evening", 24));
        for (int row = 0; row < 4; row++) page.addView(pair(56, "Liked Songs", "Funk"));
        page.addView(text("Recents", 24));
        page.addView(pair(160, "Breath", "Creu"));
        page.addView(text("Made for you", 24));
        page.addView(pair(160, "Daily Mix 1", "Daily Mix 2"));
        main.addView(page);
        root.addView(main);

        TextView player = text("Harness Beat  ·  Test Artist", 14);
        player.setId(R.id.now_playing_bar_layout);
        player.setPadding(dp(16), 0, 0, 0);
        player.setGravity(Gravity.CENTER_VERTICAL);
        player.setBackground(panel(0xF0182848));
        FrameLayout.LayoutParams bottom = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(60), Gravity.BOTTOM);
        bottom.setMargins(dp(8), 0, dp(8), dp(84));
        root.addView(player, bottom);
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        setContentView(root);
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    private TextView text(String value, float size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(Color.WHITE);
        view.setPadding(0, dp(12), 0, dp(8));
        return view;
    }

    private GradientDrawable panel(int color) {
        GradientDrawable panel = new GradientDrawable();
        panel.setColor(color);
        panel.setCornerRadius(dp(8));
        return panel;
    }

    private View pair(int height, String... names) {
        LinearLayout row = new LinearLayout(this);
        for (String name : names) {
            TextView card = text(name, 14);
            card.setGravity(height > 100 ? Gravity.BOTTOM : Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), 0, 0, height > 100 ? dp(10) : 0);
            card.setBackground(panel(0x400E1D3D)); // a quarter opaque, as Spicetify leaves cards over an image
            LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(0, dp(height), 1);
            place.setMargins(dp(4), dp(4), dp(4), dp(4));
            row.addView(card, place);
        }
        return row;
    }

    /** What Spicetify's Theme colors patch leaves behind once a theme with an image is applied. */
    private void saveTheme(String palette) {
        String colors;
        switch (palette) {
            case "gold":
                colors = roles(0xFFE8B923L, 0xFFFFD96BL, 0xFF3A2A0DL, 0xFF110C03L, 0xFF2C200AL, 0xFFFFF8E6L, 0xFFDCC58EL);
                break;
            case "ivory":
                colors = roles(0xFFE6DCC4L, 0xFFFFF6DFL, 0xFF38342DL, 0xFF100F0DL, 0xFF27251FL, 0xFFF6F1E4L, 0xFFCFC7B2L);
                break;
            default:
                colors = roles(0xFF3D7BFFL, 0xFFA9CEFFL, 0xFF12295AL, 0xFF040A18L, 0xFF0E1D3DL, 0xFFEDF3FFL, 0xFF9DB2D8L);
        }
        getSharedPreferences("spicetify_theme", MODE_PRIVATE).edit().putString("kind", "scheme").putString("colors", colors).commit();
        try (FileOutputStream image = new FileOutputStream(new File(getFilesDir(), "spicetify_background"))) {
            image.write(1);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String roles(long button, long active, long highlight, long main, long elevated, long text, long subtext) {
        return "{\"button\":" + button + ",\"button-active\":" + active + ",\"highlight\":" + highlight + ",\"main\":" + main
                + ",\"main-elevated\":" + elevated + ",\"text\":" + text + ",\"subtext\":" + subtext + "}";
    }
}
