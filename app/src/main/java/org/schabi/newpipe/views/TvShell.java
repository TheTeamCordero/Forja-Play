package org.schabi.newpipe.views;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import org.schabi.newpipe.MainActivity;
import org.schabi.newpipe.R;
import org.schabi.newpipe.util.NavigationHelper;
import org.schabi.newpipe.util.ServiceHelper;

/** Forja Play TV frame: side menu and top bar around the existing screens. */
public final class TvShell {
    private final MainActivity activity;
    private final float density;

    private TvShell(final MainActivity activity) {
        this.activity = activity;
        this.density = activity.getResources().getDisplayMetrics().density;
    }

    public static void install(final MainActivity activity) {
        new TvShell(activity).build();
    }

    private void build() {
        final ViewGroup root = activity.findViewById(android.R.id.content);
        final View content = root.getChildAt(0);
        root.removeView(content);

        final LinearLayout rail = box(LinearLayout.VERTICAL);
        rail.setPadding(dp(8), dp(16), dp(8), dp(16));
        rail.addView(button(R.string.forja_home, v ->
                NavigationHelper.gotoMainFragment(activity.getSupportFragmentManager())));
        rail.addView(button(R.string.forja_recommended, v ->
                NavigationHelper.openFeedFragment(activity.getSupportFragmentManager())));
        rail.addView(button(R.string.forja_library, v ->
                NavigationHelper.openBookmarksFragment(activity.getSupportFragmentManager())));
        rail.addView(button(R.string.forja_subscriptions, v ->
                NavigationHelper.openSubscriptionFragment(activity.getSupportFragmentManager())));
        rail.addView(button(R.string.forja_history, v ->
                NavigationHelper.openStatisticFragment(activity.getSupportFragmentManager())));
        rail.addView(button(R.string.forja_settings, v ->
                NavigationHelper.openSettings(activity)));

        final LinearLayout top = box(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(8), dp(8), dp(16), dp(8));
        top.addView(button(R.string.forja_search, v -> NavigationHelper.openSearchFragment(
                activity.getSupportFragmentManager(),
                ServiceHelper.getSelectedServiceId(activity), "")),
                new LinearLayout.LayoutParams(dp(260), dp(44)));
        top.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1));
        final TextView logo = new TextView(activity);
        logo.setText(R.string.forja_brand);
        top.addView(chip(logo));
        final TextClock clock = new TextClock(activity);
        clock.setFormat12Hour("dd/MM  h:mm a");
        clock.setFormat24Hour("dd/MM  HH:mm");
        top.addView(chip(clock));

        final LinearLayout column = box(LinearLayout.VERTICAL);
        column.addView(top, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        final LinearLayout frame = box(LinearLayout.HORIZONTAL);
        frame.addView(rail, new LinearLayout.LayoutParams(
                dp(160), ViewGroup.LayoutParams.MATCH_PARENT));
        frame.addView(column, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        root.addView(frame);

        // Hide the frame while the video screen is open
        final View player = activity.findViewById(R.id.fragment_player_holder);
        frame.getViewTreeObserver().addOnPreDrawListener(() -> {
            final int state = BottomSheetBehavior.from(player).getState();
            final boolean menus = state == BottomSheetBehavior.STATE_HIDDEN
                    || state == BottomSheetBehavior.STATE_COLLAPSED;
            final int visibility = menus ? View.VISIBLE : View.GONE;
            if (rail.getVisibility() != visibility) {
                rail.setVisibility(visibility);
                top.setVisibility(visibility);
            }
            return true;
        });
    }

    private LinearLayout box(final int orientation) {
        final LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(orientation);
        layout.setBackgroundColor(Color.BLACK);
        return layout;
    }

    private TextView button(final int text, final View.OnClickListener listener) {
        final TextView view = new TextView(activity);
        view.setText(text);
        view.setTextColor(Color.WHITE);
        view.setTextSize(16);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setPadding(dp(14), 0, dp(14), 0);
        view.setFocusable(true);
        view.setOnClickListener(listener);
        final StateListDrawable background = new StateListDrawable();
        background.addState(new int[]{android.R.attr.state_focused}, rounded("#555555"));
        background.addState(new int[]{}, rounded("#1E1E1E"));
        view.setBackground(background);
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        params.setMargins(0, dp(4), 0, dp(4));
        view.setLayoutParams(params);
        return view;
    }

    private TextView chip(final TextView view) {
        view.setTextColor(Color.WHITE);
        view.setTextSize(16);
        view.setPadding(dp(16), dp(10), dp(16), dp(10));
        view.setBackground(rounded("#1E1E1E"));
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(dp(8));
        view.setLayoutParams(params);
        return view;
    }

    private GradientDrawable rounded(final String color) {
        final GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.parseColor(color));
        shape.setCornerRadius(dp(14));
        return shape;
    }

    private int dp(final int value) {
        return Math.round(value * density);
    }
}
