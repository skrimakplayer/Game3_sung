package com.doaid.spacecleaner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Array;

/**
 * Таблица лучших результатов. Сохраняется в Preferences (постоянная память).
 * Хранит до 5 лучших результатов, позволяет добавить результат и очистить таблицу.
 */
public class Records {

    private static final int MAX = 5;
    private final Preferences prefs;
    public final Array<Integer> scores = new Array<Integer>();

    public Records() {
        prefs = Gdx.app.getPreferences("space_cleaner_records");
        for (int i = 0; i < MAX; i++) {
            int v = prefs.getInteger("score_" + i, 0);
            scores.add(v);
        }
    }

    /** Добавить очки в таблицу, если результат входит в топ-5. Возвращает место (-1 если нет). */
    public int add(int score) {
        if (score <= 0) return -1;
        int index = -1;
        for (int i = 0; i < scores.size; i++) {
            if (score > scores.get(i)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            // Ниже лучших — не входит.
            return -1;
        }
        // Сдвиг вниз и вставка.
        for (int i = MAX - 1; i > index; i--) {
            scores.set(i, scores.get(i - 1));
        }
        scores.set(index, score);
        save();
        return index + 1;
    }

    public void clear() {
        for (int i = 0; i < MAX; i++) {
            scores.set(i, 0);
        }
        save();
    }

    private void save() {
        for (int i = 0; i < MAX; i++) {
            prefs.putInteger("score_" + i, scores.get(i));
        }
        prefs.flush();
    }

    /** Отсортированный список (по убыванию) — для отображения. */
    public Array<Integer> list() {
        Array<Integer> out = new Array<Integer>();
        for (int i = 0; i < scores.size; i++) {
            if (scores.get(i) > 0) out.add(scores.get(i));
        }
        return out;
    }
}
