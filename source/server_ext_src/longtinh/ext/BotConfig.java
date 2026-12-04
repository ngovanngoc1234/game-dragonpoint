package longtinh.ext;

import org.dom4j.Element;
import yoyo.service.base.AbsConfig;

public class BotConfig extends AbsConfig {
    public boolean enabled = true;
    public int count = 50;
    public int accountIdBase = 900000;
    public short serverId = 9;
    public long startDelayMs = 30000;
    public long tickMs = 400;
    public int dungeonIntervalMin = 15;
    public int dungeonStayMin = 8;
    public int partySize = 5;
    public float botExpRate = 3.0f;
    public int botGearUpgradeIntervalMin = 30;
    public long monitorIntervalMs = 10000;
    public boolean logBotKills = false;
    public boolean worldBossEnabled = true;
    public int worldBossMapId = 415;
    public String worldBossModelId = "m700003";
    public boolean dailyBossEnabled = true;
    public boolean dailyDungeonEventEnabled = true;
    public boolean weeklyBossEnabled = true;
    public boolean weeklyGuildWarEnabled = true;
    public String eventTimezone = "Asia/Ho_Chi_Minh";
    public int dailyEventHour = 20;
    public int dailyEventMinute = 0;
    public int weeklyEventHour = 20;
    public int weeklyEventMinute = 0;
    public int weeklyGuildWarDurationMin = 60;
    public boolean botChatEnabled = true;
    public int botChatIntervalMin = 5;
    public int botChatJitterMin = 8;
    public int botWorldChatIntervalMin = 30;
    public float skillPhysBoost = 1.5f;
    public float skillPhysFloor = 1.2f;
    public float skillMagicBoost = 5.0f;
    public int skillFlatPhys = 800, skillFlatMagic = 1200, skillExtraTargets = 2;
    public float skillCdScale = 0.7f, skillMpScale = 0.6f;
    public int botGroupChatChancePercent = 35;
    public boolean botGuildEnabled = true;
    public String botGuildNames = "Long Tinh Các,Thiên Kiếm Môn,Huyết Ảnh Bang,Vân Tiêu Điện";
    public int botGuildMemberMax = 10;
    public int botGuildChatChancePercent = 25;
    public int guildWarReward1 = 300000;
    public int guildWarReward2 = 200000;
    public int guildWarReward3 = 100000;
    public boolean soloBossEnabled = true;
    public int soloBossDailyLimit = 3;
    public int soloBossMinutes = 10;
    public int soloBossMinLevel = 15;
    public int soloBossArenaMapId = 415;
    public int soloBossGoldPerLevel = 2000;
    public boolean embeddedLogin = true;
    public String loginConfig = "conf/gateway.properties";

