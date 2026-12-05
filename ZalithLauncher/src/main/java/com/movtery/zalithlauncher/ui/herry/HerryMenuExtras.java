package com.movtery.zalithlauncher.ui.herry;

import android.app.AlertDialog;
import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import com.movtery.zalithlauncher.R;
import com.movtery.zalithlauncher.setting.AllSettings;
import com.movtery.zalithlauncher.setting.AllStaticSettings;

/** HerryLauncher: adds PC window mode and resolution rows to the in-game menu */
public class HerryMenuExtras {
    private static final String[] LABELS = {"Auto", "480p", "540p", "720p", "900p", "1080p"};
    private static final String[] VALUES = {"auto", "480", "540", "720", "900", "1080"};

    public static void install(View anchor, Runnable refresh) {
        try {
            View row = anchor;
            while (true) {
                ViewParent p = row.getParent();
                if (!(p instanceof ViewGroup)) return;
                if (p instanceof LinearLayout && ((LinearLayout) p).getOrientation() == LinearLayout.VERTICAL) break;
                row = (View) p;
            }
            ViewGroup parent = (ViewGroup) row.getParent();
            Context ctx = anchor.getContext();
            int pad = ctx.getResources().getDimensionPixelSize(R.dimen._12sdp);
            float textSize = ctx.getResources().getDimension(R.dimen._12ssp);
            int textColor = ctx.getColor(R.color.black_or_white);

            Switch pcSwitch = new Switch(ctx);
            pcSwitch.setText("PC Window Mode");
            pcSwitch.setTextColor(textColor);
            pcSwitch.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
            pcSwitch.setPadding(pad, pad, pad, pad);
            pcSwitch.setChecked(AllSettings.getPcWindowMode().getValue());
            pcSwitch.setOnCheckedChangeListener((button, checked) -> {
                AllSettings.getPcWindowMode().put(checked).save();
                refresh.run();
            });

            TextView resolution = new TextView(ctx);
            resolution.setTextColor(textColor);
            resolution.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
            resolution.setPadding(pad, pad, pad, pad);
            resolution.setText(resolutionText());
            resolution.setOnClickListener(v -> new AlertDialog.Builder(v.getContext())
                    .setTitle("Game Resolution")
                    .setItems(LABELS, (dialog, which) -> {
                        String value = VALUES[which];
                        AllSettings.getCustomResolution().put(value).save();
                        if ("auto".equals(value)) {
                            AllStaticSettings.scaleFactor = AllSettings.getResolutionRatio().getValue() / 100f;
                        }
                        resolution.setText(resolutionText());
                        refresh.run();
                    })
                    .show());

            int index = parent.indexOfChild(row) + 1;
            ViewGroup.LayoutParams lp = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            parent.addView(pcSwitch, index, lp);
            parent.addView(resolution, index + 1, lp);
        } catch (Throwable ignored) {
        }
    }

    private static String resolutionText() {
        String current = AllSettings.getCustomResolution().getValue();
        for (int i = 0; i < VALUES.length; i++) {
            if (VALUES[i].equals(current)) return "Game Resolution: " + LABELS[i];
        }
        return "Game Resolution: Auto";
    }
}
