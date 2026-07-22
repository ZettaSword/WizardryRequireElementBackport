package zettasword.wizardry_require;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.Logger;

@Mod(modid = WizardryRequire.MODID, name = WizardryRequire.NAME, version = WizardryRequire.VERSION, dependencies = "required-after:ebwizardry@[4.3.11,);")
public class WizardryRequire
{
    public static final String MODID = "wizardry_require";
    public static final String NAME = "Wizardry Require";
    public static final String VERSION = "1.1.0";

    public static Logger logger;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event)
    {
        logger = event.getModLog();
    }

    @EventHandler
    public void init(FMLInitializationEvent event)
    {
        // some example code
        //logger.info("DIRT BLOCK >> {}", Blocks.DIRT.getRegistryName());
    }
}
