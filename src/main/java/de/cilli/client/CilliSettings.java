package de.cilli.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class CilliSettings extends Screen {
    private final Screen parent;
    CilliSettings(Screen parent) { super(Component.literal("CILLI Settings")); this.parent = parent; }
    private Component label(String key, String title) {
        return Component.literal(title + " : " + (CilliClient.enabled(key) ? "ON" : "OFF"));
    }
    @Override protected void init() {
        String[] keys = {"hud","fps","coordinates","armor"};
        String[] titles = {"HUD","FPS","Coordinates","Armor HUD"};
        int top = Math.max(30, height/2-48);
        int bw = Math.min(180,width-20);
        for (int i=0;i<keys.length;i++) {
            String key=keys[i], title=titles[i];
            addRenderableWidget(Button.builder(label(key,title), b -> {
                CilliClient.toggle(key);
                b.setMessage(label(key,title));
            }).bounds((width-bw)/2,top+i*22,bw,20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
            .bounds((width-bw)/2,top+92,bw,20).build());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float delta) {
        g.fill(0,0,width,height,0xFF171411);
        g.fill(0,0,width,3,0xFFFF922B);
        int top=Math.max(30,height/2-48);
        CilliClient.logo(g,(width-CilliClient.LOGO_WIDTH*2)/2,Math.max(4,top-28),2);
        super.extractRenderState(g,mx,my,delta);
    }
    @Override public void onClose() { Minecraft.getInstance().setScreenAndShow(parent); }
}
