package com.streetdrag.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.math.Vector3;
import com.streetdrag.game.rendering.PbrVehicleFleetRenderer;

/** Night-garage front end: car, live stats, quick tuning and race navigation. */
final class MainMenuScreen extends Base3DScreen {
    private static final Color HEADER = new Color(.045f,.065f,.105f,.94f);
    private static final Color BLUE = new Color(.08f,.22f,.39f,.98f);
    private static final Color BLUE_DARK = new Color(.055f,.11f,.21f,.98f);
    private static final Color GREEN = new Color(.035f,.36f,.20f,.98f);
    private static final Color WHITE = new Color(.91f,.94f,.99f,1f);
    private static final Color MUTED = new Color(.66f,.73f,.83f,1f);
    private static final Color CYAN = new Color(.30f,.88f,.94f,1f);
    private static final Color GOLD = new Color(.96f,.78f,.35f,1f);
    private static final Color SHADOW = new Color(.008f,.014f,.025f,.88f);
    private static final Color HEADER_EDGE = new Color(.30f,.49f,.63f,.38f);
    private static final Color HUD_PANEL = new Color(.012f,.022f,.04f,.84f);
    private static final Color DISTANCE_PANEL = new Color(.025f,.05f,.09f,.78f);
    private static final Color DISTANCE_EDGE = new Color(.28f,.60f,.75f,.75f);
    private static final Color BUTTON_ACCENT = new Color(.70f,.90f,1f,.70f);
    private static final Color ARROW_PANEL = new Color(.02f,.035f,.065f,.62f);
    private static final Color SOFT_WHITE = new Color(.83f,.90f,.97f,1f);
    private static final Color RACE_CAPTION = new Color(.77f,.92f,.81f,1f);
    private static final Color BOTTOM_RAIL = new Color(.008f,.013f,.026f,.94f);
    private static final Color ARROW_MARK = new Color(.72f,.88f,.96f,.82f);
    private static final Color MICRO_LINE = new Color(1f,1f,1f,.20f);
    private static final Color BACK_ARROW = new Color(.10f,.17f,.28f,1f);
    private final Color scratchHighlight = new Color();
    private VehicleSpec spec;
    private final PbrVehicleFleetRenderer pbr;
    private final Texture garageBackground;
    private VehicleModel fallbackCar;
    private float elapsed;
    private float messageTime;
    private String message = "";

    MainMenuScreen(StreetDragGame game) {
        super(game);
        world = null;
        garageBackground = new Texture(Gdx.files.internal("images/ui/night-garage-backdrop.jpg"));
        garageBackground.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        spec = game.profile.car();
        pbr = new PbrVehicleFleetRenderer(camera);
        pbr.setSkyboxVisible(false);
        selectCar();
        camera.fieldOfView = 48f;
        camera.position.set(8.4f, 3.1f, .25f);
        camera.lookAt(0f, .9f, 0f);
        camera.far = 110f;
        camera.update();
    }

