package uk.aste.kqc;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.resource.ResourceManager;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

/** Server data resources shared by Fabric mods and vanilla data packs. */
record PackSetting(Identifier id, Identifier project, Item icon, JsonObject labels, String objective, boolean global) {
    private static ResourceManager cachedManager;
    private static List<PackSetting> cached = List.of();

    static List<PackSetting> available(ResourceManager manager, boolean op) {
        if (cachedManager != manager) {
            var found = new ArrayList<PackSetting>();
            var files = manager.findResources("aste_settings", path -> path.getPath().endsWith(".json"));
            for (var entry : files.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
                try (var reader = entry.getValue().getReader()) {
                    var data = JsonParser.parseReader(reader).getAsJsonObject();
                    var labels = JsonHelper.getObject(data, "label");
                    if (JsonHelper.getString(labels, "en_us").isBlank()) throw new IllegalArgumentException("Empty English label");
                    for (var label : labels.entrySet()) JsonHelper.getString(labels, label.getKey());
                    var icon = Registries.ITEM.getOptionalValue(Identifier.of(JsonHelper.getString(data, "icon"))).orElseThrow();
                    String objective = JsonHelper.getString(data, "objective");
                    if (!objective.matches("[A-Za-z0-9_.+-]{1,16}")) throw new IllegalArgumentException("Invalid objective");
                    boolean global = switch (JsonHelper.getString(data, "scope")) {
                        case "player" -> false;
                        case "server" -> true;
                        default -> throw new IllegalArgumentException("Unknown scope");
                    };
                    var project = Identifier.of(JsonHelper.getString(data, "project", "aste:loaded/" + entry.getKey().getNamespace()));
                    found.add(new PackSetting(entry.getKey(), project, icon, labels, objective, global));
                } catch (IOException | RuntimeException error) {
                    LogUtils.getLogger().warn("Skipping invalid aste settings entry {}", entry.getKey(), error);
                }
            }
            cached = List.copyOf(found);
            cachedManager = manager;
        }
        return op ? cached : cached.stream().filter(setting -> !setting.global()).toList();
    }

    String label(ServerPlayerEntity player) {
        String locale = player.getClientOptions().language();
        String fallback = switch (HearingAccess.language(locale)) {
            case CN -> "zh_cn"; case TW -> "zh_tw"; case JA -> "ja_jp"; case EN -> "en_us";
        };
        return JsonHelper.getString(labels, locale, JsonHelper.getString(labels, fallback, labels.get("en_us").getAsString()));
    }

    private ScoreHolder holder(ServerPlayerEntity player) {
        return global ? ScoreHolder.fromName("#global") : player;
    }

    boolean active(ServerPlayerEntity player) {
        var board = player.getServerWorld().getScoreboard();
        var obj = board.getNullableObjective(objective);
        var score = obj == null ? null : board.getScore(holder(player), obj);
        return score != null && score.getScore() != 0;
    }

    void set(ServerPlayerEntity player, boolean enabled) {
        if (global && !AnnouncementSettings.isOp(player)) return;
        var board = player.getServerWorld().getScoreboard();
        var obj = board.getNullableObjective(objective);
        if (obj == null) obj = board.addObjective(objective, ScoreboardCriterion.DUMMY, Text.literal(objective),
            ScoreboardCriterion.RenderType.INTEGER, false, null);
        if (obj.getCriterion() != ScoreboardCriterion.DUMMY) return;
        var score = board.getOrCreateScore(holder(player), obj);
        score.setScore(enabled ? 1 : 0);
    }
}
