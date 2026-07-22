package zettasword.wizardry_require;

import com.mojang.realmsclient.gui.ChatFormatting;
import electroblob.wizardry.constants.Element;
import electroblob.wizardry.event.SpellCastEvent;
import electroblob.wizardry.item.ItemWizardArmour;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Arrays;

@Mod.EventBusSubscriber(modid = WizardryRequire.MODID)
public class RequireEvent {

    @SubscribeEvent
    public static void preCast(SpellCastEvent.Pre event){
        if (event.getSource() != SpellCastEvent.Source.WAND) return;
        if (!event.isCanceled() && event.getCaster() != null){
            Element element = event.getSpell().getElement();
            int count = 0;
            int cause = 0; // 0 Is that one does not wear enough wizard armor, 1 is not matching element of the spell.
            for(ItemStack stack : event.getCaster().getArmorInventoryList()){
                if (stack.getItem().getRegistryName() == null) return;
                String translation = stack.getItem().getRegistryName().toString();
                if (stack.getItem() instanceof ItemArmor) {
                    ItemArmor item = (ItemArmor) stack.getItem();
                    Element item_element = null;
                    boolean counted = false;

                    if(Config.logArmor) {
                        WizardryRequire.logger.warn("ARMOR PIECE IS....");
                        WizardryRequire.logger.warn(translation);
                    }

                    if (stack.getItem() instanceof ItemWizardArmour){
                        item_element = ((ItemWizardArmour)stack.getItem()).getElement();
                        if(Config.logArmor) WizardryRequire.logger.warn(((ItemWizardArmour) stack.getItem()).getElement().getDisplayName());
                        counted=true;
                    }

                    if (Arrays.asList(Config.considerElementMagic).contains(translation)) {
                        //item_element = Element.MAGIC;
                        if(Config.logArmor) WizardryRequire.logger.warn("MAGIC");
                        counted=true;
                    }
                    if (Arrays.asList(Config.considerElementSorcery).contains(translation)) {
                        item_element = Element.SORCERY;
                        if(Config.logArmor) WizardryRequire.logger.warn("SORCERY");
                        counted=true;
                    }
                    if (Arrays.asList(Config.considerElementFire).contains(translation)) {
                        item_element = Element.FIRE;
                        if(Config.logArmor) WizardryRequire.logger.warn("FIRE");
                        counted=true;
                    }
                    if (Arrays.asList(Config.considerElementIce).contains(translation)) {
                        item_element = Element.ICE;
                        if(Config.logArmor) WizardryRequire.logger.warn("ICE");
                        counted=true;
                    }
                    if (Arrays.asList(Config.considerElementEarth).contains(translation)) {
                        item_element = Element.EARTH;
                        if(Config.logArmor) WizardryRequire.logger.warn("EARTH");
                        counted=true;
                    }
                    if (Arrays.asList(Config.considerElementLightning).contains(translation)) {
                        item_element = Element.LIGHTNING;
                        if(Config.logArmor) WizardryRequire.logger.warn("LIGHTNING");
                        counted=true;
                    }
                    if (Arrays.asList(Config.considerElementHealing).contains(translation)) {
                        item_element = Element.HEALING;
                        if(Config.logArmor) WizardryRequire.logger.warn("HEALING");
                        counted=true;
                    }
                    if (Arrays.asList(Config.considerElementNecromancy).contains(translation)) {
                        item_element = Element.NECROMANCY;
                        if(Config.logArmor) WizardryRequire.logger.warn("NECROMANCY");
                        counted=true;
                    }

                    if (counted) {
                        if(Config.logArmor) WizardryRequire.logger.warn("COUNTED!");
                        if (Config.requireMatchingElementArmor &&
                                ((item_element == null
                                        && (element != Element.MAGIC)) || (item_element != element && item_element != null))) {
                            event.setCanceled(true);
                            cause = 1;
                            break;
                        }

                        if (Config.requireOnlyHat && item.getEquipmentSlot() == EntityEquipmentSlot.HEAD){
                            count++;
                            break;
                        }

                        count++;
                    }else{
                        if(Config.logArmor) WizardryRequire.logger.warn("NOT COUNTED!");

                    }
                }
            }

            if (count < Config.requireAtLeast){
                event.setCanceled(true);
            }

            if (event.isCanceled() && !event.getWorld().isRemote){
                TextComponentTranslation component = new TextComponentTranslation("wizardry_require.cant_cast");
                if (cause == 1) component = new TextComponentTranslation("wizardry_require.cant_cast_must_element");
                event.getCaster().sendMessage(component);
            }
        }
    }
}
