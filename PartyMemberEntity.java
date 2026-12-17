package com.example.xcparty;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class PartyMemberEntity extends PathfinderMob {
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> SKIN =
        net.minecraft.network.syncher.SynchedEntityData.defineId(PartyMemberEntity.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    private UUID owner;
    private boolean holding;

    public PartyMemberEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob_attrs();
    }
    private static AttributeSupplier.Builder Mob_attrs() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 40.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.ATTACK_DAMAGE, 5.0)
            .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(2, new FollowOwnerGoal(this));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new AssistOwnerGoal(this, true));
        targetSelector.addGoal(2, new AssistOwnerGoal(this, false));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(SKIN, "");
    }
    public String getSkin() { return entityData.get(SKIN); }
    public void setSkin(String s) { entityData.set(SKIN, s == null ? "" : s); }

    public UUID getOwnerId() { return owner; }
    public void setOwnerId(UUID id) { owner = id; }
    public boolean isHolding() { return holding; }
    public void setHolding(boolean h) { holding = h; if (h) getNavigation().stop(); }

    public Player getOwnerPlayer() { return owner == null ? null : level().getPlayerByUUID(owner); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putBoolean("Holding", holding);
        tag.putString("Skin", getSkin());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        holding = tag.getBoolean("Holding");
        setSkin(tag.getString("Skin"));
    }

    @Override
    public boolean removeWhenFarAway(double d) { return false; }

    static class FollowOwnerGoal extends Goal {
        private final PartyMemberEntity m;
        FollowOwnerGoal(PartyMemberEntity m) { this.m = m; setFlags(EnumSet.of(Flag.MOVE)); }
        public boolean canUse() {
            Player o = m.getOwnerPlayer();
            return o != null && !m.holding && m.getTarget() == null && m.distanceToSqr(o) > 25;
        }
        public boolean canContinueToUse() {
            Player o = m.getOwnerPlayer();
            return o != null && !m.holding && m.getTarget() == null && m.distanceToSqr(o) > 9;
        }
        public void tick() {
            Player o = m.getOwnerPlayer();
            if (o == null) return;
            if (m.distanceToSqr(o) > 1024) m.teleportTo(o.getX(), o.getY(), o.getZ());
            else m.getNavigation().moveTo(o, 1.1);
        }
        public void stop() { m.getNavigation().stop(); }
    }

    static class AssistOwnerGoal extends TargetGoal {
        private final PartyMemberEntity m;
        private final boolean defend;
        private LivingEntity found;
        AssistOwnerGoal(PartyMemberEntity m, boolean defend) {
            super(m, false); this.m = m; this.defend = defend;
            setFlags(EnumSet.of(Flag.TARGET));
        }
        public boolean canUse() {
            Player o = m.getOwnerPlayer();
            if (o == null) return false;
            found = defend ? o.getLastHurtByMob() : o.getLastHurtMob();
            if (found == null || found == m || found instanceof PartyMemberEntity || found == o) return false;
            return canAttack(found, net.minecraft.world.entity.ai.targeting.TargetingConditions.DEFAULT);
        }
        public void start() { m.setTarget(found); super.start(); }
    }
}
