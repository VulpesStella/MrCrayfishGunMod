package com.mrcrayfish.guns.client;

import com.mrcrayfish.framework.api.client.FrameworkClientAPI;
import com.mrcrayfish.guns.client.handler.*;
import com.mrcrayfish.guns.client.network.ClientPlayHandler;
import com.mrcrayfish.guns.client.network.ClientPlayHandlerImpl;
import com.mrcrayfish.guns.client.render.gun.ModelOverrides;
import com.mrcrayfish.guns.client.render.gun.model.GrenadeLauncherModel;
import com.mrcrayfish.guns.client.render.gun.model.MiniGunModel;
import com.mrcrayfish.guns.client.render.gun.model.SimpleModel;
import com.mrcrayfish.guns.client.util.PropertyHelper;
import com.mrcrayfish.guns.client.util.RenderUtil;
import com.mrcrayfish.guns.entity.ISpawnData;
import com.mrcrayfish.guns.event.GunFireEvent;
import com.mrcrayfish.guns.init.ModEnchantments;
import com.mrcrayfish.guns.init.ModItems;
import com.mrcrayfish.guns.item.AttachmentItem;
import com.mrcrayfish.guns.item.GunItem;
import com.mrcrayfish.guns.item.IColored;
import com.mrcrayfish.guns.item.attachment.IAttachment;
import com.mrcrayfish.guns.item.attachment.impl.Attachment;
import com.mrcrayfish.guns.network.PacketHandler;
import com.mrcrayfish.guns.network.SpawnDataPayload;
import com.mrcrayfish.guns.network.message.C2SMessageAttachments;
import com.mrcrayfish.guns.util.StackData;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import static com.mrcrayfish.guns.Reference.MOD_ID;

/**
 * Author: MrCrayfish
 */
