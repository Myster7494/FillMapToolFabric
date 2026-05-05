package me.myster.fillmaptoolfabric;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.UUID;

import static me.myster.fillmaptoolfabric.FillMapToolFabric.FILLED_MAP_ID;

public class FillMapToolItem {
    private static final HashMap<UUID, Long> COOLDOWN_MAP = new HashMap<>();

    public static boolean isFillMapToolItem(ItemStack itemStack) {
        if (itemStack == null || ! itemStack.is(Items.BRUSH)) return false;
        CustomData customData = itemStack.get(DataComponents.CUSTOM_DATA);
        return customData != null && customData.copyTag().contains(FILLED_MAP_ID);
    }

    public static int getToolId(ItemStack itemStack) {
        CustomData customData = itemStack.get(DataComponents.CUSTOM_DATA);
        if (customData != null) {
            CompoundTag nbt = customData.copyTag();
            if (nbt.contains(FILLED_MAP_ID)) {
                return nbt.getInt(FILLED_MAP_ID).get();
            }
        }
        return 0;
    }

    public static void setToolId(ItemStack itemStack, int mapId) {
        CustomData.update(DataComponents.CUSTOM_DATA, itemStack, (nbt) -> {
            nbt.putInt(FILLED_MAP_ID, mapId);
        });
    }

    public static void setMapId(ItemStack itemStack, int mapId) {
        itemStack.set(DataComponents.MAP_ID, new MapId(mapId));
    }

    public static InteractionResult useEntityCallback(Player player, Level world, InteractionHand hand, Entity entity, @Nullable EntityHitResult hitResult) {
        if (world.isClientSide()) return InteractionResult.PASS;
        if (hand == InteractionHand.OFF_HAND) return InteractionResult.PASS;
        long currentTime = world.getGameTime();
        long lastTime = COOLDOWN_MAP.getOrDefault(player.getUUID(), 0L);
        if (currentTime - lastTime < 2) {
            return InteractionResult.FAIL;
        }

        ItemStack itemStack = player.getItemInHand(hand);
        if (entity.getType() != EntityType.ITEM_FRAME || ! isFillMapToolItem(itemStack)) {
            return InteractionResult.PASS;
        }
        COOLDOWN_MAP.put(player.getUUID(), currentTime);
        int mapId = getToolId(itemStack);
        ItemStack filledMap = new ItemStack(Items.FILLED_MAP);
        setMapId(filledMap, mapId);
        ItemFrame itemFrame = (ItemFrame) entity;
        itemFrame.setItem(filledMap, false);
        itemFrame.setInvisible(true);
        int nextId = mapId + 1;
        setToolId(itemStack, nextId);
        giveFilledMap(player, nextId);
        return InteractionResult.SUCCESS;
    }

    public static void giveFilledMap(Player player, int mapId) {
        ItemStack filledMap = new ItemStack(Items.FILLED_MAP);
        setMapId(filledMap, mapId);
        player.setItemInHand(InteractionHand.OFF_HAND, filledMap);
    }

    public static void giveFillMapToolItem(Player player, int mapId) {
        ItemStack itemStack = new ItemStack(Items.BRUSH);
        setToolId(itemStack, mapId);
        player.getInventory().add(itemStack);
        giveFilledMap(player, mapId);
    }
}