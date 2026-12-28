package com.example.android.quakereport;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.PositionAssertions.isCompletelyBelow;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SettingsScreenTest {

    @Rule
    public final ActivityScenarioRule<SettingsActivity> screen =
            new ActivityScenarioRule<>(SettingsActivity.class);

    @Test
    public void orderByIsBelowTheTitleBar() {
        onView(withText(R.string.settings_order_by_label))
                .check(isCompletelyBelow(withId(androidx.appcompat.R.id.action_bar_container)));
    }
}