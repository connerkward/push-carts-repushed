package io.github.connerkward.pushcarts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A hand cart pulled by a player ("player draft class"): right-click to take hold, right-click again to let go, sneak + right-click
 * to open its storage (1 row of 9 by default; a horse wagon carries far more). The puller is slowed (config slowdown + loadSlowdown
 * scaled by how full the cart is) and the small wheels wear faster (config wearMultiplier). It trails the puller by a fixed
 * handle length, climbs one-block steps, and lets go if the puller gets too far ahead. Its wheels wear with the distance it is
 * hauled (roads wear less, a full cart wears more); at 100 wear it breaks down (let go, held still, crashed look on clients)
 * until a cart wheel (full repair) or iron ingots (config ironWearPerIngot each) are fitted by right-click.
 */
public class PushCartEntity extends Entity {
    static final double HANDLE = 2.2;     // blocks behind the puller the cart sits
    static final double LET_GO = 6.0;     // distance at which the cart is dropped
    static final double MAX_SPEED = 0.22; // blocks per tick (a walk; the puller is slowed below this anyway)
    private static final ResourceLocation DRAG_ID = ResourceLocation.fromNamespaceAndPath(PushCartsMod.MODID, "push_cart_drag");

    private static final EntityDataAccessor<Boolean> BROKEN = SynchedEntityData.defineId(PushCartEntity.class, EntityDataSerializers.BOOLEAN);
    static final TagKey<Block> ROADS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(PushCartsMod.MODID, "roads"));
    private float wear; // 0 new .. 100 broken; server side, saved
    private Player puller; // transient: a cart is never still held after a save/load or the puller leaving
    private final int rows = PushCartConfig.STORAGE_ROWS.get();
    private final SimpleContainer cargo = new SimpleContainer(rows * 9) {
        @Override public boolean stillValid(Player p) { return !isRemoved() && p.distanceToSqr(PushCartEntity.this) <= 64.0; }
    };
    private Player dragged; // the player currently carrying our speed modifier

    public PushCartEntity(EntityType<? extends PushCartEntity> type, Level level) {
        super(type, level);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(BROKEN, false); }
    public boolean isBroken() { return entityData.get(BROKEN); }
    public float wear() { return wear; }
    @Override public float maxUpStep() { return 1.0f; }
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean isPushable() { return false; }
    @Override public ItemStack getPickResult() { return new ItemStack(PushCartRegistry.PUSH_CART_ITEM.get()); }

    public void release() { setPuller(null); }

    /** How full the storage is, 0..1 (by slots used, ignoring stack size: a simple, predictable load). */
    public double fill() {
        int used = 0;
        for (int i = 0; i < cargo.getContainerSize(); i++) if (!cargo.getItem(i).isEmpty()) used++;
        return used / (double) cargo.getContainerSize();
    }

    private void setPuller(Player p) {
        if (p != puller) clearDrag();
        puller = p;
    }

    private void clearDrag() {
        if (dragged != null) {
            AttributeInstance a = dragged.getAttribute(Attributes.MOVEMENT_SPEED);
            if (a != null) a.removeModifier(DRAG_ID);
            dragged = null;
        }
    }

    private void applyDrag(Player p) {
        AttributeInstance a = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (a == null) return;
        double pen = Math.min(0.95, PushCartConfig.SLOWDOWN.get() + PushCartConfig.LOAD_SLOWDOWN.get() * fill());
        a.addOrUpdateTransientModifier(new AttributeModifier(DRAG_ID, -pen, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        dragged = p;
    }

    @Override
    public void remove(RemovalReason reason) {
        clearDrag();
        super.remove(reason);
    }
    public boolean isPulled() { return puller != null; }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (player.isSecondaryUseActive()) {
            MenuType<?> type = rows == 1 ? MenuType.GENERIC_9x1 : rows == 2 ? MenuType.GENERIC_9x2 : MenuType.GENERIC_9x3;
            player.openMenu(new SimpleMenuProvider((id, inv, pl) -> new ChestMenu(type, id, inv, cargo, rows),
                    Component.translatable("entity.tradewind_push_carts.push_cart")));
            return InteractionResult.CONSUME;
        }
        ItemStack held = player.getItemInHand(hand);
        boolean wheel = held.is(PushCartRegistry.CART_WHEEL.get());
        if ((wheel || held.is(Items.IRON_INGOT)) && wear > 0f) {
            float was = wear;
            wear = wheel ? 0f : Math.max(0f, wear - PushCartConfig.IRON_WEAR_PER_INGOT.get().floatValue());
            if (wear == was) return InteractionResult.PASS;
            boolean wasBroken = isBroken();
            entityData.set(BROKEN, wear >= WearModel.MAX_WEAR);
            if (!player.getAbilities().instabuild) held.shrink(1);
            level().playSound(null, blockPosition(), SoundEvents.WOOD_PLACE, SoundSource.NEUTRAL, 1.0f, 1.0f);
            player.displayClientMessage(Component.translatable(wasBroken && !isBroken() ? "message.tradewind_push_carts.replaced"
                    : "message.tradewind_push_carts.condition", WearModel.conditionPercent(wear)), true);
            return InteractionResult.CONSUME;
        }
        if (isBroken()) {
            player.displayClientMessage(Component.translatable("message.tradewind_push_carts.broken"), true);
            return InteractionResult.CONSUME;
        }
        boolean grab = player != puller;
        setPuller(grab ? player : null);
        player.displayClientMessage(Component.translatable(grab ? "message.tradewind_push_carts.push_cart.grab" : "message.tradewind_push_carts.push_cart.release"), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || level().isClientSide || isRemoved()) return false;
        if (source.getEntity() instanceof Player) {
            Containers.dropContents(level(), blockPosition(), cargo);
            spawnAtLocation(getPickResult());
            discard();
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (isBroken()) smoke();
            return;
        }
        if (isBroken()) setPuller(null);

        Player p = puller;
        Vec3 push = Vec3.ZERO;
        if (p != null && p.isAlive() && !p.isRemoved() && p.level() == level() && !p.isSpectator()
                && p.distanceToSqr(this) <= LET_GO * LET_GO) {
            Vec3 to = new Vec3(p.getX() - getX(), 0, p.getZ() - getZ());
            double d = to.length();
            if (d > 1.0e-3) {
                Vec3 dir = to.scale(1.0 / d);
                setYRot((float) (Math.toDegrees(Math.atan2(-dir.x, dir.z))));
                double gap = d - HANDLE;
                if (gap > 0.05) push = dir.scale(Math.min(MAX_SPEED, gap * 0.5));
            }
        } else if (puller != null) {
            if (p.isAlive() && !p.isRemoved() && p.level() == level()) {
                p.displayClientMessage(Component.translatable("message.tradewind_push_carts.push_cart.slipped"), true);
            }
            setPuller(null);
        }
        if (puller != null) { if (tickCount % 10 == 0 || dragged == null) applyDrag(puller); } else clearDrag();
        yRotO = getYRot();
        Vec3 v = new Vec3(push.x, getDeltaMovement().y - 0.08, push.z);
        move(MoverType.SELF, v);
        setDeltaMovement(0, onGround() ? 0 : v.y * 0.98, 0);
        if (puller != null) accrueWear(Math.hypot(getX() - xOld, getZ() - zOld));
    }

    /** Wear from being hauled {@code dist} blocks: terrain (roads) and load (fill) scale it. */
    private void accrueWear(double dist) {
        if (dist < 0.001 || dist > 8.0 || isBroken()) return;
        boolean road = level().getBlockState(BlockPos.containing(getX(), getY() - 0.2, getZ())).is(ROADS);
        double terrain = road ? PushCartConfig.ROAD_MULTIPLIER.get() : 1.0;
        double load = WearModel.loadMultiplier(fill(), PushCartConfig.LOAD_CAP.get());
        float before = wear;
        wear = WearModel.accrue(before, dist, terrain, load, PushCartConfig.BLOCKS_PER_POINT.get());
        WearModel.State was = WearModel.state(before), is = WearModel.state(wear);
        if (was == is) return;
        if (is == WearModel.State.BROKEN) {
            entityData.set(BROKEN, true);
            ((ServerLevel) level()).playSound(null, blockPosition(), SoundEvents.WOOD_BREAK, SoundSource.NEUTRAL, 1.0f, 0.7f);
            setPuller(null);
        }
        if (PushCartConfig.MESSAGES.get() && puller != null && is != WearModel.State.SOUND) {
            puller.displayClientMessage(Component.translatable("message.tradewind_push_carts.state." + is.name().toLowerCase()), true);
        }
    }

    /** Client: smoke and splinters from the wrecked wheel station of a broken cart. */
    private void smoke() {
        float yaw = getYRot() * ((float) Math.PI / 180f);
        double ax = getX() + Math.cos(yaw) * 0.656, az = getZ() + Math.sin(yaw) * 0.656, ay = getY() + 0.25;
        var rnd = level().random;
        if (tickCount % 2 == 0) {
            level().addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, ax + rnd.nextGaussian() * 0.12, ay + 0.2,
                    az + rnd.nextGaussian() * 0.12, rnd.nextGaussian() * 0.01, 0.06 + rnd.nextDouble() * 0.04, rnd.nextGaussian() * 0.01);
        }
        if (tickCount % 3 == 0) {
            level().addParticle(ParticleTypes.SMOKE, ax + rnd.nextGaussian() * 0.3, ay + 0.4, az + rnd.nextGaussian() * 0.3,
                    rnd.nextGaussian() * 0.02, 0.05, rnd.nextGaussian() * 0.02);
        }
    }

    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        puller = null;
        wear = tag.getFloat("Wear");
        entityData.set(BROKEN, wear >= WearModel.MAX_WEAR);
        NonNullList<ItemStack> items = NonNullList.withSize(cargo.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registryAccess());
        for (int i = 0; i < items.size(); i++) cargo.setItem(i, items.get(i));
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Wear", wear);
        NonNullList<ItemStack> items = NonNullList.withSize(cargo.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < items.size(); i++) items.set(i, cargo.getItem(i));
        ContainerHelper.saveAllItems(tag, items, registryAccess());
    }
}
