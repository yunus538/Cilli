package de.cilli.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import java.nio.file.*;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.Properties;
import org.slf4j.LoggerFactory;

public final class CilliClient implements ClientModInitializer {
    private static final int ORANGE = 0xFFFF922B;
    private static final int WHITE = 0xFFF5F5F5;
    private static final Properties config = new Properties();
    private static Path configPath;
    static boolean enabled(String key) { return Boolean.parseBoolean(config.getProperty(key, "true")); }
    static int pos(String key,int fallback) { try { return Integer.parseInt(config.getProperty(key, ""+fallback)); } catch(NumberFormatException e) { return fallback; } }
    static void move(String key,int x,int y) { config.setProperty(key+".x", ""+x); config.setProperty(key+".y", ""+y); save(); }
    static void toggle(String key) {
        config.setProperty(key, Boolean.toString(!enabled(key))); save(); }
    static void save() {
        try (var out = Files.newOutputStream(configPath)) { config.store(out, "CILLI HUD settings"); }
        catch (java.io.IOException e) { LoggerFactory.getLogger("CILLI").warn("Cannot save settings", e); }
    }
    static void logo(GuiGraphicsExtractor g, int x, int y, int scale) {
        // Draw the original pixel lettering using the already tested fill API.
        for (int i = 0; i < LOGO.length; i++) {
            String row = LOGO[i];
            for (int j = 0; j < row.length(); j++) {
                char c = row.charAt(j);
                if (c == '.') continue;
                int color = c == 'o' ? 0xFF27150D : c == 's' ? 0xFFA8440B : 0xFFFF922B;
                g.fill(x+j*scale,y+i*scale,x+(j+1)*scale,y+(i+1)*scale,color);
            }
        }
    }
    static final int LOGO_WIDTH = 30;
    private static final String[] LOGO = {"..............................","..ooooooooooooo..oooo..ooooo..",".ooxxxxoxxxoxxo..oxxo..oxxxo..",".oxxsssosxsoxxo..oxxo..osxso..",".oxxoooooxooxxo..oxxo..ooxoo..",".oxxo...oxooxxo..oxxo...oxo...",".oxxo...oxooxxo..oxxo...oxo...",".oxxoooooxooxxooooxxoooooxoo..",".osxxxxoxxxoxxxxxoxxxxxoxxxo..",".oossssosssosssssosssssossso..","..oooooooooooooooooooooooooo..",".............................."};
    private Screen activeScreen;
    private boolean shift, leftDown, rightDown;
    private final java.util.ArrayDeque<Long> leftClicks=new java.util.ArrayDeque<>(), rightClicks=new java.util.ArrayDeque<>();
    private static int lc,rc;
    private Integer oldFov;
    static void set(String k,int v){config.setProperty(k,""+v);save();}
    static int tint(String k){return switch(Math.floorMod(pos(k+".color",0),4)){case 1->0xFF55DD66;case 2->0xFF66BBFF;case 3->0xFFFFFFFF;default->ORANGE;};}

