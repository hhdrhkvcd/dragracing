package com.streetdrag.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

/** Offline parts marketplace: buy, sell, timed lots, categories and favorites. */
final class MarketScreen extends Base3DScreen {
    private static final String[] CATEGORIES = {
        "Все", "Ящики", "Двигатели", "Купоны", "Детали", "Чертежи", "Автомобили", "Моды", "Избранное"
    };
    private static final Item[] STOCK = {
        new Item("lvfts", "Двигатель L-VFTS", 2, 7, 573401, "Класс A  ·  +32 л.с.", false),
        new Item("supra_a90", "Двигатель T-Supra A90", 2, 19, 5879034, "Класс D  ·  +85 л.с.", true),
        new Item("sr20", "Двигатель SR20DET", 2, 2, 7810833, "Класс D  ·  +72 л.с.", true),
        new Item("quattro", "Двигатель A-Quattro 80'", 2, 1, 2221959, "Класс C  ·  +48 л.с.", false),
        new Item("mr2", "Двигатель T-MR2 W20", 2, 2, 22000000, "Класс D  ·  +90 л.с.", true),
        new Item("v8", "Двигатель V8 Muscle", 2, 5, 4344710, "Класс B  ·  +64 л.с.", false),
        new Item("street_box", "Уличный ящик деталей", 1, 12, 48000, "Случайная деталь для авто", false),
        new Item("coupon", "Купон на скидку", 3, 5, 120000, "Скидка на улучшение", false),
        new Item("turbo_kit", "Турбокомплект Stage 1", 4, 8, 85000, "Турбина  ·  +5% тяги", false),
        new Item("blueprint", "Чертёж облегчения", 5, 3, 160000, "Схема модернизации кузова", false),
        new Item("retro_car", "Retro City Turbo", 6, 2, 250000, "Компактный городской проект", false),
        new Item("body_kit", "Уличный обвес", 7, 9, 125000, "Внешний вид  ·  комплект", false)
    };
    private static final float[] GRID_X = {226f, 568f, 910f};
    private static final float[] GRID_Y = {294f, 46f};
    private static final float CARD_W = 326f, CARD_H = 232f;

    private final Preferences market = Gdx.app.getPreferences("StreetDragMarket");
    private int tab;
    private int category;
    private int page;
    private String notice = "";
    private float noticeTime;

    MarketScreen(StreetDragGame game) { this(game, 0, 0); }
    MarketScreen(StreetDragGame game, int initialTab) { this(game, initialTab, 0); }
    MarketScreen(StreetDragGame game, int initialTab, int initialCategory) {
        super(game);
        world = null;
        setBackdrop("images/ui/city-hub-map.jpg", false);
        tab = Math.max(0, Math.min(2, initialTab));
        category = Math.max(0, Math.min(CATEGORIES.length - 1, initialCategory));
    }

