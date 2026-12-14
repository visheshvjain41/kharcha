package com.kharcha.app;

import androidx.annotation.NonNull;
import androidx.room.*;

@Database(entities = OrderDatabase.Row.class, version = 1, exportSchema = false)
public abstract class OrderDatabase extends RoomDatabase {
    public abstract Orders orders();

    @Entity(tableName = "zomato_orders")
    public static class Row {
        @PrimaryKey @NonNull public String orderId = "";
        public long amountPaise;
        public long observedAt;
        public String merchant = "Zomato";
        public String category = "FOOD";
        public String method = "UNKNOWN";
        public boolean notSpending;
        public boolean fixedCost;
    }

    @Dao public interface Orders {
        @Insert(onConflict = OnConflictStrategy.IGNORE) long insert(Row row);
        @Update void update(Row row);
        @Query("SELECT * FROM zomato_orders ORDER BY observedAt DESC") java.util.List<Row> all();
        @Query("DELETE FROM zomato_orders") void clear();
    }
}
