package com.example.xcparty;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.player.Player;

public class PartyCrystalItem extends Item {
    public static final int MAX_PARTY = 6;

    public PartyCrystalItem(Properties p) { super(p); }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        if (!(ctx.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (PartyCommands.members(level, player).size() >= MAX_PARTY) {
            player.displayClientMessage(Component.literal("Your party is full (" + MAX_PARTY + ")."), true);
            return InteractionResult.FAIL;
        }
        PartyMemberEntity m = XcParty.PARTY_MEMBER.get().create(level);
        if (m == null) return InteractionResult.FAIL;
        var pos = ctx.getClickedPos().relative(ctx.getClickedFace());
        m.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), 0);
        m.setOwnerId(player.getUUID());
        m.setCustomName(Component.literal(player.getName().getString() + "'s ally"));
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
        level.addFreshEntity(m);
        return InteractionResult.CONSUME;
    }
}