    @Override public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                Vector2 p = touch(sx, sy);
                float x = p.x, y = p.y;
                if (y >= 640f && x < 120f) { game.showMenu(); return true; }
                if (y >= 640f && x > 1180f) { toast("Покупки за реальные деньги отключены: игра офлайн"); return true; }
                if (y >= 565f && y < 635f && x >= 210f) {
                    tab = x < 535f ? 0 : x < 870f ? 1 : 2;
                    page = 0;
                    return true;
                }
                if (x < 205f && y < 635f && y > 80f) {
                    category = Math.max(0, Math.min(CATEGORIES.length - 1, (int)((635f - y) / 60f)));
                    page = 0;
                    return true;
                }
                if (x > 1240f && y > 100f && y < 570f) {
                    page += y > 340f ? -1 : 1;
                    page = Math.max(0, Math.min(maxPage(), page));
                    return true;
                }
                List<Item> visible = visibleItems();
                for (int slot = 0; slot < 6; slot++) {
                    float bx = GRID_X[slot % 3], by = GRID_Y[slot / 3];
                    if (!hit(x, y, bx, by, CARD_W, CARD_H)) continue;
                    int idx = page * 6 + slot;
                    if (idx >= visible.size()) return true;
                    Item item = visible.get(idx);
                    if (x > bx + CARD_W - 54f && y > by + CARD_H - 60f) {
                        toggleFavorite(item);
                    } else if (tab == 1) {
                        sell(item);
                    } else {
                        buy(item);
                    }
                    return true;
                }
                return true;
            }

            @Override public boolean keyDown(int key) {
                if (key == Input.Keys.ESCAPE || key == Input.Keys.BACK) game.showMenu();
                if (key == Input.Keys.LEFT) { page = Math.max(0, page - 1); }
                if (key == Input.Keys.RIGHT) { page = Math.min(maxPage(), page + 1); }
                return true;
            }
        });
    }

    private void buy(Item item) {
        if (item.stock <= 0) { toast("Лот уже продан"); return; }
        int price = tab == 2 ? Math.round(item.price * .9f) : item.price;
        if (game.profile.money < price) { toast("Не хватает средств"); return; }
        game.profile.money -= price;
        game.profile.save();
        market.putInteger("inventory_" + item.id, market.getInteger("inventory_" + item.id, 0) + 1);
        market.putInteger("stock_" + item.id, Math.max(0, market.getInteger("stock_" + item.id, item.stock) - 1));
        market.flush();
        toast("Куплено: " + item.name);
    }

    private void sell(Item item) {
        int count = market.getInteger("inventory_" + item.id, 0);
        if (count <= 0) { toast("Нет предметов для продажи"); return; }
        market.putInteger("inventory_" + item.id, count - 1);
        market.flush();
        game.profile.money += Math.round(item.price * .65f);
        game.profile.save();
        toast("Продано за ₽ " + money(Math.round(item.price * .65f)));
    }

    private void toggleFavorite(Item item) {
        String key = "favorite_" + item.id;
        market.putBoolean(key, !market.getBoolean(key, false));
        market.flush();
        toast(market.getBoolean(key, false) ? "Добавлено в избранное" : "Удалено из избранного");
    }

    private List<Item> visibleItems() {
        ArrayList<Item> result = new ArrayList<Item>();
        for (Item item : STOCK) {
            if (category > 0 && category < 8 && item.category != category) continue;
            if (category == 8 && !market.getBoolean("favorite_" + item.id, false)) continue;
            if (tab == 1 && market.getInteger("inventory_" + item.id, 0) <= 0) continue;
            if (tab == 2 && !item.lot) continue;
            result.add(item);
        }
        return result;
    }

    private int maxPage() { return Math.max(0, (visibleItems().size() - 1) / 6); }

    private void toast(String value) { notice = value; noticeTime = 2.1f; }
    private static String money(int value) { return String.format("%,d", value).replace(',', ' '); }

    @Override void renderModels(ModelBatch batch) { }

    @Override public void render(float delta) {
        clear(.055f,.075f,.14f);
        beginHud();
        drawBackdrop(.72f);
        panel(0,0,1280,720,new Color(.035f,.055f,.12f,.62f));
        panel(0,640,1280,80,new Color(.10f,.115f,.22f,1));
        button(8,648,92,57,new Color(.72f,.88f,.97f,1));
        panel(0,635,200,5,new Color(.05f,.14f,.30f,1));
        panel(0,80,200,555,new Color(.075f,.105f,.19f,.96f));
        // Left filters.
        for (int i=0;i<CATEGORIES.length;i++) {
            float y=580f-i*60f;
            if (i==category) panel(0,y-18,200,48,new Color(.18f,.36f,.55f,1));
        }
        // Buy / sell / lots tabs.
        String[] tabs={"КУПИТЬ","ПРОДАТЬ","ЛОТЫ"};
        for (int i=0;i<3;i++) {
            float x=214f+i*337f;
            panel(x,566,330,61,i==tab?new Color(.78f,.89f,.98f,1):new Color(.105f,.15f,.27f,1));
        }
        List<Item> items=visibleItems();
        for (int slot=0;slot<6;slot++) {
            float x=GRID_X[slot%3], y=GRID_Y[slot/3];
            panel(x,y,CARD_W,CARD_H,new Color(.12f,.20f,.34f,.98f));
            panel(x+2,y+2,CARD_W-4,CARD_H-4,new Color(.13f,.23f,.39f,.98f));
            panel(x+12,y+12,CARD_W-24,CARD_H-24,new Color(.14f,.245f,.42f,.55f));
            panel(x+CARD_W-44,y+CARD_H-45,29,29,new Color(.17f,.30f,.48f,1));
            panel(x+CARD_W-82,y+CARD_H-45,29,29,new Color(.17f,.30f,.48f,1));
            panel(x+16,y+16,130,3,new Color(.42f,.67f,.9f,.35f));
            if (slot<items.size()-page*6 && slot<6) drawPartIcon(x+CARD_W-145,y+90);
            int idx=page*6+slot;
            if (idx>=items.size()) panel(x+CARD_W-80,y+14,64,24,new Color(.12f,.17f,.25f,.65f));
        }
        // Right page rail and top wallet area.
        panel(1245,185,28,383,new Color(.035f,.05f,.10f,.8f));
        panel(1254, maxPage()==0?376:(376f-page*90f), 10, 48, new Color(.62f,.72f,.9f,.85f));
        button(1217,648,54,57,new Color(.92f,.31f,.20f,1));
        if (noticeTime>0f) { noticeTime-=delta; panel(386,18,510,44,new Color(.05f,.08f,.14f,.98f)); }

        beginText();
        text("<",41,659,2.4f,new Color(.055f,.095f,.16f,1));
        text("●  " + money(game.profile.money),1015,682,.95f,new Color(.94f,.88f,.72f,1));
        text("◆  " + game.profile.premium,1017,655,.88f,new Color(.52f,.84f,.52f,1));
        text("+",1231,655,1.8f,Color.WHITE);
        for (int i=0;i<CATEGORIES.length;i++) text(CATEGORIES[i],22,610f-i*60f,.91f,i==category?Color.WHITE:new Color(.78f,.84f,.93f,1));
        for (int i=0;i<3;i++) text(tabs[i],214f+i*337f+106f,590,.95f,tab==i?new Color(.08f,.14f,.22f,1):new Color(.87f,.91f,.98f,1));
        text("РЫНОК  /  " + CATEGORIES[category].toUpperCase(),226,543,.73f,new Color(.69f,.78f,.91f,1));
        if (items.isEmpty()) text(tab==1?"У ТЕБЯ ПОКА НЕТ ПРЕДМЕТОВ ДЛЯ ПРОДАЖИ":"В ЭТОЙ КАТЕГОРИИ ПОКА НЕТ ЛОТОВ",440,340,.92f,Color.LIGHT_GRAY);
        for (int slot=0;slot<6;slot++) {
            int idx=page*6+slot;
            if (idx>=items.size()) continue;
            Item item=items.get(idx);
            float x=GRID_X[slot%3],y=GRID_Y[slot/3];
            int count=tab==1?market.getInteger("inventory_"+item.id,0):market.getInteger("stock_"+item.id,item.stock);
            String grade=item.description.substring(0, Math.min(item.description.indexOf('·')>0?item.description.indexOf('·'):item.description.length(),12));
            text(item.name,x+18,y+CARD_H-35,.90f,Color.WHITE);
            text(tab==1?"У ТЕБЯ: "+count+" ШТ.":count+" ШТ.",x+18,y+CARD_H-68,.83f,new Color(.83f,.88f,.96f,1));
            text(grade,x+18,y+CARD_H-101,.65f,new Color(.67f,.79f,.91f,1));
            text("?",x+25,y+47,1.15f,new Color(.47f,.73f,.95f,1));
            text("↗",x+84,y+46,1.0f,new Color(.47f,.73f,.95f,1));
            boolean favorite=market.getBoolean("favorite_"+item.id,false);
            text(favorite?"★":"☆",x+CARD_W-38,y+CARD_H-34,.95f,favorite?Color.YELLOW:new Color(.50f,.65f,.81f,1));
            if(tab==1) text("ПРОДАТЬ",x+CARD_W-106,y+20,.58f,new Color(.90f,.94f,1,1));
            else text("КУПИТЬ",x+CARD_W-106,y+20,.58f,new Color(.90f,.94f,1,1));
            text("● " + money(tab==2?Math.round(item.price*.9f):item.price),x+18,y+21,.88f,new Color(.95f,.82f,.40f,1));
            if(tab==1) text("ВЫРУЧКА  ₽ "+money(Math.round(item.price*.65f)),x+20,y+83,.57f,new Color(.62f,.82f,.96f,1));
        }
        text("‹",1254,550,.95f,Color.WHITE);
        text("›",1254,202,.95f,Color.WHITE);
        if(noticeTime>0f) text(notice,405,32,.72f,Color.WHITE);
        endText();
    }

    private void drawPartIcon(float x, float y) {
        ShapeRenderer shape=game.uiShapes;
        shape.begin(ShapeRenderer.ShapeType.Filled);
        shape.setColor(.30f,.34f,.40f,1); shape.rect(x-37,y-19,76,38);
        shape.setColor(.47f,.52f,.58f,1); shape.rect(x-29,y-30,59,58);
        shape.setColor(.19f,.23f,.28f,1); shape.rect(x-21,y-36,42,7);
        shape.setColor(.62f,.68f,.73f,1); shape.rect(x-32,y+24,65,6);
        for(int i=0;i<4;i++) {
            shape.setColor(.70f,.75f,.79f,1); shape.circle(x-22+i*15,y+5,7,12);
            shape.setColor(.20f,.24f,.30f,1); shape.circle(x-22+i*15,y+5,3,10);
        }
        shape.setColor(.72f,.78f,.82f,1); shape.rect(x-42,y-6,10,23);
        shape.rect(x+32,y-6,10,23);
        shape.end();
    }

    private static final class Item {
        final String id, name, description;
        final int category, stock, price;
        final boolean lot;
        Item(String id,String name,int category,int stock,int price,String description,boolean lot) {
            this.id=id; this.name=name; this.category=category; this.stock=stock; this.price=price; this.description=description; this.lot=lot;
        }
    }
}
