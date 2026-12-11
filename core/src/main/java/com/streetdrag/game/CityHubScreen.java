package com.streetdrag.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.math.Vector2;

/** Android city-services map inspired by the supplied in-game map reference. */
final class CityHubScreen extends Base3DScreen {
    private static final String[] TITLES = {
        "МАСТЕРСКАЯ", "РЫНОК", "АВТОМОЙКА", "РЫНОК ВИНИЛОВ",
        "ГАИ", "ТУРНИРНЫЙ\nАВТОСАЛОН", "АВТОСАЛОН", "АВТОСЕРВИС",
        "СКУПЩИК", "ЭКСКЛЮЗИВНЫЙ\nАВТОСАЛОН", "ПОКРАСКА", "КОНФИГУРАТОР"
    };
    private static final String[] SUBTITLES = {
        "Улучшение автомобиля", "Покупка и продажа деталей", "Помыть автомобиль", "Цвета и стиль",
        "Номера и документы", "Особые автомобили", "Покупка автомобилей", "Свап и настройка двигателя",
        "Продажа автомобилей", "Редкие автомобили", "Покраска кузова", "Подбор комплектации"
    };
    private static final String[] ICONS = {"W", "₽", "A", "V", "#", "T", "A", "S", "₽", "E", "P", "C"};
    private static final Color[] TINTS = {
        new Color(.47f,.61f,.20f,1), new Color(.49f,.36f,.69f,1), new Color(.24f,.55f,.72f,1), new Color(.46f,.34f,.68f,1),
        new Color(.73f,.58f,.20f,1), new Color(.70f,.30f,.24f,1), new Color(.42f,.33f,.65f,1), new Color(.72f,.32f,.24f,1),
        new Color(.20f,.46f,.63f,1), new Color(.14f,.55f,.51f,1), new Color(.20f,.49f,.66f,1), new Color(.50f,.59f,.22f,1)
    };
    private String notice = "";
    private float noticeTimer;

    CityHubScreen(StreetDragGame game) {
        super(game);
        world = null;
    }

