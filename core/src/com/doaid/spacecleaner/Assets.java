package com.doaid.spacecleaner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

/**
 * Ассеты игры: сгенерированные кодом текстуры (корабль, мусор, пуля, фон)
 * и загруженное из файлов аудио (музыка, выстрел, взрыв).
 * Текстуры рисуем кодом, чтобы проект собирался без внешних ассетов.
 */
public class Assets {

    public Texture ship;
    public Texture debris;
    public Texture bullet;
    public Texture bgBack;
    public Texture bgFront;
    public Texture bgCloud;

    public Music music;
    public Sound shot;
    public Sound boom;

    /** Генерирует текстуры (корабль, мусор, пуля, фоны) в пиксельных стилях. */
    public void loadTextures() {
        ship = makeShip();
        debris = makeDebris();
        bullet = makeBullet();
        bgBack = makeBackdrop(0.04f, 0.05f, 0.12f);
        bgFront = makeBackdrop(0.10f, 0.12f, 0.24f);
        bgCloud = makeCloud();
    }

    /** Загружает аудио из assets/audio. */
    public void loadAudio() {
        music = Gdx.audio.newMusic(Gdx.files.internal("audio/music.wav"));
        music.setLooping(true);
        music.setVolume(0.6f);
        shot = Gdx.audio.newSound(Gdx.files.internal("audio/shot.wav"));
        boom = Gdx.audio.newSound(Gdx.files.internal("audio/boom.wav"));
    }

    /** Корабль: треугольный корпус с кабиной и соплом. */
    private Texture makeShip() {
        Pixmap pm = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        // корпус (светло-серый)
        pm.setColor(0.75f, 0.80f, 0.88f, 1f);
        pm.fillTriangle(32, 4, 10, 52, 54, 52);
        // кабина (голубая)
        pm.setColor(0.40f, 0.70f, 0.95f, 1f);
        pm.fillCircle(32, 34, 8);
        // сопло/пламя (оранжевое)
        pm.setColor(0.95f, 0.55f, 0.20f, 1f);
        pm.fillTriangle(26, 52, 38, 52, 32, 60);
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    /** Космический мусор: разноцветный «камень». */
    private Texture makeDebris() {
        Pixmap pm = new Pixmap(40, 40, Pixmap.Format.RGBA8888);
        pm.setColor(0.60f, 0.45f, 0.30f, 1f);
        pm.fillCircle(20, 20, 17);
        pm.setColor(0.40f, 0.30f, 0.20f, 1f);
        pm.fillCircle(14, 16, 6);
        pm.setColor(0.70f, 0.55f, 0.38f, 1f);
        pm.fillCircle(26, 24, 5);
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    /** Пуля: маленький светлый прямоугольник с ореолом. */
    private Texture makeBullet() {
        Pixmap pm = new Pixmap(12, 24, Pixmap.Format.RGBA8888);
        pm.setColor(1f, 0.95f, 0.40f, 1f);
        pm.fillRectangle(3, 0, 6, 24);
        pm.setColor(1f, 1f, 1f, 1f);
        pm.fillRectangle(5, 4, 2, 16);
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    /** Однотонный фон с лёгким градиентом внизу. */
    private Texture makeBackdrop(float r, float g, float b) {
        Pixmap pm = new Pixmap(64, 128, Pixmap.Format.RGBA8888);
        for (int y = 0; y < 128; y++) {
            float f = y / 127f;
            pm.setColor(r * (1 - f) + 0.0f, g * (1 - f) + 0.0f, b * (1 - f) + 0.02f, 1f);
            pm.drawLine(0, y, 63, y);
        }
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    /** Облако/звезда — маленький белый ореол для параллакс-фона. */
    private Texture makeCloud() {
        Pixmap pm = new Pixmap(24, 24, Pixmap.Format.RGBA8888);
        pm.setColor(1f, 1f, 1f, 0.35f);
        pm.fillCircle(12, 12, 10);
        pm.setColor(1f, 1f, 1f, 0.6f);
        pm.fillCircle(12, 12, 5);
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    public void dispose() {
        if (ship != null) ship.dispose();
        if (debris != null) debris.dispose();
        if (bullet != null) bullet.dispose();
        if (bgBack != null) bgBack.dispose();
        if (bgFront != null) bgFront.dispose();
        if (bgCloud != null) bgCloud.dispose();
        if (music != null) music.dispose();
        if (shot != null) shot.dispose();
        if (boom != null) boom.dispose();
    }
}
