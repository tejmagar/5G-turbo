package ngandco.turbo.nr.only;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import ngandco.turbo.nr.only.tools.netwokscanner.measure.DataUsageDao;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.DataUsageItem;


@Database(entities = {DataUsageItem.class}, version = 1, exportSchema = false)
public abstract class Db extends RoomDatabase {
    public abstract DataUsageDao dataUsageDao();
}

