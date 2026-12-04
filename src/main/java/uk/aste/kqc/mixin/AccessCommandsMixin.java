package uk.aste.kqc.mixin;

import net.minecraft.server.command.CommandManager;
import net.minecraft.command.argument.IdentifierArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import uk.aste.kqc.SettingsMenu;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uk.aste.kqc.HearingAccess;
import uk.aste.kqc.AnnouncementSettings;
import net.minecraft.server.command.ServerCommandSource;
import org.spongepowered.asm.mixin.Unique;

@Mixin(CommandManager.class)
abstract class AccessCommandsMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void kqc$commands(CommandManager.RegistrationEnvironment env, CommandRegistryAccess registry, CallbackInfo ci) {
        ((CommandManager)(Object)this).getDispatcher().register(CommandManager.literal("aste")
            .then(CommandManager.literal("notice").executes(ctx -> kqc$notice(ctx.getSource())))
            .then(CommandManager.literal("kqc_mark_duration").requires(AccessCommandsMixin::kqc$isAdmin)
                .then(CommandManager.argument("seconds", IntegerArgumentType.integer(1, AnnouncementSettings.MAX_MARK_SECONDS)).executes(ctx -> {
                    var source = ctx.getSource();
                    int seconds = IntegerArgumentType.getInteger(ctx, "seconds");
                    AnnouncementSettings.get(source.getServer()).setMarkSeconds(seconds);
                    if (source.getEntity() instanceof ServerPlayerEntity player) SettingsMenu.show(player, 2);
                    else source.sendFeedback(() -> Text.literal(seconds + " s"), false);
                    return 1;
                })))
            .then(kqc$creeperModes())
            .then(CommandManager.literal("kqc_mark_limit").requires(AccessCommandsMixin::kqc$isAdmin)
                .then(CommandManager.argument("count", IntegerArgumentType.integer(0)).executes(ctx -> {
                    var source = ctx.getSource();
                    AnnouncementSettings.get(source.getServer()).setInitialLimit(IntegerArgumentType.getInteger(ctx, "count"));
                    if (source.getEntity() instanceof ServerPlayerEntity player) SettingsMenu.show(player, 2);
                    return 1;
                })))
            .then(kqc$lightningModes()).then(kqc$chainRules())
            .then(CommandManager.literal("kqc_creeper_explosion").requires(AccessCommandsMixin::kqc$isAdmin)
                .then(CommandManager.literal("enable").executes(ctx -> kqc$creeperExplosion(ctx.getSource(), true)))
                .then(CommandManager.literal("disable").executes(ctx -> kqc$creeperExplosion(ctx.getSource(), false))))
            .then(CommandManager.literal("kqc_griefing").requires(AccessCommandsMixin::kqc$isAdmin)
                .then(CommandManager.literal("enable").executes(ctx -> kqc$griefing(ctx.getSource(), true)))
                .then(CommandManager.literal("disable").executes(ctx -> kqc$griefing(ctx.getSource(), false))))
            .then(CommandManager.literal("announcement").executes(ctx -> kqc$notice(ctx.getSource()))
                .then(CommandManager.literal("settings").requires(AccessCommandsMixin::kqc$isAdmin).executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrThrow();
                    HearingAccess.of(player).policies(player);
                    return 1;
                })).then(kqc$presets()).then(kqc$policy("players", false)).then(kqc$policy("ops", true)))
            .then(CommandManager.literal("dismiss").executes(ctx -> {
                var player = ctx.getSource().getPlayerOrThrow();
                return kqc$dismiss(player, !player.getCommandTags().contains(HearingAccess.DISMISSED));
            }).then(CommandManager.literal("enable").executes(ctx -> kqc$dismiss(ctx.getSource().getPlayerOrThrow(), true)))
              .then(CommandManager.literal("disable").executes(ctx -> kqc$dismiss(ctx.getSource().getPlayerOrThrow(), false))))
            .executes(ctx -> kqc$notice(ctx.getSource()))
            .then(CommandManager.literal("settings").executes(ctx -> {
                var player = ctx.getSource().getPlayerOrThrow();
                SettingsMenu.directory(player, 1);
                return 1;
            }).then(CommandManager.literal("kqc").executes(ctx -> {
                SettingsMenu.openKqc(ctx.getSource().getPlayerOrThrow());
                return 1;
            })).then(CommandManager.literal("project").then(CommandManager.argument("project", IdentifierArgumentType.identifier())
                .then(CommandManager.argument("page", IntegerArgumentType.integer(1)).executes(ctx -> {
                    SettingsMenu.projectPage(ctx.getSource().getPlayerOrThrow(), IdentifierArgumentType.getIdentifier(ctx, "project"),
                        IntegerArgumentType.getInteger(ctx, "page"));
                    return 1;
                })))).then(CommandManager.literal("directory").then(CommandManager.argument("number", IntegerArgumentType.integer(1))
                .executes(ctx -> {
                    SettingsMenu.directory(ctx.getSource().getPlayerOrThrow(), IntegerArgumentType.getInteger(ctx, "number"));
                    return 1;
                }))).then(CommandManager.argument("page", IntegerArgumentType.integer(1)).executes(ctx -> {
                SettingsMenu.show(ctx.getSource().getPlayerOrThrow(), IntegerArgumentType.getInteger(ctx, "page"));
                return 1;
            })).then(CommandManager.literal("entry").then(CommandManager.argument("id", IdentifierArgumentType.identifier())
                .then(kqc$entryValue("enable", true)).then(kqc$entryValue("disable", false)))))
            .then(CommandManager.literal("accessibility")
                .executes(ctx -> {
                    var player = ctx.getSource().getPlayerOrThrow();
                    return kqc$accessibility(player, !player.getCommandTags().contains(HearingAccess.TAG));
                })
                .then(CommandManager.literal("enable").executes(ctx ->
                    kqc$accessibility(ctx.getSource().getPlayerOrThrow(), true)))
                .then(CommandManager.literal("disable").executes(ctx ->
                    kqc$accessibility(ctx.getSource().getPlayerOrThrow(), false)))));
    }

    @Unique private static LiteralArgumentBuilder<ServerCommandSource> kqc$creeperModes() {
        var branch = CommandManager.literal("kqc_mode").requires(AccessCommandsMixin::kqc$isAdmin);
        for (var mode : AnnouncementSettings.CreeperMode.values()) {
            branch.then(CommandManager.literal(mode.name().toLowerCase(java.util.Locale.ROOT)).executes(ctx -> {
                var source = ctx.getSource();
                AnnouncementSettings.get(source.getServer()).setCreeperMode(mode);
                if (source.getEntity() instanceof ServerPlayerEntity player) SettingsMenu.show(player, 2);
                return 1;
            }));
        }
        return branch;
    }

    @Unique private static LiteralArgumentBuilder<ServerCommandSource> kqc$entryValue(String name, boolean enabled) {
        return CommandManager.literal(name).executes(ctx -> SettingsMenu.setEntry(ctx.getSource().getPlayerOrThrow(),
            IdentifierArgumentType.getIdentifier(ctx, "id"), enabled));
    }

    @Unique private static LiteralArgumentBuilder<ServerCommandSource> kqc$lightningModes() {
        var branch = CommandManager.literal("kqc_lightning").requires(AccessCommandsMixin::kqc$isAdmin);
        for (var stage : AnnouncementSettings.Stage.values()) {
            var stageBranch = CommandManager.literal(stage.id());
            for (var mode : AnnouncementSettings.Lightning.values()) {
                stageBranch.then(CommandManager.literal(mode.id()).executes(ctx -> {
                    var source = ctx.getSource();
                    AnnouncementSettings.get(source.getServer()).setLightning(stage, mode);
                    if (source.getEntity() instanceof ServerPlayerEntity player) SettingsMenu.show(player, 3);
                    else source.sendFeedback(() -> Text.literal(mode.id()), false);
                    return 1;
                }));
            }
            branch.then(stageBranch);
        }
        return branch;
    }

    @Unique private static LiteralArgumentBuilder<ServerCommandSource> kqc$chainRules() {
        var root = CommandManager.literal("kqc_fusion").requires(AccessCommandsMixin::kqc$isAdmin);
        for (var channel : AnnouncementSettings.Channel.values()) {
            var branch = CommandManager.literal(channel.id());
            var skip = CommandManager.literal("skip");
            for (boolean value : new boolean[]{true, false}) {
                String name = value ? "enable" : "disable";
                branch.then(CommandManager.literal(name).executes(ctx ->
                    kqc$setRule(ctx.getSource(), channel, rule -> rule.withEnabled(value))));
                skip.then(CommandManager.literal(name).executes(ctx ->
                    kqc$setRule(ctx.getSource(), channel, rule -> rule.withSkip(value))));
            }
            branch.then(skip).then(CommandManager.literal("limit").then(CommandManager.argument("count", IntegerArgumentType.integer(0))
                .executes(ctx -> kqc$setRule(ctx.getSource(), channel, rule -> rule.withLimit(IntegerArgumentType.getInteger(ctx, "count"))))));
            root.then(branch);
        }
        return root;
    }

    @Unique private static int kqc$setRule(ServerCommandSource source, AnnouncementSettings.Channel channel,
            java.util.function.UnaryOperator<AnnouncementSettings.ChainRule> update) {
        var settings = AnnouncementSettings.get(source.getServer());
        settings.setChain(channel, update.apply(settings.chain(channel)));
        if (source.getEntity() instanceof ServerPlayerEntity player) SettingsMenu.show(player, channel == AnnouncementSettings.Channel.LIGHTNING ? 3 : 2);
        else source.sendFeedback(() -> Text.literal(channel.id() + " " + settings.chain(channel)), false);
        return 1;
    }

    @Unique private static int kqc$notice(ServerCommandSource source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var player = source.getPlayerOrThrow();
        HearingAccess.of(player).welcome(player);
        return 1;
    }

    @Unique private static boolean kqc$isAdmin(ServerCommandSource source) {
        return source.getEntity() instanceof ServerPlayerEntity player
            ? AnnouncementSettings.isOp(player) : source.hasPermissionLevel(2);
    }

    @Unique private static int kqc$creeperExplosion(ServerCommandSource source, boolean enabled) {
        AnnouncementSettings.get(source.getServer()).setCreeperExplosion(enabled);
        if (source.getEntity() instanceof ServerPlayerEntity player) SettingsMenu.show(player, 2);
        else source.sendFeedback(() -> Text.literal("Creeper Explosion " + (enabled ? "enabled" : "disabled")), false);
        return 1;
    }

    @Unique private static int kqc$griefing(ServerCommandSource source, boolean enabled) {
        AnnouncementSettings.get(source.getServer()).setGriefing(enabled);
        if (source.getEntity() instanceof ServerPlayerEntity player) SettingsMenu.show(player, 2);
        else source.sendFeedback(() -> Text.literal("Killer Queen Griefing " + (enabled ? "enabled" : "disabled")), false);
        return 1;
    }

    @Unique private static int kqc$accessibility(net.minecraft.server.network.ServerPlayerEntity player, boolean enabled) {
        if (enabled) player.addCommandTag(HearingAccess.TAG);
        else player.removeCommandTag(HearingAccess.TAG);
        SettingsMenu.show(player, 1);
        return 1;
    }

    @Unique private static int kqc$dismiss(ServerPlayerEntity player, boolean dismissed) {
        if (dismissed) player.addCommandTag(HearingAccess.DISMISSED);
        else player.removeCommandTag(HearingAccess.DISMISSED);
        SettingsMenu.show(player, 1);
        return 1;
    }

    @Unique private static LiteralArgumentBuilder<ServerCommandSource> kqc$presets() {
        var branch = CommandManager.literal("show").requires(AccessCommandsMixin::kqc$isAdmin);
        for (var preset : AnnouncementSettings.Preset.values()) {
            branch.then(CommandManager.literal(preset.id()).executes(ctx -> {
                var source = ctx.getSource();
                AnnouncementSettings.get(source.getServer()).apply(preset);
                if (source.getEntity() instanceof ServerPlayerEntity player) {
                    SettingsMenu.show(player, 1);
                } else source.sendFeedback(() -> Text.literal(preset.id()), false);
                return 1;
            }));
        }
        return branch;
    }

    @Unique private static LiteralArgumentBuilder<ServerCommandSource> kqc$policy(String audience, boolean op) {
        var branch = CommandManager.literal(audience).requires(AccessCommandsMixin::kqc$isAdmin);
        for (var mode : AnnouncementSettings.Mode.values()) {
            branch.then(CommandManager.literal(mode.id()).executes(ctx -> {
                var source = ctx.getSource();
                AnnouncementSettings.get(source.getServer()).setMode(op, mode);
                if (source.getEntity() instanceof ServerPlayerEntity player) HearingAccess.of(player).policies(player);
                else source.sendFeedback(() -> Text.literal(audience + " · " + mode.id()), false);
                return 1;
            }));
        }
        return branch;
    }
}
