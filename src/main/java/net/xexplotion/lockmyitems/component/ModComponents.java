package net.xexplotion.lockmyitems.component;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.xexplotion.lockmyitems.LockMyItems;

public class ModComponents {
    public static final DataComponentType<?> LOCK_MODE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            LockMyItems.id("lock_mode"),
            DataComponentType.<LockModeType>builder().persistent(LockModeType.CODEC).networkSynchronized(LockModeType.STREAM_CODEC).build()
    );

    public static void initialize() {
        LockMyItems.LOGGER.info("Registering {} components", LockMyItems.MOD_ID);
    }
}
