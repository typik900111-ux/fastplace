package com.example.fastplace;

import java.lang.reflect.Field;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;

@Mod(modid = "fastplace", name = "FastPlace", version = "1.0",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class FastPlace {

    private KeyBinding toggleKey;
    private boolean enabled = true;
    private Field delayField;

    @EventHandler
    public void init(FMLInitializationEvent event) {
        toggleKey = new KeyBinding("Fast place on/off", Keyboard.KEY_R, "FastPlace");
        ClientRegistry.registerKeyBinding(toggleKey);
        delayField = ReflectionHelper.findField(Minecraft.class,
                "field_71467_ac", "rightClickDelayTimer");
        FMLCommonHandler.instance().bus().register(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        if (toggleKey.isPressed()) {
            enabled = !enabled;
            mc.thePlayer.addChatMessage(new ChatComponentText(
                    "FastPlace: " + (enabled ? "включен" : "выключен")));
        }

        if (!enabled || mc.currentScreen != null) return;
        if (mc.thePlayer.getHeldItem() == null
                || !(mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock)) return;

        try {
            delayField.setInt(mc, 0);
        } catch (Exception ignored) {
        }
    }
}
