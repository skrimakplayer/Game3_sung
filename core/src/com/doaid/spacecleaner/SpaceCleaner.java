package com.doaid.spacecleaner;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

/**
 * Главный класс игры «Space Cleaner» (Спринт 3 «Работаем с Box2D»).
 * Космический корабль управляется свайпом в нижней половине экрана,
 * автоматически стреляет пулями и сбивает космический мусор.
 * Три экрана: главное меню, настройки, игра. Поддерживается музыка и звуки
 * с возможностью отключения, а также таблица рекордов (до 5).
 */
public class SpaceCleaner extends Game {

    public static final float WORLD_WIDTH = 480f;   // вертикальная ориентация
    public static final float WORLD_HEIGHT = 800f;

    private BitmapFont font;
    private Preferences prefs;

    // Флаги настроек.
    private boolean musicOn;
    private boolean soundOn;

    @Override
    public void create() {
        this.prefs = Gdx.app.getPreferences("space_cleaner");
        this.musicOn = prefs.getBoolean("music", true);
        this.soundOn = prefs.getBoolean("sound", true);
        this.font = createCyrillicFont();
        setScreen(new MainMenuScreen(this));
    }

    public BitmapFont font() {
        return font;
    }

    public Preferences prefs() {
        return prefs;
    }

    public boolean isMusicOn() {
        return musicOn;
    }

    public boolean isSoundOn() {
        return soundOn;
    }

    public void setMusicOn(boolean v) {
        this.musicOn = v;
        prefs.putBoolean("music", v);
        prefs.flush();
    }

    public void setSoundOn(boolean v) {
        this.soundOn = v;
        prefs.putBoolean("sound", v);
        prefs.flush();
    }

    public void showMenu() {
        setScreen(new MainMenuScreen(this));
    }

    public void showSettings() {
        setScreen(new SettingsScreen(this));
    }

    public void startGame() {
        setScreen(new GameScreen(this));
    }

    public void showGameOver(Records records) {
        setScreen(new GameOverScreen(this, records));
    }

    /** Кириллический HUD-шрифт через FreeType (arial.ttf из assets/fonts). */
    private BitmapFont createCyrillicFont() {
        FreeTypeFontGenerator gen = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/arial.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter p =
                new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = 26;
        p.characters = FreeTypeFontGenerator.DEFAULT_CHARS;
        p.characters += "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"
                + "абвгдежзийклмнопрстуфхцчшщъыьэюя" + "Ёё";
        BitmapFont f = gen.generateFont(p);
        gen.dispose();
        return f;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (font != null) {
            font.dispose();
            font = null;
        }
    }
}
