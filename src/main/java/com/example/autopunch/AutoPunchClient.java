package com.example.autopunch;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.SwordItem;
import org.lwjgl.glfw.GLFW;

public class AutoPunchClient implements ClientModInitializer {
    public static boolean isEnabled = false;
    public static float delay = 2.0f; // seconds (default 2 seconds)
    public static boolean hitPlayers = true;
    public static boolean hitHostileMobs = true;
    public static boolean onlyWeapon = false;
    
    private static KeyBinding openMenuKey;
    private static long lastHitTime = 0;
    private static boolean wasEnabled = false;

    @Override
    public void onInitializeClient() {
        // Register keybinding
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.autopunch.open_menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_SHIFT,
            "category.autopunch"
        ));

        // Tick event
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Check for menu key press
            while (openMenuKey.wasPressed()) {
                isEnabled = !isEnabled;
                if (isEnabled) {
                    client.setScreen(new ModMenu());
                }
            }

            // Auto-punch logic
            if (isEnabled && client.world != null && client.player != null) {
                long currentTime = System.currentTimeMillis();
                
                // Check delay
                if (currentTime - lastHitTime >= (delay * 1000)) {
                    // Check weapon requirement
                    if (onlyWeapon) {
                        var item = client.player.getMainHandStack().getItem();
                        if (!(item instanceof SwordItem)) {
                            return;
                        }
                    }

                    // Find target
                    Entity target = findTarget(client.player);
                    
                    if (target != null) {
                        // Perform attack
                        client.player.attack(target);
                        client.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                        lastHitTime = currentTime;
                    }
                }
            }
            
            wasEnabled = isEnabled;
        });
    }

    private Entity findTarget(PlayerEntity player) {
        double range = 4.0; // Attack range
        Entity closestTarget = null;
        double closestDistance = range;

        var world = player.getWorld();
        var entities = world.getEntitiesByClass(LivingEntity.class, 
            player.getBoundingBox().expand(range), 
            entity -> entity != null && !entity.isDead());
        
        for (LivingEntity living : entities) {
            if (living == player) continue;

            double distance = player.squaredDistanceTo(living);
            if (distance > closestDistance * closestDistance) continue;

            boolean isValidTarget = false;

            if (living instanceof PlayerEntity otherPlayer) {
                if (hitPlayers && otherPlayer != player) {
                    isValidTarget = true;
                }
            } else if (living instanceof HostileEntity) {
                if (hitHostileMobs) {
                    isValidTarget = true;
                }
            }

            if (isValidTarget && distance < closestDistance * closestDistance) {
                closestDistance = Math.sqrt(distance);
                closestTarget = living;
            }
        }

        return closestTarget;
    }
}
