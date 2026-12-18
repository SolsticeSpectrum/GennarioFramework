package cz.gennario.gennarioframework.mysql;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

// platform independent part of PolySQL: a connection and its tables
@Data
public abstract class SQLDatabase {

    protected SQLConnection sqlConnection;
    protected Map<String, SQLTable> tables = new HashMap<>();

    public SQLDatabase() {
    }

    public SQLDatabase(SQLConnection sqlConnection) {
        this.sqlConnection = sqlConnection;
    }

    public SQLDatabase appendTable(SQLTable table) {
        table.setPolySQL((PolySQL) this);
        tables.put(table.getName(), table);
        return this;
    }

    public SQLTable getTable(String name) {
        return tables.get(name);
    }

}
