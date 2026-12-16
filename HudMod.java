package hudmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class HudMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.of("hudmod", "hud"),
                (context, tickCounter) -> render(context));
    }

    private void render(DrawContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) {
            return;
        }

        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry entry =
                    mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) {
                ping = entry.getLatency();
            }
        }

        String address = mc.getCurrentServerEntry() != null
                ? mc.getCurrentServerEntry().address
                : "Tek oyunculu";

        drawText(context, mc, "FPS: " + mc.getCurrentFps(), 5, 5);
        drawText(context, mc, "Ping: " + ping + " ms", 5, 17);
        drawText(context, mc, "IP: " + address, 5, 29);

        int y = 43;
        EquipmentSlot[] slots = {
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET
        };

        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (stack.isEmpty()) {
                continue;
            }

            context.drawItem(stack, 5, y);
            if (stack.isDamageable()) {
                int remainingDurability = stack.getMaxDamage() - stack.getDamage();
                drawText(context, mc, String.valueOf(remainingDurability), 25, y + 4);
            }
            y += 18;
        }
    }

    private void drawText(DrawContext context, MinecraftClient mc,
                          String text, int x, int y) {
        context.drawTextWithShadow(mc.textRenderer, text, x, y, 0xFFFFFFFF);
    }
}
