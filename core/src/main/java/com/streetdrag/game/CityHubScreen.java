package com.streetdrag.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.math.Vector2;

/** Service map laid out to match the supplied StreetDrag city-services reference. */
final class CityHubScreen extends Base3DScreen {
    private static final String[] TITLES = {
        "МАСТЕРСКАЯ", "РЫНОК", "АВТОМОЙКА", "РЫНОК ВИНИЛОВ",
        "ГАИ", "ТУРНИРНЫЙ\nАВТОСАЛОН", "АВТОСАЛОН", "АВТОСЕРВИС",
        "СКУПЩИК", "ЭКСКЛЮЗИВНЫЙ\nАВТОСАЛОН", "ПОКРАСКА", "КОНФИГУРАТОР"
    };
    private static final String[] SUBTITLES = {
        "Создание и улучшение", "Покупка и продажа", "Помыть автомобиль", "Покраски игроков",
        "Номера и документы", "Особые автомобили", "Покупка автомобилей", "Свап двигателя",
        "Продажа автомобилей", "Редкие автомобили", "Покраска авто", "Подбор комплектации"
    };
    private static final Color[] TINTS = {
        new Color(.48f,.61f,.20f,1), new Color(.47f,.35f,.66f,1), new Color(.28f,.57f,.72f,1), new Color(.45f,.34f,.66f,1),
        new Color(.76f,.62f,.22f,1), new Color(.73f,.34f,.25f,1), new Color(.47f,.37f,.70f,1), new Color(.78f,.36f,.27f,1),
        new Color(.28f,.51f,.68f,1), new Color(.16f,.57f,.54f,1), new Color(.27f,.52f,.68f,1), new Color(.54f,.62f,.25f,1)
    };
    private static final float[] CARD_X = {48f, 350f, 652f, 954f};
    private static final float[] CARD_Y = {477f, 292f, 107f};
    private static final Color PALE = new Color(.80f,.89f,.96f,1f);
    private static final Color CARD_SHADOW = new Color(.045f,.065f,.15f,.78f);
    private static final Color ICON_BACK = new Color(.10f,.14f,.28f,.91f);
    private static final Color PIN_CONNECTOR = new Color(.80f,.74f,.61f,.78f);
    private static final Color MAP_VIGNETTE = new Color(.025f,.04f,.12f,.38f);
    private static final Color MAP_BOTTOM_GLOW = new Color(.25f,.40f,.72f,.34f);
    private static final Color HEADER_TITLE = new Color(.81f,.87f,.96f,1f);
    private static final Color MONEY_TEXT = new Color(.95f,.84f,.57f,1f);
    private static final Color PREMIUM_TEXT = new Color(.62f,.89f,.62f,1f);
    private static final Color SUBTITLE_TEXT = new Color(.68f,.76f,.91f,1f);
    private static final Color BACK_ARROW = new Color(.12f,.19f,.31f,1f);
    private static final Color NOTICE_PANEL = new Color(.055f,.075f,.15f,.97f);
    private static final Color HEADER_BG = new Color(.12f,.13f,.25f,1f);
    private static final Color HEADER_EDGE = new Color(.04f,.055f,.11f,1f);
    private static final Color PLUS_BG = new Color(.91f,.35f,.22f,1f);
    private static final Color PLUS_GLOW = new Color(1f,.69f,.48f,.75f);
    private static final Color PLUS_MARK = new Color(1f,.95f,.88f,1f);
    private static final Color SCROLL_BG = new Color(.045f,.065f,.14f,.86f);
    private static final Color SCROLL_TICK = new Color(.62f,.69f,.86f,.72f);
    private static final Color SCROLL_THUMB = new Color(.61f,.72f,.89f,.70f);
    private final Color scratchShade = new Color();
    private final Color scratchGlint = new Color();
    private final Color scratchLabel = new Color();
    private final Color scratchSubtitle = new Color();
    private final float[] hoverBlend = new float[TITLES.length];
    private int hoveredIndex = -1;
    private int cachedMoney = Integer.MIN_VALUE;
    private int cachedPremium = Integer.MIN_VALUE;
    private String cachedMoneyLabel = "";
    private String cachedPremiumLabel = "";
    private String notice = "";
    private float noticeTimer;
    private float elapsed;
    private final Texture mapBackground;

