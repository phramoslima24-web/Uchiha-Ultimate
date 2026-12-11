package com.uchihaultimate.eyes;

import com.uchihaultimate.ModRegistry;
import javax.annotation.Nullable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

/** Conversao entre {@link Eye} e itens. */
public final class EyeItems {
    private EyeItems() {}

    /** Item de um olho. Mangekyou comum tem um item por dono; os demais usam NBT {@code Owner} quando ha dono. */
    public static RegistryObject<Item> registryFor(Eye eye) {
        switch (eye.type) {
            case BYAKUGAN:
                return ModRegistry.BYAKUGAN_EYE;
            case SHARINGAN:
                return ModRegistry.SHARINGAN_EYE;
            case MANGEKYO: {
                RegistryObject<Item> owned = ModRegistry.MANGEKYOU_EYES.get(eye.owner);
                return owned != null ? owned : ModRegistry.MANGEKYO_EYE;
            }
            case ETERNAL:
                return ModRegistry.ETERNAL_EYE;
            case RINNEGAN:
                return ModRegistry.RINNEGAN_EYE;
            default:
                return ModRegistry.HUMAN_EYE;
        }
    }

    /** Item correspondente a um olho (olho humano comum vira o item "human_eye"). */
    public static ItemStack create(Eye eye) {
        RegistryObject<Item> reg = registryFor(eye);
        ItemStack stack = new ItemStack(reg.get());
        boolean fixed = reg.get() instanceof EyeItem item && !item.fixedOwner.isEmpty();
        if (!eye.owner.isEmpty() && !fixed) stack.getOrCreateTag().putString(EyeItem.OWNER_TAG, eye.owner);
        return stack;
    }

    /** Olho representado pelo item, ou null se o item nao for um olho. */
    @Nullable
    public static Eye describe(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof EyeItem item)) return null;
        return new Eye(item.eyeType, item.ownerOf(stack));
    }
}
