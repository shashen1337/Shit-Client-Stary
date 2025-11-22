package shopstray.wtf.utils.scoreboard;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mirrors scoreboard team meta strictly from incoming packets so that we can
 * recover prefix/suffix data even when the vanilla {@link net.minecraft.world.scores.Scoreboard}
 * throws and loses state (e.g. after hot injection).
 */
public final class ScoreboardTeamMirror {

    private static final Map<String, MirrorTeam> TEAM_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, String> PLAYER_TO_TEAM = new ConcurrentHashMap<>();

    private static final Field FIELD_TEAM_NAME;
    private static final Field FIELD_ACTION_ID;
    private static final Field FIELD_PLAYERS;
    private static final Field FIELD_PARAMETERS;
    // Fallback-discovered fields (when obf names change)
    private static volatile Field FALLBACK_TEAM_NAME;
    private static volatile Field FALLBACK_ACTION_ID;
    private static volatile Field FALLBACK_PLAYERS;
    private static volatile Field FALLBACK_PARAMETERS;

    private static final Class<?> PARAMETERS_CLASS;
    private static final Field FIELD_PARAM_DISPLAY;
    private static final Field FIELD_PARAM_PREFIX;
    private static final Field FIELD_PARAM_SUFFIX;
    private static final Field FIELD_PARAM_COLOR;
    // Fallback-discovered parameter fields
    private static volatile Field FALLBACK_PARAM_DISPLAY;
    private static volatile Field FALLBACK_PARAM_PREFIX;
    private static volatile Field FALLBACK_PARAM_SUFFIX;
    private static volatile Field FALLBACK_PARAM_COLOR;

