package io.github.orion1911.keymapper;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

/** Listens for the launcher's Boost toggles so the key helper follows them.
 *
 * The launcher's BoostService toggles Accessibility on/off over a companion setting;
 * this receiver mirrors that, so the key helper is enabled when Boost is on and
 * disabled when Boost is off. On TV sets where Boost and the accessibility toggle
 * share a setting, this keeps the two in sync.
 */
public class BoostSyncReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null
                || !intent.getAction().equals("com.gathin.tvhome.ACTION_BOOST_ACCESSIBILITY_TOGGLED")) {
            return;
        }
        boolean enabled = intent.getBooleanExtra("enabled", false);
        Settings.Secure.putInt(context.getContentResolver(),
                Settings.Secure.ACCESSIBILITY_ENABLED, enabled ? 1 : 0);
        String service = context.getPackageName() + "/" + KeyService.class.getName();
        String current = Settings.Secure.getString(context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (enabled) {
            if (current == null || !current.contains(service)) {
                String next = current != null && !current.isEmpty() ? current + ":" : "";
                Settings.Secure.putString(context.getContentResolver(),
                        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, next + service);
            }
        } else {
            if (current != null && current.contains(service)) {
                Settings.Secure.putString(context.getContentResolver(),
                        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                        current.replace(service, "").replaceAll("^:|:$", ""));
            }
        }
    }
}