    public void init(Element root) throws Exception {
        Element p = root.element("para");
        if (p == null) return;
        enabled = bool(p, "enabled", enabled);
        count = num(p, "count", count);
        accountIdBase = num(p, "account_id_base", accountIdBase);
        serverId = (short) num(p, "server_id", serverId);
        startDelayMs = num(p, "start_delay_ms", (int) startDelayMs);
        tickMs = num(p, "tick_ms", (int) tickMs);
        dungeonIntervalMin = Math.max(1, num(p, "dungeon_interval_min", dungeonIntervalMin));
        dungeonStayMin = Math.max(1, num(p, "dungeon_stay_min", dungeonStayMin));
        partySize = Math.max(1, Math.min(5, num(p, "party_size", partySize)));
        botExpRate = decimal(p, "bot_exp_rate", botExpRate);
        botGearUpgradeIntervalMin = Math.max(5,
                Math.min(1440, num(p, "bot_gear_upgrade_interval_min", botGearUpgradeIntervalMin)));
        monitorIntervalMs = num(p, "monitor_interval_ms", (int) monitorIntervalMs);
        logBotKills = bool(p, "log_bot_kills", logBotKills);
        worldBossEnabled = bool(p, "world_boss_enabled", worldBossEnabled);
        worldBossMapId = Math.max(1, num(p, "world_boss_map_id", worldBossMapId));
        String bossModel = p.elementTextTrim("world_boss_model_id");
        if (bossModel != null && bossModel.length() > 0) worldBossModelId = bossModel;
        dailyBossEnabled = bool(p, "daily_boss_enabled", dailyBossEnabled);
        dailyDungeonEventEnabled = bool(p, "daily_dungeon_event_enabled", dailyDungeonEventEnabled);
        weeklyBossEnabled = bool(p, "weekly_boss_enabled", weeklyBossEnabled);
        weeklyGuildWarEnabled = bool(p, "weekly_guild_war_enabled", weeklyGuildWarEnabled);
        String timezone = p.elementTextTrim("event_timezone");
        if (timezone != null && timezone.length() > 0) eventTimezone = timezone;
        dailyEventHour = Math.max(0, Math.min(23, num(p, "daily_event_hour", dailyEventHour)));
        dailyEventMinute = Math.max(0, Math.min(59, num(p, "daily_event_minute", dailyEventMinute)));
        weeklyEventHour = Math.max(0, Math.min(23, num(p, "weekly_event_hour", weeklyEventHour)));
        weeklyEventMinute = Math.max(0, Math.min(59, num(p, "weekly_event_minute", weeklyEventMinute)));
        weeklyGuildWarDurationMin = Math.max(5,
                Math.min(180, num(p, "weekly_guild_war_duration_min", weeklyGuildWarDurationMin)));
        botChatEnabled = bool(p, "bot_chat_enabled", botChatEnabled);
        botChatIntervalMin = Math.max(5, Math.min(240, num(p, "bot_chat_interval_min", botChatIntervalMin)));
        botChatJitterMin = Math.max(0, Math.min(240, num(p, "bot_chat_jitter_min", botChatJitterMin)));
        botWorldChatIntervalMin = Math.max(30,
                Math.min(1440, num(p, "bot_world_chat_interval_min", botWorldChatIntervalMin)));
        skillPhysBoost = Math.max(1f, Math.min(20f, decimal(p, "skill_phys_boost", skillPhysBoost)));
        skillPhysFloor = Math.max(1f, Math.min(20f, decimal(p, "skill_phys_floor", skillPhysFloor)));
        skillMagicBoost = Math.max(1f, Math.min(50f, decimal(p, "skill_magic_boost", skillMagicBoost)));
        skillFlatPhys = Math.max(0, Math.min(1000000, Math.round(decimal(p, "skill_flat_phys", skillFlatPhys))));
        skillFlatMagic = Math.max(0, Math.min(1000000, Math.round(decimal(p, "skill_flat_magic", skillFlatMagic))));
        skillExtraTargets = Math.max(0, Math.min(10, Math.round(decimal(p, "skill_extra_targets", skillExtraTargets))));
        skillCdScale = Math.max(0.1f, Math.min(1f, decimal(p, "skill_cd_scale", skillCdScale)));
        skillMpScale = Math.max(0.05f, Math.min(1f, decimal(p, "skill_mp_scale", skillMpScale)));
        botGroupChatChancePercent = Math.max(0,
                Math.min(100, num(p, "bot_group_chat_chance_percent", botGroupChatChancePercent)));
        botGuildEnabled = bool(p, "bot_guild_enabled", botGuildEnabled);
        String gn = p.elementTextTrim("bot_guild_names");
        if (gn != null && gn.length() > 0) botGuildNames = gn;
        botGuildMemberMax = Math.max(0, Math.min(45, num(p, "bot_guild_member_max", botGuildMemberMax)));
        botGuildChatChancePercent = Math.max(0,
                Math.min(100, num(p, "bot_guild_chat_chance_percent", botGuildChatChancePercent)));
        guildWarReward1 = Math.max(0, num(p, "guild_war_reward_1", guildWarReward1));
        guildWarReward2 = Math.max(0, num(p, "guild_war_reward_2", guildWarReward2));
        guildWarReward3 = Math.max(0, num(p, "guild_war_reward_3", guildWarReward3));
        soloBossEnabled = bool(p, "solo_boss_enabled", soloBossEnabled);
        soloBossDailyLimit = Math.max(0, Math.min(50, num(p, "solo_boss_daily_limit", soloBossDailyLimit)));
        soloBossMinutes = Math.max(2, Math.min(60, num(p, "solo_boss_minutes", soloBossMinutes)));
        soloBossMinLevel = Math.max(1, Math.min(100, num(p, "solo_boss_min_level", soloBossMinLevel)));
        soloBossArenaMapId = Math.max(1, num(p, "solo_boss_arena_map_id", soloBossArenaMapId));
        soloBossGoldPerLevel = Math.max(0, Math.min(1000000, num(p, "solo_boss_gold_per_level", soloBossGoldPerLevel)));
        embeddedLogin = bool(p, "embedded_login", embeddedLogin);
        String lc = p.elementTextTrim("login_config");
        if (lc != null && lc.length() > 0) loginConfig = lc;
    }

    private static int num(Element p, String k, int def) {
        String v = p.elementTextTrim(k);
        if (v == null || v.length() == 0) return def;
        try { return Integer.parseInt(v); } catch (Exception e) { return def; }
    }

    private static boolean bool(Element p, String k, boolean def) {
        String v = p.elementTextTrim(k);
        if (v == null || v.length() == 0) return def;
        return v.equalsIgnoreCase("true") || v.equals("1") || v.equalsIgnoreCase("yes");
    }

    private static float decimal(Element p, String k, float def) {
        String v = p.elementTextTrim(k);
        if (v == null || v.length() == 0) return def;
        try {
            float value = Float.parseFloat(v);
            return Float.isNaN(value) || Float.isInfinite(value) ? def : Math.max(1.0f, Math.min(6.0f, value));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
