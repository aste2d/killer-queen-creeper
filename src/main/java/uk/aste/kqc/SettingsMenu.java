package uk.aste.kqc;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public final class SettingsMenu {
    private static final Formatting HEADING = Formatting.LIGHT_PURPLE;
    private static final Formatting CONTROL = Formatting.AQUA;
    private static final int PAGE_SIZE = 5;
    private static final String PAGE = "/aste settings ";
    private SettingsMenu() {}

    private static MutableText menuText() {
        return Text.empty().styled(style -> style.withShadowColor(0xFF181818));
    }

    record Project(Identifier id, Text title) {}

    private static void sendMenu(ServerPlayerEntity player, Text menu) {
        player.sendMessage(Text.literal("\n".repeat(20)), false);
        // Give each visible row its own chat component and preserve the style of each clickable span.
        var row = Text.empty();
        menu.visit((style, span) -> {
            String[] fragments = span.split("\\n", -1);
            for (int i = 0; i < fragments.length; i++) {
                if (i > 0) {
                    player.sendMessage(row.copy(), false);
                    row.getSiblings().clear();
                }
                if (!fragments[i].isEmpty()) row.append(Text.literal(fragments[i]).setStyle(style));
            }
            return java.util.Optional.empty();
        }, net.minecraft.text.Style.EMPTY);
        player.sendMessage(row, false);
    }

    static java.util.List<Project> projects(ServerPlayerEntity player) {
        var server = player.getServerWorld().getServer();
        var loader = net.fabricmc.loader.api.FabricLoader.getInstance();
        var found = new java.util.TreeMap<Identifier, Project>();
        var represented = new java.util.HashSet<String>();
        for (var entry : server.getAdvancementLoader().getAdvancements()) {
            var id = entry.id();
            if (!id.getNamespace().equals("aste") || !id.getPath().startsWith("loaded/")) continue;
            String slug = id.getPath().substring("loaded/".length());
            String resource = "data/aste/advancement/" + id.getPath() + ".json";
            var owner = loader.getModContainer(slug);
            if (owner.isEmpty()) owner = loader.getAllMods().stream().filter(mod -> mod.findPath(resource).isPresent()).findFirst();
            owner.ifPresent(mod -> represented.add(mod.getMetadata().getId()));
            Text fallback = Text.literal(owner.map(mod -> mod.getMetadata().getName()).orElse(slug));
            Text title = entry.value().display().map(d -> d.getTitle()).orElse(fallback);
            if (title.getContent() instanceof net.minecraft.text.TranslatableTextContent translation && translation.getFallback() == null)
                title = Text.translatableWithFallback(translation.getKey(), fallback.getString(), translation.getArgs());
            found.put(id, new Project(id, title));
        }
        for (var mod : loader.getAllMods()) {
            var meta = mod.getMetadata();
            if (represented.contains(meta.getId()) || meta.getAuthors().stream().noneMatch(author -> author.getName().equalsIgnoreCase("aste"))) continue;
            var id = Identifier.of("aste", "loaded/" + meta.getId());
            found.putIfAbsent(id, new Project(id, Text.literal(meta.getName())));
        }
        return java.util.List.copyOf(found.values());
    }

    public static void directory(ServerPlayerEntity player, int requested) {
        var lang = HearingAccess.of(player);
        var projects = projects(player);
        int pages = Math.max(1, Math.ceilDiv(projects.size(), PAGE_SIZE));
        int page = Math.clamp(requested, 1, pages);
        var menu = menuText();
        boolean op = AnnouncementSettings.isOp(player);
        var settings = AnnouncementSettings.get(player.getServerWorld().getServer());
        menu.append(Text.literal(lang.local("Client Settings", "个人设置", "個人設定", "個人設定")).formatted(HEADING, Formatting.BOLD));
        toggle(menu, lang, lang.hearingLabel, HearingAccess.ACCESSIBILITY, player.getCommandTags().contains(HearingAccess.TAG));
        toggle(menu, lang, lang.dismissLabel(), "/aste dismiss", player.getCommandTags().contains(HearingAccess.DISMISSED));
        if (op) {
            menu.append("\n\n").append(Text.literal(lang.local("Server Settings", "服务器设置", "伺服器設定", "サーバー設定") + " · " + lang.opLabel()).formatted(HEADING, Formatting.BOLD));
            menu.append("\n").append(settingName(lang.noticeSetting())).append("\n");
            for (var preset : AnnouncementSettings.Preset.values()) {
                option(menu, lang.presetLabel(preset), "/aste announcement show " + preset.id(), settings.matches(preset));
            }
        }
        var resources = player.getServerWorld().getServer().getResourceManager();
        var withSettings = PackSetting.available(resources, true).stream().map(PackSetting::project).collect(java.util.stream.Collectors.toSet());
        var registered = projects.stream().map(e -> e.id()).collect(java.util.stream.Collectors.toSet());
        int start = (page - 1) * PAGE_SIZE;
        var visible = projects.subList(start, Math.min(start + PAGE_SIZE, projects.size()));
        for (boolean configurable : new boolean[]{true, false}) {
            String heading = configurable ? lang.local("Per Mod Settings", "各模组设置", "各模組設定", "Mod 別設定")
                : lang.local("Mods without Settings", "无设置的模组", "無設定的模組", "設定のない Mod");
            menu.append("\n\n").append(Text.literal(heading).formatted(HEADING, Formatting.BOLD));
            boolean any = false;
            for (var project : visible) {
                var id = project.id();
                boolean kqc = id.equals(HearingAccess.PROJECT);
                if ((kqc || withSettings.contains(id)) != configurable) continue;
                var name = kqc ? Text.literal(lang.title) : project.title().copy();
                var owner = net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(id.getPath().substring("loaded/".length()));
                var creativeTab = owner.map(mod -> mod.getMetadata().getCustomValue("aste:creative_tab"))
                    .filter(value -> value.getType() == net.fabricmc.loader.api.metadata.CustomValue.CvType.STRING)
                    .map(value -> Identifier.tryParse(value.getAsString()));
                String command = !configurable && creativeTab.isPresent() ? "/aste catalog " + creativeTab.get() : kqc ? PAGE + "kqc" : PAGE + "project " + id + " 1";
                menu.append("\n").append(name.styled(style -> configurable || creativeTab.isPresent() ? style.withColor(Formatting.GREEN).withUnderline(true)
                    .withClickEvent(new net.minecraft.text.ClickEvent(net.minecraft.text.ClickEvent.Action.RUN_COMMAND, command))
                    : style.withColor(Formatting.GREEN)));
                any = true;
            }
            if (configurable && PackSetting.available(resources, op).stream().anyMatch(entry -> !registered.contains(entry.project()))) {
                menu.append("\n").append(HearingAccess.action(lang.local("Additional settings", "扩展设置", "擴充設定", "追加設定"),
                    PAGE + (op ? 4 : 2), CONTROL));
                any = true;
            }
            if (!any) menu.append("\n").append(Text.literal(lang.local("None", "无", "無", "なし")).formatted(Formatting.GRAY));
        }
        if (pages > 1) {
            menu.append("\n");
            if (page > 1) menu.append(HearingAccess.action("◀", PAGE + "directory " + (page - 1), CONTROL));
            menu.append(" " + page + " / " + pages + " ");
            if (page < pages) menu.append(HearingAccess.action("▶", PAGE + "directory " + (page + 1), CONTROL));
        }
        sendMenu(player, menu);
    }

    public static void projectPage(ServerPlayerEntity player, Identifier id, int requested) {
        var project = projects(player).stream().filter(e -> e.id().equals(id)).findFirst();
        if (project.isEmpty()) { directory(player, 1); return; }
        var lang = HearingAccess.of(player);
        var entries = PackSetting.available(player.getServerWorld().getServer().getResourceManager(), AnnouncementSettings.isOp(player))
            .stream().filter(e -> e.project().equals(id)).toList();
        var menu = menuText();
        menu.append(project.get().title().copy().formatted(HEADING, Formatting.BOLD));
        int pages = Math.max(1, Math.ceilDiv(entries.size(), PAGE_SIZE));
        int page = Math.clamp(requested, 1, pages);
        int start = (page - 1) * PAGE_SIZE;
        for (var entry : entries.subList(start, Math.min(start + PAGE_SIZE, entries.size()))) {
            toggle(menu, lang, entry.label(player), "/aste settings entry " + entry.id(), entry.active(player));
        }
        if (entries.isEmpty()) adminHeading(menu, lang);
        String path = PAGE + "project " + id + " ";
        menu.append("\n");
        if (page > 1) menu.append(HearingAccess.action("◀", path + (page - 1), CONTROL)).append(" ");
        if (page < pages) menu.append(HearingAccess.action("▶", path + (page + 1), CONTROL)).append(" ");
        menu.append(HearingAccess.action(lang.settingsLabel(), "/aste settings", CONTROL));
        sendMenu(player, menu);
    }

    public static void openKqc(ServerPlayerEntity player) {
        if (AnnouncementSettings.isOp(player)) {
            show(player, 2);
            return;
        }
        var lang = HearingAccess.of(player);
        var menu = menuText().append(Text.literal(lang.title).formatted(HEADING, Formatting.BOLD));
        menu.append("\n").append(lang.local("These settings are managed by server operators.", "此模组的设置由 OP 管理。", "此模組的設定由 OP 管理。", "この Mod の設定は OP が管理します。"))
            .append("\n").append(HearingAccess.action(lang.settingsLabel(), "/aste settings", CONTROL));
        sendMenu(player, menu);
    }

    public static void show(ServerPlayerEntity player, int requestedPage) {
        var lang = HearingAccess.of(player);
        var server = player.getServerWorld().getServer();
        var settings = AnnouncementSettings.get(server);
        boolean op = AnnouncementSettings.isOp(player);
        var entries = PackSetting.available(server.getResourceManager(), op);
        int builtIn = op ? 3 : 1;
        int pages = builtIn + (entries.size() + PAGE_SIZE - 1) / PAGE_SIZE;
        int page = Math.clamp(requestedPage, 1, pages);
        if (page == 1) {
            directory(player, 1);
            return;
        }
        var menu = menuText();
        String section = page == 3 && op ? lang.local("Lightning", "落雷", "落雷", "落雷") : page == 2 && op ? lang.title : lang.settingsLabel();
        menu.append(Text.literal(section).formatted(HEADING, Formatting.BOLD));
        if (page == 2 && op) {
            menu.append("\n\n").append(settingName(lang.local("Creeper mode", "苦力怕模式", "苦力怕模式", "クリーパーのモード"))).append("  ");
            for (var mode : AnnouncementSettings.CreeperMode.values()) {
                var label = switch (mode) {
                    case BOTH -> lang.local("Both", "两者", "兩者", "両方");
                    case KILLER_QUEEN -> lang.local("Killer Queen", "杀手皇后", "殺手皇后", "キラークイーン");
                    case VANILLA -> lang.local("Vanilla", "原版", "原版", "バニラ");
                };
                option(menu, label, "/aste kqc_mode " + mode.name().toLowerCase(java.util.Locale.ROOT), mode == settings.creeperMode());
            }
            menu.append("\n").append(settingName(lang.griefingLabel())).append("  ");
            option(menu, lang.onOff(true), "/aste kqc_griefing enable", settings.griefing());
            option(menu, lang.onOff(false), "/aste kqc_griefing disable", !settings.griefing());
            menu.append("\n").append(settingName(lang.local("Killer Queen mark limit", "杀手皇后印记上限", "殺手皇后印記上限", "キラークイーンの印の上限"))).append(" ");
            number(menu, lang, "/aste kqc_mark_limit", settings.initialLimit(), 0, Integer.MAX_VALUE);
            menu.append("\n").append(settingName(lang.local("Mark duration (seconds)", "印记时长（秒）", "印記時長（秒）", "印の持続時間（秒）"))).append(" ");
            number(menu, lang, "/aste kqc_mark_duration", settings.markSeconds(), 1, AnnouncementSettings.MAX_MARK_SECONDS);
            chain(menu, lang, settings, AnnouncementSettings.Channel.EXPLOSION);
        } else if (page == 3 && op) {
            for (var stage : AnnouncementSettings.Stage.values()) {
                menu.append("\n\n").append(settingName(lang.lightningLabel(stage))).append("\n  ");
                for (var mode : java.util.List.of(AnnouncementSettings.Lightning.ALL, AnnouncementSettings.Lightning.VICTIM_ONLY, AnnouncementSettings.Lightning.SOURCE_ONLY, AnnouncementSettings.Lightning.DISABLE)) {
                    if (mode == AnnouncementSettings.Lightning.SOURCE_ONLY) menu.append("\n  ");
                    option(menu, lang.lightningOption(stage, mode), "/aste kqc_lightning " + stage.id() + " " + mode.id(),
                        mode == settings.lightning(stage));
                }
            }
            chain(menu, lang, settings, AnnouncementSettings.Channel.LIGHTNING);
        } else {
            int start = (page - builtIn - 1) * PAGE_SIZE;
            for (var entry : entries.subList(start, Math.min(start + PAGE_SIZE, entries.size()))) {
                String name = (entry.global() ? lang.opLabel() + " · " : "") + entry.label(player);
                toggle(menu, lang, name, "/aste settings entry " + entry.id(), entry.active(player));
            }
        }
        int firstPage = page <= builtIn ? 2 : builtIn + 1;
        int lastPage = page <= builtIn ? builtIn : pages;
        menu.append("\n\n\n").append(nav("◀", page > firstPage, page - 1))
            .append("  " + (page - firstPage + 1) + " / " + (lastPage - firstPage + 1) + "  ")
            .append(nav("▶", page < lastPage, page + 1)).append("  ")
            .append(HearingAccess.action(lang.local("Directory", "目录", "目錄", "一覧"), "/aste settings", CONTROL));
        sendMenu(player, menu);
    }

    public static int setEntry(ServerPlayerEntity player, Identifier id, boolean enabled) {
        boolean op = AnnouncementSettings.isOp(player);
        var entries = PackSetting.available(player.getServerWorld().getServer().getResourceManager(), op);
        for (int i = 0; i < entries.size(); i++) {
            var entry = entries.get(i);
            if (entry.id().equals(id)) {
                entry.set(player, enabled);
                if (projects(player).stream().anyMatch(project -> project.id().equals(entry.project()))) {
                    long before = entries.subList(0, i).stream().filter(other -> other.project().equals(entry.project())).count();
                    projectPage(player, entry.project(), 1 + (int)before / PAGE_SIZE);
                } else show(player, (op ? 4 : 2) + i / PAGE_SIZE);
                return 1;
            }
        }
        show(player, 1);
        return 0;
    }

    private static void chain(MutableText menu, HearingAccess lang, AnnouncementSettings settings, AnnouncementSettings.Channel channel) {
        boolean lightning = channel == AnnouncementSettings.Channel.LIGHTNING;
        boolean available = !lightning || settings.lightning(AnnouncementSettings.Stage.VICTIM).victim();
        var rule = settings.chain(channel);
        String command = "/aste kqc_fusion " + channel.id();
        String name = lightning ? lang.local("Lightning chain reaction", "落雷链式反应", "落雷連鎖反應", "落雷の連鎖反応")
            : lang.local("Explosion chain reaction", "爆炸链式反应", "爆炸連鎖反應", "爆発の連鎖反応");
        String chainHint = lightning
            ? lang.local("When a charged mark calls down lightning on nearby victims, each bolt can mark targets around its strike point.",
                "高压印记引爆时，劈向周围受击者的每道闪电都能给落点附近的目标施加印记。",
                "高壓印記引爆時，劈向周圍受擊者的每道閃電都能給落點附近的目標施加印記。",
                "帯電した印が起爆すると、周囲の被弾者に落ちた雷が、落雷地点の近くの対象に印を付けます。")
            : lang.local("When a mark expires, targets within reach of its blast can receive a new mark.",
                "印记到期时，爆炸能波及的目标可以获得新印记。",
                "印記到期時，爆炸能波及的目標可以獲得新印記。",
                "印の時間が切れると、爆風が届く対象に新しい印を付けます。");
        menu.append("\n\n").append(explained(name, chainHint))
            .append(Text.literal(" ⚠").formatted(Formatting.GOLD)).append(" ");
        if (!available) {
            menu.append("\n  ").append(Text.literal(lang.local("Requires lightning to strike blast targets.", "需对周围受击者落雷", "需對周圍受擊者落雷", "周囲の被弾者への落雷が必要")).formatted(Formatting.GRAY));
            return;
        }
        var yes = lang.local("Yes", "是", "是", "はい");
        var no = lang.local("No", "否", "否", "いいえ");
        option(menu, lang.onOff(true), command + " enable", rule.enabled());
        option(menu, lang.onOff(false), command + " disable", !rule.enabled());
        String limitHint = lightning
            ? lang.local("Maximum new marks per bolt. Closest eligible targets first. 0 means unlimited.",
                "每道闪电单独计算上限，优先传播给离落点最近的合格目标。0 表示不限数量。",
                "每道閃電單獨計算上限，優先傳播給離落點最近的合格目標。0 表示不限數量。",
                "雷1本ごとの上限です。落雷地点に近い対象から印を付けます。0 は無制限です。")
            : lang.local("Maximum new marks per explosion. Closest eligible targets first. 0 means unlimited.",
                "每次爆炸单独计算上限，优先传播给离爆心最近的合格目标。0 表示不限数量。",
                "每次爆炸單獨計算上限，優先傳播給離爆心最近的合格目標。0 表示不限數量。",
                "爆発1回ごとの上限です。爆心に近い対象から印を付けます。0 は無制限です。");
        menu.append("\n  ").append(explained(lightning ? lang.local("Targets per bolt", "每道落雷传播上限", "每道落雷傳播上限", "落雷1本あたりの伝播上限") : lang.local("Targets per explosion", "每次爆炸传播上限", "每次爆炸傳播上限", "爆発1回あたりの伝播上限"), limitHint)).append(" ");
        number(menu, lang, command + " limit", rule.limit(), 0, Integer.MAX_VALUE);
        String skipHint = lang.local("Skip the carrier’s blast if at least one target receives a new mark. If no mark is passed on, the carrier explodes as usual.",
            "至少一个目标获得新印记时，跳过携带者本次爆炸。没有传出印记时，携带者照常引爆。",
            "至少一個目標獲得新印記時，略過攜帶者本次爆炸。沒有傳出印記時，攜帶者照常引爆。",
            "新しい印が1体以上に移ると、元の持ち主の爆発を省略します。誰にも移らなければ通常どおり爆発します。");
        menu.append("\n  ").append(explained(lang.local("Skip detonation if a mark spreads", "传播成功时跳过爆炸", "傳播成功時略過爆炸", "転移成功時は爆発を省略"), skipHint)).append(" ");
        option(menu, yes, command + " skip enable", rule.skip());
        option(menu, no, command + " skip disable", !rule.skip());
    }

    private static MutableText explained(String name, String hint) {
        return settingName(name).styled(style -> style.withHoverEvent(
            new net.minecraft.text.HoverEvent(net.minecraft.text.HoverEvent.Action.SHOW_TEXT, Text.literal(hint))));
    }

    private static MutableText settingName(String name) {
        return Text.literal(name).styled(style -> style.withColor(0x96C7FF));
    }

    private static void number(MutableText menu, HearingAccess lang, String command, int current, int min, int max) {
        String hint = lang.local("Edit value and press Enter", "输入数值后按回车", "輸入數值後按 Enter", "数値を入力して Enter");
        if (current > min) menu.append(HearingAccess.action("−", command + " " + (current - 1), CONTROL));
        else menu.append(Text.literal("[−]"));
        var value = current == 0 ? lang.local("Unlimited", "无限", "無限", "無制限") : Integer.toString(current);
        menu.append(" ").append(Text.literal("[" + value + " ✎]").styled(style -> style.withColor(CONTROL)
            .withUnderline(true).withClickEvent(new net.minecraft.text.ClickEvent(net.minecraft.text.ClickEvent.Action.SUGGEST_COMMAND, command + " "))
            .withHoverEvent(new net.minecraft.text.HoverEvent(net.minecraft.text.HoverEvent.Action.SHOW_TEXT, Text.literal(hint)))));
        menu.append(" ");
        if (current < max) menu.append(HearingAccess.action("+", command + " " + (current + 1), CONTROL));
        else menu.append(Text.literal("[+]"));
    }

    private static void adminHeading(MutableText menu, HearingAccess lang) {
        menu.append("\n\n").append(Text.literal(lang.opLabel()).formatted(HEADING, Formatting.BOLD));
    }

    private static void toggle(MutableText menu, HearingAccess lang, String name, String command, boolean enabled) {
        menu.append("\n").append(settingName(name)).append("  ");
        option(menu, lang.toggleLabel(true), command + " enable", enabled);
        option(menu, lang.toggleLabel(false), command + " disable", !enabled);
    }

    private static void option(MutableText menu, String label, String command, boolean selected) {
        var button = HearingAccess.action(selected ? "✓ " + label : label, command, selected ? CONTROL : Formatting.WHITE).copy();
        if (selected) button.formatted(Formatting.BOLD);
        menu.append(button).append(" ");
    }

    private static Text nav(String label, boolean available, int target) {
        return available ? HearingAccess.action(label, PAGE + target, CONTROL)
            : Text.literal("[" + label + "]").formatted(Formatting.GRAY);
    }
}
