package zettasword.wizardry_require;

import com.google.common.collect.Lists;
import net.minecraftforge.common.config.Config.Comment;
import net.minecraftforge.common.config.Config.RangeInt;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.List;

@GameRegistry.ObjectHolder(WizardryRequire.MODID)
@net.minecraftforge.common.config.Config(modid = WizardryRequire.MODID, name = "wizardry_require", category = "general")
public class Config {

    @Comment("Require at least X armor pieces to be wizardry ones to cast spells.")
    @RangeInt(min = 1, max = 4)
    public static int requireAtLeast = 4;

    @Comment("Require only wizardry hat to be present to cast spells")
    public static boolean requireOnlyHat = false;

    @Comment("Require matching elemental armor (spell element)")
    public static boolean requireMatchingElementArmor = false;

    @Comment("Enabled if we log casting spells with armor. Gives information about pieces you wear.")
    public static boolean logArmor = false;

    @Comment("Consider to be Elemental Armor (Magic Element)")
    public static String[] considerElementMagic = new String[]{"mod_id:item_id", "mod_id:item_id2"};

    @Comment("Consider to be Elemental Armor (Fire Element)")
    public static String[] considerElementFire = new String[]{"mod_id:item_id", "mod_id:item_id2"};

    @Comment("Consider to be Elemental Armor (Ice Element)")
    public static String[] considerElementIce = new String[]{"mod_id:item_id", "mod_id:item_id2"};

    @Comment("Consider to be Elemental Armor (Earth Element)")
    public static String[] considerElementEarth = new String[]{"mod_id:item_id", "mod_id:item_id2"};

    @Comment("Consider to be Elemental Armor (Lightning Element)")
    public static String[] considerElementLightning = new String[]{"mod_id:item_id", "mod_id:item_id2"};

    @Comment("Consider to be Elemental Armor (Healing Element)")
    public static String[] considerElementHealing = new String[]{"mod_id:item_id", "mod_id:item_id2"};

    @Comment("Consider to be Elemental Armor (Necromancy Element)")
    public static String[] considerElementNecromancy = new String[]{"mod_id:item_id", "mod_id:item_id2"};

    @Comment("Consider to be Elemental Armor (Sorcery Element)")
    public static String[] considerElementSorcery = new String[]{"mod_id:item_id", "mod_id:item_id2"};
}