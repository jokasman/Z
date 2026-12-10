package pt.dedinho.android;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;

import pt.setorzero.core.Store;

/**
 * Ecrã inteiro, sem barras, ecrã sempre ligado. Não pede nenhuma autorização nem usa a internet. Só guarda, no
 * próprio telemóvel, o nível de cada jogo de pensar.
 */
public final class MainActivity extends Activity {
    private Ecra ecra;
    private AndroidSom som;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        som = new AndroidSom(this);
        final SharedPreferences prefs = getSharedPreferences("dedinho", MODE_PRIVATE);
        Store store = new Store() {
            @Override public int get(String key, int def) { return prefs.getInt(key, def); }
            @Override public void put(String key, int value) { prefs.edit().putInt(key, value).apply(); }
        };
        ecra = new Ecra(this, som, store);
        setContentView(ecra);
        semBarras();
    }

    @SuppressWarnings("deprecation")
    private void semBarras() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) semBarras();
    }

    @Override protected void onPause() {
        super.onPause();
        ecra.postPause();
        som.setMudo(true);
    }

    @Override protected void onResume() {
        super.onResume();
        som.setMudo(false);
        semBarras();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        som.release();
    }

    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() {
        ecra.postBack();
    }
}
