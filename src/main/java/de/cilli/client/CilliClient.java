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
    static void toggle(String key) {
        config.setProperty(key, Boolean.toString(!enabled(key)));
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
    @Override public void onInitializeClient() {
        var root = FabricLoader.getInstance().getGameDir();
        config.setProperty("armor", "true");
        config.setProperty("fps", "true");
        config.setProperty("coordinates", "true");
        config.setProperty("hud", "true");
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
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof TitleScreen) && !(screen instanceof PauseScreen)) return;
            Screens.getButtons(screen).add(Button.builder(Component.literal("CILLI"), b ->
                client.setScreenAndShow(new CilliSettings(screen)))
                .bounds(6, height - 26, 76, 20).build());
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterExtract(screen).register((s, g, mx, my, tick) -> {
                    int scale = Math.max(1, Math.min(3, width / 100));
                    int lx = (width - LOGO_WIDTH * scale) / 2;
                    g.fill(lx - 5, 3, lx + LOGO_WIDTH * scale + 5, 8 + 12 * scale, 0xF01B1511);
                    logo(g, lx, 5, scale);
                });
            }
        });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("cilli", "hud"), (graphics, delta) -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null || !enabled("hud")) return;
            int y = 8;
            graphics.fill(6, y, 142, y + 28, 0xD91B1B1B);
            graphics.fill(6, y, 8, y + 28, ORANGE);
            logo(graphics, 12, y + 2, 2);
            y += 32;
            if (Boolean.parseBoolean(config.getProperty("fps"))) {
                graphics.text(mc.font, "FPS: " + mc.getFps(), 10, y, WHITE, true);
                y += 12;
            }
            if (Boolean.parseBoolean(config.getProperty("coordinates"))) {
                var p = mc.player.blockPosition();
                graphics.text(mc.font, "XYZ: " + p.getX() + " / " + p.getY() + " / " + p.getZ(), 10, y, WHITE, true);
                y += 14;
            }
            if (enabled("armor")) {
                graphics.fill(6, y, 90, y + 26, 0xD91B1B1B);
                int ax = 9;
                for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    var stack = mc.player.getItemBySlot(slot);
                    graphics.fill(ax, y+3, ax+18, y+23, 0xFF302820);
                    if (!stack.isEmpty()) {
                        graphics.item(stack, ax+1, y+4);
                        graphics.itemBar(stack, ax+1, y+4);
                    }
                    ax += 20;
                }
            }
        });
    }
}
