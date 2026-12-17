package com.example.xcparty.client;

import com.example.xcparty.XcParty;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.brigadier.Command;
import java.io.InputStream;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

/** Skins live in config/xcparty/skins/<name>.png (64x64, classic/wide arms). */
@EventBusSubscriber(modid = XcParty.MODID, value = Dist.CLIENT)
public class ClientSkins {
    private static final Map<String, ResourceLocation> CACHE = new HashMap<>();

    public static Path dir() {
        Path p = FMLPaths.CONFIGDIR.get().resolve("xcparty/skins");
        try { Files.createDirectories(p); } catch (Exception ignored) {}
        return p;
    }

    public static ResourceLocation get(String name) {
        if (name == null || name.isEmpty()) return null;
        if (CACHE.containsKey(name)) return CACHE.get(name);
        ResourceLocation loc = null;
        Path f = dir().resolve(name + ".png");
        if (Files.exists(f)) {
            try (InputStream in = Files.newInputStream(f)) {
                NativeImage img = NativeImage.read(in);
                if (img.getWidth() == 64 && img.getHeight() == 64) {
                    loc = ResourceLocation.fromNamespaceAndPath(XcParty.MODID, "skin/" + name);
                    Minecraft.getInstance().getTextureManager().register(loc, new DynamicTexture(img));
                } else img.close();
            } catch (Exception ignored) {}
        }
        CACHE.put(name, loc);
        return loc;
    }

    public static void clear() { CACHE.clear(); }

    private static String clean(String s) {
        return s.toLowerCase().replaceAll("\\.png$", "").replaceAll("[^a-z0-9_]", "_");
    }

    private static void msg(String s) {
        var p = Minecraft.getInstance().player;
        if (p != null) p.displayClientMessage(Component.literal(s), false);
    }

    @SubscribeEvent
    public static void commands(RegisterClientCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("partyskin")
            .then(Commands.literal("upload").executes(c -> {
                Minecraft.getInstance().execute(ClientSkins::upload);
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("folder").executes(c -> {
                Util.getPlatform().openPath(dir());
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("list").executes(c -> {
                try (Stream<Path> s = Files.list(dir())) {
                    msg("Skins: " + String.join(", ", s.map(x -> x.getFileName().toString())
                        .filter(x -> x.endsWith(".png")).map(x -> x.substring(0, x.length() - 4)).toList()));
                } catch (Exception ex) { msg("Could not read skin folder."); }
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("reload").executes(c -> { clear(); msg("Skins reloaded."); return Command.SINGLE_SUCCESS; })));
    }

    private static void upload() {
        String path;
        try (MemoryStack st = MemoryStack.stackPush()) {
            PointerBuffer filters = st.mallocPointer(1);
            filters.put(st.UTF8("*.png")).flip();
            path = TinyFileDialogs.tinyfd_openFileDialog("Choose a 64x64 skin PNG", "", filters, "PNG skin", false);
        }
        if (path == null) { msg("No file chosen."); return; }
        try {
            Path src = Paths.get(path);
            String name = clean(src.getFileName().toString());
            Files.copy(src, dir().resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
            CACHE.remove(name);
            msg("Imported skin '" + name + "'. Apply it with /party skin <slot> " + name);
        } catch (Exception ex) { msg("Import failed: " + ex.getMessage()); }
    }
}
