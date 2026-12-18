package cz.gennario.gennarioframework.mysql;

import dev.dejvokep.boostedyaml.block.implementation.Section;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.nio.file.Path;

@Data
@EqualsAndHashCode(callSuper = true)
public class PolySQL extends SQLDatabase {

    public PolySQL(Path dataFolder, Section connectionSection) {
        this(dataFolder, SQLConnection.DatabaseType.valueOf(connectionSection.getString("type")),
                connectionSection.getSection(connectionSection.getString("type").toLowerCase()));
    }

    public PolySQL(Path dataFolder, SQLConnection.DatabaseType databaseType, Section connectionSection) {
        sqlConnection = switch (databaseType) {
            case MYSQL -> new SQLConnection(
                    connectionSection.getString("host"),
                    connectionSection.getInt("port"),
                    connectionSection.getString("username"),
                    connectionSection.getString("password"),
                    connectionSection.getString("database"),
                    connectionSection.getBoolean("autoReconnect", true),
                    connectionSection.getBoolean("useSSL", false));
            case SQLITE -> new SQLConnection(dataFolder + "/" + connectionSection.getString("database"));
        };
    }

    public PolySQL(String host, int port, String user, String password, String database, boolean autoReconnect, boolean useSSL) {
        super(new SQLConnection(host, port, user, password, database, autoReconnect, useSSL));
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
