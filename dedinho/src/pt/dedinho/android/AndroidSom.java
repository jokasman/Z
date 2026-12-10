package pt.dedinho.android;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

import java.io.File;
import java.io.FileOutputStream;

import pt.dedinho.core.Sintese;
import pt.dedinho.core.Som;

/** Sons gerados por código (Sintese), gravados uma vez na cache como WAV e tocados pelo SoundPool. */
final class AndroidSom implements Som {
    private final SoundPool pool;
    private final int[] ids = new int[COUNT];
    private final boolean[] pronto = new boolean[COUNT];
    private volatile boolean mudo;

    AndroidSom(Context ctx) {
        AudioAttributes attrs = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build();
        pool = new SoundPool.Builder().setMaxStreams(12).setAudioAttributes(attrs).build();
        pool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            @Override public void onLoadComplete(SoundPool p, int sampleId, int status) {
                if (status != 0) return;
                synchronized (ids) {
                    for (int i = 0; i < COUNT; i++) if (ids[i] == sampleId) pronto[i] = true;
                }
            }
        });
        final File dir = ctx.getCacheDir();
        new Thread(new Runnable() {
            @Override public void run() {
                for (int i = 0; i < COUNT; i++) {
                    try {
                        File f = new File(dir, "dedinho-" + i + "-v1.wav");
                        if (!f.exists()) gravar(f, Sintese.wav(i));
                        synchronized (ids) { ids[i] = pool.load(f.getPath(), 1); }
                    } catch (Exception ignored) {
                        // sem esse som
                    }
                }
            }
        }, "sons").start();
    }

    private static void gravar(File f, byte[] data) throws Exception {
        File tmp = new File(f.getPath() + ".tmp");
        FileOutputStream out = new FileOutputStream(tmp);
        out.write(data);
        out.close();
        if (!tmp.renameTo(f)) throw new Exception("rename");
    }

    void setMudo(boolean m) { mudo = m; }

    @Override public void play(int id, float vol, float rate) {
        if (mudo || id < 0 || id >= COUNT) return;
        int sample;
        synchronized (ids) {
            if (!pronto[id]) return;
            sample = ids[id];
        }
        pool.play(sample, vol, vol, 1, 0, Math.max(0.5f, Math.min(2f, rate)));
    }

    void release() { pool.release(); }
}
