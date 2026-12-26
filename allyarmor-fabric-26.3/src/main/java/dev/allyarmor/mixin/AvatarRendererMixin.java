package dev.allyarmor.mixin;

import dev.allyarmor.AllyArmor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Only changes what YOU see. Real items and the server are never touched.
@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void allyarmor$recolor(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!AllyArmor.enabled || !(avatar instanceof AbstractClientPlayer player)) return;
        if (player == mc.player) return;
        // skip most server NPCs, which aren't in the player list
        if (mc.getConnection() == null || mc.getConnection().getPlayerInfo(player.getUUID()) == null) return;

        int color = AllyArmor.isAlly(player.getGameProfile().name()) ? 0x2F55FF : 0xE02020;
        state.headEquipment = allyarmor$dyed(Items.LEATHER_HELMET, color);
        if (!state.chestEquipment.is(Items.ELYTRA)) {
            state.chestEquipment = allyarmor$dyed(Items.LEATHER_CHESTPLATE, color);
        }
        state.legsEquipment = allyarmor$dyed(Items.LEATHER_LEGGINGS, color);
        state.feetEquipment = allyarmor$dyed(Items.LEATHER_BOOTS, color);
    }

    private static ItemStack allyarmor$dyed(Item item, int color) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color));
        return stack;
    }
}
