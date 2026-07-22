package zettasword.wizardry_require;

import electroblob.wizardry.constants.Element;
import electroblob.wizardry.event.SpellCastEvent;
import electroblob.wizardry.item.ItemWizardArmour;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = WizardryRequire.MODID)
public class RequireEvent {

    @SubscribeEvent
    public static void preCast(SpellCastEvent.Pre event) {
        // 1. Only check wands (add other sources here if needed)
        if (event.getSource() != SpellCastEvent.Source.WAND) return;

        if (event.getCaster() == null) return;

        Element spellElement = event.getSpell().getElement();
        int count = 0;
        int cause = 0; // 0: Not enough wizard armor, 1: Element mismatch

        // 3. Optimized requireOnlyHat logic: check ONLY the head slot directly
        if (Config.requireOnlyHat) {
            ItemStack headStack = event.getCaster().getItemStackFromSlot(EntityEquipmentSlot.HEAD);
            if (isValidWizardArmor(headStack, spellElement)) {
                count = Config.requireAtLeast;
            }
        } else {
            // 4. Normal loop for all armor pieces
            for (ItemStack stack : event.getCaster().getArmorInventoryList()) {
                if (stack.isEmpty()) continue; // Skip empty slots safely
                if (stack.getItem().getRegistryName() == null) continue; // Use continue, NOT return!

                String registryName = stack.getItem().getRegistryName().toString();

                if (stack.getItem() instanceof ItemArmor) {
                    Element itemElement = null;
                    boolean counted = false;

                    if (Config.logArmor) {
                        WizardryRequire.logger.warn("ARMOR PIECE IS.... ");
                        WizardryRequire.logger.warn(registryName);
                        if (event.getSpell().getRegistryName() != null) {
                            WizardryRequire.logger.warn("Spell is: " + event.getSpell().getRegistryName().toString());
                        }
                        WizardryRequire.logger.warn("Equipment Slot is: " + ((ItemArmor)stack.getItem()).armorType.getName());
                    }

                    if (stack.getItem() instanceof ItemWizardArmour) {
                        itemElement = ((ItemWizardArmour) stack.getItem()).getElement();
                        if (itemElement == null) itemElement = Element.MAGIC;
                        if (Config.logArmor) WizardryRequire.logger.warn("Wizard Armor: " + itemElement);
                        counted = true;
                    }

                    if (containsConfig(Config.considerElementMagic, registryName)) {
                        itemElement = Element.MAGIC;
                        if (Config.logArmor) WizardryRequire.logger.warn("MAGIC: " + itemElement);
                        counted = true;
                    }

                    if (containsConfig(Config.considerElementSorcery, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.SORCERY;
                        if (Config.logArmor) WizardryRequire.logger.warn("SORCERY: " + itemElement);
                        counted = true;
                    }

                    if (containsConfig(Config.considerElementFire, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.FIRE;
                        if (Config.logArmor) WizardryRequire.logger.warn("FIRE: " + itemElement);
                        counted = true;
                    }
                    if (containsConfig(Config.considerElementIce, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.ICE;
                        if (Config.logArmor) WizardryRequire.logger.warn("ICE: " + itemElement);
                        counted = true;
                    }
                    if (containsConfig(Config.considerElementEarth, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.EARTH;
                        if (Config.logArmor) WizardryRequire.logger.warn("EARHT: " + itemElement);
                        counted = true;
                    }
                    if (containsConfig(Config.considerElementLightning, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.LIGHTNING;
                        if (Config.logArmor) WizardryRequire.logger.warn("LIGHTNING: " + itemElement);
                        counted = true;
                    }
                    if (containsConfig(Config.considerElementHealing, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.HEALING;
                        if (Config.logArmor) WizardryRequire.logger.warn("HEALING: " + itemElement);
                        counted = true;
                    }

                    if (containsConfig(Config.considerElementNecromancy, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.NECROMANCY;
                        if (Config.logArmor) WizardryRequire.logger.warn("NECROMANCY: " + itemElement);
                        counted = true;
                    }

                    if (counted) {
                        if (Config.logArmor) WizardryRequire.logger.warn("COUNTED! Final Chosen Element: " + itemElement);

                        // 5. Simplified and robust element matching check
                        if (Config.requireMatchingElementArmor && itemElement != spellElement) {
                            event.setCanceled(true);
                            cause = 1;
                            break;
                        }
                        count++;
                    } else {
                        if (Config.logArmor) WizardryRequire.logger.warn("NOT COUNTED!");
                    }
                }
            }
        }

        // 6. Final requirement check
        if (count < Config.requireAtLeast) {
            event.setCanceled(true);
        }

        // 7. Send message to player (only on server side)
        if (event.isCanceled() && event.getWorld() != null && !event.getWorld().isRemote) {
            String translationKey = (cause == 1)
                    ? "wizardry_require.cant_cast_must_element"
                    : "wizardry_require.cant_cast";
            if (event.getCaster() instanceof EntityPlayer) {
                if (!event.getCaster().getHeldItem(EnumHand.MAIN_HAND).isEmpty())
                    ((EntityPlayer) event.getCaster()).getCooldownTracker().setCooldown(event.getCaster().getHeldItem(EnumHand.MAIN_HAND).getItem(), 40);

                if (!event.getCaster().getHeldItem(EnumHand.OFF_HAND).isEmpty())
                    ((EntityPlayer) event.getCaster()).getCooldownTracker().setCooldown(event.getCaster().getHeldItem(EnumHand.OFF_HAND).getItem(), 40);
            }
            event.getCaster().sendMessage(new TextComponentTranslation(translationKey));
        }
    }

    @SubscribeEvent
    public static void tickCast(SpellCastEvent.Tick event){
        // 1. Only check wands (add other sources here if needed)
        if (event.getSource() != SpellCastEvent.Source.WAND) return;


        // 2. Safety checks: prevent NPEs
        if (event.getCaster() == null) return;

        Element spellElement = event.getSpell().getElement();
        int count = 0;
        int cause = 0; // 0: Not enough wizard armor, 1: Element mismatch

        // 3. Optimized requireOnlyHat logic: check ONLY the head slot directly
        if (Config.requireOnlyHat) {
            ItemStack headStack = event.getCaster().getItemStackFromSlot(EntityEquipmentSlot.HEAD);
            if (isValidWizardArmor(headStack, spellElement)) {
                count = 1;
            }
        } else {
            // 4. Normal loop for all armor pieces
            for (ItemStack stack : event.getCaster().getArmorInventoryList()) {
                if (stack.isEmpty()) continue; // Skip empty slots safely
                if (stack.getItem().getRegistryName() == null) continue; // Use continue, NOT return!

                String registryName = stack.getItem().getRegistryName().toString();

                if (stack.getItem() instanceof ItemArmor) {
                    Element itemElement = null;
                    boolean counted = false;

                    if (Config.logArmor) {
                        WizardryRequire.logger.warn("ARMOR PIECE IS.... ");
                        WizardryRequire.logger.warn(registryName);
                        if (event.getSpell().getRegistryName() != null) {
                            WizardryRequire.logger.warn("Spell is: " + event.getSpell().getRegistryName().toString());
                        }
                        WizardryRequire.logger.warn("Equipment Slot is: " + ((ItemArmor)stack.getItem()).armorType.getName());
                    }

                    if (stack.getItem() instanceof ItemWizardArmour) {
                        itemElement = ((ItemWizardArmour) stack.getItem()).getElement();
                        if (itemElement == null) itemElement = Element.MAGIC;
                        if (Config.logArmor) WizardryRequire.logger.warn("Wizard Armor: " + itemElement);
                        counted = true;
                    }

                    if (containsConfig(Config.considerElementMagic, registryName)) {
                        itemElement = Element.MAGIC;
                        if (Config.logArmor) WizardryRequire.logger.warn("MAGIC: " + itemElement);
                        counted = true;
                    }

                    if (containsConfig(Config.considerElementSorcery, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.SORCERY;
                        if (Config.logArmor) WizardryRequire.logger.warn("SORCERY: " + itemElement);
                        counted = true;
                    }

                    if (containsConfig(Config.considerElementFire, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.FIRE;
                        if (Config.logArmor) WizardryRequire.logger.warn("FIRE: " + itemElement);
                        counted = true;
                    }
                    if (containsConfig(Config.considerElementIce, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.ICE;
                        if (Config.logArmor) WizardryRequire.logger.warn("ICE: " + itemElement);
                        counted = true;
                    }
                    if (containsConfig(Config.considerElementEarth, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.EARTH;
                        if (Config.logArmor) WizardryRequire.logger.warn("EARHT: " + itemElement);
                        counted = true;
                    }
                    if (containsConfig(Config.considerElementLightning, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.LIGHTNING;
                        if (Config.logArmor) WizardryRequire.logger.warn("LIGHTNING: " + itemElement);
                        counted = true;
                    }
                    if (containsConfig(Config.considerElementHealing, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.HEALING;
                        if (Config.logArmor) WizardryRequire.logger.warn("HEALING: " + itemElement);
                        counted = true;
                    }

                    if (containsConfig(Config.considerElementNecromancy, registryName)) {
                        itemElement = spellElement == itemElement ? itemElement : Element.NECROMANCY;
                        if (Config.logArmor) WizardryRequire.logger.warn("NECROMANCY: " + itemElement);
                        counted = true;
                    }

                    if (counted) {
                        if (Config.logArmor) WizardryRequire.logger.warn("COUNTED! Final Chosen Element: " + itemElement);

                        // 5. Simplified and robust element matching check
                        if (Config.requireMatchingElementArmor && itemElement != spellElement) {
                            event.setCanceled(true);
                            cause = 1;
                            break;
                        }
                        count++;
                    } else {
                        if (Config.logArmor) WizardryRequire.logger.warn("NOT COUNTED!");
                    }
                }
            }
        }

        // 6. Final requirement check
        if (count < Config.requireAtLeast) {
            event.setCanceled(true);
        }

        // 7. Send message to player (only on server side)
        if (event.isCanceled() && event.getWorld() != null && !event.getWorld().isRemote) {
            String translationKey = (cause == 1)
                    ? "wizardry_require.cant_cast_must_element"
                    : "wizardry_require.cant_cast";
            if (event.getCaster() instanceof EntityPlayer) {
                if (!event.getCaster().getHeldItem(EnumHand.MAIN_HAND).isEmpty())
                    ((EntityPlayer) event.getCaster()).getCooldownTracker().setCooldown(event.getCaster().getHeldItem(EnumHand.MAIN_HAND).getItem(), 40);

                if (!event.getCaster().getHeldItem(EnumHand.OFF_HAND).isEmpty())
                    ((EntityPlayer) event.getCaster()).getCooldownTracker().setCooldown(event.getCaster().getHeldItem(EnumHand.OFF_HAND).getItem(), 40);
            }
            event.getCaster().sendMessage(new TextComponentTranslation(translationKey));
        }
    }

    /**
     * Helper method to check array contents without creating garbage (Arrays.asList)
     */
    private static boolean containsConfig(String[] configArray, String value) {
        if (configArray == null) return false;
        for (String s : configArray) {
            if (s.equals(value)) return true;
        }
        return false;
    }

    /**
     * Helper method to consolidate the armor validation logic (used for requireOnlyHat)
     */
    private static boolean isValidWizardArmor(ItemStack stack, Element spellElement) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) return false;

        String registryName = stack.getItem().getRegistryName().toString();
        Element itemElement = null;
        boolean counted = false;

        if (stack.getItem() instanceof ItemWizardArmour) {
            itemElement = ((ItemWizardArmour) stack.getItem()).getElement();
            if (itemElement == null) itemElement = Element.MAGIC;
            counted = true;
        }
        if (containsConfig(Config.considerElementMagic, registryName)) {
            itemElement = Element.MAGIC;
            counted = true;
        }
        if (containsConfig(Config.considerElementSorcery, registryName)) {
            itemElement = spellElement == itemElement ? itemElement : Element.SORCERY;
            counted = true;
        }
        if (containsConfig(Config.considerElementFire, registryName)) {
            itemElement = spellElement == itemElement ? itemElement : Element.FIRE;
            counted = true;
        }
        if (containsConfig(Config.considerElementIce, registryName)) {
            itemElement = spellElement == itemElement ? itemElement : Element.ICE;
            counted = true;
        }
        if (containsConfig(Config.considerElementEarth, registryName)) {
            itemElement = spellElement == itemElement ? itemElement : Element.EARTH;
            counted = true;
        }
        if (containsConfig(Config.considerElementLightning, registryName)) {
            itemElement = spellElement == itemElement ? itemElement : Element.LIGHTNING;
            counted = true;
        }
        if (containsConfig(Config.considerElementHealing, registryName)) {
            itemElement = spellElement == itemElement ? itemElement : Element.HEALING;
            counted = true;
        }
        if (containsConfig(Config.considerElementNecromancy, registryName)) {
            itemElement = spellElement == itemElement ? itemElement : Element.NECROMANCY;
            counted = true;
        }

        if (!counted) return false;
        return !Config.requireMatchingElementArmor || itemElement == spellElement;
    }
}