package com.alemdoequilibrio.game;

/** Contrato de integração em pixels do mundo. O corredor é uma regra do santuário,
 * não uma exigência da conservação de energia eletrostática. */
public final class RuinsSealMechanics {
    public static final int WIDTH = 1800, HEIGHT = 1800;
    public static final int CENTER_X = 900, CENTER_Y = 820;
    public static final int INNER_RADIUS = 140, FIRST_RADIUS = 260, SECOND_RADIUS = 400;
    public static final int ENTRY_Y = 1560, EXIT_Y = 300;
    public static final int SPAWN_X = 60, SPAWN_Y = 1540, RETURN_X = 1700, RETURN_Y = 280;
    public static final double TOLERANCE = 30, INTERACTION_RADIUS = 30;
    public static final String[] START_IDS = {"RUINS_SEAL_1_START", "RUINS_SEAL_2_START"};
    public static final String[] END_IDS = {"RUINS_SEAL_1_END", "RUINS_SEAL_2_END"};
    public static int radius(int pair) { return pair == 0 ? FIRST_RADIUS : SECOND_RADIUS; }
    public static int startY(int pair) { return CENTER_Y + radius(pair); }
    public static int endY(int pair) { return CENTER_Y - radius(pair); }
    private int active = -1;
    private double lastX, lastY, angle, swept;
    private String status = "Ative o selo inicial";
    public int activePair() { return active; }
    public String status() { return status; }
    public void reset() { active = -1; swept = 0; status = "Ative o selo inicial"; }
    public static double distance(double x, double y) { return Math.hypot(x-CENTER_X,y-CENTER_Y); }
    public static boolean near(double x,double y,double targetY) {
        return Math.hypot(x-CENTER_X,y-targetY) <= INTERACTION_RADIUS;
    }
    // Potencial relativo de uma fonte central positiva: r em pixels, 2600 em unidades relativas × px.
    // A regularização em r=1 é gráfica; não é um cálculo de potencial SI nem depende da carga do herói.
    public static double potential(double x,double y) { return 2600 / Math.max(1,distance(x,y)); }
    public double deltaPotential(double x,double y) {
        return active < 0 ? 0 : potential(x,y) - 2600.0/radius(active);
    }
    public boolean begin(int pair,double x,double y) {
        if (pair < 0 || pair > 1 || !near(x,y,startY(pair))) return false;
        active = pair; lastX=x; lastY=y; angle=Math.atan2(y-CENTER_Y,x-CENTER_X); swept=0;
        status="Conexão ativa · siga a faixa";
        return true;
    }
    public void advance(double x,double y) {
        if(active<0) return;
        double d=Math.hypot(x-lastX,y-lastY);
        int steps=Math.max(1,(int)Math.ceil(d/5));
        for(int i=1;i<=steps;i++){
            double t=(double)i/steps;
            if(Math.abs(distance(lastX+(x-lastX)*t,lastY+(y-lastY)*t)-radius(active))>TOLERANCE){
                active=-1; swept=0; status="Conexão interrompida · retorne ao início"; return;
            }
        }
        double next=Math.atan2(y-CENTER_Y,x-CENTER_X);
        swept+=Math.atan2(Math.sin(next-angle),Math.cos(next-angle));
        angle=next; lastX=x; lastY=y;
    }
    public boolean finish(int pair,double x,double y){
        if(active!=pair) return false;
        advance(x,y);
        if(active!=pair || !near(x,y,endY(pair)) || Math.abs(swept)<Math.PI-0.25) return false;
        active=-1; status="Par de selos estabilizado"; return true;
    }
}
