package com.example.xcparty;

import com.mojang.brigadier.Command;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class PartyCommands {
    public static List<PartyMemberEntity> members(ServerLevel level, net.minecraft.world.entity.player.Player p) {
        return level.getEntities(XcParty.PARTY_MEMBER.get(), e -> p.getUUID().equals(e.getOwnerId()));
    }

    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("party")
            .then(Commands.literal("list").executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                var list = members(p.serverLevel(), p);
                c.getSource().sendSuccess(() -> Component.literal("Party: " + list.size() + "/" + PartyCrystalItem.MAX_PARTY), false);
                for (var m : list)
                    c.getSource().sendSuccess(() -> Component.literal("- " + m.getDisplayName().getString()
                        + " HP " + (int) m.getHealth() + "/" + (int) m.getMaxHealth()
                        + (m.isHolding() ? " [holding]" : " [following]")), false);
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("skin")
                .then(Commands.argument("index", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 6))
                .then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    int i = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "index") - 1;
                    String n = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name");
                    var list = members(p.serverLevel(), p);
                    if (i >= list.size()) {
                        c.getSource().sendFailure(Component.literal("No party member in slot " + (i + 1)));
                        return 0;
                    }
                    list.get(i).setSkin(n.equalsIgnoreCase("default") ? "" : n.toLowerCase());
                    c.getSource().sendSuccess(() -> Component.literal("Skin set to " + n), false);
                    return Command.SINGLE_SUCCESS;
                }))))
            .then(Commands.literal("follow").executes(c -> hold(c.getSource(), false)))
            .then(Commands.literal("hold").executes(c -> hold(c.getSource(), true)))
            .then(Commands.literal("gather").executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                for (var m : members(p.serverLevel(), p)) m.teleportTo(p.getX(), p.getY(), p.getZ());
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("heal").executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                for (var m : members(p.serverLevel(), p)) m.heal(m.getMaxHealth());
                return Command.SINGLE_SUCCESS;
            }))
            .then(Commands.literal("dismiss").executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                for (var m : members(p.serverLevel(), p)) m.discard();
                return Command.SINGLE_SUCCESS;
            })));
    }

    private static int hold(CommandSourceStack s, boolean h) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = s.getPlayerOrException();
        for (var m : members(p.serverLevel(), p)) m.setHolding(h);
        s.sendSuccess(() -> Component.literal(h ? "Party holding position." : "Party following."), false);
        return Command.SINGLE_SUCCESS;
    }
}
