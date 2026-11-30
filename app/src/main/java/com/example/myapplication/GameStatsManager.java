package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameStatsManager {

    private static final String PREFS_NAME = "space_xo_stats";

    // ---------- Data classes ----------

    public static class PlayerStats {
        public final String name;
        public final int games, wins, losses, draws;
        public PlayerStats(String name, int games, int wins, int losses, int draws) {
            this.name = name; this.games = games; this.wins = wins;
            this.losses = losses; this.draws = draws;
        }
    }

    public static class DuelStats {
        public final String playerA, playerB;
        public final int games, winsA, winsB, draws;
        public DuelStats(String playerA, String playerB, int games, int winsA, int winsB, int draws) {
            this.playerA = playerA; this.playerB = playerB;
            this.games = games; this.winsA = winsA; this.winsB = winsB; this.draws = draws;
        }
    }

    // ---------- Internal helpers ----------

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static String normalizeKey(String name) {
        return name.trim().toLowerCase().replaceAll("\\s+", "_");
    }

    private static String displayName(String name) {
        String trimmed = name.trim();
        return trimmed.isEmpty() ? "Joueur" : trimmed;
    }

    private static class DuelBase {
        String base, firstName, secondName;
        DuelBase(String base, String firstName, String secondName) {
            this.base = base; this.firstName = firstName; this.secondName = secondName;
        }
    }

    private static DuelBase duelBase(String playerA, String playerB) {
        String aDisplay = displayName(playerA);
        String bDisplay = displayName(playerB);
        String aKey = normalizeKey(aDisplay);
        String bKey = normalizeKey(bDisplay);
        if (aKey.compareTo(bKey) <= 0) {
            return new DuelBase("duel_" + aKey + "_" + bKey, aDisplay, bDisplay);
        } else {
            return new DuelBase("duel_" + bKey + "_" + aKey, bDisplay, aDisplay);
        }
    }

    private static void inc(SharedPreferences prefs, SharedPreferences.Editor editor, String key) {
        editor.putInt(key, prefs.getInt(key, 0) + 1);
    }

    private static String cleanDisplayName(String name) {
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    // ---------- Public API ----------

    public static void recordMatch(Context context, String gameMode,
                                   String playerX, String playerO, String winner) {
        String xName = displayName(playerX);
        String oName = displayName(playerO);

        Set<String> forbidden = new HashSet<>();
        Collections.addAll(forbidden, "Joueur X", "Joueur O", "Joueur");
        if (forbidden.contains(xName) || forbidden.contains(oName)) return;
        if (xName.equalsIgnoreCase(oName)) return;

        SharedPreferences prefs = prefs(context);
        SharedPreferences.Editor editor = prefs.edit();

        String xKey = normalizeKey(xName);
        String oKey = normalizeKey(oName);

        inc(prefs, editor, "player_" + xKey + "_games");
        inc(prefs, editor, "player_" + oKey + "_games");
        inc(prefs, editor, "mode_" + gameMode + "_games");

        if ("X".equals(winner)) {
            inc(prefs, editor, "player_" + xKey + "_wins");
            inc(prefs, editor, "player_" + oKey + "_losses");
            inc(prefs, editor, "mode_" + gameMode + "_x_wins");
        } else if ("O".equals(winner)) {
            inc(prefs, editor, "player_" + oKey + "_wins");
            inc(prefs, editor, "player_" + xKey + "_losses");
            inc(prefs, editor, "mode_" + gameMode + "_o_wins");
        } else {
            inc(prefs, editor, "player_" + xKey + "_draws");
            inc(prefs, editor, "player_" + oKey + "_draws");
            inc(prefs, editor, "mode_" + gameMode + "_draws");
        }

        DuelBase db = duelBase(xName, oName);
        String firstKey = normalizeKey(db.firstName);
        String secondKey = normalizeKey(db.secondName);

        inc(prefs, editor, db.base + "_games");
        if ("X".equals(winner)) {
            String winnerKey = xName.equalsIgnoreCase(db.firstName) ? firstKey : secondKey;
            inc(prefs, editor, db.base + "_" + winnerKey + "_wins");
        } else if ("O".equals(winner)) {
            String winnerKey = oName.equalsIgnoreCase(db.firstName) ? firstKey : secondKey;
            inc(prefs, editor, db.base + "_" + winnerKey + "_wins");
        } else {
            inc(prefs, editor, db.base + "_draws");
        }

        Set<String> players = new HashSet<>(prefs.getStringSet("players_list", new HashSet<>()));
        players.add(cleanDisplayName(xName));
        players.add(cleanDisplayName(oName));
        editor.putStringSet("players_list", players);

        Set<String> duels = new HashSet<>(prefs.getStringSet("duels_list", new HashSet<>()));
        duels.add(db.firstName + "|" + db.secondName);
        editor.putStringSet("duels_list", duels);

        editor.apply();
    }

    public static int getPlayersCount(Context context) {
        Set<String> players = prefs(context).getStringSet("players_list", new HashSet<>());
        return players != null ? players.size() : 0;
    }

    public static List<String> getPlayers(Context context) {
        Set<String> players = prefs(context).getStringSet("players_list", new HashSet<>());
        List<String> list = new ArrayList<>(players != null ? players : new HashSet<>());
        Collections.sort(list);
        return list;
    }

    public static List<String> getAllPlayers(Context context) {
        Set<String> players = prefs(context).getStringSet("players_list", new HashSet<>());
        List<String> list = new ArrayList<>(players != null ? players : new HashSet<>());
        list.sort(String.CASE_INSENSITIVE_ORDER);
        return list;
    }

    public static PlayerStats getPlayerStats(Context context, String playerName) {
        SharedPreferences prefs = prefs(context);
        String name = displayName(playerName);
        String key = normalizeKey(name);
        return new PlayerStats(
            name,
            prefs.getInt("player_" + key + "_games", 0),
            prefs.getInt("player_" + key + "_wins", 0),
            prefs.getInt("player_" + key + "_losses", 0),
            prefs.getInt("player_" + key + "_draws", 0)
        );
    }

    public static List<DuelStats> getAllDuels(Context context) {
        SharedPreferences prefs = prefs(context);
        Set<String> rawDuels = prefs.getStringSet("duels_list", new HashSet<>());
        List<DuelStats> result = new ArrayList<>();
        if (rawDuels == null) return result;

        for (String raw : rawDuels) {
            String[] parts = raw.split("\\|");
            if (parts.length != 2) continue;
            String aName = parts[0];
            String bName = parts[1];
            DuelBase db = duelBase(aName, bName);
            String firstKey = normalizeKey(db.firstName);
            String secondKey = normalizeKey(db.secondName);
            result.add(new DuelStats(
                db.firstName, db.secondName,
                prefs.getInt(db.base + "_games", 0),
                prefs.getInt(db.base + "_" + firstKey + "_wins", 0),
                prefs.getInt(db.base + "_" + secondKey + "_wins", 0),
                prefs.getInt(db.base + "_draws", 0)
            ));
        }
        result.sort((a, b) -> b.games - a.games);
        return result;
    }

    public static String buildStatsReport(Context context) {
        List<String> players = getAllPlayers(context);
        List<DuelStats> duels = getAllDuels(context);
        if (players.isEmpty()) return "Aucune statistique enregistrée pour le moment.";

        StringBuilder sb = new StringBuilder();
        sb.append("📊 STATISTIQUES GLOBALES\n\n");

        for (String player : players) {
            PlayerStats stats = getPlayerStats(context, player);
            int winRate = stats.games > 0 ? (stats.wins * 100 / stats.games) : 0;
            sb.append("👤 ").append(stats.name).append("\n");
            sb.append("Parties : ").append(stats.games).append("\n");
            sb.append("Victoires : ").append(stats.wins).append("\n");
            sb.append("Défaites : ").append(stats.losses).append("\n");
            sb.append("Égalités : ").append(stats.draws).append("\n");
            sb.append("Taux de victoire : ").append(winRate).append("%\n\n");
        }

        if (!duels.isEmpty()) {
            sb.append("⚔️ FACE-À-FACE\n\n");
            for (DuelStats duel : duels) {
                sb.append(duel.playerA).append(" vs ").append(duel.playerB).append("\n");
                sb.append("Matchs : ").append(duel.games).append("\n");
                sb.append(duel.playerA).append(" gagnés : ").append(duel.winsA).append("\n");
                sb.append(duel.playerB).append(" gagnés : ").append(duel.winsB).append("\n");
                sb.append("Égalités : ").append(duel.draws).append("\n\n");
            }
        }

        return sb.toString();
    }

    public static void clearAll(Context context) {
        context.getSharedPreferences("space_xo_stats", Context.MODE_PRIVATE).edit().clear().apply();
    }
}
