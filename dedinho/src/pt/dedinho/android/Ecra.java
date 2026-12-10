package pt.dedinho.android;

import android.app.Activity;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.concurrent.ConcurrentLinkedQueue;

import pt.dedinho.core.Dedinho;
import pt.setorzero.core.Store;

/** Superfície do jogo, com thread própria. Os toques passam por uma fila para a thread do jogo. */
final class Ecra extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private static final int DOWN = 0, MOVE = 1, UP = 2, CANCEL = 3, BACK = 4, RESIZE = 5, PAUSE = 6;

    private final Activity activity;
    private final Dedinho jogo;
    private final AndroidGfx gfx = new AndroidGfx();
    private final ConcurrentLinkedQueue<float[]> eventos = new ConcurrentLinkedQueue<>();
    private Thread thread;
    private volatile boolean correr;
    private boolean comTamanho;

    Ecra(Activity activity, AndroidSom som, Store store) {
        super(activity);
        this.activity = activity;
        this.jogo = new Dedinho(som, store);
        getHolder().addCallback(this);
        setFocusable(true);
        setKeepScreenOn(true);
    }

    @Override public void surfaceCreated(SurfaceHolder holder) {
        correr = true;
        thread = new Thread(this, "jogo");
        thread.start();
    }

    @Override public void surfaceChanged(SurfaceHolder holder, int format, int w, int h) {
        eventos.add(new float[]{RESIZE, 0, w, h});
    }

    @Override public void surfaceDestroyed(SurfaceHolder holder) {
        correr = false;
        if (thread != null) {
            try { thread.join(1000); } catch (InterruptedException ignored) { }
            thread = null;
        }
    }

    void postBack() { eventos.add(new float[]{BACK, 0, 0, 0}); }

    void postPause() { eventos.add(new float[]{PAUSE, 0, 0, 0}); }

    @Override public void run() {
        long antes = System.nanoTime();
        while (correr) {
            long agora = System.nanoTime();
            float dt = (agora - antes) / 1e9f;
            antes = agora;
            float[] e;
            while ((e = eventos.poll()) != null) tratar(e);
            jogo.update(dt);
            if (comTamanho) {
                SurfaceHolder h = getHolder();
                Canvas c;
                try { c = h.lockHardwareCanvas(); } catch (Exception ex) { c = null; }
                if (c == null) {
                    try { c = h.lockCanvas(); } catch (Exception ex) { c = null; }
                }
                if (c != null) {
                    try {
                        gfx.set(c);
                        jogo.render(gfx);
                    } finally {
                        try { h.unlockCanvasAndPost(c); } catch (Exception ignored) { }
                    }
                }
            }
            long gasto = (System.nanoTime() - agora) / 1000000L;
            if (gasto < 15) {
                try { Thread.sleep(15 - gasto); } catch (InterruptedException ignored) { }
            }
        }
    }

    private void tratar(float[] e) {
        switch ((int) e[0]) {
            case DOWN: jogo.pointerDown((int) e[1], e[2], e[3]); break;
            case MOVE: jogo.pointerMove((int) e[1], e[2], e[3]); break;
            case UP: jogo.pointerUp((int) e[1], e[2], e[3]); break;
            case CANCEL: jogo.pointerCancel(); break;
            case RESIZE:
                jogo.resize(e[2], e[3]);
                comTamanho = true;
                break;
            case PAUSE: jogo.pause(); break;
            case BACK:
                if (!jogo.back()) {
                    activity.runOnUiThread(new Runnable() {
                        @Override public void run() { activity.finish(); }
                    });
                }
                break;
        }
    }

    @Override public boolean onTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                int i = ev.getActionIndex();
                eventos.add(new float[]{DOWN, ev.getPointerId(i), ev.getX(i), ev.getY(i)});
                break;
            }
            case MotionEvent.ACTION_MOVE:
                for (int i = 0; i < ev.getPointerCount(); i++)
                    eventos.add(new float[]{MOVE, ev.getPointerId(i), ev.getX(i), ev.getY(i)});
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP: {
                int i = ev.getActionIndex();
                eventos.add(new float[]{UP, ev.getPointerId(i), ev.getX(i), ev.getY(i)});
                break;
            }
            case MotionEvent.ACTION_CANCEL:
                eventos.add(new float[]{CANCEL, 0, 0, 0});
                break;
        }
        return true;
    }
}
