package me.cptidea.trueclothes;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/** DataComponents carried by a clothing ItemStack. */
public final class TCComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(TrueClothes.MODID);

    /** Which clothing definition this stack is (id into the loaded/synced definition map). */
    public static final Supplier<DataComponentType<ResourceLocation>> DEFINITION =
            COMPONENTS.registerComponentType("definition", b -> b
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC));

    /** Dye color (RGB), if the garment is dyed. */
    public static final Supplier<DataComponentType<Integer>> DYE =
            COMPONENTS.registerComponentType("dye", b -> b
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT));

    private TCComponents() {}
}