    static {
        try {
            FIELD_TEAM_NAME = tryAccessibleOrNull(ClientboundSetPlayerTeamPacket.class, "f_133287_");
            FIELD_ACTION_ID = tryAccessibleOrNull(ClientboundSetPlayerTeamPacket.class, "f_133295_");
            FIELD_PLAYERS = tryAccessibleOrNull(ClientboundSetPlayerTeamPacket.class, "f_133294_");
            FIELD_PARAMETERS = tryAccessibleOrNull(ClientboundSetPlayerTeamPacket.class, "f_179316_");

            Class<?> params = null;
            try {
                params = Class.forName("net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket$Parameters");
            } catch (ClassNotFoundException ignore) {
                // try to discover the single declared inner class as a fallback
                for (Class<?> c : ClientboundSetPlayerTeamPacket.class.getDeclaredClasses()) {
                    if (c.getSimpleName().toLowerCase().contains("param")) {
                        params = c;
                        break;
                    }
                }
                if (params == null) throw new ClassNotFoundException("Parameters inner class not found");
            }
            PARAMETERS_CLASS = params;
            FIELD_PARAM_DISPLAY = tryAccessibleOrNull(PARAMETERS_CLASS, "f_179352_");
            FIELD_PARAM_PREFIX = tryAccessibleOrNull(PARAMETERS_CLASS, "f_179353_");
            FIELD_PARAM_SUFFIX = tryAccessibleOrNull(PARAMETERS_CLASS, "f_179354_");
            FIELD_PARAM_COLOR = tryAccessibleOrNull(PARAMETERS_CLASS, "f_179357_");
        } catch (ReflectiveOperationException ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    private ScoreboardTeamMirror() {
    }

    public static void reset() {
        TEAM_CACHE.clear();
        PLAYER_TO_TEAM.clear();
    }

    public static void ingest(ClientboundSetPlayerTeamPacket packet) {
        if (packet == null) {
            return;
        }

        String teamName = safe(readTeamName(packet));
        int actionId = readActionId(packet);
        Collection<String> players = readPlayers(packet);
        MirrorTeamData data = extractParameters(readParametersObject(packet));

        switch (actionId) {
            case 0 -> { // ADD
                MirrorTeam team = MirrorTeam.fromData(teamName, data);
                TEAM_CACHE.put(teamName, team);
                if (!players.isEmpty()) {
                    team.addMembers(players);
                    for (String player : players) {
                        if (player != null) {
                            PLAYER_TO_TEAM.put(player, teamName);
                        }
                    }
                }
            }
            case 1 -> { // REMOVE
                MirrorTeam removed = TEAM_CACHE.remove(teamName);
                if (removed != null) {
                    for (String member : removed.members) {
                        PLAYER_TO_TEAM.remove(member, teamName);
                    }
                }
                if (!players.isEmpty()) {
                    for (String player : players) {
                        PLAYER_TO_TEAM.remove(player, teamName);
                    }
                }
            }
            case 2 -> { // CHANGE
                MirrorTeam team = TEAM_CACHE.computeIfAbsent(teamName, key -> MirrorTeam.fromData(key, MirrorTeamData.EMPTY));
                team.apply(data);
            }
            case 3 -> { // JOIN
                MirrorTeam team = TEAM_CACHE.computeIfAbsent(teamName, key -> MirrorTeam.fromData(key, data));
                team.addMembers(players);
                for (String player : players) {
                    if (player != null) {
                        PLAYER_TO_TEAM.put(player, teamName);
                    }
                }
            }
            case 4 -> { // LEAVE
                MirrorTeam team = TEAM_CACHE.get(teamName);
                for (String player : players) {
                    if (player == null) continue;
                    PLAYER_TO_TEAM.remove(player, teamName);
                    if (team != null) {
                        team.removeMember(player);
                    }
                }
            }
            default -> {
            }
        }
    }

    public static TeamSnapshot getSnapshot(String player) {
        if (player == null) {
            return null;
        }
        String teamName = PLAYER_TO_TEAM.get(player);
        if (teamName == null) {
            return null;
        }
        MirrorTeam team = TEAM_CACHE.get(teamName);
        if (team == null) {
            return null;
        }
        return new TeamSnapshot(teamName, copy(team.prefix), copy(team.suffix), copy(team.displayName), team.color);
    }

    private static String safe(String input) {
        return input == null ? "" : input;
    }

    private static Component copy(Component component) {
        if (component == null) {
            return null;
        }
        return component.copy();
    }

    private static Field accessible(Class<?> owner, String name) throws NoSuchFieldException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Field tryAccessibleOrNull(Class<?> owner, String name) {
        try {
            return accessible(owner, name);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    private static String readTeamName(ClientboundSetPlayerTeamPacket packet) {
        try {
            Field f = FIELD_TEAM_NAME != null ? FIELD_TEAM_NAME : ensureFallbackTeamName(packet.getClass());
            return (String) f.get(packet);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private static int readActionId(ClientboundSetPlayerTeamPacket packet) {
        try {
            Field f = FIELD_ACTION_ID != null ? FIELD_ACTION_ID : ensureFallbackActionId(packet.getClass());
            return f.getInt(packet);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Collection<String> readPlayers(ClientboundSetPlayerTeamPacket packet) {
        try {
            Field f = FIELD_PLAYERS != null ? FIELD_PLAYERS : ensureFallbackPlayers(packet.getClass());
            Collection<String> players = (Collection<String>) f.get(packet);
            return players != null ? players : Collections.emptyList();
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private static Object readParametersObject(ClientboundSetPlayerTeamPacket packet) {
        try {
            Field f = FIELD_PARAMETERS != null ? FIELD_PARAMETERS : ensureFallbackParameters(packet.getClass());
            Optional<?> optional = (Optional<?>) f.get(packet);
            return optional != null ? optional.orElse(null) : null;
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private static MirrorTeamData extractParameters(Object params) {
        if (params == null) {
            return MirrorTeamData.EMPTY;
        }
        try {
            Field d = FIELD_PARAM_DISPLAY != null ? FIELD_PARAM_DISPLAY : ensureFallbackParamDisplay(params.getClass());
            Field p = FIELD_PARAM_PREFIX != null ? FIELD_PARAM_PREFIX : ensureFallbackParamPrefix(params.getClass());
            Field s = FIELD_PARAM_SUFFIX != null ? FIELD_PARAM_SUFFIX : ensureFallbackParamSuffix(params.getClass());
            Field c = FIELD_PARAM_COLOR != null ? FIELD_PARAM_COLOR : ensureFallbackParamColor(params.getClass());

            Component display = copy((Component) d.get(params));
            Component prefix = copy((Component) p.get(params));
            Component suffix = copy((Component) s.get(params));
            ChatFormatting color = (ChatFormatting) c.get(params);
            return new MirrorTeamData(display, prefix, suffix, color);
        } catch (IllegalAccessException e) {
            return MirrorTeamData.EMPTY;
        }
    }

    // -------- fallback discovery (by field types) --------

    private static Field ensureFallbackTeamName(Class<?> pkt) {
        Field f = FALLBACK_TEAM_NAME;
        if (f != null) return f;
        for (Field it : pkt.getDeclaredFields()) {
            if (it.getType() == String.class) {
                it.setAccessible(true);
                FALLBACK_TEAM_NAME = it;
                return it;
            }
        }
        throw new IllegalStateException("Unable to locate teamName field on " + pkt.getName());
    }

    private static Field ensureFallbackActionId(Class<?> pkt) {
        Field f = FALLBACK_ACTION_ID;
        if (f != null) return f;
        for (Field it : pkt.getDeclaredFields()) {
            if (it.getType() == int.class) {
                it.setAccessible(true);
                FALLBACK_ACTION_ID = it;
                return it;
            }
        }
        throw new IllegalStateException("Unable to locate actionId field on " + pkt.getName());
    }

    private static Field ensureFallbackPlayers(Class<?> pkt) {
        Field f = FALLBACK_PLAYERS;
        if (f != null) return f;
        for (Field it : pkt.getDeclaredFields()) {
            if (Collection.class.isAssignableFrom(it.getType())) {
                it.setAccessible(true);
                FALLBACK_PLAYERS = it;
                return it;
            }
        }
        throw new IllegalStateException("Unable to locate players field on " + pkt.getName());
    }

    private static Field ensureFallbackParameters(Class<?> pkt) {
        Field f = FALLBACK_PARAMETERS;
        if (f != null) return f;
        for (Field it : pkt.getDeclaredFields()) {
            if (Optional.class.isAssignableFrom(it.getType())) {
                it.setAccessible(true);
                FALLBACK_PARAMETERS = it;
                return it;
            }
        }
        throw new IllegalStateException("Unable to locate parameters Optional field on " + pkt.getName());
    }

    private static Field ensureFallbackParamDisplay(Class<?> params) {
        Field f = FALLBACK_PARAM_DISPLAY;
        if (f != null) return f;
        // Heuristic: first Component field
        for (Field it : params.getDeclaredFields()) {
            if (Component.class.isAssignableFrom(it.getType())) {
                it.setAccessible(true);
                FALLBACK_PARAM_DISPLAY = it;
                return it;
            }
        }
        throw new IllegalStateException("Unable to locate display Component on " + params.getName());
    }

    private static Field ensureFallbackParamPrefix(Class<?> params) {
        Field f = FALLBACK_PARAM_PREFIX;
        if (f != null) return f;
        // Heuristic: second Component field
        int seen = 0;
        for (Field it : params.getDeclaredFields()) {
            if (Component.class.isAssignableFrom(it.getType())) {
                if (seen == 1) {
                    it.setAccessible(true);
                    FALLBACK_PARAM_PREFIX = it;
                    return it;
                }
                seen++;
            }
        }
        throw new IllegalStateException("Unable to locate prefix Component on " + params.getName());
    }

    private static Field ensureFallbackParamSuffix(Class<?> params) {
        Field f = FALLBACK_PARAM_SUFFIX;
        if (f != null) return f;
        // Heuristic: third Component field
        int seen = 0;
        for (Field it : params.getDeclaredFields()) {
            if (Component.class.isAssignableFrom(it.getType())) {
                if (seen == 2) {
                    it.setAccessible(true);
                    FALLBACK_PARAM_SUFFIX = it;
                    return it;
                }
                seen++;
            }
        }
        throw new IllegalStateException("Unable to locate suffix Component on " + params.getName());
    }

    private static Field ensureFallbackParamColor(Class<?> params) {
        Field f = FALLBACK_PARAM_COLOR;
        if (f != null) return f;
        for (Field it : params.getDeclaredFields()) {
            if (it.getType().getName().endsWith("ChatFormatting")) {
                it.setAccessible(true);
                FALLBACK_PARAM_COLOR = it;
                return it;
            }
        }
        // last resort: scan enums
        for (Field it : params.getDeclaredFields()) {
            if (it.getType().isEnum()) {
                it.setAccessible(true);
                FALLBACK_PARAM_COLOR = it;
                return it;
            }
        }
        throw new IllegalStateException("Unable to locate color on " + params.getName());
    }

    private static final class MirrorTeam {
        private volatile Component prefix;
        private volatile Component suffix;
        private volatile Component displayName;
        private volatile ChatFormatting color;
        private final Set<String> members = Collections.newSetFromMap(new ConcurrentHashMap<>());

        private MirrorTeam() {
        }

        static MirrorTeam fromData(String name, MirrorTeamData data) {
            MirrorTeam team = new MirrorTeam();
            team.apply(data);
            return team;
        }

        void apply(MirrorTeamData data) {
            this.displayName = data.display();
            this.prefix = data.prefix();
            this.suffix = data.suffix();
            this.color = data.color();
        }

        void addMembers(Collection<String> players) {
            for (String player : players) {
                if (player != null) {
                    members.add(player);
                }
            }
        }

        void removeMember(String player) {
            if (player != null) {
                members.remove(player);
            }
        }
    }

    public record TeamSnapshot(String teamName,
                               Component prefix,
                               Component suffix,
                               Component displayName,
                               ChatFormatting color) {

        public Component decorate(Component base) {
            MutableComponent out = Component.empty();
            if (prefix != null) {
                out.append(prefix);
            }
            out.append(base);
            if (suffix != null) {
                out.append(suffix);
            }
            return out;
        }
    }

    private record MirrorTeamData(Component display,
                                  Component prefix,
                                  Component suffix,
                                  ChatFormatting color) {
        private static final MirrorTeamData EMPTY = new MirrorTeamData(null, null, null, null);
    }
}
