package de.cilli.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import java.nio.file.*;
import java.util.Properties;
import org.slf4j.LoggerFactory;

public final class CilliClient implements ClientModInitializer {
    private static final int ORANGE = 0xFFFF922B;
    private static final int WHITE = 0xFFF5F5F5;
    @Override public void onInitializeClient() {
        var root = FabricLoader.getInstance().getGameDir();
        var config = new Properties();
        config.setProperty("fps", "true");
        config.setProperty("coordinates", "true");
        config.setProperty("hud", "true");
        try {
            var path = root.resolve("config/cilli.properties");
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
        if (!Boolean.parseBoolean(config.getProperty("hud"))) return;
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("cilli", "hud"), (graphics, delta) -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            int y = 8;
            graphics.fill(6, y, 142, y + 15, 0xD91B1B1B);
            graphics.drawString(mc.font, "CILLI", 10, y + 4, ORANGE, true);
            y += 17;
            if (Boolean.parseBoolean(config.getProperty("fps"))) {
                graphics.drawString(mc.font, "FPS: " + mc.getFps(), 10, y, WHITE, true);
                y += 12;
            }
            if (Boolean.parseBoolean(config.getProperty("coordinates"))) {
                var p = mc.player.blockPosition();
                graphics.drawString(mc.font, "XYZ: " + p.getX() + " / " + p.getY() + " / " + p.getZ(), 10, y, WHITE, true);
            }
        });
    }
}