    @Override public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                Vector2 p = touch(sx, sy);
                if (p.y >= 640f) {
                    if (p.x < 125f) game.showDashboard();
                    else if (p.x > 1180f) showNotice("Премиум-валюта доступна в офлайн-наградах");
                    return true;
                }
                for (int i = 0; i < TITLES.length; i++) {
                    float x = 49f + (i % 4) * 306f;
                    float y = 500f - (i / 4) * 184f;
                    if (hit(p.x, p.y, x, y, 274f, 98f)) {
                        openLocation(i);
                        return true;
                    }
                }
                // The night-race button keeps racing one tap away from the hub.
                if (p.y < 108f && p.x > 465f && p.x < 815f) game.showRace();
                return true;
            }

            @Override public boolean keyDown(int key) {
                if (key == Input.Keys.ESCAPE || key == Input.Keys.BACK) game.showDashboard();
                return true;
            }
        });
    }

    private void openLocation(int index) {
        switch (index) {
            case 0: case 7: game.showTuning(); break;
            case 1: game.showMarket(); break;
            case 2: case 3: case 10: case 11: game.showGarage(); break;
            case 6: case 9: game.showDealer(); break;
            case 4: game.showMarket(); break;
            case 5: game.showCareer(); break;
            case 8: game.showMarketSell(); break;
            default: showNotice("Сервис скоро откроется");
        }
    }

    private void showNotice(String value) { notice = value; noticeTimer = 2.2f; }

    @Override void renderModels(ModelBatch batch) { }

    @Override public void render(float delta) {
        clear(.045f, .061f, .12f);
        beginHud();
        panel(0, 0, 1280, 720, new Color(.055f,.072f,.145f,1));
        // Subtle city-grid lines behind the service nodes.
        game.uiShapes.begin(ShapeRenderer.ShapeType.Line);
        game.uiShapes.setColor(.27f,.32f,.53f,.20f);
        for (int i = 0; i < 16; i++) {
            float x = i * 94f - 40f;
            game.uiShapes.line(x, 85f, x + 250f, 640f);
            game.uiShapes.line(x + 120f, 80f, x + 30f, 640f);
        }
        for (int row = 0; row < 4; row++) {
            float y = 135f + row * 136f;
            game.uiShapes.line(0f, y, 1280f, y + 44f);
        }
        game.uiShapes.end();
        // Header bar, wallet, and map viewport rail.
        panel(0, 640, 1280, 80, new Color(.10f,.115f,.22f,1));
        panel(0, 637, 1280, 3, new Color(.03f,.045f,.09f,1));
        button(8, 648, 92, 57, new Color(.72f,.88f,.97f,1));
        button(1217, 648, 54, 57, new Color(.92f,.31f,.20f,1));
        panel(1248, 185, 27, 405, new Color(.035f,.05f,.10f,.78f));
        panel(1258, 530, 8, 4, new Color(.68f,.73f,.88f,.75f));
        panel(1258, 392, 8, 4, new Color(.68f,.73f,.88f,.75f));
        panel(1258, 254, 8, 4, new Color(.68f,.73f,.88f,.75f));

        // Location cards with connector pins, arranged as the reference's four-by-three map.
        for (int i = 0; i < TITLES.length; i++) {
            float x = 49f + (i % 4) * 306f;
            float y = 500f - (i / 4) * 184f;
            Color tint = TINTS[i];
            panel(x, y + 20, 274, 70, tint);
            panel(x + 3, y + 23, 268, 64, new Color(tint.r * .73f, tint.g * .73f, tint.b * .73f, .95f));
            panel(x + 7, y + 28, 150, 30, new Color(.78f,.88f,.95f,1));
            panel(x + 8, y + 4, 237, 20, new Color(.035f,.055f,.13f,.82f));
            panel(x + 193, y + 12, 67, 68, new Color(.16f,.20f,.36f,.88f));
            panel(x + 195, y + 14, 63, 64, tint);
            panel(x + 127, y - 3, 20, 3, new Color(.75f,.66f,.44f,.72f));
        }

        // A quick-race chip keeps the core gameplay one tap away.
        panel(500, 20, 280, 46, new Color(.12f,.19f,.32f,.96f));
        panel(500, 20, 4, 46, new Color(.80f,.95f,.25f,1));
        if (noticeTimer > 0f) {
            noticeTimer -= delta;
            panel(390, 86, 500, 45, new Color(.07f,.10f,.18f,.97f));
        }

        beginText();
        text("<", 41, 659, 2.4f, new Color(.055f,.095f,.16f,1));
        text("●  " + String.format("%,d", game.profile.money).replace(',', ' '), 1015, 682, .95f, new Color(.94f,.88f,.72f,1));
        text("◆  " + game.profile.premium, 1017, 655, .88f, new Color(.52f,.84f,.52f,1));
        text("+", 1231, 655, 1.8f, Color.WHITE);
        for (int i = 0; i < TITLES.length; i++) {
            float x = 49f + (i % 4) * 306f;
            float y = 500f - (i / 4) * 184f;
            text(TITLES[i], x + 13, y + (TITLES[i].indexOf('\n') >= 0 ? 46f : 37f), .67f, new Color(.055f,.09f,.15f,1));
            text(SUBTITLES[i], x + 15, y + 9, .57f, new Color(.63f,.72f,.86f,1));
            text(ICONS[i], x + 215, y + 30, 1.55f, Color.WHITE);
            text("↓", x + 128, y - 13, .80f, new Color(.90f,.81f,.60f,1));
        }
        text("НОЧНОЙ ЗАЕЗД   >", 528, 36, .86f, new Color(.90f,.95f,1f,1));
        if (noticeTimer > 0f) text(notice, 410, 101, .75f, Color.WHITE);
        endText();
    }
}