    @Override public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                Vector3 p = new Vector3(sx, sy, 0f);
                game.hudViewport.unproject(p);
                float x = p.x, y = p.y;
                if (y >= 640f && x < 116f) {
                    game.showMenu();
                    return true;
                }
                if (y < 160f) {
                    if (x < 426f) game.showDealer();
                    else if (x < 853f) game.showTuning();
                    else game.showRace();
                    return true;
                }
                if (y >= 580f && x > 470f && x < 865f) {
                    game.profile.toggleRaceDistance();
                    return true;
                }
                if (y > 245f && y < 510f) {
                    if (x < 160f) changeCar(-1);
                    else if (x > 1120f) changeCar(1);
                    else if (x > 470f && x < 865f) game.profile.toggleRaceDistance();
                }
                return true;
            }

            @Override public boolean keyDown(int key) {
                if (key == Input.Keys.ESCAPE || key == Input.Keys.BACK) game.showMenu();
                if (key == Input.Keys.ENTER || key == Input.Keys.SPACE) game.showRace();
                if (key == Input.Keys.G) game.showGarage();
                if (key == Input.Keys.T) game.showTuning();
                if (key == Input.Keys.K) game.showCareer();
                if (key == Input.Keys.D) game.profile.toggleRaceDistance();
                if (key == Input.Keys.LEFT) changeCar(-1);
                if (key == Input.Keys.RIGHT) changeCar(1);
                return true;
            }
        });
    }

    private void changeCar(int direction) {
        game.profile.select(game.profile.nextOwnedCar(direction));
        selectCar();
    }

    private void selectCar() {
        spec = game.profile.car();
        pbr.setActiveVehicle(spec);
        if (fallbackCar != null) {
            fallbackCar.dispose();
            fallbackCar = null;
        }
        if (!pbr.hasModel(spec)) {
            fallbackCar = new VehicleModel(spec);
            fallbackCar.setTransform(0f, 0f, 0f, 0f);
        }
        pbr.setTransform(spec, 0f, 0f, 0f, 0f);
    }

    @Override void renderModels(ModelBatch batch) {
        if (fallbackCar != null) fallbackCar.render(batch, renderEnvironment());
    }

    @Override void renderPbr(float delta) { pbr.render(camera, delta); }

    @Override public void render(float delta) {
        float frame = Math.min(delta, .05f);
        elapsed += frame;
        float yaw = (float)Math.sin(elapsed * .32f) * 7f;
        pbr.setTransform(spec, 0f, 0f, 0f, yaw);
        if (fallbackCar != null) fallbackCar.setTransform(0f, 0f, 0f, yaw);

        clear(.008f, .014f, .027f);
        drawGarageBackground();
        renderWorld(frame);
        beginHud();
        drawGarageHud();
        drawGarageText(frame);
    }

    private void drawGarageBackground() {
        beginHud();
        game.uiBatch.begin();
        game.uiBatch.setColor(Color.WHITE);
        game.uiBatch.draw(garageBackground, 0f, 0f, 1280f, 720f);
        game.uiBatch.end();

        // Contact shadow and animated floor rings sit behind the 3D car.
        game.uiShapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.uiShapes.setColor(.005f,.012f,.024f,.52f);
        game.uiShapes.ellipse(470f, 239f, 340f, 62f);
        game.uiShapes.setColor(.06f,.21f,.34f,.13f);
        game.uiShapes.ellipse(500f, 251f, 280f, 38f);
        game.uiShapes.end();
        float pulse = .5f + .5f * (float)Math.sin(elapsed * 2.3f);
        game.uiShapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Line);
        game.uiShapes.setColor(.26f,.70f,1f,.18f + pulse*.12f);
        game.uiShapes.ellipse(465f, 244f, 350f + pulse*8f, 47f + pulse*3f);
        game.uiShapes.setColor(.98f,.52f,.20f,.11f + pulse*.08f);
        game.uiShapes.ellipse(510f, 248f, 260f, 31f);
        game.uiShapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
    }

    private void drawGarageHud() {
        // A deep lower rail and slim header frame the 3D car without covering it.
        panel(0, 0, 1280, 178, BOTTOM_RAIL);
        panel(0, 175, 1280, 3, HEADER_EDGE);
        panel(0, 640, 1280, 80, HEADER);
        panel(0, 638, 1280, 2, HEADER_EDGE);
        button(12, 650, 94, 54, SOFT_WHITE);

        // Glass stats card sits in the upper-left, like the garage reference.
        panel(30, 401, 420, 230, HUD_PANEL);
        panel(30, 401, 4, 230, CYAN);
        panel(433, 588, 414, 57, DISTANCE_PANEL);
        panel(433, 588, 414, 2, DISTANCE_EDGE);

        float pulse = .5f + .5f * (float)Math.sin(elapsed * 2.3f);
        drawActionButton(22, 25, 397, 117, BLUE, 0f);
        drawActionButton(441, 25, 397, 117, BLUE_DARK, .3f);
        drawActionButton(860, 25, 398, 117, GREEN, .6f + pulse * .15f);

        panel(22, 315, 68, 84, ARROW_PANEL);
        panel(1190, 315, 68, 84, ARROW_PANEL);
        panel(50, 339, 4, 34, ARROW_MARK);
        panel(1208, 339, 4, 34, ARROW_MARK);
    }

    private void drawActionButton(float x, float y, float w, float h, Color color, float glow) {
        panel(x + 3f, y - 4f, w, h, SHADOW);
        panel(x, y, w, h, color);
        scratchHighlight.set(.92f,.96f,1f,.30f + glow*.20f);
        panel(x, y + h - 3f, w, 3f, scratchHighlight);
        panel(x, y, 5f, h, BUTTON_ACCENT);
        panel(x + w - 32f, y + h - 27f, 18f, 2f, MICRO_LINE);
    }

    private void drawGarageText(float delta) {
        if (messageTime > 0f) messageTime -= delta;
        beginText();
        text("ГОРОД", 20, 667, .53f, BACK_ARROW);
        text("←", 49, 655, 1.25f, BACK_ARROW);
        text("STREET DRAG  /  3D GARAGE", 128, 689, 1.12f, WHITE);
        text(spec.name, 130, 660, .86f, CYAN);
        text("₽ " + String.format("%,d", game.profile.money).replace(',', ' '), 1014, 687, .93f, GOLD);
        text("◆ " + game.profile.premium, 1016, 657, .80f, CYAN);

        float power = spec.powerHp * game.profile.engineMultiplier() * game.profile.turboMultiplier();
        float torque = spec.torqueNm * game.profile.engineMultiplier() * game.profile.turboMultiplier();
        text("ТЕКУЩИЙ АВТОМОБИЛЬ", 45, 606, .66f, GOLD);
        text(spec.name, 45, 573, .93f, WHITE);
        text("МОЩНОСТЬ", 45, 538, .62f, MUTED);
        text((int)power + " Л.С.", 45, 506, 1.02f, CYAN);
        text("КРУТЯЩИЙ МОМЕНТ", 230, 538, .60f, MUTED);
        text((int)torque + " Н·М", 230, 506, .94f, WHITE);
        text("ПРИВОД  " + (spec.awd ? "AWD" : "RWD"), 45, 457, .70f, WHITE);
        text("ПОБЕДЫ  " + game.profile.careerWins, 230, 457, .70f, GOLD);
        text("ДИСТАНЦИЯ  " + game.profile.raceDistance + " М  ↓", 486, 630, .75f, WHITE);

        text("МАШИНЫ  >", 60, 81, 1.1f, WHITE);
        text("АВТОСАЛОН И КОЛЛЕКЦИЯ", 59, 51, .62f, MUTED);
        text("ТЮНИНГ", 580, 81, 1.1f, WHITE);
        text("НАСТРОЙ МОЩНОСТЬ И ПОДВЕСКУ", 478, 51, .60f, MUTED);
        text("СТАРТ ЗАЕЗДА  >", 946, 81, 1.1f, WHITE);
        text("402 / 804 М  •  БЫСТРАЯ ГОНКА", 936, 51, .60f, RACE_CAPTION);
        text("←", 42, 364, 1.8f, WHITE);
        text("→", 1213, 364, 1.8f, WHITE);
        text("АВТОМОБИЛЬ  " + (game.profile.selected + 1) + " / " + VehicleSpec.ALL.length, 534, 198, .66f, MUTED);
        if (messageTime > 0f) text(message, 475, 568, .75f, GOLD);
        endText();
    }

    @Override public void dispose() {
        pbr.dispose();
        garageBackground.dispose();
        if (fallbackCar != null) fallbackCar.dispose();
        super.dispose();
    }
}
