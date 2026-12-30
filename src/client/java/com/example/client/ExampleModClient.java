package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;

import java.util.UUID;

public class ExampleModClient implements ClientModInitializer {
    private UUID target;
    private String targetName = "";

    @Override
    public void onInitializeClient() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof PlayerEntity enemy && !enemy.isInvisible()) {
                target = enemy.getUuid();
                targetName = enemy.getName().getString();
            }
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null) {
                target = null;
                return;
            }
            if (target == null || client.options.hudHidden) return;

            PlayerEntity enemy = client.world.getPlayerByUuid(target);
            String text;
            int color;
            if (enemy == null) {
                text = targetName + ": hilang (vanish / jauh)";
                color = 0xFFAAAAAA;
            } else if (enemy.isInvisible()) {
                text = targetName + ": INVISIBLE, kemungkinan immune";
                color = 0xFFFF5555;
            } else {
                text = targetName + ": kelihatan, bisa dicoba pukul";
                color = 0xFF55FF55;
            }

            context.drawCenteredTextWithShadow(client.textRenderer, text,
                    context.getScaledWindowWidth() / 2,
                    context.getScaledWindowHeight() / 2 + 20, color);
        });
    }
}
