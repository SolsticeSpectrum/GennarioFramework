package cz.gennario.gennarioframework.mysql;

import dev.dejvokep.boostedyaml.block.implementation.Section;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.bukkit.plugin.java.JavaPlugin;


@Data
@EqualsAndHashCode(callSuper = true)
public class PolySQL extends SQLDatabase {

    public PolySQL(JavaPlugin instance, Section connectionSection) {
        SQLConnection.DatabaseType databaseType = SQLConnection.DatabaseType.valueOf(connectionSection.getString("type"));
        if (databaseType == null) throw new IllegalArgumentException("Invalid database type");

        switch (databaseType) {
            case MYSQL -> {
                Section mysql = connectionSection.getSection("mysql");
                sqlConnection = new SQLConnection(
                        mysql.getString("host"),
                        mysql.getInt("port"),
                        mysql.getString("username"),
                        mysql.getString("password"),
                        mysql.getString("database"),
                        mysql.getBoolean("autoReconnect", true),
                        mysql.getBoolean("useSSL", false)
                );
            }
            case SQLITE -> {
                Section sqlite = connectionSection.getSection("sqlite");
                sqlConnection = new SQLConnection(
                        instance.getDataFolder()+"/"+sqlite.getString("database")
                );
            }
        }
    }

    public PolySQL(JavaPlugin instance, SQLConnection.DatabaseType databaseType, Section connectionSection) {
        switch (databaseType) {
            case MYSQL -> {
                sqlConnection = new SQLConnection(
                        connectionSection.getString("host"),
                        connectionSection.getInt("port"),
                        connectionSection.getString("username"),
                        connectionSection.getString("password"),
                        connectionSection.getString("database"),
                        connectionSection.getBoolean("autoReconnect", true),
                        connectionSection.getBoolean("useSSL", false)
                );
            }
            case SQLITE -> {
                sqlConnection = new SQLConnection(
                        instance.getDataFolder()+"/"+connectionSection.getString("database")
                );
            }
        }
    }

    public PolySQL(String host, int port, String user, String password, String database, boolean autoReconnect, boolean useSSL) {
        sqlConnection = new SQLConnection(
                host,
                port,
                user,
                password,
                database,
                autoReconnect,
                useSSL
        );
    }

    public PolySQL(SQLConnection sqlConnection) {
        super(sqlConnection);
    }

    @Override
    public PolySQL appendTable(SQLTable table) {
        super.appendTable(table);
        return this;
    }

}
