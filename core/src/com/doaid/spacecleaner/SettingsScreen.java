package com.doaid.spacecleaner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * Экран настроек. Переключатели музыки и звука, кнопка очистки таблицы рекордов,
 * кнопка «Назад» в меню.
 */
public class SettingsScreen extends ScreenAdapter {

    private final SpaceCleaner game;
    private final Stage stage;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final Texture pixel;
    private final Label musicLabel;
    private final Label soundLabel;

    public SettingsScreen(SpaceCleaner game) {
        this.game = game;
        this.font = game.font();
        this.batch = new SpriteBatch();
        this.stage = new Stage(new FitViewport(SpaceCleaner.WORLD_WIDTH, SpaceCleaner.WORLD_HEIGHT), batch);
        this.pixel = makePixelTexture();

        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.WHITE);
        this.musicLabel = new Label("", labelStyle);
        this.soundLabel = new Label("", labelStyle);
        buildUi();
        refreshLabels();
    }

    private Texture makePixelTexture() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    private void refreshLabels() {
        musicLabel.setText("MUSIC: " + (game.isMusicOn() ? "ON" : "OFF"));
        soundLabel.setText("SOUND: " + (game.isSoundOn() ? "ON" : "OFF"));
    }

    private TextButton.TextButtonStyle makeStyle() {
        TextureRegionDrawable up = new TextureRegionDrawable(new TextureRegion(pixel));
        up.tint(new Color(0.20f, 0.45f, 0.80f, 1f));
        TextureRegionDrawable over = new TextureRegionDrawable(new TextureRegion(pixel));
        over.tint(new Color(0.13f, 0.34f, 0.62f, 1f));
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font = font;
        s.fontColor = Color.WHITE;
        s.up = up;
        s.over = over;
        return s;
    }

    private void buildUi() {
        Label.LabelStyle titleStyle = new Label.LabelStyle(font, new Color(0.8f, 0.9f, 1f, 1f));
        Label title = new Label("SETTINGS", titleStyle);
        title.setAlignment(Align.center);

        TextButton.TextButtonStyle style = makeStyle();

        TextButton btnMusic = new TextButton("MUSIC", style);
        btnMusic.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                game.setMusicOn(!game.isMusicOn());
                refreshLabels();
            }
        });

        TextButton btnSound = new TextButton("SOUND", style);
        btnSound.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                game.setSoundOn(!game.isSoundOn());
                refreshLabels();
            }
        });

        TextButton btnClear = new TextButton("CLEAR RECORDS", style);
        btnClear.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                new Records().clear();
            }
        });

        TextButton btnBack = new TextButton("BACK", style);
        btnBack.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) { game.showMenu(); }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(title).padBottom(40f);
        table.row();
        table.add(musicLabel).padBottom(6f);
        table.row();
        table.add(btnMusic).width(240f).height(52f).padBottom(20f);
        table.row();
        table.add(soundLabel).padBottom(6f);
        table.row();
        table.add(btnSound).width(240f).height(52f).padBottom(24f);
        table.row();
        table.add(btnClear).width(240f).height(52f).padBottom(24f);
        table.row();
        table.add(btnBack).width(240f).height(52f);
        stage.addActor(table);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.04f, 0.05f, 0.12f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
        batch.dispose();
        pixel.dispose();
    }
}
