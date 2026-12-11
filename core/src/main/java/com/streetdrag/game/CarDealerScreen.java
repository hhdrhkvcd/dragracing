package com.streetdrag.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

/** Local car collection and dealership, arranged as a touch-first six-card catalog. */
final class CarDealerScreen extends Base3DScreen {
    private static final String[] FILTERS = {"ВСЕ", "F", "Q", "R", "S", "T"};
    private static final float[] CARD_X = {196f, 541f, 886f};
    private static final float[] CARD_Y = {324f, 76f};
    private static final float CARD_W = 326f, CARD_H = 230f;
    private int filter, page;
    private int focus = -1;
    private String notice = "";
    private float noticeTime;

    CarDealerScreen(StreetDragGame game) {
        super(game);
        world = null;
        setBackdrop("images/ui/dealer-showroom.jpg", false);
    }

    @Override public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                Vector2 p = touch(sx, sy);
                float x = p.x, y = p.y;
                if (y >= 640f && x < 120f) { game.showMenu(); return true; }
                if (x < 180f && y < 635f && y > 80f) {
                    filter = Math.max(0, Math.min(FILTERS.length - 1, (int)((635f-y)/90f)));
                    page = 0;
                    return true;
                }
                if (x > 1235f && y > 100f && y < 575f) {
                    page = Math.max(0, Math.min(maxPage(), page + (y > 340f ? -1 : 1)));
                    return true;
                }
                VehicleSpec[] visible = filteredCars();
                for (int slot=0; slot<6; slot++) {
                    float bx=CARD_X[slot%3], by=CARD_Y[slot/3];
                    if (!hit(x,y,bx,by,CARD_W,CARD_H)) continue;
                    int idx=page*6+slot;
                    if (idx>=visible.length) return true;
                    int carIndex=indexOf(visible[idx]);
                    focus=carIndex;
                    if (y<by+62f) activateCar(carIndex);
                    else if (game.profile.isCarOwned(carIndex) && game.profile.selected!=carIndex) {
                        game.profile.select(carIndex);
                        notice="АВТОМОБИЛЬ ВЫБРАН";
                        noticeTime=1.8f;
                    }
                    return true;
                }
                return true;
            }

            @Override public boolean keyDown(int key) {
                if(key==Input.Keys.ESCAPE || key==Input.Keys.BACK) game.showMenu();
                if(key==Input.Keys.LEFT) page=Math.max(0,page-1);
                if(key==Input.Keys.RIGHT) page=Math.min(maxPage(),page+1);
                return true;
            }
        });
    }

    private void activateCar(int index) {
        if (game.profile.isCarOwned(index)) {
            game.profile.select(index);
            game.showGarage();
            return;
        }
        if (!game.profile.purchaseCar(index)) {
            notice="НЕ ХВАТАЕТ ДЕНЕГ · ₽ "+game.profile.carPrice(index);
            noticeTime=2f;
            return;
        }
        notice="АВТОМОБИЛЬ КУПЛЕН — ОН УЖЕ В ГАРАЖЕ";
        noticeTime=2.2f;
        focus=index;
    }

    private int indexOf(VehicleSpec car) {
        for(int i=0;i<VehicleSpec.ALL.length;i++) if(VehicleSpec.ALL[i]==car) return i;
        return 0;
    }

    private VehicleSpec[] filteredCars() {
        java.util.ArrayList<VehicleSpec> result=new java.util.ArrayList<VehicleSpec>();
        for(VehicleSpec car:VehicleSpec.ALL) {
            int bucket=classBucket(car.powerHp);
            if(filter==0 || filter==bucket) result.add(car);
        }
        return result.toArray(new VehicleSpec[result.size()]);
    }

    private int classBucket(float hp) {
        if(hp<130) return 1;
        if(hp<220) return 2;
        if(hp<360) return 3;
        if(hp<600) return 4;
        return 5;
    }

    private int maxPage() { return Math.max(0,(filteredCars().length-1)/6); }
    private int ownedCount() {
        int n=0; for(int i=0;i<VehicleSpec.ALL.length;i++) if(game.profile.isCarOwned(i)) n++;
        return n;
    }
    private String money(int value) { return String.format("%,d",value).replace(',', ' '); }
    private void toast(String value) { notice=value; noticeTime=2f; }

    @Override void renderModels(ModelBatch batch) { }

    @Override public void render(float delta) {
        clear(.055f,.075f,.14f);
        beginHud();
        drawBackdrop(.95f);
        panel(0,0,1280,720,new Color(.035f,.055f,.105f,.30f));
        panel(0,640,1280,80,new Color(.10f,.115f,.22f,1));
        button(8,648,92,57,new Color(.72f,.88f,.97f,1));
        panel(0,80,180,555,new Color(.075f,.105f,.19f,.96f));
        for(int i=0;i<FILTERS.length;i++) {
            float y=562f-i*88f;
            if(i==filter) panel(0,y-22,180,58,new Color(.18f,.36f,.55f,1));
        }
        panel(187,566,1055,61,new Color(.10f,.15f,.27f,1));
        panel(187,566,1055,5,new Color(.20f,.40f,.62f,1));
        panel(1247,185,27,390,new Color(.035f,.05f,.10f,.78f));
        int max=maxPage();
        panel(1255,max==0?350:Math.max(200,350-page*80),11,48,new Color(.65f,.74f,.9f,.85f));
        VehicleSpec[] cars=filteredCars();
        for(int slot=0;slot<6;slot++) {
            float x=CARD_X[slot%3],y=CARD_Y[slot/3];
            int idx=page*6+slot;
            Color cardColor=idx<cars.length?new Color(.12f,.20f,.34f,.98f):new Color(.075f,.105f,.17f,.7f);
            panel(x,y,CARD_W,CARD_H,cardColor);
            panel(x+3,y+3,CARD_W-6,CARD_H-6,new Color(.14f,.23f,.39f,.96f));
            panel(x+12,y+12,CARD_W-24,CARD_H-24,new Color(.14f,.245f,.42f,.62f));
            if(idx<cars.length) {
                VehicleSpec car=cars[idx];
                panel(x+18,y+CARD_H-46,60,25,new Color(.17f,.25f,.37f,.95f));
                panel(x+CARD_W-68,y+CARD_H-46,48,32,gradeColor(classBucket(car.powerHp)));
                if(focus==indexOf(car)) panel(x+2,y+2,CARD_W-4,3,new Color(.80f,.95f,.25f,1));
                drawCar(x+CARD_W*.58f,y+111f,car.paint);
                boolean owned=game.profile.isCarOwned(indexOf(car));
                boolean selected=game.profile.selected==indexOf(car);
                panel(x+15,y+13,CARD_W-30,42,selected?new Color(.12f,.35f,.21f,1)
                    :owned?new Color(.12f,.25f,.34f,1):new Color(.16f,.25f,.38f,1));
            }
        }
        if(noticeTime>0f) { noticeTime-=delta; panel(390,18,500,44,new Color(.05f,.08f,.14f,.98f)); }

        beginText();
        text("<",41,659,2.4f,new Color(.055f,.095f,.16f,1));
        text("КОЛЛЕКЦИЯ АВТОМОБИЛЕЙ  " + ownedCount() + "/" + VehicleSpec.ALL.length,215,671,1.05f,Color.WHITE);
        text("●  " + money(game.profile.money),1015,682,.95f,new Color(.94f,.88f,.72f,1));
        text("◆  " + game.profile.premium,1017,655,.88f,new Color(.52f,.84f,.52f,1));
        for(int i=0;i<FILTERS.length;i++) text(FILTERS[i],25,568f-i*88f,.95f,i==filter?Color.WHITE:new Color(.78f,.84f,.93f,1));
        text("КЛАСС",22,616,.58f,new Color(.66f,.75f,.88f,1));
        text("МАШИНЫ  /  НАЖМИ НА КАРТОЧКУ, ЧТОБЫ ВЫБРАТЬ ИЛИ КУПИТЬ",207,592,.72f,new Color(.77f,.84f,.93f,1));
        text("‹",1254,555,.95f,Color.WHITE); text("›",1254,205,.95f,Color.WHITE);
        for(int slot=0;slot<6;slot++) {
            int idx=page*6+slot; if(idx>=cars.length) continue;
            VehicleSpec car=cars[idx]; int carIndex=indexOf(car);
            float x=CARD_X[slot%3], y=CARD_Y[slot/3];
            boolean owned=game.profile.isCarOwned(carIndex), selected=game.profile.selected==carIndex;
            text(car.name,x+18,y+CARD_H-31,.82f,Color.WHITE);
            text(Math.round(car.powerHp)+" Л.С.  ·  "+Math.round(car.massKg)+" КГ",x+18,y+CARD_H-66,.66f,new Color(.72f,.81f,.91f,1));
            text("КЛАСС",x+25,y+CARD_H-29,.53f,new Color(.64f,.75f,.9f,1));
            text(FILTERS[classBucket(car.powerHp)],x+CARD_W-58,y+CARD_H-39,.78f,Color.WHITE);
            text(owned?selected?"ВЫБРАНО":"В ГАРАЖЕ":"●  ₽ "+money(game.profile.carPrice(carIndex)),x+23,y+29,.75f,owned?Color.WHITE:new Color(.96f,.83f,.42f,1));
            text(owned?"ОТКРЫТЬ":"КУПИТЬ",x+CARD_W-111,y+29,.62f,new Color(.94f,.97f,1,1));
        }
        if(noticeTime>0f) text(notice,410,32,.72f,Color.WHITE);
        endText();
    }

    private Color gradeColor(int bucket) {
        switch(bucket) {
            case 1:return new Color(.27f,.57f,.37f,1);
            case 2:return new Color(.30f,.49f,.73f,1);
            case 3:return new Color(.58f,.40f,.72f,1);
            case 4:return new Color(.78f,.62f,.14f,1);
            default:return new Color(.75f,.28f,.20f,1);
        }
    }

    private void drawCar(float x,float y,Color paint) {
        ShapeRenderer s=game.uiShapes;
        s.begin(ShapeRenderer.ShapeType.Filled);
        s.setColor(.03f,.04f,.07f,.85f); s.ellipse(x-115,y-12,230,20);
        s.setColor(paint); s.rect(x-99,y,198,33);
        s.triangle(x-67,y+32,x-39,y+65,x+50,y+32);
        s.rect(x-42,y+32,91,27);
        s.setColor(.38f,.62f,.79f,.95f); s.rect(x-31,y+38,40,19); s.rect(x+15,y+38,24,19);
        s.setColor(.05f,.06f,.08f,1); s.circle(x-59,y,19,16); s.circle(x+60,y,19,16);
        s.setColor(.65f,.70f,.76f,1); s.circle(x-59,y,10,14); s.circle(x+60,y,10,14);
        s.setColor(.11f,.13f,.16f,1); s.circle(x-59,y,4,10); s.circle(x+60,y,4,10);
        s.setColor(.95f,.86f,.48f,1); s.rect(x-100,y+19,12,7);
        s.setColor(.95f,.18f,.13f,1); s.rect(x+88,y+19,12,8);
        s.end();
    }
}
