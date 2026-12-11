package com.streetdrag.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

abstract class Base3DScreen extends ScreenAdapter {
    final StreetDragGame game;
    final ModelBatch modelBatch = new ModelBatch();
    final PerspectiveCamera camera = new PerspectiveCamera(62f, StreetDragGame.HUD_W, StreetDragGame.HUD_H);
    final Environment fallbackEnvironment = new Environment();
    World3D world;
    private Texture backdrop;
    private boolean backdropBehindWorld;

    Base3DScreen(StreetDragGame game) {
        this.game=game;
        fallbackEnvironment.set(ColorAttribute.createAmbientLight(.46f,.48f,.54f,1f));
        fallbackEnvironment.add(new DirectionalLight().set(.8f,.84f,.92f,-.4f,-1f,-.3f));
        camera.near=.1f;
        camera.far=700f;
        camera.up.set(0,1,0);
    }

    void clear(float r,float g,float b) {
        Gdx.gl.glViewport(0,0,Gdx.graphics.getWidth(),Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(r,g,b,1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        Gdx.gl.glDisable(GL20.GL_BLEND);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
    }

    Environment renderEnvironment() {
        return world != null ? world.environment : fallbackEnvironment;
    }

    void setBackdrop(String internalPath, boolean behindWorld) {
        if (backdrop != null) backdrop.dispose();
        backdrop = new Texture(Gdx.files.internal(internalPath));
        backdrop.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        backdropBehindWorld = behindWorld;
    }

    /** Draws the selected art plate while the HUD viewport is active. */
    void drawBackdrop(float alpha) {
        if (backdrop == null) return;
        game.uiBatch.begin();
        game.uiBatch.setColor(1f,1f,1f,alpha);
        game.uiBatch.draw(backdrop, 0f, 0f, StreetDragGame.HUD_W, StreetDragGame.HUD_H);
        game.uiBatch.setColor(Color.WHITE);
        game.uiBatch.end();
    }

    private void drawBackdropBehindWorld() {
        if (!backdropBehindWorld || backdrop == null) return;
        beginHud();
        drawBackdrop(1f);
        Gdx.gl.glDisable(GL20.GL_BLEND);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
    }

    void renderWorld() {
        renderWorld(0f);
    }

    void renderWorld(float delta) {
        drawBackdropBehindWorld();
        camera.update();
        modelBatch.begin(camera);
        if(world!=null) world.render(modelBatch);
        renderModels(modelBatch);
        modelBatch.end();

        renderPbr(delta);

        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
    }

    void renderPbr(float delta) {
        // PBR rendering hook for vehicle models.
    }

    abstract void renderModels(ModelBatch batch);

    void beginHud() {
        game.hudViewport.apply();
        game.hudCamera.update();
        game.uiBatch.setProjectionMatrix(game.hudCamera.combined);
        game.uiShapes.setProjectionMatrix(game.hudCamera.combined);
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    void panel(float x,float y,float w,float h,Color color) {
        game.uiShapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.uiShapes.setColor(color);
        game.uiShapes.rect(x,y,w,h);
        game.uiShapes.end();
    }

    void button(float x,float y,float w,float h,Color color) {
        game.uiShapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.uiShapes.setColor(color); game.uiShapes.rect(x,y,w,h);
        game.uiShapes.setColor(1f,1f,1f,.18f); game.uiShapes.rect(x,y+h-3,w,3);
        game.uiShapes.end();
    }

    void beginText() { game.uiBatch.begin(); }
    void text(String value,float x,float y,float scale,Color color) {
        game.font.getData().setScale(scale); game.font.setColor(color);
        game.font.draw(game.uiBatch,value,x,y);
    }
    void endText() { game.uiBatch.end(); }

    Vector2 touch(int sx,int sy) {
        return game.hudViewport.unproject(new Vector2(sx,sy));
    }

    boolean hit(float x,float y,float bx,float by,float bw,float bh) {
        return x>=bx && x<=bx+bw && y>=by && y<=by+bh;
    }

    @Override public void dispose() {
        if(world!=null) world.dispose();
        if(backdrop!=null) backdrop.dispose();
        modelBatch.dispose();
    }
}