public class ClientHandler {
    public static void init() {
        KeyBinds.register();
        net.minecraft.client.gui.screens.MenuScreens.register(com.mrcrayfish.guns.init.ModContainers.ATTACHMENTS, com.mrcrayfish.guns.client.screen.AttachmentScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(com.mrcrayfish.guns.init.ModContainers.WORKBENCH, com.mrcrayfish.guns.client.screen.WorkbenchScreen::new);
        GunEntityRenderers.register();
        ParticleFactoryRegistry.register();
        PackHandler.register();
        registerColors();
        registerModelOverrides();
        registerItemRenderers();
        registerCreativeTab();
        registerReloadListener();
        registerNetwork();
        registerEvents();
    }

    private static void registerEvents() {
        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            AimingHandler.get().onClientTick();
            ShootingHandler.get().onHandleShooting();
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            BulletTrailRenderingHandler.get().onClientTick();
            CrosshairHandler.get().onClientTick();
            GunRenderingHandler.get().onTick();
            ReloadHandler.get().handleKeys();
            ReloadHandler.get().onClientTick();
            ShootingHandler.get().onPostClientTick();
            SoundHandler.get().deafenPlayer();
            while (KeyBinds.KEY_ATTACHMENTS.consumeClick()) {
                if (mc.player != null) {
                    PacketHandler.getPlayChannel().sendToServer(new C2SMessageAttachments());
                }
            }
        });
        ClientTickEvents.START_WORLD_TICK.register(level -> level.players().forEach(player -> {
            AimingHandler.get().onPlayerTick(player);
            ModelOverrides.tick(player);
        }));
        ClientPreAttackCallback.EVENT.register((mc, player, clickCount) -> ShootingHandler.get().onAttack(player, clickCount));
        /* The fire event also runs on the integrated server */
        GunFireEvent.POST.register((player, stack) -> {
            if (player.level().isClientSide) {
                CrosshairHandler.get().onGunFired();
                GunRenderingHandler.get().onGunFire(stack);
                RecoilHandler.get().onGunFire(stack);
            }
        });
        WorldRenderEvents.LAST.register(context -> BulletTrailRenderingHandler.get().render(context.tickCounter().getGameTimeDeltaPartialTick(false)));
        HudRenderCallback.EVENT.register((graphics, delta) -> GunRenderingHandler.get().renderIndicators(graphics, delta.getGameTimeDeltaPartialTick(true)));
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> Attachment.addPerkTooltip(stack, lines));
        ClientPlayConnectionEvents.DISCONNECT.register((listener, mc) -> mc.execute(() -> {
            AimingHandler.get().onDisconnect();
            BulletTrailRenderingHandler.get().clear();
            CustomGunManager.onDisconnect();
            ModelOverrides.onDisconnect();
        }));
    }

    private static void registerNetwork() {
        ClientPlayHandler.setHandler(new ClientPlayHandlerImpl());
        ClientPlayNetworking.registerGlobalReceiver(SpawnDataPayload.TYPE, (payload, context) -> {
            var level = context.client().level;
            if (level != null && level.getEntity(payload.entityId()) instanceof ISpawnData entity) {
                payload.apply(entity, level.registryAccess());
            }
        });
    }

    private static void registerItemRenderers() {
        AttachmentItem.renderingWeapon = () -> GunRenderingHandler.get().getRenderingWeapon();
        GunItemStackRenderer renderer = new GunItemStackRenderer();
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item instanceof GunItem) {
                BuiltinItemRendererRegistry.INSTANCE.register(item, renderer);
            }
        });
    }

    private static void registerReloadListener() {
        FrameworkClientAPI.registerDataLoader(MetaLoader.getInstance());
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return ResourceLocation.fromNamespaceAndPath(MOD_ID, "property_cache");
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager) {
                PropertyHelper.resetCache();
            }
        });
    }

    private static void registerColors() {
        ItemColor color = (stack, index) -> {
            if (!IColored.isDyeable(stack)) {
                return -1;
            }
            if (index == 0 && StackData.has(stack) && StackData.get(stack).contains("Color", Tag.TAG_INT)) {
                // Colours are saved as RGB; vanilla item rendering reads alpha, so 0 alpha is invisible.
                return 0xFF000000 | StackData.get(stack).getInt("Color");
            }
            if (index == 0 && stack.getItem() instanceof IAttachment) {
                ItemStack renderingWeapon = GunRenderingHandler.get().getRenderingWeapon();
                if (renderingWeapon != null) {
                    return RenderUtil.getItemColor(renderingWeapon, index);
                }
            }
            if (index == 2) // Reticle colour
            {
                return 0xFF000000 | PropertyHelper.getReticleColor(stack);
            }
            return -1;
        };
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item instanceof IColored) {
                ColorProviderRegistry.ITEM.register(color, item);
            }
        });
    }

    private static void registerModelOverrides() {
        /* Weapons */
        ModelOverrides.register(ModItems.ASSAULT_RIFLE, new SimpleModel(SpecialModels.ASSAULT_RIFLE::getModel));
        ModelOverrides.register(ModItems.BAZOOKA, new SimpleModel(SpecialModels.BAZOOKA::getModel));
        ModelOverrides.register(ModItems.GRENADE_LAUNCHER, new GrenadeLauncherModel());
        ModelOverrides.register(ModItems.HEAVY_RIFLE, new SimpleModel(SpecialModels.HEAVY_RIFLE::getModel));
        ModelOverrides.register(ModItems.MACHINE_PISTOL, new SimpleModel(SpecialModels.MACHINE_PISTOL::getModel));
        ModelOverrides.register(ModItems.MINI_GUN, new MiniGunModel());
        ModelOverrides.register(ModItems.PISTOL, new SimpleModel(SpecialModels.PISTOL::getModel));
        ModelOverrides.register(ModItems.RIFLE, new SimpleModel(SpecialModels.RIFLE::getModel));
        ModelOverrides.register(ModItems.SHOTGUN, new SimpleModel(SpecialModels.SHOTGUN::getModel));
    }

    private static void registerCreativeTab() {
        CreativeModeTab.Builder builder = FabricItemGroup.builder();
        builder.title(Component.translatable("itemGroup." + MOD_ID));
        builder.icon(() -> {
            ItemStack stack = new ItemStack(ModItems.PISTOL);
            StackData.update(stack, tag -> tag.putBoolean("IgnoreAmmo", true));
            return stack;
        });
        builder.displayItems((flags, output) ->
        {
            BuiltInRegistries.ITEM.stream().filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(MOD_ID)).forEach(item ->
            {
                ItemStack stack = new ItemStack(item);
                if (item instanceof GunItem gun) {
                    StackData.update(stack, tag -> tag.putInt("AmmoCount", gun.getGun().getGeneral().getMaxAmmo()));
                }
                output.accept(stack);
            });
            CustomGunManager.fill(output, flags.holders());
            var enchantments = flags.holders().lookupOrThrow(Registries.ENCHANTMENT);
            for(var key : java.util.List.of(ModEnchantments.QUICK_HANDS, ModEnchantments.TRIGGER_FINGER, ModEnchantments.LIGHTWEIGHT,
                    ModEnchantments.COLLATERAL, ModEnchantments.OVER_CAPACITY, ModEnchantments.RECLAIMED,
                    ModEnchantments.ACCELERATOR, ModEnchantments.PUNCTURING, ModEnchantments.FIRE_STARTER))
            {
                enchantments.get(key).ifPresent(enchantment -> output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, enchantment.value().getMaxLevel())), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY));
            }
        });
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath(MOD_ID, "creative_tab"), builder.build());
    }
}
