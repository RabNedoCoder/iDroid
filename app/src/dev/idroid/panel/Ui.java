// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Material 3 Expressive + Monet UI kit for iDroid settings, setup guide and dialogs.
 * Uses pure Android SDK views with dynamic Monet tonal palettes on Android 12+ (API 31+),
 * segmented 24dp/4dp cards, pill buttons, custom M3 switches, and tactile spring feedback.
 */
final class Ui {
    private static final Object SEGMENT_TAG = new Object();
    private static final Object STROKE_CARD_TAG = new Object();
    private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    final Activity a;
    final int bg, card, cardHigh, line, textPrimary, textSecondary, accent, onAccent;
    final int accentContainer, onAccentContainer, secondaryContainer, onSecondaryContainer;
    final int ok, warn, error;
    private final int outerRadius, innerRadius, segmentGap, rowHeight;

    Ui(Activity a) {
        this.a = a;
        bg = a.getColor(R.color.bg);
        card = a.getColor(R.color.card);
        cardHigh = a.getColor(R.color.card_high);
        line = a.getColor(R.color.line);
        textPrimary = a.getColor(R.color.text_primary);
        textSecondary = a.getColor(R.color.text_secondary);
        accent = a.getColor(R.color.accent);
        onAccent = a.getColor(R.color.on_accent);
        accentContainer = a.getColor(R.color.accent_container);
        onAccentContainer = a.getColor(R.color.on_accent_container);
        secondaryContainer = a.getColor(R.color.secondary_container);
        onSecondaryContainer = a.getColor(R.color.on_secondary_container);
        ok = a.getColor(R.color.ok);
        warn = a.getColor(R.color.warn);
        error = a.getColor(R.color.error);
        outerRadius = dp(24);
        innerRadius = dp(4);
        segmentGap = dp(2);
        rowHeight = dp(58);
    }

