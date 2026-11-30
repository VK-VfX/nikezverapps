package app.skypix.android;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import app.skypix.core.Cards;
import app.skypix.core.Nowcast;
import app.skypix.core.Weather;
import app.skypix.core.Wmo;
import app.skypix.weather.R;

/** Quick Settings tile: the temperature and condition, or "Rain in 20 min" when rain is about to start. Tap opens Purrcast. */
public final class QuickTile extends TileService {

    @Override
    public void onTileAdded() {
        refresh();
    }

    @Override
    public void onStartListening() {
        refresh();
    }

    @Override
    public void onClick() {
        Intent open = new Intent(this, MainActivity.class).setAction(Intent.ACTION_MAIN)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        Jobs.kick(this);
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 31, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        } else {
            startActivityAndCollapse(open);
        }
    }

    private void refresh() {
        Tile t = getQsTile();
        if (t == null) return;
        try {
            Cards.Data d = Store.data(this);
            t.setIcon(Icon.createWithResource(this, R.drawable.ic_stat_weather));
            if (!d.ready()) {
                t.setLabel("Purrcast");
                if (Build.VERSION.SDK_INT >= 29) t.setSubtitle("Tap to set up");
                t.setState(Tile.STATE_INACTIVE);
            } else {
                Weather.Now n = d.weather.now(d.nowSec);
                Nowcast.Result rain = Nowcast.compute(d.weather, d.nowSec);
                String line = Wmo.label(n.code);
                boolean wet = false;
                if (rain != null && rain.state == Nowcast.STARTS) {
                    line = "Rain in " + Nowcast.minutesText(rain.minutes);
                    wet = true;
                } else if (rain != null && rain.state == Nowcast.RAINING) {
                    line = rain.minutes > 0 ? "Raining, stops in " + Nowcast.minutesText(rain.minutes) : "Raining";
                    wet = true;
                }
                t.setLabel(d.units.t(n.temp) + " " + d.place.shortName());
                if (Build.VERSION.SDK_INT >= 29) t.setSubtitle(line);
                t.setContentDescription(d.place.shortName() + ": " + d.units.t(n.temp) + ", " + line);
                t.setState(wet ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            }
        } catch (Throwable e) {
            Ui.report("tile", e);
        }
        t.updateTile();
    }

    /** Asks Android to redraw the tile soon (after a forecast refresh). Safe when the tile is not added. */
    static void poke(Context c) {
        try {
            TileService.requestListeningState(c, new ComponentName(c, QuickTile.class));
        } catch (Throwable ignored) {
        }
    }
}