    @Override public void onInitializeClient() {
        var root = FabricLoader.getInstance().getGameDir();
        config.setProperty("armor", "true");
        config.setProperty("fps", "true");
        config.setProperty("coordinates", "true");
        config.setProperty("hud", "true");
        for(String k:new String[]{"ping","effects","keystrokes","cps","zoom"}) config.setProperty(k,"false");
        try {
            var path = root.resolve("config/cilli.properties");
            configPath = path;
            Files.createDirectories(path.getParent());
            if (Files.exists(path)) { try (var in = Files.newInputStream(path)) { config.load(in); } }
            else { try (var out = Files.newOutputStream(path)) { config.store(out, "CILLI HUD settings"); } }
            var pack = root.resolve("resourcepacks/CILLI V2.zip");
            Files.createDirectories(pack.getParent());
            if (Files.notExists(pack)) {
                try (var in = CilliClient.class.getResourceAsStream("/cilli-pack.zip")) {
                    if (in != null) Files.copy(in, pack);
                }
            }
        } catch (java.io.IOException e) { LoggerFactory.getLogger("CILLI").warn("CILLI setup failed", e); }
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            CilliInput.refresh();
            if(activeScreen instanceof CilliSettings settings) settings.updateEditor();
            boolean down = CilliInput.key(229);
            if (down && !shift && client.player != null && activeScreen == null) client.setScreenAndShow(new CilliSettings(null));
            shift = down;
            boolean l=CilliInput.mouse(1),r=CilliInput.mouse(4);
            long now=System.nanoTime();
            if(client.player!=null&&activeScreen==null){if(l&&!leftDown)leftClicks.add(now);if(r&&!rightDown)rightClicks.add(now);}
            leftDown=l;rightDown=r;
            while(!leftClicks.isEmpty()&&now-leftClicks.peek()>1000000000L)leftClicks.remove();
            while(!rightClicks.isEmpty()&&now-rightClicks.peek()>1000000000L)rightClicks.remove();
            lc=leftClicks.size();rc=rightClicks.size();
            boolean zoom=enabled("zoom")&&client.player!=null&&activeScreen==null&&CilliInput.key(6);
            if(zoom&&oldFov==null){oldFov=client.options.fov().get();client.options.fov().set(30);}
            if(!zoom&&oldFov!=null){client.options.fov().set(oldFov);oldFov=null;}

        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            activeScreen = screen;
            ScreenEvents.remove(screen).register(removed -> { if (activeScreen == removed) activeScreen = null; });
            if (!(screen instanceof TitleScreen) && !(screen instanceof PauseScreen)) return;
            Screens.getWidgets(screen).add(Button.builder(Component.literal("CILLI"), b ->
                client.setScreenAndShow(new CilliSettings(screen)))
                .bounds(6, height - 26, 76, 20).build());
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterExtract(screen).register((s, g, mx, my, tick) -> {
                    int scale = Math.max(1, Math.min(3, width / 100));
                    scale=1;
                    int lx = width - LOGO_WIDTH * scale - 12;
                    
                    int side=Math.max(0,(width-230)/2);
                    if(side>8){
                        g.fill(0,0,side-4,height,0xDD161412);
                        g.fill(width-side+4,0,width,height,0xDD161412);
                        g.fill(side-5,0,side-3,height,ORANGE);
                        g.fill(width-side+3,0,width-side+5,height,ORANGE);
                    }
                    g.fill(0,0,width,2,ORANGE);
                    g.fill(lx-12,height-37,width-3,height-3,0xF01B1511);
                    logo(g,lx,height-34,scale);
                    g.text(client.font,"by Yunus",lx-8,height-19,WHITE,true);
                });
            }
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("cilli", "hud"), (graphics, delta) -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null || activeScreen instanceof CilliSettings || !enabled("hud")) return;
            for (String key : KEYS) if (enabled(key)) draw(graphics,key,pos(key+".x",6),pos(key+".y",defaultY(key)),false);
        });
    }
    static final String[] KEYS={"brand","fps","coordinates","armor","ping","effects","keystrokes","cps"};
    static final String[] TITLES={"CILLI","FPS","Coordinates","Armor HUD","Ping","Effects","Keystrokes","CPS"};
    static int defaultY(String k) { for(int i=0;i<KEYS.length;i++) if(KEYS[i].equals(k)) return new int[]{8,48,66,84,120,138,170,216}[i]; return 8; }
    static int boxW(String k) { return switch(k) { case "armor" -> 100; case "coordinates" -> 180; case "brand" -> 84; case "effects" -> 150; default -> 100; }; }
    static int boxH(String k) { return switch(k) { case "armor","brand" -> 38; case "keystrokes" -> 42; default -> 16; }; }
    static void draw(GuiGraphicsExtractor g,String k,int x,int y,boolean preview) {
        var mc=Minecraft.getInstance(); int w=boxW(k), h=boxH(k);
        g.fill(x,y,x+w,y+h,(Math.max(0,Math.min(255,pos(k+".opacity",217)))<<24)|0x1B1B1B); g.fill(x,y,x+2,y+h,tint(k));
        if(k.equals("brand")) { logo(g,x+8,y+2,2); g.text(mc.font,"by Yunus",x+8,y+25,WHITE,true); return; }
        if(k.equals("armor")) { int ax=x+4; for(var slot:new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET}) {
            g.fill(ax,y+3,ax+22,y+31,0xFF302820);
            if(mc.player!=null) { var stack=mc.player.getItemBySlot(slot); if(!stack.isEmpty()) { g.item(stack,ax+3,y+4); if(stack.getMaxDamage()>0) { int pct=Math.max(0,Math.min(100,100*(stack.getMaxDamage()-stack.getDamageValue())/stack.getMaxDamage())); int color=pct>60?0xFF55DD66:pct>25?0xFFFFCC33:0xFFFF4444; g.fill(ax+2,y+22,ax+20,y+24,0xFF111111); g.fill(ax+2,y+22,ax+2+18*pct/100,y+24,color); g.text(mc.font,pct+"%",ax+1,y+25,color,false); } } } ax+=24; } return; }
        String label=switch(k) { case "cps" -> "CPS: "+lc+" / "+rc; case "fps" -> "FPS: "+mc.getFps(); case "coordinates" -> mc.player==null?"XYZ: --": "XYZ: "+mc.player.blockPosition().getX()+" / "+mc.player.blockPosition().getY()+" / "+mc.player.blockPosition().getZ(); case "ping" -> "Ping: "+(mc.player!=null && mc.getConnection()!=null && mc.getConnection().getPlayerInfo(mc.player.getUUID())!=null ? mc.getConnection().getPlayerInfo(mc.player.getUUID()).getLatency()+" ms":"--"); case "effects" -> "Effects: "+(mc.player==null?0:mc.player.getActiveEffects().size()); default -> ""; };
        if(k.equals("keystrokes")) { int[] codes={26,4,22,7}; String[] names={"W","A","S","D"}; for(int i=0;i<4;i++){ int bx=x+(i==0?39:15+(i-1)*24), by=y+(i==0?2:22); boolean pressed=CilliInput.key(codes[i]); g.fill(bx,by,bx+22,by+18,pressed?ORANGE:0xFF35302C); g.text(mc.font,names[i],bx+8,by+5,WHITE,false); } return; }
        g.text(mc.font,label,x+6,y+4,tint(k),true);
    }
}
