package uk.aste.kqc;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.advancement.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public enum HearingAccess {
    EN("Killer Queen Creeper", "Hearing Accessibility enabled.", "Hearing Accessibility disabled.",
        "Loaded creations\n\nI put a Golden Carrot here simply because I love eating Golden Carrots.", "Show announcement", "Toggle Accessibility", "Hearing Accessibility", "All settings", "Creeper blasts leave a timed mark."),
    CN("杀手皇后苦力怕", "已启用听力无障碍。", "已关闭听力无障碍。",
        "已加载的作品\n\n我在这里放个金胡萝卜，只是因为我爱吃金胡萝卜。", "查看进服公告", "切换听力无障碍", "听力无障碍", "全部设置", "苦力怕爆炸会给目标留下延时爆炸的印记。"),
    TW("殺手皇后苦力怕", "已啟用聽力無障礙。", "已關閉聽力無障礙。",
        "已載入的作品\n\n我在這裡放個金胡蘿蔔，只是因為我愛吃金胡蘿蔔。", "查看進服公告", "切換聽力無障礙", "聽力無障礙", "全部設定", "苦力怕爆炸會留下延時印記。"),
    JA("キラークイーン・クリーパー", "聴覚アクセシビリティを有効にしました。", "聴覚アクセシビリティを無効にしました。",
        "読み込み済みの作品\n\nここに金のニンジンを置いたのは、ただ食べるのが大好きだからです。", "ログイン通知を表示", "聴覚支援を切り替え", "聴覚アクセシビリティ", "すべての設定", "クリーパーの爆発で時限式の印が付きます。");
    
    public static final String WEBSITE = "https://www.aste2d.com";
    public static final String MODRINTH = "https://modrinth.com/user/aste";
    public static final Identifier COMMANDS = Identifier.of("aste", "commands");
    public static final String TAG = "aste.hearing_accessibility";
    public static final String DISMISSED = "aste.announcement_dismissed";
    public static final String ACCESSIBILITY = "/aste accessibility";
    public static final Identifier MILK = Identifier.of("aste", "kqc/milk");
    public static final Identifier WATER = Identifier.of("aste", "kqc/water");
    public static final Identifier CAT = Identifier.of("aste", "kqc/natural_enemy");
    public static final Identifier PROJECT = Identifier.of("aste", "loaded/killer_queen_creeper");
    public static final Identifier ROOT = Identifier.of("aste", "root");
    public final String title, enabled, disabled;
    final String hearingLabel, noticeLabel;
    private final String rootDescription, toggleAccessLabel, allSettingsLabel, projectDescription;

    HearingAccess(String title, String enabled, String disabled,
                  String rootDescription, String noticeLabel, String toggleAccessLabel, String hearingLabel, String allSettingsLabel,
                  String projectDescription) {
        this.title = title;
        this.enabled = enabled;
        this.disabled = disabled;
        this.rootDescription = rootDescription;
        this.noticeLabel = noticeLabel;
        this.toggleAccessLabel = toggleAccessLabel;
        this.hearingLabel = hearingLabel;
        this.allSettingsLabel = allSettingsLabel;
        this.projectDescription = projectDescription;
    }

    public static HearingAccess language(String locale) {
        String code = locale.toLowerCase(Locale.ROOT).replace('-', '_');
        if (code.startsWith("ja")) return JA;
        if (code.startsWith("zh")) {
            return code.contains("tw") || code.contains("hk") || code.contains("mo") || code.contains("hant") ? TW : CN;
        }
        return EN;
    }

    public static HearingAccess of(ServerPlayerEntity player) {
        return language(player.getClientOptions().language());
    }

    public void welcome(ServerPlayerEntity player) {
        long count = SettingsMenu.projects(player).size();
        Text author = Text.literal("aste").styled(style -> style.withColor(Formatting.LIGHT_PURPLE).withUnderline(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, WEBSITE)));
        String quantity = switch (this) {
            case CN -> count + " 个模组";
            case TW -> count + " 個模組";
            case JA -> count + " 個の Mod";
            case EN -> count + (count == 1 ? " game modification" : " game modifications");
        };
        Text mods = Text.literal(quantity).styled(style -> style.withColor(Formatting.GREEN).withUnderline(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, MODRINTH)));
        var message = switch (this) {
            case EN -> Text.literal("Loaded ").append(mods).append(" by ").append(author).append(".");
            case CN -> Text.literal("已加载 ").append(author).append(" 的 ").append(mods).append("。");
            case TW -> Text.literal("已載入 ").append(author).append(" 的 ").append(mods).append("。");
            case JA -> Text.empty().append(author).append(" の ").append(mods).append(" を読み込みました。");
        };
        String guide = switch (this) {
            case CN -> "按 %s 打开进度，查看机制改动。";
            case TW -> "按 %s 開啟進度，查看機制變更。";
            case JA -> "%s で進捗を開き、ゲームの仕様変更を確認できます。";
            case EN -> "Press %s to open Advancements and see gameplay changes.";
        };
        Text key = Text.literal("[").append(Text.keybind("key.advancements")).append("]");
        message.append(" ").append(action(settingsLabel(), "/aste settings", Formatting.GRAY));
        message.append("\n").append(Text.translatableWithFallback("aste.kqc.advancements_hint", guide, key));
        player.sendMessage(message, false);
    }

    String settingsLabel() {
        return switch (this) { case EN -> "Settings"; case CN -> "设置"; case TW -> "設定"; case JA -> "設定"; };
    }

    public void settings(ServerPlayerEntity player) {
        SettingsMenu.directory(player, 1);
    }

    String dismissLabel() {
        return switch (this) {
            case EN -> "Dismiss announcements for me"; case CN -> "对我隐藏公告";
            case TW -> "對我隱藏公告"; case JA -> "自分の公告を非表示";
        };
    }

    String opLabel() {
        return switch (this) {
            case EN -> "OPs Only"; case CN -> "仅限 OP"; case TW -> "僅限 OP"; case JA -> "OP 専用";
        };
    }

    String toggleLabel(boolean enable) {
        return switch (this) {
            case EN -> enable ? "Enable" : "Disable"; case CN -> enable ? "启用" : "关闭";
            case TW -> enable ? "啟用" : "關閉"; case JA -> enable ? "有効" : "無効";
        };
    }

    String universalLabel() {
        return switch (this) { case EN -> "Universal"; case CN -> "通用"; case TW -> "通用"; case JA -> "共通"; };
    }

    String local(String en, String cn, String tw, String ja) {
        return switch (this) { case EN -> en; case CN -> cn; case TW -> tw; case JA -> ja; };
    }

    String onOff(boolean on) {
        return on ? local("On", "开启", "開啟", "オン") : local("Off", "关闭", "關閉", "オフ");
    }

    String lightningLabel(AnnouncementSettings.Stage stage) {
        return stage == AnnouncementSettings.Stage.CREEPER
            ? local("On charged creeper explosion", "高压苦力怕自爆时落雷", "高壓苦力怕自爆時落雷", "帯電クリーパーの自爆時")
            : local("On charged mark detonation", "高压印记引爆落雷", "高壓印記引爆落雷", "帯電した印の起爆時");
    }

    String lightningOption(AnnouncementSettings.Stage stage, AnnouncementSettings.Lightning mode) {
        return switch (mode) {
            case ALL -> local("Both", "两处", "兩處", "両方");
            case SOURCE_ONLY -> stage == AnnouncementSettings.Stage.CREEPER
                ? local("Creeper only", "仅苦力怕", "僅苦力怕", "クリーパーのみ")
                : local("Mark holder only", "仅印记携带者", "僅印記攜帶者", "印の持ち主のみ");
            case VICTIM_ONLY -> local("Blast targets only", "仅周围受击者", "僅周圍受擊者", "周囲の被弾者のみ");
            case DISABLE -> onOff(false);
        };
    }

    String stateLabel(boolean active) {
        return switch (this) {
            case EN -> active ? "Enabled" : "Disabled";
            case CN -> active ? "已启用" : "已关闭"; case TW -> active ? "已啟用" : "已關閉";
            case JA -> active ? "有効" : "無効";
        };
    }

    String presetLabel(AnnouncementSettings.Preset preset) {
        if (preset == AnnouncementSettings.Preset.OPS_ONLY) {
            return switch (this) { case EN -> "OPs Only"; case CN -> "仅 OP"; case TW -> "僅 OP"; case JA -> "OP のみ"; };
        }
        return modeLabel(preset.players);
    }

    String noticeSetting() {
        return switch (this) {
            case EN -> "Announcement"; case CN -> "公告";
            case TW -> "公告"; case JA -> "お知らせ";
        };
    }

    String griefingLabel() {
        return switch (this) {
            case EN -> "Explosion block damage"; case CN -> "爆炸破坏方块";
            case TW -> "爆炸破壞方塊"; case JA -> "爆発によるブロック破壊";
        };
    }

    public void policies(ServerPlayerEntity player) {
        var settings = AnnouncementSettings.get(player.getServerWorld().getServer());
        player.sendMessage(Text.empty().append(policy(false, settings.mode(false))).append("\n")
            .append(policy(true, settings.mode(true))), false);
    }

    private String modeLabel(AnnouncementSettings.Mode mode) {
        return switch (mode) {
            case ALWAYS -> switch (this) { case EN -> "Always"; case CN -> "总是"; case TW -> "總是"; case JA -> "毎回"; };
            case NEVER -> switch (this) { case EN -> "Never"; case CN -> "从不"; case TW -> "從不"; case JA -> "表示しない"; };
            case FIRST_JOIN -> switch (this) { case EN -> "On First Join"; case CN -> "仅首次进服"; case TW -> "僅首次進服"; case JA -> "初回のみ"; };
        };
    }

    private String audienceLabel(boolean op) {
        return switch (this) {
            case EN -> op ? "Announcement (OPs)" : "Announcement (players)";
            case CN -> op ? "OP 进服公告" : "普通玩家进服公告";
            case TW -> op ? "OP 進服公告" : "一般玩家進服公告";
            case JA -> op ? "OP のログイン通知" : "一般プレイヤーのログイン通知";
        };
    }

    private Text policy(boolean op, AnnouncementSettings.Mode current) {
        var row = Text.literal(audienceLabel(op));
        for (var mode : AnnouncementSettings.Mode.values()) {
            row.append(" ").append(action(modeLabel(mode), "/aste announcement " + (op ? "ops " : "players ") + mode.id(),
                mode == current ? Formatting.WHITE : Formatting.GRAY));
        }
        return row;
    }

    static Text action(String label, String command, Formatting color) {
        return Text.literal("[" + label + "]").styled(style -> style.withColor(color).withUnderline(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    public static void award(ServerPlayerEntity player, Identifier id) {
        var advancement = player.getServerWorld().getServer().getAdvancementLoader().get(id);
        if (advancement != null) player.getAdvancementTracker().grantCriterion(advancement, "complete");
    }

    private static Text commandEntry(String syntax, String label) {
        return Text.empty().append(Text.literal(syntax).formatted(Formatting.AQUA))
            .append("\n").append(Text.literal("  " + label).formatted(Formatting.GRAY));
    }

    public AdvancementEntry localize(AdvancementEntry entry) {
        boolean project = PROJECT.equals(entry.id());
        var adv = entry.value();
        boolean commands = COMMANDS.equals(entry.id());
        boolean milk = MILK.equals(entry.id());
        boolean water = WATER.equals(entry.id());
        if ((!CAT.equals(entry.id()) && !milk && !water && !project && !commands && !ROOT.equals(entry.id())) || adv.display().isEmpty()) return entry;
        var d = adv.display().get();
        Text heading = d.getTitle();
        Text description;
        if (commands) {
            heading = Text.literal(switch (this) {
                case CN -> "命令";
                case TW -> "指令";
                case JA -> "コマンド";
                case EN -> "Commands";
            });
            description = Text.empty()
                .append(commandEntry("/aste", noticeLabel)).append("\n")
                .append(commandEntry("/aste settings", allSettingsLabel)).append("\n")
                .append(commandEntry(ACCESSIBILITY, toggleAccessLabel));
        } else if (CAT.equals(entry.id())) {
            heading = Text.literal(local("Natural Enemy", "天敌", "天敵", "天敵"));
            description = Text.literal(local("Tame a cat. Creepers fear cats and ocelots, both of which are immune to their marks.",
                "驯服一只猫。苦力怕害怕猫和豹猫，它们都对印记免疫。", "馴服一隻貓。苦力怕害怕貓和豹貓，牠們都對印記免疫。",
                "ネコを手なずける。クリーパーはネコとヤマネコを恐れ、どちらにも印を付けられない。"));
        } else if (milk || water) {
            heading = Text.literal(switch (this) {
                case EN -> milk ? "Milk the Mark Away" : "Take the Plunge";
                case CN -> milk ? "一桶解印" : "水中引爆";
                case TW -> milk ? "一桶解印" : "水中引爆";
                case JA -> milk ? "牛乳で解除" : "水中で起爆";
            });
            description = Text.literal(switch (this) {
                case EN -> milk ? "After a creeper marks you, drink a bucket of milk to clear the mark." : "After a creeper marks you, enter water to take less damage when the mark detonates.";
                case CN -> milk ? "被苦力怕标记后喝一桶牛奶，解开印记。" : "被苦力怕标记后入水引爆，降低受到的伤害。";
                case TW -> milk ? "被苦力怕標記後喝一桶牛奶，解開印記。" : "被苦力怕標記後入水引爆，降低受到的傷害。";
                case JA -> milk ? "クリーパーに印を付けられたら、牛乳をバケツ一杯飲んで印を解除する。" : "クリーパーに印を付けられたら、水に入って起爆時のダメージを軽減する。";
            });
        } else if (project) {
            heading = Text.literal(title);
            description = Text.literal(projectDescription);
        } else {
            description = Text.literal(rootDescription);
        }
        var view = new AdvancementDisplay(d.getIcon(), heading, description, d.getBackground(), d.getFrame(),
            d.shouldShowToast(), d.shouldAnnounceToChat(), d.isHidden());
        // Keep the guide above the loaded projects, including rows assigned by Mooshroom Energy.
        view.setPos(commands ? 1 : d.getX(), commands ? -1 : d.getY());
        return new AdvancementEntry(entry.id(), new Advancement(adv.parent(), Optional.of(view),
            adv.rewards(), adv.criteria(), adv.requirements(), adv.sendsTelemetryEvent()));
    }
}
