package de.diddiz.LogBlock;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.regex.Pattern;

/**
 * What made an actor change a block, for example a creeper the player ignited. See {@link Actor#withCause(String)}.
 * Plugins can use own names, preferably prefixed with the plugin name ("myplugin:treefeller"). Every name is stored
 * once in lb-causes and never removed, so do not put variable data into it.
 */
public final class ChangeCause {
    public static final String BED_EXPLOSION = "bed_explosion";
    public static final String CREEPER = "creeper";
    public static final String CREEPER_IGNITED = "creeper_ignited";
    public static final String CREEPER_TARGETED = "creeper_targeted";
    public static final String END_CRYSTAL = "end_crystal";
    public static final String ENDER_DRAGON = "ender_dragon";
    public static final String FIRE = "fire";
    public static final String FIREBALL = "fireball";
    public static final String LAVA_FLOW = "lava_flow";
    public static final String RESPAWN_ANCHOR_EXPLOSION = "respawn_anchor_explosion";
    public static final String TNT = "tnt";
    public static final String TNT_MINECART = "tnt_minecart";
    public static final String WATER_FLOW = "water_flow";
    public static final String WITHER = "wither";
    public static final String WITHER_SKULL = "wither_skull";
    public static final String WORLDEDIT = "worldedit";

    private static final String[] BUILT_IN = { BED_EXPLOSION, CREEPER, CREEPER_IGNITED, CREEPER_TARGETED, END_CRYSTAL, ENDER_DRAGON, FIRE, FIREBALL, LAVA_FLOW, RESPAWN_ANCHOR_EXPLOSION, TNT, TNT_MINECART, WATER_FLOW, WITHER, WITHER_SKULL, WORLDEDIT };
    private static final Pattern VALID_NAME = Pattern.compile("[a-z0-9_:.-]{1,64}");

    private static final HashMap<String, Integer> nameToId = new HashMap<>();
    private static final HashMap<Integer, String> idToName = new HashMap<>();

    private ChangeCause() {
    }

    static String checkName(String name) {
        if (name != null && !VALID_NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Invalid cause name: '" + name + "'");
        }
        return name;
    }

    static synchronized void initialize(Connection connection) throws SQLException {
        try (connection) {
            connection.setAutoCommit(true);
            load(connection);
            for (String name : BUILT_IN) {
                if (!nameToId.containsKey(name)) {
                    insert(connection, name);
                }
            }
            load(connection);
        }
    }

    /**
     * @return the id of the cause, or 0 if there is no cause or it could not be stored
     */
    static synchronized int getOrAddId(String name) {
        if (name == null) {
            return 0;
        }
        Integer id = nameToId.get(name);
        if (id == null) {
            try (Connection connection = LogBlock.getInstance().getConnection()) {
                if (connection == null) {
                    return 0;
                }
                connection.setAutoCommit(true);
                insert(connection, name);
                load(connection);
            } catch (SQLException e) {
                LogBlock.getInstance().getLogger().log(Level.SEVERE, "Could not update lb-causes", e);
            }
            id = nameToId.get(name);
        }
        return id == null ? 0 : id;
    }

    static synchronized String getName(int id) {
        return idToName.get(id);
    }

    /**
     * "creeper" also finds "creeper_ignited" and "creeper_targeted"
     */
    static synchronized List<Integer> findIds(String name) {
        final List<Integer> ids = new ArrayList<>();
        nameToId.forEach((key, id) -> {
            if (key.equals(name) || key.startsWith(name + "_")) {
                ids.add(id);
            }
        });
        return ids;
    }

    static synchronized void put(int id, String name) {
        nameToId.put(name, id);
        idToName.put(id, name);
    }

    private static void insert(Connection connection, String name) throws SQLException {
        try (PreparedStatement st = connection.prepareStatement("INSERT IGNORE INTO `lb-causes` (name) VALUES (?)")) {
            st.setString(1, name);
            st.executeUpdate();
        }
    }

    private static void load(Connection connection) throws SQLException {
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery("SELECT id, name FROM `lb-causes`")) {
            while (rs.next()) {
                put(rs.getInt(1), rs.getString(2));
            }
        }
    }
}
