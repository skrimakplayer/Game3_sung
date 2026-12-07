package com.doaid.spacecleaner;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * Игровой экран «Space Cleaner». Корабль перемещается свайпом по нижней половине экрана,
 * автоматически стреляет пулями вверх, сбивает падающий сверху космический мусор
 * (Box2D-физика). 3 жизни; при касании мусора отнимается жизнь и мусор исчезает;
 * при 0 жизней — конец игры и показ таблицы рекордов.
 */
public class GameScreen extends ScreenAdapter implements InputProcessor {

    private final SpaceCleaner game;
    private final Assets assets;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final Stage ui;

    // Box2D.
    private final World world;
    private Body shipBody;
    private final Array<Body> debrisBodies = new Array<Body>();
    private final Array<Body> bulletBodies = new Array<Body>();

    // Игровое состояние.
    private final Rectangle shipBounds = new Rectangle();
    private int lives = 3;
    private int score;
    private boolean paused;
    private boolean gameOver;
    private float time;

    // Cвайп-управление.
    private Vector2 dragStart;
    private float shipX;
    private float shipY;
    private float shipTargetX;
    private float shipTargetY;

    // Стрельба.
    private float shootTimer;
    private static final float SHOOT_INTERVAL = 0.4f;

    // Мусор.
    private float spawnTimer;
    private float spawnInterval = 1.4f;
    private static final float MIN_SPAWN = 0.5f;

    private Records records;

    public GameScreen(SpaceCleaner game) {
        this.game = game;
        this.assets = new Assets();
        assets.loadTextures();
        assets.loadAudio();
        this.font = game.font();
        this.batch = new SpriteBatch();
        this.ui = new Stage(new FitViewport(SpaceCleaner.WORLD_WIDTH, SpaceCleaner.WORLD_HEIGHT), batch);

        this.world = new World(new Vector2(0, 0), true);
        Box2D.init();
        createShip();
        setupContacts();

        this.records = new Records();
        if (game.isMusicOn()) assets.music.play();

        shipX = SpaceCleaner.WORLD_WIDTH / 2f;
        shipY = SpaceCleaner.WORLD_HEIGHT * 0.22f;
        shipTargetX = shipX;
        shipTargetY = shipY;
        dragStart = new Vector2(0, 0);

        buildPauseUi();
    }

    private void createShip() {
        BodyDef bd = new BodyDef();
        bd.type = BodyDef.BodyType.DynamicBody;
        bd.position.set(shipX, shipY);
        shipBody = world.createBody(bd);
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(18f / SpaceCleaner.WORLD_WIDTH, 18f / SpaceCleaner.WORLD_HEIGHT);
        shipBody.createFixture(shape, 1f);
        shape.dispose();
    }

    private void setupContacts() {
        world.setContactListener(new ContactListener() {
            @Override public void beginContact(Contact contact) { onContact(contact); }
            @Override public void endContact(Contact contact) {}
            @Override public void preSolve(Contact contact, Manifold oldManifold) {}
            @Override public void postSolve(Contact contact, ContactImpulse impulse) {}
        });
    }

    // Упрощённая логика столкновений: раз в кадр проверяем пересечения AABB
    // вместо ContactListener, чтобы игра была предсказуемой и не «теряла» события.
    private void checkCollisions() {
        Rectangle ship = shipBounds;
        for (int i = 0; i < debrisBodies.size; i++) {
            Body d = debrisBodies.get(i);
            Rectangle dr = bodyBounds(d, assets.debris.getWidth(), assets.debris.getHeight());
            if (ship.overlaps(dr)) {
                destroyDebris(i);
                if (game.isSoundOn()) assets.boom.play();
                lives--;
                if (lives <= 0) { gameOver = true; break; }
                i--;
            }
        }
        if (gameOver) return;
        for (int i = 0; i < bulletBodies.size; i++) {
            Body b = bulletBodies.get(i);
            Rectangle br = bodyBounds(b, assets.bullet.getWidth(), assets.bullet.getHeight());
            for (int j = 0; j < debrisBodies.size; j++) {
                Body d = debrisBodies.get(j);
                Rectangle dr = bodyBounds(d, assets.debris.getWidth(), assets.debris.getHeight());
                if (br.overlaps(dr)) {
                    destroyBullet(i);
                    destroyDebris(j);
                    if (game.isSoundOn()) assets.boom.play();
                    score += 10;
                    i--;
                    break;
                }
            }
        }
    }

