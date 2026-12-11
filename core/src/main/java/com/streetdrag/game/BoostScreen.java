package com.streetdrag.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.math.Vector2;
import com.streetdrag.game.rendering.PbrVehicleFleetRenderer;

/** Sequential small-to-large turbo, bi-turbo, supercharger, and twincharger setup. */
final class BoostScreen extends Base3DScreen {
    private static final float[] ROW_Y = {492f, 388f, 284f, 180f};
    private static final String[] TITLES = {
        "МАЛЫЙ ТУРБОКОМПРЕССОР", "БОЛЬШОЙ ТУРБОКОМПРЕССОР",
        "BI-TURBO  ·  ДВЕ ТУРБИНЫ", "SUPERCHARGER  ·  МЕХАНИЧЕСКИЙ"
    };
    private final VehicleSpec spec;
    private final PbrVehicleFleetRenderer pbr;
    private final VehicleModel fallbackCar;
    private String notice = "";
    private float noticeTime;

    BoostScreen(StreetDragGame game) {
        super(game);
        world = null;
        setBackdrop("images/ui/tuning-bay.jpg", true);
        spec = game.profile.car();
        pbr = new PbrVehicleFleetRenderer(camera, spec);
        pbr.setSkyboxVisible(false);
        fallbackCar = pbr.hasModel(spec) ? null : new VehicleModel(spec);
        if (fallbackCar != null) fallbackCar.setTransform(0f,0f,0f,0f);
        pbr.setTransform(spec,0f,0f,0f,0f);
        camera.fieldOfView=49f;
        camera.position.set(8.2f,3.1f,.2f);
        camera.lookAt(0f,.9f,0f);
        camera.far=110f;
        camera.update();
    }