    int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, a.getResources().getDisplayMetrics()));
    }

    int alpha(int color, int a8) {
        return (color & 0x00FFFFFF) | ((a8 & 0xFF) << 24);
    }

    void column(LinearLayout body) {
        if (a.getResources().getConfiguration().screenWidthDp <= 600) return;
        android.widget.FrameLayout.LayoutParams p = new android.widget.FrameLayout.LayoutParams(dp(600),
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.CENTER_HORIZONTAL;
        body.setLayoutParams(p);
    }

    CharSequence words(CharSequence s) {
        return Device.current(a).words(s);
    }

    // ---- text ----

    TextView label(LinearLayout parent, CharSequence s, float sp, int color) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setLineSpacing(0, 1.18f);
        parent.addView(t);
        return t;
    }

    TextView text(LinearLayout parent, CharSequence s, float sp, int color, int top) {
        TextView t = new TextView(a);
        t.setText(words(s));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setLineSpacing(0, 1.24f);
        parent.addView(t, wrap(top));
        return t;
    }

    void paragraph(LinearLayout parent, CharSequence s) {
        TextView t = label(parent, s, 14, textSecondary);
        t.setPadding(dp(8), dp(14), dp(8), 0);
    }

    // ---- MD3 Expressive segmented cards and rows ----

    LinearLayout card(LinearLayout body, String heading) {
        return card(body, heading, 0);
    }

    LinearLayout card(LinearLayout body, String heading, int stroke) {
        if (heading != null) {
            TextView h = label(body, heading, 13, accent);
            h.setTypeface(MEDIUM);
            h.setLetterSpacing(0.02f);
            h.setPadding(dp(16), dp(22), dp(16), dp(6));
        }
        LinearLayout g = new LinearLayout(a);
        g.setOrientation(LinearLayout.VERTICAL);
        if (stroke != 0) {
            g.setTag(STROKE_CARD_TAG);
            GradientDrawable bgDrawable = new GradientDrawable();
            bgDrawable.setColor(card);
            bgDrawable.setCornerRadius(outerRadius);
            bgDrawable.setStroke(dp(1.5f), stroke);
            g.setBackground(bgDrawable);
            g.setClipToOutline(true);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(heading != null ? 2 : 16);
        body.addView(g, lp);
        return g;
    }

    TextView row(LinearLayout group, String label, String detail, View.OnClickListener click) {
        LinearLayout r = new LinearLayout(a);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(18), dp(14), dp(14), dp(14));
        r.setMinimumHeight(rowHeight);
        if (click != null) {
            r.setOnClickListener(click);
            attachSpring(r);
        }
        LinearLayout texts = new LinearLayout(a);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = label(texts, label, 16, textPrimary);
        titleView.setTypeface(MEDIUM);
        TextView d = detail != null ? label(texts, detail, 13, textSecondary) : null;
        if (d != null) d.setPadding(0, dp(2), 0, 0);
        r.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        r.addView(chevron());
        addSegment(group, r, click != null);
        return d;
    }

    void controlRow(LinearLayout group, String label, String detail, View control, View.OnClickListener click) {
        LinearLayout r = new LinearLayout(a);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(18), dp(12), dp(16), dp(12));
        r.setMinimumHeight(rowHeight);
        if (click != null) {
            r.setOnClickListener(click);
            attachSpring(r);
        }
        LinearLayout texts = new LinearLayout(a);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = label(texts, label, 16, textPrimary);
        titleView.setTypeface(MEDIUM);
        if (detail != null) {
            TextView d = label(texts, detail, 13, textSecondary);
            d.setPadding(0, dp(2), 0, 0);
        }
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        tlp.rightMargin = dp(12);
        r.addView(texts, tlp);
        r.addView(control);
        addSegment(group, r, click != null);
    }

    Switch switchRow(LinearLayout group, String label, String detail, boolean on,
                     android.widget.CompoundButton.OnCheckedChangeListener changed) {
        Switch toggle = new Switch(a);
        styleSwitch(toggle);
        toggle.setChecked(on);
        toggle.setOnCheckedChangeListener(changed);
        controlRow(group, label, detail, toggle, v -> toggle.toggle());
        return toggle;
    }

    void sliderRow(LinearLayout group, SeekBar bar) {
        styleSeekBar(bar);
        LinearLayout r = new LinearLayout(a);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(dp(14), dp(10), dp(14), dp(12));
        r.addView(bar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        addSegment(group, r, false);
    }

    void styleSwitch(Switch toggle) {
        toggle.setText(null);
        toggle.setShowText(false);
        toggle.setSwitchMinWidth(dp(52));

        GradientDrawable trackOn = new GradientDrawable();
        trackOn.setShape(GradientDrawable.RECTANGLE);
        trackOn.setCornerRadius(dp(16));
        trackOn.setSize(dp(52), dp(32));
        trackOn.setColor(accent);

        GradientDrawable trackOff = new GradientDrawable();
        trackOff.setShape(GradientDrawable.RECTANGLE);
        trackOff.setCornerRadius(dp(16));
        trackOff.setSize(dp(52), dp(32));
        trackOff.setColor(cardHigh);
        trackOff.setStroke(dp(2), line);

        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked}, trackOn);
        track.addState(new int[]{}, trackOff);
        toggle.setTrackDrawable(track);

        GradientDrawable thumbOn = new GradientDrawable();
        thumbOn.setShape(GradientDrawable.OVAL);
        thumbOn.setSize(dp(24), dp(24));
        thumbOn.setColor(onAccent);
        thumbOn.setStroke(dp(4), Color.TRANSPARENT);

        GradientDrawable thumbOff = new GradientDrawable();
        thumbOff.setShape(GradientDrawable.OVAL);
        thumbOff.setSize(dp(18), dp(18));
        thumbOff.setColor(textSecondary);
        thumbOff.setStroke(dp(7), Color.TRANSPARENT);

        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(new int[]{android.R.attr.state_checked}, thumbOn);
        thumb.addState(new int[]{}, thumbOff);
        toggle.setThumbDrawable(thumb);
    }

    void styleSeekBar(SeekBar bar) {
        bar.setProgressTintList(ColorStateList.valueOf(accent));
        bar.setProgressBackgroundTintList(ColorStateList.valueOf(secondaryContainer));
        bar.setThumbTintList(ColorStateList.valueOf(accent));
    }

    void footer(LinearLayout card, CharSequence note) {
        TextView t = label(card, note, 12.5f, textSecondary);
        t.setPadding(dp(16), dp(8), dp(16), dp(4));
    }

    void check(LinearLayout body, CharSequence label, String finding, int color) {
        LinearLayout row = new LinearLayout(a);
        row.setGravity(Gravity.TOP);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bgDrawable = new GradientDrawable();
        bgDrawable.setColor(card);
        bgDrawable.setCornerRadius(dp(20));
        row.setBackground(bgDrawable);

        TextView mark = new TextView(a);
        mark.setText(color == ok ? "✓" : color == error ? "✕" : "!");
        mark.setTextColor(color);
        mark.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        mark.setTypeface(MEDIUM);
        mark.setGravity(Gravity.CENTER);
        GradientDrawable badge = new GradientDrawable();
        badge.setShape(GradientDrawable.OVAL);
        badge.setColor(alpha(color, 32));
        mark.setBackground(badge);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(dp(32), dp(32));
        mlp.rightMargin = dp(12);
        row.addView(mark, mlp);

        LinearLayout words = new LinearLayout(a);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView l = new TextView(a);
        l.setText(words(label));
        l.setTextColor(textPrimary);
        l.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        l.setTypeface(MEDIUM);
        words.addView(l);
        TextView f = new TextView(a);
        f.setText(words(finding));
        f.setTextColor(color == ok ? textSecondary : color);
        f.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        f.setPadding(0, dp(2), 0, 0);
        words.addView(f);
        row.addView(words, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        body.addView(row, wrap(dp(10)));
    }

    void noteRow(LinearLayout group, CharSequence title, CharSequence detail) {
        LinearLayout r = new LinearLayout(a);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(dp(18), dp(14), dp(18), dp(14));
        TextView l = label(r, title, 15.5f, textPrimary);
        l.setTypeface(MEDIUM);
        l.setText(words(title));
        if (detail != null) {
            TextView d = label(r, detail, 13.5f, warn);
            d.setPadding(0, dp(3), 0, 0);
            d.setText(words(detail));
        }
        addSegment(group, r, false);
    }

    TextView code(LinearLayout parent, String s) {
        TextView t = text(parent, s, 12, textPrimary, dp(12));
        t.setTypeface(Typeface.MONOSPACE);
        t.setTextIsSelectable(true);
        GradientDrawable bgDrawable = new GradientDrawable();
        bgDrawable.setColor(cardHigh);
        bgDrawable.setCornerRadius(dp(18));
        t.setBackground(bgDrawable);
        t.setPadding(dp(16), dp(12), dp(16), dp(12));
        return t;
    }

    ProgressBar progress(LinearLayout parent, int top) {
        ProgressBar p = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        p.setMax(1000);
        GradientDrawable track = new GradientDrawable();
        track.setCornerRadius(dp(4));
        track.setColor(secondaryContainer);
        GradientDrawable fill = new GradientDrawable();
        fill.setCornerRadius(dp(4));
        fill.setColor(accent);
        ClipDrawable clip = new ClipDrawable(fill, Gravity.START, ClipDrawable.HORIZONTAL);
        LayerDrawable ld = new LayerDrawable(new Drawable[]{track, clip});
        ld.setId(0, android.R.id.background);
        ld.setId(1, android.R.id.progress);
        p.setProgressDrawable(ld);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(8));
        lp.topMargin = top;
        parent.addView(p, lp);
        return p;
    }

    // ---- MD3 Expressive pill buttons ----

    Button button(LinearLayout parent, String label, View.OnClickListener click) {
        Button b = new Button(a);
        b.setText(words(label));
        b.setAllCaps(false);
        b.setTypeface(MEDIUM);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        b.setMinHeight(dp(46));
        b.setMinimumHeight(dp(46));
        b.setPadding(dp(20), dp(10), dp(20), dp(10));
        b.setStateListAnimator(null);
        b.setElevation(0);
        b.setBackground(pillRipple(secondaryContainer, accent));
        b.setTextColor(onSecondaryContainer);
        b.setOnClickListener(click);
        attachSpring(b);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        lp.rightMargin = dp(8);
        parent.addView(b, lp);
        return b;
    }

    void primary(Button b) {
        b.setAllCaps(false);
        b.setTypeface(MEDIUM);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        b.setMinWidth(dp(124));
        b.setMinHeight(dp(46));
        b.setMinimumHeight(dp(46));
        b.setPadding(dp(24), dp(10), dp(24), dp(10));
        b.setStateListAnimator(null);
        b.setElevation(0);
        b.setBackground(pillRipple(accent, onAccent));
        b.setTextColor(onAccent);
        attachSpring(b);
    }

    void flat(Button b) {
        b.setAllCaps(false);
        b.setTypeface(MEDIUM);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        b.setMinHeight(dp(46));
        b.setMinimumHeight(dp(46));
        b.setPadding(dp(18), dp(10), dp(18), dp(10));
        b.setStateListAnimator(null);
        b.setElevation(0);
        b.setBackground(pillRipple(Color.TRANSPARENT, accent));
        b.setTextColor(accent);
    }

    Drawable tonalCircle(int fillColor, int rippleColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(fillColor);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(alpha(rippleColor, 48)), shape, mask);
    }

    LinearLayout.LayoutParams wrap(int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = top;
        return lp;
    }

    // ---- segmented layout internals ----

    private void addSegment(LinearLayout group, View row, boolean clickable) {
        boolean isStrokeCard = STROKE_CARD_TAG == group.getTag();
        if (isStrokeCard) {
            if (group.getChildCount() > 0) {
                View sep = new View(a);
                sep.setBackgroundColor(alpha(line, 140));
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1);
                slp.leftMargin = dp(18);
                slp.rightMargin = dp(18);
                group.addView(sep, slp);
            }
            if (clickable) {
                row.setBackground(new RippleDrawable(ColorStateList.valueOf(alpha(accent, 36)), null, null));
            }
            group.addView(row);
            return;
        }
        row.setTag(SEGMENT_TAG);
        row.setTag(R.id.tag_clickable_segment, clickable ? Boolean.TRUE : Boolean.FALSE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        group.addView(row, lp);
        updateSegmentCorners(group);
    }

    private void updateSegmentCorners(LinearLayout group) {
        java.util.List<View> segs = new java.util.ArrayList<>();
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getTag() == SEGMENT_TAG) segs.add(child);
        }
        int count = segs.size();
        for (int i = 0; i < count; i++) {
            View seg = segs.get(i);
            boolean first = (i == 0);
            boolean last = (i == count - 1);
            float top = first ? outerRadius : innerRadius;
            float bot = last ? outerRadius : innerRadius;
            float[] radii = new float[]{top, top, top, top, bot, bot, bot, bot};

            GradientDrawable content = new GradientDrawable();
            content.setColor(card);
            content.setCornerRadii(radii);

            boolean clickable = Boolean.TRUE.equals(seg.getTag(R.id.tag_clickable_segment));
            if (clickable) {
                GradientDrawable mask = new GradientDrawable();
                mask.setColor(Color.WHITE);
                mask.setCornerRadii(radii);
                seg.setBackground(new RippleDrawable(ColorStateList.valueOf(alpha(accent, 36)), content, mask));
            } else {
                seg.setBackground(content);
            }
            seg.setClipToOutline(true);

            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) seg.getLayoutParams();
            lp.topMargin = first ? 0 : segmentGap;
            seg.setLayoutParams(lp);
        }
    }

    private Drawable pillRipple(int fillColor, int rippleColor) {
        GradientDrawable content = new GradientDrawable();
        content.setColor(fillColor);
        content.setCornerRadius(dp(24));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(24));
        return new RippleDrawable(ColorStateList.valueOf(alpha(rippleColor, 48)), content, mask);
    }

    private void attachSpring(View v) {
        v.setOnTouchListener((view, ev) -> {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.982f).scaleY(0.982f).setDuration(90).start();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(220)
                        .setInterpolator(new OvershootInterpolator(1.6f)).start();
            }
            return false;
        });
    }

    private TextView chevron() {
        TextView chevron = new TextView(a);
        chevron.setText("›");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevron.setTextColor(textSecondary);
        chevron.setPadding(dp(8), 0, dp(2), dp(2));
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return chevron;
    }

    // ---- glass sheets & MD3 Expressive choice dialog ----

    GradientDrawable sheet(int radius) {
        return glass(radius, a.getColor(R.color.glass_top), a.getColor(R.color.glass_bottom),
                a.getColor(R.color.glass_line));
    }

    static GradientDrawable glass(int radius, int top, int bottom) {
        return glass(radius, top, bottom, 0x55ffffff);
    }

    private static GradientDrawable glass(int radius, int top, int bottom, int stroke) {
        GradientDrawable bgDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{top, bottom});
        bgDrawable.setCornerRadius(radius);
        bgDrawable.setStroke(1, stroke);
        return bgDrawable;
    }

    void choose(CharSequence title, String[] labels, int checked, ChoiceChoice picked) {
        LinearLayout container = new LinearLayout(a);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(22), dp(20), dp(14));

        if (title != null) {
            TextView tv = new TextView(a);
            tv.setText(title);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            tv.setTypeface(MEDIUM);
            tv.setTextColor(textPrimary);
            tv.setPadding(dp(4), 0, dp(4), dp(14));
            container.addView(tv);
        }

        AlertDialog dialog = new AlertDialog.Builder(a, R.style.Idroid_Dialog)
                .setView(container)
                .setNegativeButton(android.R.string.cancel, null)
                .create();

        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            boolean selected = (i == checked);
            LinearLayout opt = new LinearLayout(a);
            opt.setGravity(Gravity.CENTER_VERTICAL);
            opt.setPadding(dp(16), dp(13), dp(16), dp(13));
            opt.setMinimumHeight(dp(48));

            float top = (i == 0) ? dp(18) : dp(4);
            float bot = (i == labels.length - 1) ? dp(18) : dp(4);
            float[] radii = new float[]{top, top, top, top, bot, bot, bot, bot};
            GradientDrawable bgD = new GradientDrawable();
            bgD.setColor(selected ? accentContainer : card);
            bgD.setCornerRadii(radii);
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadii(radii);
            opt.setBackground(new RippleDrawable(ColorStateList.valueOf(alpha(accent, 42)), bgD, mask));
            opt.setClipToOutline(true);

            View dot = new View(a);
            GradientDrawable dotD = new GradientDrawable();
            dotD.setShape(GradientDrawable.OVAL);
            if (selected) {
                dotD.setColor(accent);
                dotD.setStroke(dp(3), accentContainer);
            } else {
                dotD.setColor(Color.TRANSPARENT);
                dotD.setStroke(dp(2), textSecondary);
            }
            dot.setBackground(dotD);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(18), dp(18));
            dlp.rightMargin = dp(14);
            opt.addView(dot, dlp);

            TextView lbl = new TextView(a);
            lbl.setText(labels[i]);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            lbl.setTypeface(selected ? MEDIUM : Typeface.DEFAULT);
            lbl.setTextColor(selected ? onAccentContainer : textPrimary);
            opt.addView(lbl, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

            opt.setOnClickListener(v -> {
                dialog.dismiss();
                picked.onChoice(index);
            });
            attachSpring(opt);

            LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) olp.topMargin = dp(2);
            container.addView(opt, olp);
        }

        dialog.show();
    }

    interface ChoiceChoice {
        void onChoice(int which);
    }
}
