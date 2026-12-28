package org.surrel.facebooknotifications;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Exercises the exact code path that runs in MainActivity.onCreate() at every launch
 * (PreferenceManager.setDefaultValues on res/xml/preferences.xml) — the path that
 * crashed on v1.12.1 (issue #52).
 *
 * This variant uses the PLATFORM android.preference.PreferenceManager,
 * i.e. the code as merged from PR #53.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class PreferenceInflationTest {

    @Test
    public void platformSetDefaultValues_inflatesPreferencesXml_withoutCrash() {
        // Simulate a fresh install: both PreferenceManager implementations skip parsing
        // res/xml/preferences.xml once "_has_set_default_values" is flagged.
        Context ctx = RuntimeEnvironment.getApplication();
        ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                .edit().clear().commit();
        ctx.getSharedPreferences("_has_set_default_values", Context.MODE_PRIVATE)
                .edit().clear().commit();

        // Same call MainActivity.onCreate() makes on startup:
        PreferenceManager.setDefaultValues(
                RuntimeEnvironment.getApplication(), R.xml.preferences, false);
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(
                RuntimeEnvironment.getApplication());

        assertNotNull(prefs);
        // Defaults from res/xml/preferences.xml, including its <RingtonePreference> entries:
        assertEquals(true, prefs.getBoolean("enable_notification_synchro", false));
        assertEquals("5", prefs.getString("update_interval", null));
        assertEquals(true, prefs.getBoolean("notification_friends", false));
        assertEquals("content://settings/system/notification_sound",
                prefs.getString("notification_sound_choice_friends", null));
        assertEquals("vibrate_short", prefs.getString("notification_vibrate_choice_friends", null));
        assertEquals("slow", prefs.getString("notification_blink_rate_friends", null));
    }
}
