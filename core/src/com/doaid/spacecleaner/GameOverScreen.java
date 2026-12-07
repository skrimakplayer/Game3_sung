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
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * Экран проигрыша: показывает счёт и топ-5 таблицы рекордов.
 * Кнопки: «Играть снова» и «В меню».
 */
public class GameOverScreen extends ScreenAdapter {

    private final SpaceCleaner game;
    private final Stage stage;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final Texture pixel;

    public GameOverScreen(SpaceCleaner game, Records records) {
        this.game = game;
        this.font = game.font();
        this.batch = new SpriteBatch();
        this.stage = new Stage(new FitViewport(SpaceCleaner.WORLD_WIDTH, SpaceCleaner.WORLD_HEIGHT), batch);
        this.pixel = makePixelTexture();
        buildUi(records);
    }

    private Texture makePixelTexture() {
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();
        return tex;
    }

    private void buildUi(Records records) {
        Label.LabelStyle titleStyle = new Label.LabelStyle(font, Color.WHITE);
        Label title = new Label("GAME OVER", titleStyle);
        title.setAlignment(Align.center);

        // Таблица рекордов.
        StringBuilder sb = new StringBuilder();
        sb.append("Топ результатов:\n");
        Array<Integer> list = records.list();
        if (list.size == 0) {
            sb.append("—\n");
        } else {
            for (int i = 0; i < list.size && i < 5; i++) {
                sb.append((i + 1)).append(". ").append(list.get(i)).append("\n");
            }
        }
        Label.LabelStyle recStyle = new Label.LabelStyle(font, new Color(0.9f, 0.95f, 1f, 1f));
        Label recs = new Label(sb.toString(), recStyle);
        recs.setAlignment(Align.left);

        TextureRegionDrawable up = new TextureRegionDrawable(new TextureRegion(pixel));
        up.tint(new Color(0.20f, 0.45f, 0.80f, 1f));
        TextureRegionDrawable over = new TextureRegionDrawable(new TextureRegion(pixel));
        over.tint(new Color(0.13f, 0.34f, 0.62f, 1f));
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = font;
        style.fontColor = Color.WHITE;
        style.up = up;
        style.over = over;

        TextButton btnAgain = new TextButton("ИГРАТЬ СНОВА", style);
        btnAgain.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) { game.startGame(); }
        });
        TextButton btnMenu = new TextButton("В МЕНЮ", style);
        btnMenu.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) { game.showMenu(); }
        });

        Table table = new Table();
        table.setFillParent(true);
        table.center();
        table.add(title).padBottom(20f);
        table.row();
        table.add(recs).padBottom(30f);
        table.row();
        table.add(btnAgain).width(240f).height(52f).padBottom(14f);
        table.row();
        table.add(btnMenu).width(240f).height(52f);
        stage.addActor(table);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.03f, 0.04f, 0.10f, 1f);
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
