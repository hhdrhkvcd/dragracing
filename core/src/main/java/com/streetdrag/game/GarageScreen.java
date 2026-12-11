package com.streetdrag.game;

import com.badlogic.gdx.Gdx;
import com.streetdrag.game.rendering.PbrVehicleFleetRenderer;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.math.Vector3;

/** 3D garage. The PBR environment is retained when the selected car changes. */
final class GarageScreen extends Base3DScreen {
    private VehicleModel fallbackCar;
    private VehicleSpec spec;
    private final PbrVehicleFleetRenderer pbr;
    private int previewIndex;
    private String message = "";
    private float messageTime;
    private float elapsed;

    GarageScreen(StreetDragGame game) {
        super(game);
        world = null;
        setBackdrop("images/ui/night-garage-backdrop.jpg", true);
        previewIndex = game.profile.selected;
        spec = game.profile.car();
        pbr = new PbrVehicleFleetRenderer(camera);
        pbr.setSkyboxVisible(false);
        selectCurrentCar();

        camera.fieldOfView = 48f;
        camera.position.set(8.4f, 3.1f, .25f);
        camera.lookAt(0f, .9f, 0f);
        camera.far = 100f;
        camera.update();
    }

    private void selectCurrentCar() {
        spec = VehicleSpec.ALL[previewIndex];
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

    @Override public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                Vector3 p3 = new Vector3(sx, sy, 0);
                game.hudViewport.unproject(p3);
                float x = p3.x, y = p3.y;
                if (y > 640f && x < 110f) { game.showMenu(); return true; }
                if (y < 125f) {
                    int section = Math.max(0, Math.min(5, (int)(x / 213.33f)));
                    openSection(section);
                    return true;
                }
                if (y > 250f && y < 510f) {
                    if (x < 170f) nextCar(-1);
                    else if (x > 1090f) nextCar(1);
                    else {
                        game.profile.select(previewIndex);
                        message = "АВТОМОБИЛЬ ВЫБРАН";
                        messageTime = 1.8f;
                    }
                }
                return true;
            }

