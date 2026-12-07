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
 * Главное меню. Статичный фон, кнопки: Start, Settings, Exit.
 */
public class MainMenuScreen extends ScreenAdapter {

    private final SpaceCleaner game;
    private final Stage stage;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final Texture pixel;

    public MainMenuScreen(SpaceCleaner game) {
        this.game = game;
        this.font = game.font();
        this.batch = new SpriteBatch();
        this.stage = new Stage(new FitViewport(SpaceCleaner.WORLD_WIDTH, SpaceCleaner.WORLD_HEIGHT), batch);
        this.pixel = makePixelTexture();
        buildUi();
    }

    private Texture makePixelTexture() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    private void buildUi() {
        Label.LabelStyle titleStyle = new Label.LabelStyle(font, Color.WHITE);
        Label title = new Label("SPACE CLEANER", titleStyle);
        title.setAlignment(Align.center);

        Label.LabelStyle subStyle = new Label.LabelStyle(font, new Color(0.8f, 0.9f, 1f, 1f));
        Label sub = new Label("Убирай космический мусор!", subStyle);
        sub.setAlignment(Align.center);

        TextureRegionDrawable up = new TextureRegionDrawable(new TextureRegion(pixel));
        up.tint(new Color(0.20f, 0.45f, 0.80f, 1f));
        TextureRegionDrawable over = new TextureRegionDrawable(new TextureRegion(pixel));
        over.tint(new Color(0.13f, 0.34f, 0.62f, 1f));

        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = Color.WHITE;
        style.up = up;
        style.over = over;

        TextButton btnStart = new TextButton("START", style);
        btnStart.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) { game.startGame(); }
        });

        TextButton btnSettings = new TextButton("SETTINGS", style);
        btnSettings.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) { game.showSettings(); }
        });

        TextButton btnExit = new TextButton("EXIT", style);
        btnExit.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) { Gdx.app.exit(); }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(title).padBottom(6f);
        table.row();
        table.add(sub).padBottom(50f);
        table.row();
        table.add(btnStart).width(240f).height(56f).padBottom(16f);
        table.row();
        table.add(btnSettings).width(240f).height(56f).padBottom(16f);
        table.row();
        table.add(btnExit).width(240f).height(56f);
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
