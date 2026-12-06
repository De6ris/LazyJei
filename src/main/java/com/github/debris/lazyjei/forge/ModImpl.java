package com.github.debris.lazyjei.forge;

import com.github.debris.lazyjei.LazyJei;
import com.github.debris.lazyjei.ModReference;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = LazyJei.MOD_ID,
        name = LazyJei.MOD_NAME,
        version = LazyJei.VERSION,
        clientSideOnly = true,
        acceptedMinecraftVersions = "[1.12.2]",
        dependencies = "required-after:mixinbooter@[11.13,);after:jei@[4.16.1.1013]")
public final class ModImpl {
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (ModReference.hasMod(ModReference.JEI)) {
            MinecraftForge.EVENT_BUS.register(ClientEvents.class);
        }
    }
}