            @Override public boolean keyDown(int key) {
                if (key == Input.Keys.ESCAPE) game.showMenu();
                if (key == Input.Keys.LEFT) nextCar(-1);
                if (key == Input.Keys.RIGHT) nextCar(1);
                if (key == Input.Keys.T) openTuning();
                if (key == Input.Keys.ENTER) activateCar();
                return true;
            }
        });
    }

    private void nextCar(int amount) {
        int index = previewIndex;
        for (int i = 0; i < VehicleSpec.ALL.length; i++) {
            index = (index + amount + VehicleSpec.ALL.length) % VehicleSpec.ALL.length;
            if (game.profile.isCarOwned(index)) {
                previewIndex = index;
                selectCurrentCar();
                return;
            }
        }
    }

    private void openSection(int section) {
        switch (section) {
            case 0: message = "ТЫ В БОКСЕ"; messageTime = 1.5f; break;
            case 1: game.showMarketCategory(4); break;
            case 2: game.showMarketCategory(5); break;
            case 3: game.showMarketSell(); break;
            case 4: openTuning(); break;
            case 5: game.showDealer(); break;
            default: break;
        }
    }

    private void openTuning() {
        if (!game.profile.isCarOwned(previewIndex)) {
            message = "СНАЧАЛА КУПИ АВТОМОБИЛЬ";
            messageTime = 2f;
            return;
        }
        game.profile.select(previewIndex);
        game.showTuning();
    }

    private void activateCar() {
        if (!game.profile.isCarOwned(previewIndex)) {
            if (!game.profile.purchaseCar(previewIndex)) {
                message = "НЕ ХВАТАЕТ ДЕНЕГ · ₽ " + game.profile.carPrice(previewIndex);
                messageTime = 2.2f;
                return;
            }
            message = "АВТОМОБИЛЬ КУПЛЕН";
            messageTime = 2.2f;
            selectCurrentCar();
            return;
        }
        if (previewIndex != game.profile.selected) {
            game.profile.select(previewIndex);
            message = "АВТОМОБИЛЬ ВЫБРАН";
            messageTime = 2f;
            return;
        }
        game.showRace();
    }

    @Override void renderModels(ModelBatch batch) {
        if (fallbackCar != null) fallbackCar.render(batch, renderEnvironment());
    }

    @Override void renderPbr(float delta) {
        pbr.render(camera, delta);
    }

    @Override public void render(float delta) {
        elapsed += Math.min(delta, .05f);
        float yaw = (float)Math.sin(elapsed * .30f) * 8f;
        pbr.setTransform(spec, 0f, 0f, 0f, yaw);
        if (fallbackCar != null) fallbackCar.setTransform(0f, 0f, 0f, yaw);
        clear(.012f, .018f, .03f);
        renderWorld(delta);
        beginHud();
        panel(0, 0, 1280, 122, new Color(.012f, .022f, .04f, .96f));
        panel(0, 640, 1280, 80, new Color(.10f,.115f,.22f,1));
        button(8, 648, 92, 57, new Color(.72f,.88f,.97f,1));
        panel(24, 486, 365, 205, new Color(.012f, .022f, .04f, .88f));
        for (int i = 0; i < 6; i++) {
            float x = 12f + i * 210f;
            panel(x, 20, 198, 82, i == 0 ? new Color(.18f,.34f,.48f,1) : new Color(.07f,.11f,.18f,1));
            panel(x, 20, 4, 82, i == 0 ? new Color(.78f,.92f,.34f,1) : new Color(.22f,.34f,.48f,1));
        }
        boolean active = previewIndex == game.profile.selected;
        if (messageTime > 0f) panel(820, 160, 430, 44, new Color(.035f,.055f,.10f,.92f));
        beginText();
        text("<", 41, 659, 2.4f, new Color(.055f,.095f,.16f,1));
        text("ГАРАЖ  /  БОКС", 125, 675, 1.7f, Color.WHITE);
        text(spec.name, 45, 625, 1.35f, Color.WHITE);
        float powerMultiplier = active ? game.profile.engineMultiplier() * game.profile.turboMultiplier() : 1f;
        text("МОЩНОСТЬ  " + (int)(spec.powerHp * powerMultiplier) + " Л.С.", 45, 582, 1.15f, Color.CYAN);
        text("КРУТЯЩИЙ МОМЕНТ  " + (int)(spec.torqueNm * powerMultiplier) + " Н·М", 45, 548, 1.05f, Color.LIGHT_GRAY);
        text(spec.awd ? "ПРИВОД  ПОЛНЫЙ" : "ПРИВОД  ЗАДНИЙ", 45, 516, 1.05f, Color.LIGHT_GRAY);
        text("В ГАРАЖЕ", 45, 496, .68f, Color.GREEN);
        text("●  " + String.format("%,d", game.profile.money).replace(',', ' '), 1015, 682, .95f, Color.GREEN);
        text("◆  " + game.profile.premium, 1017, 655, .88f, Color.CYAN);
        String[] sections = {"БОКС", "ДЕТАЛИ", "ЧЕРТЕЖИ", "ИНВЕНТАРЬ", "ТЮНИНГ", "КОЛЛЕКЦИЯ"};
        for (int i = 0; i < sections.length; i++) {
            float x = 12f + i * 210f;
            text(sections[i], x + 24f, 55f, .75f, i == 0 ? Color.WHITE : new Color(.78f,.85f,.94f,1));
        }
        text("АВТОМОБИЛЬ  " + (previewIndex + 1) + " / " + VehicleSpec.ALL.length, 45, 468, .68f, Color.LIGHT_GRAY);
        if (messageTime > 0f) {
            messageTime -= delta;
            text(message, 840, 188, .75f, Color.YELLOW);
        }
        endText();
    }

    @Override public void dispose() {
        pbr.dispose();
        if (fallbackCar != null) fallbackCar.dispose();
        super.dispose();
    }
}