    CityHubScreen(StreetDragGame game) {
        super(game);
        world = null;
        mapBackground = new Texture(Gdx.files.internal("images/ui/city-hub-map.jpg"));
        mapBackground.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    @Override public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                Vector2 p = touch(sx, sy);
                if (p.y >= 640f) {
                    if (p.x < 120f) game.showDashboard();
                    else if (p.x > 1180f) showNotice("Премиум-валюта доступна в офлайн-наградах");
                    return true;
                }
                for (int i = 0; i < TITLES.length; i++) {
                    float x = CARD_X[i % 4];
                    float y = CARD_Y[i / 4];
                    if (hit(p.x, p.y, x - 6f, y - 5f, 284f, 100f)) {
                        openLocation(i);
                        return true;
                    }
                }
                return true;
            }

            @Override public boolean mouseMoved(int sx, int sy) {
                updateHover(sx, sy);
                return true;
            }

            @Override public boolean touchDragged(int sx, int sy, int pointer) {
                updateHover(sx, sy);
                return true;
            }

            @Override public boolean keyDown(int key) {
                if (key == Input.Keys.ESCAPE || key == Input.Keys.BACK) game.showDashboard();
                return true;
            }
        });
    }

    private void updateHover(int sx, int sy) {
        Vector2 p = touch(sx, sy);
        hoveredIndex = -1;
        for (int i = 0; i < TITLES.length; i++) {
            if (hit(p.x, p.y, CARD_X[i % 4] - 6f, CARD_Y[i / 4] - 5f, 284f, 100f)) {
                hoveredIndex = i;
                break;
            }
        }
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
        float frame = Math.min(delta, .05f);
        elapsed += frame;
        for (int i = 0; i < hoverBlend.length; i++) {
            float target = hoveredIndex == i ? 1f : 0f;
            hoverBlend[i] += (target - hoverBlend[i]) * Math.min(1f, frame * 10f);
        }
        if (cachedMoney != game.profile.money) {
            cachedMoney = game.profile.money;
            cachedMoneyLabel = String.format("%,d", cachedMoney).replace(',', ' ');
        }
        if (cachedPremium != game.profile.premium) {
            cachedPremium = game.profile.premium;
            cachedPremiumLabel = String.valueOf(cachedPremium);
        }
        clear(.025f, .035f, .095f);
        beginHud();
        drawMapBackground();
        drawMapTexture();

        for (int i = 0; i < TITLES.length; i++) drawServiceCard(i, hoverBlend[i]);
        drawHeader();
        if (noticeTimer > 0f) {
            noticeTimer -= frame;
            panel(365, 83, 550, 44, NOTICE_PANEL);
        }

        beginText();
        text("<", 38, 658, 2.5f, BACK_ARROW);
        text("ГОРОД  /  СЕРВИСЫ", 126, 678, .85f, HEADER_TITLE);
        text(cachedMoneyLabel, 1030, 687, .92f, MONEY_TEXT);
        text(cachedPremiumLabel, 1032, 658, .83f, PREMIUM_TEXT);
        text("+", 1232, 656, 1.8f, Color.WHITE);
        for (int i = 0; i < TITLES.length; i++) drawServiceLabels(i);
        if (noticeTimer > 0f) text(notice, 390, 99, .72f, Color.WHITE);
        endText();
    }

    private void drawMapBackground() {
        float driftX = (float)Math.sin(elapsed * .075f) * 3f;
        float driftY = (float)Math.cos(elapsed * .06f) * 1.7f;
        game.uiBatch.begin();
        game.uiBatch.setColor(.92f,.94f,1f,1f);
        game.uiBatch.draw(mapBackground, -4f + driftX, -3f + driftY, 1288f, 726f);
        game.uiBatch.setColor(Color.WHITE);
        game.uiBatch.end();
        // Cool vignette keeps the labels crisp while leaving the map visible.
        panel(0, 0, 1280, 720, MAP_VIGNETTE);
        // A restrained animated route sweep adds life without distracting from the services.
        float sweep = (elapsed * 58f) % 1450f - 120f;
        ShapeRenderer s = game.uiShapes;
        s.begin(ShapeRenderer.ShapeType.Line);
        s.setColor(.34f,.65f,1f,.23f);
        s.line(sweep, 84f, sweep + 240f, 625f);
        s.setColor(.68f,.47f,.25f,.16f);
        s.line(1280f - sweep, 85f, 1020f - sweep, 620f);
        s.end();
    }

    private void drawHeader() {
        panel(0, 640, 1280, 80, HEADER_BG);
        panel(0, 638, 1280, 2, HEADER_EDGE);
        button(7, 647, 94, 58, PALE);
        panel(1216, 647, 55, 58, PLUS_BG);
        panel(1220, 700, 47, 3, PLUS_GLOW);
        panel(1238, 660, 12, 32, PLUS_MARK);
        panel(1228, 670, 32, 12, PLUS_MARK);
        drawWalletIcons();
        // Map scroll rail and thumb echo the reference UI.
        panel(1240, 155, 27, 390, SCROLL_BG);
        panel(1249, 439, 9, 4, SCROLL_TICK);
        panel(1249, 343, 9, 4, SCROLL_TICK);
        panel(1249, 247, 9, 4, SCROLL_TICK);
        panel(1244, 306, 19, 68, SCROLL_THUMB);
    }

    private void drawWalletIcons() {
        ShapeRenderer s = game.uiShapes;
        s.begin(ShapeRenderer.ShapeType.Filled);
        s.setColor(.80f,.64f,.25f,1f);
        s.circle(1015f, 681f, 10f, 24);
        s.setColor(.98f,.83f,.43f,1f);
        s.circle(1015f, 681f, 7f, 24);
        s.setColor(.53f,.38f,.14f,1f);
        s.rect(1014f, 677f, 2f, 8f);
        s.rect(1012f, 681f, 6f, 2f);
        s.setColor(.31f,.66f,.35f,1f);
        s.rect(1005f, 647f, 21f, 16f);
        s.setColor(.68f,.88f,.60f,1f);
        s.rect(1008f, 650f, 15f, 10f);
        s.setColor(.25f,.50f,.27f,1f);
        s.circle(1015.5f,655f,3f,16);
        s.end();
    }

    private void drawMapTexture() {
        // Faint blueprint streets, kept behind the cards like the supplied city map.
        ShapeRenderer s = game.uiShapes;
        s.begin(ShapeRenderer.ShapeType.Line);
        s.setColor(.31f,.35f,.57f,.19f);
        for (int i = -1; i < 8; i++) {
            float x = i * 205f - 55f;
            s.line(x, 75f, x + 260f, 636f);
            s.line(x + 80f, 638f, x - 125f, 74f);
        }
        for (int i = 0; i < 6; i++) {
            float y = 100f + i * 96f;
            s.line(0f, y, 1280f, y + (i % 2 == 0 ? 35f : -24f));
        }
        // Small district blocks make the background read as a map, not a flat panel.
        s.setColor(.43f,.42f,.65f,.15f);
        for (int i = 0; i < 14; i++) {
            float x = 26f + (i * 173f) % 1170f;
            float y = 86f + (i * 97f) % 510f;
            s.rect(x, y, 30f + (i % 3) * 9f, 15f + (i % 4) * 5f);
        }
        s.end();
        // Low blue glow along the bottom edge as in the video reference.
        panel(0, 0, 1280, 5, MAP_BOTTOM_GLOW);
    }

    private float cardAppear(int index) {
        float t = Math.max(0f, Math.min(1f, (elapsed - index * .045f) / .62f));
        return t * t * (3f - 2f * t);
    }

    private void drawServiceCard(int index, float hover) {
        float x = CARD_X[index % 4];
        float appear = cardAppear(index);
        float bob = (float)Math.sin(elapsed * .9f + index * .8f) * 1.1f;
        float y = CARD_Y[index / 4] - (1f - appear) * 26f + bob;
        float pulse = .5f + .5f * (float)Math.sin(elapsed * 2.1f + index * .63f);
        Color tint = TINTS[index];
        if (hover > .001f) {
            scratchShade.set(.22f,.47f,.95f,.035f + hover * .11f);
            panel(x - 4f, y + 14f, 272f, 72f, scratchShade);
        }
        // Offset layered tiles echo the illustrated service markers in the reference.
        panel(x + 2f, y + 20f, 225f, 62f, tint);
        scratchShade.set(tint.r * .78f, tint.g * .78f, tint.b * .78f, .97f);
        panel(x + 6f, y + 16f, 218f, 59f, scratchShade);
        panel(x + 3f, y + 1f, 228f, 22f, CARD_SHADOW);
        panel(x + 1f, y + (TITLES[index].contains("\n") ? 27f : 34f),
            TITLES[index].contains("\n") ? 184f : 174f,
            TITLES[index].contains("\n") ? 40f : 27f, PALE);
        panel(x + 195f, y + 27f, 69f, 64f, ICON_BACK);
        panel(x + 198f, y + 30f, 63f, 59f, tint);
        // A slow traveling highlight makes the card feel illuminated, not flat.
        float glintX = x + 8f + ((elapsed * 48f + index * 43f) % 210f);
        scratchGlint.set(1f,1f,1f,.10f + pulse * .14f + hover * .22f);
        panel(glintX, y + 78f, 18f, 2f, scratchGlint);
        if (hover > .01f) {
            ShapeRenderer s = game.uiShapes;
            s.begin(ShapeRenderer.ShapeType.Line);
            s.setColor(.72f,.88f,1f,hover*.52f);
            s.rect(x + 1f, y + 16f, 263f, 75f);
            s.end();
        }
        // Each location has a living map pin with a soft pulse ring.
        panel(x + 123f, y - 5f, 12f, 4f, PIN_CONNECTOR);
        drawPin(x + 129f, y - 11f, pulse, tint);
        drawServiceIcon(index, x + 229f, y + 59f, tint, hover);
    }

    private void drawPin(float cx, float cy, float pulse, Color tint) {
        ShapeRenderer s = game.uiShapes;
        s.begin(ShapeRenderer.ShapeType.Line);
        s.setColor(tint.r, tint.g, tint.b, .12f + pulse * .17f);
        s.circle(cx, cy, 7f + pulse * 5f, 24);
        s.end();
        s.begin(ShapeRenderer.ShapeType.Filled);
        s.setColor(.77f,.73f,.64f,.90f);
        s.circle(cx, cy, 5.5f, 20);
        s.setColor(.15f,.19f,.32f,1f);
        s.circle(cx, cy, 2.5f, 16);
        s.end();
    }

    /** Small crisp vector pictograms replace the old generic letter icons. */
    private void drawServiceIcon(int index, float cx, float cy, Color tint, float hover) {
        ShapeRenderer s = game.uiShapes;
        float breathe = .5f + .5f * (float)Math.sin(elapsed * 2.4f + index * .7f);
        s.begin(ShapeRenderer.ShapeType.Line);
        s.setColor(tint.r, tint.g, tint.b, .18f + breathe * .18f);
        s.circle(cx, cy, 30f + breathe * 2.5f + hover * 2f, 32);
        s.end();
        s.begin(ShapeRenderer.ShapeType.Filled);
        s.setColor(.12f,.16f,.30f,1f);
        s.circle(cx, cy, 29f, 32);
        s.setColor(1f,1f,1f,.20f);
        s.circle(cx, cy, 25f, 32);
        s.setColor(.94f,.95f,.98f,1f);
        switch (index) {
            case 0: // workshop gear
                s.circle(cx, cy, 15f, 24);
                s.setColor(tint); s.circle(cx, cy, 7f, 20);
                s.setColor(.16f,.20f,.32f,1); s.circle(cx, cy, 3f, 16);
                for (int i=0;i<8;i++) {
                    double a = Math.PI * i / 4.0 + elapsed * (.65f + hover * 1.15f);
                    float tx = cx + (float)Math.cos(a) * 18f;
                    float ty = cy + (float)Math.sin(a) * 18f;
                    s.rect(tx-3f,ty-3f,6f,6f);
                }
                break;
            case 1: // market crate
                s.rect(cx-17,cy-14,34,28); s.setColor(tint); s.rect(cx-12,cy-9,24,18);
                s.setColor(.94f,.95f,.98f,1); s.rect(cx-2,cy-9,4,18); s.rect(cx-12,cy-1,24,3);
                break;
            case 2: // wash car and bubbles
                s.circle(cx-15,cy+14+(float)Math.sin(elapsed*2.5f)*2f,4,14);
                s.circle(cx+15,cy+17+(float)Math.sin(elapsed*2.0f+1f)*3f,3,14);
                s.circle(cx+18,cy+7+(float)Math.sin(elapsed*3f+2f)*2f,2,12);
                s.rect(cx-20,cy-8,40,11); s.triangle(cx-15,cy+3,cx-7,cy+13,cx+10,cy+13);
                s.triangle(cx+10,cy+13,cx+20,cy+3,cx+20,cy-8);
                s.setColor(.16f,.20f,.32f,1); s.circle(cx-11,cy-8,4,14); s.circle(cx+11,cy-8,4,14);
                break;
            case 3: // paint spray gun
                s.rect(cx-16,cy+3,22,9); s.rect(cx+2,cy+5,12,5); s.rect(cx-12,cy-2,8,8);
                s.setColor(tint); s.rect(cx-9,cy-15,14,12); s.setColor(.16f,.20f,.32f,1); s.rect(cx-7,cy-15,3,12);
                s.setColor(.98f,.84f,.49f,1); s.circle(cx+19,cy+8,2,12); s.circle(cx+23,cy+12,1.5f,10);
                float mist = (elapsed * 17f) % 9f;
                s.setColor(tint.r,tint.g,tint.b,.72f - mist * .07f);
                s.circle(cx+17+mist,cy+8+mist*.36f,Math.max(1f,2.8f-mist*.18f),12);
                s.circle(cx+20+mist*.72f,cy+10+mist*.54f,Math.max(.8f,2.2f-mist*.14f),12);
                break;
            case 4: // registration plate
                s.rect(cx-20,cy-12,40,24); s.setColor(tint); s.rect(cx-16,cy-8,32,16);
                s.setColor(.12f,.16f,.30f,1); s.rect(cx-12,cy+1,24,3); s.rect(cx-8,cy-5,16,2);
                s.circle(cx-16,cy+8,1.5f,10); s.circle(cx+16,cy+8,1.5f,10);
                break;
            case 5: // trophy
                s.rect(cx-11,cy+1,22,13); s.triangle(cx-11,cy+2,cx-7,cy-8,cx+7,cy-8); s.triangle(cx+7,cy-8,cx+11,cy+2,cx-11,cy+2);
                s.rect(cx-3,cy-14,6,7); s.rect(cx-12,cy-17,24,3);
                s.setColor(tint); s.rect(cx-17,cy+5,6,3); s.rect(cx+11,cy+5,6,3);
                break;
            case 6: // car key
                s.circle(cx-11,cy+8,11,24); s.setColor(tint); s.circle(cx-11,cy+8,4,16);
                s.setColor(.94f,.95f,.98f,1); s.rect(cx-1,cy+5,25,6); s.rect(cx+15,cy-1,5,7); s.rect(cx+7,cy+1,4,5);
                break;
            case 7: // engine block
                s.rect(cx-18,cy-12,36,24); s.rect(cx-13,cy+12,8,5); s.rect(cx,cy+12,8,5);
                s.rect(cx-12,cy-18,9,7); s.rect(cx+3,cy-18,9,7); s.setColor(tint);
                s.rect(cx-9,cy-6,18,12); s.setColor(.16f,.20f,.32f,1);
                s.rect(cx-4,cy-4,3,8); s.rect(cx+2,cy-4,3,8);
                break;
            case 8: // car with coin
                s.rect(cx-21,cy-7,39,12); s.triangle(cx-15,cy+5,cx-6,cy+13,cx+8,cy+13); s.triangle(cx+8,cy+13,cx+16,cy+4,cx+18,cy-7);
                s.setColor(.16f,.20f,.32f,1); s.circle(cx-11,cy-7,4,14); s.circle(cx+10,cy-7,4,14);
                s.setColor(tint); s.circle(cx+18,cy+18,8,20); s.setColor(.94f,.95f,.98f,1); s.rect(cx+17,cy+13,2,10); s.rect(cx+14,cy+17,8,2);
                break;
            case 9: // exclusive badge/laurel
                s.circle(cx,cy+3,15,24); s.setColor(tint); s.circle(cx,cy+3,10,20);
                s.setColor(.94f,.95f,.98f,1); s.triangle(cx,cy+11,cx+3,cy+5,cx+9,cy+5); s.triangle(cx+9,cy+5,cx+4,cy+1,cx+6,cy-5);
                s.triangle(cx,cy+11,cx-3,cy+5,cx-9,cy+5); s.triangle(cx-9,cy+5,cx-4,cy+1,cx-6,cy-5);
                break;
            case 10: // paint cans
                s.rect(cx-16,cy-15,11,27); s.rect(cx+3,cy-12,11,24);
                s.setColor(tint); s.rect(cx-16,cy-4,11,8); s.setColor(.98f,.74f,.23f,1); s.rect(cx+3,cy-3,11,7);
                s.setColor(.16f,.20f,.32f,1); s.rect(cx-13,cy+12,5,3); s.rect(cx+6,cy+12,5,3);
                break;
            default: // configurator toolbox
                s.rect(cx-20,cy-12,40,24); s.rect(cx-9,cy+12,18,5); s.setColor(tint);
                s.rect(cx-16,cy-7,32,13); s.setColor(.16f,.20f,.32f,1);
                s.rect(cx-2,cy-7,4,13); s.rect(cx-16,cy-1,32,3); s.rect(cx-5,cy+15,10,3);
                break;
        }
        s.end();
    }

    private void drawServiceLabels(int index) {
        float x = CARD_X[index % 4];
        float appear = cardAppear(index);
        float bob = (float)Math.sin(elapsed * .9f + index * .8f) * 1.1f;
        float y = CARD_Y[index / 4] - (1f - appear) * 26f + bob;
        boolean twoLines = TITLES[index].indexOf('\n') >= 0;
        float textAlpha = .42f + appear * .58f;
        scratchLabel.set(.14f,.19f,.30f,textAlpha);
        text(TITLES[index], x + 8f, y + (twoLines ? 58f : 44f), twoLines ? .58f : .63f, scratchLabel);
        scratchSubtitle.set(SUBTITLE_TEXT.r,SUBTITLE_TEXT.g,SUBTITLE_TEXT.b,textAlpha);
        text(SUBTITLES[index], x + 8f, y + 9f, .49f, scratchSubtitle);
    }

    @Override public void dispose() {
        mapBackground.dispose();
        super.dispose();
    }
}
