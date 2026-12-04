package uk.aste.kqc;

import java.util.Locale;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.PersistentState;

public final class AnnouncementSettings extends PersistentState {
    public enum Mode {
        ALWAYS, NEVER, FIRST_JOIN;

        public String id() { return name().toLowerCase(Locale.ROOT); }

        static Mode read(String id, Mode fallback) {
            for (Mode mode : values()) if (mode.id().equals(id)) return mode;
            return fallback;
        }
    }

    public enum Preset {
        FIRST_JOIN(Mode.FIRST_JOIN, Mode.FIRST_JOIN), ALWAYS(Mode.ALWAYS, Mode.ALWAYS),
        NEVER(Mode.NEVER, Mode.NEVER), OPS_ONLY(Mode.NEVER, Mode.ALWAYS);

        public final Mode players, operators;
        Preset(Mode players, Mode operators) {
            this.players = players;
            this.operators = operators;
        }
        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    public void apply(Preset preset) {
        players = preset.players;
        operators = preset.operators;
        markDirty();
    }

    public boolean matches(Preset preset) {
        return players == preset.players && operators == preset.operators;
    }

    public enum Lightning {
        ALL, SOURCE_ONLY, VICTIM_ONLY, DISABLE;

        public String id() { return name().toLowerCase(Locale.ROOT); }
        public boolean source() { return this == ALL || this == SOURCE_ONLY; }
        public boolean victim() { return this == ALL || this == VICTIM_ONLY; }
    }

    public enum Stage {
        CREEPER, VICTIM;
        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    private Lightning creeperLightning = Lightning.VICTIM_ONLY;
    private Lightning victimLightning = Lightning.VICTIM_ONLY;

    public Lightning lightning(Stage stage) {
        return stage == Stage.CREEPER ? creeperLightning : victimLightning;
    }

    public void setLightning(Stage stage, Lightning value) {
        if (stage == Stage.CREEPER) creeperLightning = value;
        else victimLightning = value;
        markDirty();
    }

    public enum Channel {
        EXPLOSION, LIGHTNING;
        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    public record ChainRule(boolean enabled, int limit, boolean skip) {
        public ChainRule withEnabled(boolean value) { return new ChainRule(value, limit, skip); }
        public ChainRule withLimit(int value) { return new ChainRule(enabled, Math.max(0, value), skip); }
        public ChainRule withSkip(boolean value) { return new ChainRule(enabled, limit, value); }
    }

    private final java.util.EnumMap<Channel, ChainRule> chains = new java.util.EnumMap<>(Channel.class);
    private static final ChainRule DEFAULT_CHAIN = new ChainRule(false, 0, false);
    public ChainRule chain(Channel channel) { return chains.getOrDefault(channel, DEFAULT_CHAIN); }
    public void setChain(Channel channel, ChainRule rule) {
        chains.put(channel, rule);
        markDirty();
    }

    public static final int MAX_MARK_SECONDS = Integer.MAX_VALUE / 20;
    private int markSeconds = 15;
    public int markSeconds() { return markSeconds; }
    public void setMarkSeconds(int seconds) {
        markSeconds = Math.clamp(seconds, 1, MAX_MARK_SECONDS);
        markDirty();
    }

    public enum CreeperMode { BOTH, KILLER_QUEEN, VANILLA }
    private CreeperMode creeperMode = CreeperMode.KILLER_QUEEN;
    private int initialLimit = 0;

    public CreeperMode creeperMode() { return creeperMode; }
    public void setCreeperMode(CreeperMode mode) {
        creeperMode = mode;
        markDirty();
    }
    public int initialLimit() { return initialLimit; }
    public void setInitialLimit(int value) {
        initialLimit = Math.max(0, value);
        markDirty();
    }
    private boolean griefing = true;
    private Mode players = Mode.FIRST_JOIN;
    private Mode operators = Mode.FIRST_JOIN;
    private static final Type<AnnouncementSettings> TYPE = new Type<>(AnnouncementSettings::new,
        (nbt, registries) -> {
            var settings = new AnnouncementSettings();
            for (var mode : Lightning.values()) {
                if (mode.id().equals(nbt.getString("creeper_lightning"))) settings.creeperLightning = mode;
                if (mode.id().equals(nbt.getString("victim_lightning"))) settings.victimLightning = mode;
            }
            for (var channel : Channel.values()) {
                var rule = nbt.getCompound("chain_" + channel.id());
                settings.chains.put(channel, new ChainRule(rule.getBoolean("enabled"), rule.contains("limit") ? Math.max(0, rule.getInt("limit")) : 0,
                    rule.getBoolean("skip")));
            }
            if (nbt.contains("mark_seconds")) settings.markSeconds = Math.clamp(nbt.getInt("mark_seconds"), 1, MAX_MARK_SECONDS);
            settings.creeperMode = nbt.getBoolean("creeper_explosion") ? CreeperMode.BOTH : CreeperMode.KILLER_QUEEN;
            for (var mode : CreeperMode.values()) {
                if (mode.name().equals(nbt.getString("creeper_mode"))) settings.creeperMode = mode;
            }
            if (nbt.contains("initial_limit")) settings.initialLimit = Math.max(0, nbt.getInt("initial_limit"));
            settings.griefing = !nbt.contains("griefing") || nbt.getBoolean("griefing");
            settings.players = Mode.read(nbt.getString("players"), settings.players);
            settings.operators = Mode.read(nbt.getString("operators"), settings.operators);
            return settings;
        }, net.minecraft.datafixer.DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    public static AnnouncementSettings get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "aste_announcements");
    }

    public static boolean isOp(ServerPlayerEntity player) {
        return player.getServerWorld().getServer().getPlayerManager().isOperator(player.getGameProfile());
    }

    public boolean creeperExplosion() { return creeperMode == CreeperMode.BOTH; }

    public void setCreeperExplosion(boolean enabled) {
        creeperMode = enabled ? CreeperMode.BOTH : CreeperMode.KILLER_QUEEN;
        markDirty();
    }

    public boolean griefing() { return griefing; }

    public void setGriefing(boolean enabled) {
        griefing = enabled;
        markDirty();
    }

    public Mode mode(boolean op) { return op ? operators : players; }

    public void setMode(boolean op, Mode mode) {
        if (op) operators = mode;
        else players = mode;
        markDirty();
    }

    @Override public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        for (var channel : Channel.values()) {
            var rule = chain(channel);
            var data = new NbtCompound();
            data.putBoolean("enabled", rule.enabled());
            data.putInt("limit", rule.limit());
            data.putBoolean("skip", rule.skip());
            nbt.put("chain_" + channel.id(), data);
        }
        nbt.putString("creeper_lightning", creeperLightning.id());
        nbt.putString("victim_lightning", victimLightning.id());
        nbt.putInt("mark_seconds", markSeconds);
        nbt.putString("creeper_mode", creeperMode.name());
        nbt.putInt("initial_limit", initialLimit);
        nbt.putBoolean("griefing", griefing);
        nbt.putString("players", players.id());
        nbt.putString("operators", operators.id());
        return nbt;
    }
}
