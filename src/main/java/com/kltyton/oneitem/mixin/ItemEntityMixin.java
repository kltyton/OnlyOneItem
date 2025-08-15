package com.kltyton.oneitem.mixin;

import com.kltyton.oneitem.Oneitem;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {

    @Inject(method = "<init>(Lnet/minecraft/entity/ItemEntity;)V", at = @At("TAIL"))
    private void oneitem$replaceItemInConstructor(ItemEntity entity, CallbackInfo ci) {
        replaceStackItem(entity.getStack());
    }
    @Inject(method = "<init>(Lnet/minecraft/world/World;DDDLnet/minecraft/item/ItemStack;DDD)V", at = @At("TAIL"))
    private void oneitem$replaceItemInConstructor1(World world, double x, double y, double z, ItemStack stack, double velocityX, double velocityY, double velocityZ, CallbackInfo ci) {
        replaceStackItem(stack);
    }
    @Inject(method = "setStack", at = @At("HEAD"))
    private void oneitem$replaceItemInSetStack(ItemStack stack, CallbackInfo ci) {
        replaceStackItem(stack);
    }

    @Unique
    private void replaceStackItem(ItemStack stack) {
        if (stack == null) {
            return;
        }
        if (stack.isEmpty()) {
            return;
        }

        Item item = stack.getItem();
        Identifier fromId = Registries.ITEM.getId(item);

        if (Oneitem.ITEM_ID_MAP.containsKey(fromId)) {
            Identifier toId = Oneitem.ITEM_ID_MAP.get(fromId);
            Item newItem = Registries.ITEM.get(toId);

            ItemStack newStack = new ItemStack(newItem, stack.getCount());
            if (stack.hasNbt() && stack.getNbt() != null) {
                newStack.setNbt(stack.getNbt().copy());
            }

            ((ItemEntity)(Object)this).setStack(newStack);
        }
    }
}