    private Rectangle bodyBounds(Body b, float w, float h) {
        return new Rectangle(b.getPosition().x - w / 2f,
                b.getPosition().y - h / 2f, w, h);
    }

    private void onContact(Contact contact) {
        // Резервный метод; фактически используем AABB-проверку в checkCollisions.
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputMultiplexer(ui, this));
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        dragStart.set(screenX, screenY);
        return true;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        // Свайп: двигаем цель корабля вслед за пальцем (в пределах нижней половины).
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        // Свайп завершён — перемещаем корабль к точке.
        float py = MathUtils.clamp(screenY, 0, SpaceCleaner.WORLD_HEIGHT * 0.5f);
        // Переводим экранные координаты в мировые (viewport).
        Vector2 v = ui.getViewport().unproject(new Vector2(screenX, screenY));
        shipTargetX = MathUtils.clamp(v.x, 40f, SpaceCleaner.WORLD_WIDTH - 40f);
        shipTargetY = MathUtils.clamp(v.y, 60f, SpaceCleaner.WORLD_HEIGHT * 0.45f);
        return true;
    }

    @Override public boolean keyDown(int keycode) { return false; }
    @Override public boolean keyUp(int keycode) { if (keycode == Input.Keys.ESCAPE) { paused = !paused; return true; } return false; }
    @Override public boolean keyTyped(char character) { return false; }
    @Override public boolean mouseMoved(int screenX, int screenY) { return false; }
    @Override public boolean scrolled(float amountX, float amountY) { return false; }
    @Override public boolean touchCancelled(int screenX, int screenY, int pointer, int button) { return false; }

    private void buildPauseUi() {
        Table table = new Table();
        table.setFillParent(true);
        table.center();
        Label.LabelStyle style = new Label.LabelStyle(font, com.badlogic.gdx.graphics.Color.WHITE);
        Label title = new Label("ПАУЗА", style);
        table.add(title);
        ui.addActor(table);
    }

    @Override
    public void render(float delta) {
        delta = Math.min(delta, 1f / 30f);
        time += delta;

        Gdx.gl.glClearColor(0.03f, 0.04f, 0.10f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (!gameOver) {
            if (!paused) {
                update(delta);
            }
        } else {
            // Конец игры — показ таблицы рекордов переходит к GameOverScreen через game.
            // Здесь просто останавливаем мир.
            gameOverScreen();
        }

        drawBackground();
        drawWorld();
        drawHud();
    }

    private void update(float delta) {
        // Движение корабля к цели (плавно).
        shipX += (shipTargetX - shipX) * Math.min(1f, delta * 8f);
        shipY += (shipTargetY - shipY) * Math.min(1f, delta * 8f);
        shipBody.setTransform(shipX, shipY, 0f);
        shipBounds.set(shipX - 18f, shipY - 18f, 36f, 36f);

        // Стрельба (авто).
        shootTimer += delta;
        if (shootTimer >= SHOOT_INTERVAL) {
            shootTimer = 0f;
            spawnBullet();
        }

        // Появление мусора (интервал уменьшается со временем).
        spawnTimer += delta;
        spawnInterval = Math.max(MIN_SPAWN, 1.4f - time * 0.02f);
        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0f;
            spawnDebris();
        }

        // Физика.
        world.step(delta, 6, 2);

        // Движение мусора вниз (прямолинейно).
        for (int i = 0; i < debrisBodies.size; i++) {
            Body d = debrisBodies.get(i);
            d.setLinearVelocity(new Vector2(0, -spawnSpeed()));
            if (d.getPosition().y < -20f) {
                destroyDebris(i);
                i--;
            }
        }
        // Пули вверх.
        for (int i = 0; i < bulletBodies.size; i++) {
            Body b = bulletBodies.get(i);
            b.setLinearVelocity(new Vector2(0, 400f));
            if (b.getPosition().y > SpaceCleaner.WORLD_HEIGHT + 20f) {
                destroyBullet(i);
                i--;
            }
        }

        checkCollisions();
    }

    private float spawnSpeed() {
        return 120f + time * 6f;
    }

    private void spawnBullet() {
        BodyDef bd = new BodyDef();
        bd.type = BodyDef.BodyType.DynamicBody;
        bd.position.set(shipX, shipY + 30f);
        Body body = world.createBody(bd);
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(6f / SpaceCleaner.WORLD_WIDTH, 12f / SpaceCleaner.WORLD_HEIGHT);
        body.createFixture(shape, 1f);
        shape.dispose();
        bulletBodies.add(body);
        if (game.isSoundOn()) assets.shot.play();
    }

    private void spawnDebris() {
        BodyDef bd = new BodyDef();
        bd.type = BodyDef.BodyType.DynamicBody;
        bd.position.set(MathUtils.random(30f, SpaceCleaner.WORLD_WIDTH - 30f), SpaceCleaner.WORLD_HEIGHT + 20f);
        Body body = world.createBody(bd);
        PolygonShape shape = new PolygonShape();
        shape.setAsBox(20f / SpaceCleaner.WORLD_WIDTH, 20f / SpaceCleaner.WORLD_HEIGHT);
        body.createFixture(shape, 1f);
        shape.dispose();
        debrisBodies.add(body);
    }

    private void destroyDebris(int i) {
        world.destroyBody(debrisBodies.get(i));
        debrisBodies.removeIndex(i);
    }

    private void destroyBullet(int i) {
        world.destroyBody(bulletBodies.get(i));
        bulletBodies.removeIndex(i);
    }

    private void gameOverScreen() {
        if (!gameOver) return;
        // Отдаём таблицу рекордов на экран рекордов (передаём через game).
        game.showGameOver(records);
        gameOver = false; // avoid loop
    }

    private void drawBackground() {
        batch.begin();
        batch.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        batch.draw(assets.bgBack, 0, 0, SpaceCleaner.WORLD_WIDTH, SpaceCleaner.WORLD_HEIGHT);
        // Параллакс-звёзды.
        for (int i = 0; i < 20; i++) {
            float x = (i * 53f + time * 15f) % SpaceCleaner.WORLD_WIDTH;
            float y = SpaceCleaner.WORLD_HEIGHT - ((i * 41f + time * 60f) % SpaceCleaner.WORLD_HEIGHT);
            batch.draw(assets.bgCloud, x, y, 12f, 12f);
        }
        batch.end();
    }

    private void drawWorld() {
        batch.begin();
        // Корабль.
        batch.draw(assets.ship, shipBounds.x, shipBounds.y, 36f, 36f);
        // Мусор.
        for (Body d : debrisBodies) {
            batch.draw(assets.debris, d.getPosition().x - 20f, d.getPosition().y - 20f, 40f, 40f);
        }
        // Пули.
        for (Body b : bulletBodies) {
            batch.draw(assets.bullet, b.getPosition().x - 6f, b.getPosition().y - 12f, 12f, 24f);
        }
        batch.end();
    }

    private void drawHud() {
        ui.act(Gdx.graphics.getDeltaTime());
        ui.draw();
        batch.begin();
        font.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        font.draw(batch, "Lives: " + lives, 20f, SpaceCleaner.WORLD_HEIGHT - 20f);
        font.draw(batch, "Score: " + score, SpaceCleaner.WORLD_WIDTH - 140f, SpaceCleaner.WORLD_HEIGHT - 20f);
        if (paused) {
            font.draw(batch, "PAUSE — Esc", SpaceCleaner.WORLD_WIDTH / 2f - 80f, SpaceCleaner.WORLD_HEIGHT / 2f);
        }
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        ui.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        ui.dispose();
        batch.dispose();
        world.dispose();
        assets.dispose();
    }
}