    @Override public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int sx,int sy,int pointer,int button) {
                Vector2 p=touch(sx,sy);
                if(p.y>=640f && p.x<120f) { game.showTuning(); return true; }
                if(p.x>=700f) {
                    for(int i=0;i<ROW_Y.length;i++) {
                        if(hit(p.x,p.y,700f,ROW_Y[i],550f,88f)) { install(i); return true; }
                    }
                }
                return true;
            }
            @Override public boolean keyDown(int key) {
                if(key==Input.Keys.ESCAPE || key==Input.Keys.BACK) game.showTuning();
                if(key>=Input.Keys.NUM_1 && key<=Input.Keys.NUM_4) install(key-Input.Keys.NUM_1);
                return true;
            }
        });
    }

    private void install(int item) {
        boolean success;
        if(item<3) {
            int target=item+1;
            int current=game.profile.turboStage();
            if(current>=target) {
                notice=current==target?"ЭТА СТУПЕНЬ УЖЕ УСТАНОВЛЕНА":"УЖЕ УСТАНОВЛЕНА СТАРШАЯ СТУПЕНЬ";
                noticeTime=2f;
                return;
            }
            if(current!=target-1) {
                notice="СНАЧАЛА УСТАНОВИ ПРЕДЫДУЩИЙ ТУРБОКОМПРЕССОР";
                noticeTime=2f;
                return;
            }
            success=game.profile.buyNextTurboStage();
            if(success) notice=item==0?"МАЛЫЙ ТУРБОКОМПРЕССОР УСТАНОВЛЕН"
                :item==1?"БОЛЬШАЯ ТУРБИНА УСТАНОВЛЕНА":"BI-TURBO УСТАНОВЛЕН";
            else notice="НЕ ХВАТАЕТ ДЕНЕГ · ₽ "+game.profile.nextTurboStageCost();
        } else {
            boolean already=game.profile.hasSupercharger();
            success=game.profile.toggleSupercharger();
            if(success) notice=already?"SUPERCHARGER СНЯТ":game.profile.turboStage()>0
                ?"TWINCHARGER: ТУРБО + SUPERCHARGER":"SUPERCHARGER УСТАНОВЛЕН";
            else notice="НЕ ХВАТАЕТ ДЕНЕГ · ₽ "+game.profile.superchargerCost();
        }
        noticeTime=2.3f;
    }

    @Override void renderModels(ModelBatch batch) {
        if(fallbackCar!=null) fallbackCar.render(batch,renderEnvironment());
    }

    @Override void renderPbr(float delta) { pbr.render(camera,delta); }

    @Override public void render(float delta) {
        clear(.01f,.018f,.03f);
        renderWorld(delta);
        beginHud();
        panel(0,640,1280,80,new Color(.10f,.115f,.22f,1));
        panel(0,0,1280,125,new Color(.012f,.022f,.04f,.95f));
        button(8,648,92,57,new Color(.72f,.88f,.97f,1));
        panel(38,475,590,155,new Color(.012f,.025f,.05f,.89f));
        panel(38,305,590,142,new Color(.012f,.025f,.05f,.89f));
        for(int i=0;i<4;i++) {
            float y=ROW_Y[i];
            boolean active=i<3?game.profile.turboStage()==i+1:game.profile.hasSupercharger();
            panel(700,y,550,88,new Color(.08f,.13f,.21f,.97f));
            panel(700,y,5,88,active?new Color(.80f,.95f,.25f,1):new Color(.19f,.43f,.63f,1));
            panel(1215,y+22,25,42,active?new Color(.19f,.47f,.29f,1):new Color(.16f,.23f,.34f,1));
        }
        if(noticeTime>0f) panel(320,137,640,43,new Color(.035f,.055f,.10f,.96f));

        beginText();
        text("<",41,659,2.4f,new Color(.055f,.095f,.16f,1));
        text("СИСТЕМА НАДДУВА",125,675,1.55f,Color.WHITE);
        text(spec.name,60,600,.98f,Color.CYAN);
        text("МОЩНОСТЬ  "+Math.round(spec.powerHp*game.profile.engineMultiplier()*game.profile.turboMultiplier())+" Л.С.",60,565,.83f,Color.WHITE);
        text("НАДДУВ  ×"+String.format("%.2f",game.profile.boostMultiplier()),60,532,.78f,Color.YELLOW);
        text("ТЕКУЩАЯ СИСТЕМА",60,420,.72f,new Color(.66f,.75f,.87f,1));
        text(game.profile.inductionSystemName(),60,383,.92f,Color.WHITE);
        text("ТУРБО-СТУПЕНЬ  "+game.profile.turboStage()+" / 3",60,346,.74f,Color.CYAN);
        text(game.profile.hasSupercharger()?"SUPERCHARGER  УСТАНОВЛЕН":"SUPERCHARGER  НЕ УСТАНОВЛЕН",60,313,.69f,Color.LIGHT_GRAY);
        text("●  "+String.format("%,d",game.profile.money).replace(',', ' '),1015,682,.95f,new Color(.94f,.88f,.72f,1));
        for(int i=0;i<4;i++) {
            float y=ROW_Y[i];
            text(TITLES[i],722,y+61,.76f,Color.WHITE);
            if(i<3) {
                int stage=i+1, current=game.profile.turboStage();
                String state= current==stage?"УСТАНОВЛЕНО":current>stage?"ЗАМЕНЁН НА СТАРШИЙ КОМПЛЕКТ":
                    current==stage-1?"СЛЕДУЮЩИЙ ЭТАП":"СНАЧАЛА ПРЕДЫДУЩИЙ ЭТАП";
                int cost=stage==1?32000:stage==2?90000:240000;
                text(state,722,y+35,.62f,current==stage?Color.GREEN:new Color(.68f,.78f,.91f,1));
                text(current>=stage?"✓":"₽ "+String.format("%,d",cost).replace(',', ' '),1078,y+34,.66f,current>=stage?Color.GREEN:Color.YELLOW);
            } else {
                text(game.profile.hasSupercharger()?(game.profile.turboStage()>0?"TWINCHARGER АКТИВЕН":"УСТАНОВЛЕН · НАЖМИ, ЧТОБЫ СНЯТЬ")
                    :"МЕХАНИЧЕСКИЙ НАГНЕТАТЕЛЬ",722,y+35,.62f,game.profile.hasSupercharger()?Color.GREEN:new Color(.68f,.78f,.91f,1));
                text(game.profile.hasSupercharger()?"СНЯТЬ":"₽ "+String.format("%,d",game.profile.superchargerCost()).replace(',', ' '),1078,y+34,.66f,game.profile.hasSupercharger()?Color.WHITE:Color.YELLOW);
            }
        }
        text("НАЗАД К ТЮНИНГУ",60,75,.78f,Color.WHITE);
        if(noticeTime>0f) { noticeTime-=delta; text(notice,340,163,.72f,Color.YELLOW); }
        endText();
    }

    @Override public void dispose() {
        pbr.dispose();
        if(fallbackCar!=null) fallbackCar.dispose();
        super.dispose();
    }
}
