package me.cptidea.trueclothes;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class TCAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, TrueClothes.MODID);

    /** The four clothing slots per player, persisted with the player's data. */
    public static final Supplier<AttachmentType<ClothingInventory>> CLOTHING_INV = ATTACHMENTS.register(
            "clothing_inv",
            () -> AttachmentType.serializable(ClothingInventory::new)
                    .copyOnDeath()
                    .build());

    private TCAttachments() {}
}
