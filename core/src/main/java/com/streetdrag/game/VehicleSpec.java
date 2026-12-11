package com.streetdrag.game;

import com.badlogic.gdx.graphics.Color;

/** Data-only vehicle catalogue. Values are gameplay estimates, not manufacturer claims. */
public final class VehicleSpec {
    public final String id, name;
    public final float massKg, powerHp, torqueNm, dragArea;
    public final boolean awd;
    public final Color paint;

    public VehicleSpec(String id, String name, float massKg, float powerHp, float torqueNm,
                       float dragArea, boolean awd, Color paint) {
        this.id=id; this.name=name; this.massKg=massKg; this.powerHp=powerHp;
        this.torqueNm=torqueNm; this.dragArea=dragArea; this.awd=awd; this.paint=new Color(paint);
    }

    public CarPhysics newPhysics() {
        return new CarPhysics(massKg, powerHp, torqueNm, dragArea, awd);
    }

    public static final VehicleSpec[] ALL = {
        new VehicleSpec("audi_rs2", "AUDI RS2 AVANT", 1595, 315, 410, .82f, true, new Color(.035f,.16f,.42f,1)),
        new VehicleSpec("audi_80", "AUDI QUATTRO 80", 1320, 170, 220, .80f, true, new Color(.48f,.50f,.52f,1)),
        new VehicleSpec("kia_rio", "KIA RIO", 1150, 105, 140, .78f, false, new Color(.63f,.48f,.08f,1)),
        new VehicleSpec("solaris", "HYUNDAI SOLARIS", 1200, 123, 150, .78f, false, new Color(.33f,.12f,.40f,1)),
        new VehicleSpec("camry", "TOYOTA CAMRY", 1450, 185, 230, .76f, false, new Color(.72f,.73f,.75f,1)),
        new VehicleSpec("gti", "VW GOLF GTI", 1350, 225, 320, .72f, false, new Color(.72f,.08f,.07f,1)),
        new VehicleSpec("bmw_m3", "BMW M3 CS TOURING", 1500, 285, 400, .70f, false, new Color(.035f,.16f,.78f,1)),
        new VehicleSpec("gtr_r35", "NISSAN GT-R R35", 1740, 425, 550, .75f, true, new Color(.045f,.05f,.06f,1)),
        new VehicleSpec("911_turbo", "PORSCHE 911 TURBO S", 1640, 520, 700, .70f, true, new Color(.78f,.78f,.72f,1)),
        new VehicleSpec("silvia_s15", "NISSAN SILVIA S15", 1250, 350, 420, .80f, false, new Color(.84f,.84f,.88f,1)),
        new VehicleSpec("bmw_m5", "BMW M5 F90", 1930, 625, 750, .88f, true, new Color(.08f,.12f,.18f,1)),
        new VehicleSpec("stagea", "NISSAN STAGEA 260RS", 1720, 280, 370, .92f, true, new Color(.15f,.18f,.22f,1)),
        new VehicleSpec("audi_rs7_c8", "AUDI RS7 SPORTBACK C8", 2050, 630, 850, .83f, true, new Color(.12f,.13f,.15f,1)),
        new VehicleSpec("amg_gtr", "MERCEDES-AMG GT R", 1630, 585, 700, .74f, false, new Color(.06f,.38f,.20f,1)),
        new VehicleSpec("luxury_suv", "LUXURY SUV", 2250, 520, 750, .94f, true, new Color(.12f,.15f,.19f,1)),
        new VehicleSpec("retro_city", "RETRO CITY TURBO", 1100, 180, 250, .78f, false, new Color(.63f,.14f,.10f,1)),
        new VehicleSpec("bmw_m5_touring_g99", "BMW M5 TOURING G99", 2475, 727, 1000, .92f, true, new Color(.09f,.12f,.18f,1)),
        new VehicleSpec("audi_rs6_c7", "AUDI RS6 AVANT C7", 1930, 560, 700, .86f, true, new Color(.15f,.18f,.23f,1)),
        new VehicleSpec("audi_rs6_c8", "AUDI RS6 AVANT C8", 2075, 600, 800, .86f, true, new Color(.10f,.12f,.16f,1)),
        new VehicleSpec("amg_e63_w212", "MERCEDES-AMG E63 W212", 1840, 525, 630, .88f, false, new Color(.13f,.16f,.20f,1)),
        new VehicleSpec("amg_e63_w213", "MERCEDES-AMG E63 W213", 1950, 612, 850, .89f, true, new Color(.08f,.09f,.12f,1)),
        new VehicleSpec("bmw_m3_touring_g81", "BMW M3 TOURING G81", 1865, 510, 650, .83f, true, new Color(.04f,.16f,.48f,1)),
        new VehicleSpec("audi_rs4_avant", "AUDI RS4 AVANT", 1790, 450, 600, .82f, true, new Color(.38f,.06f,.05f,1)),
        new VehicleSpec("subaru_22b", "SUBARU IMPREZA WRX STI 22B", 1270, 280, 363, .84f, true, new Color(.05f,.19f,.65f,1)),
        new VehicleSpec("subaru_wrx_fox", "SUBARU WRX STI ЛИСА",  1390, 280, 353, .86f, true, new Color(.04f,.18f,.62f,1)),
        new VehicleSpec("ford_focus_rs", "FORD FOCUS RS", 1599, 350, 470, .84f, true, new Color(.14f,.25f,.66f,1)),
        new VehicleSpec("porsche_911_gt3_rs", "PORSCHE 911 GT3 RS", 1450, 525, 465, .69f, false, new Color(.91f,.88f,.75f,1)),
        new VehicleSpec("bmw_m4_gt3", "BMW M4 GT3", 1250, 590, 700, .68f, false, new Color(.03f,.20f,.64f,1)),
        new VehicleSpec("supra_mk4", "TOYOTA SUPRA MK4", 1490, 320, 441, .76f, false, new Color(.62f,.13f,.08f,1)),
        new VehicleSpec("amg_c63_w204", "MERCEDES-AMG C63 W204", 1730, 457, 600, .82f, false, new Color(.10f,.12f,.16f,1)),
        new VehicleSpec("audi_rs7_c7", "AUDI RS7 SPORTBACK C7", 1930, 560, 700, .82f, true, new Color(.16f,.18f,.22f,1)),
        new VehicleSpec("amg_e63_s_estate_w213", "AMG E63 S ESTATE W213", 2020, 612, 850, .89f, true, new Color(.08f,.09f,.12f,1))
    };
}
