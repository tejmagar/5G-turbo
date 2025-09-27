package ngandco.turbo.nr.only.tools.netwokscanner.measure;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface DataUsageDao {
    @Query("SELECT * FROM datausageitem ORDER BY id DESC")
    LiveData<List<DataUsageItem>> getAll();

    @Query("SELECT * FROM datausageitem WHERE date=:date")
    DataUsageItem get(String date);

    @Insert
    void insert(DataUsageItem dataUsageItem);

    @Update
    void update(DataUsageItem dataUsageItem);

    @Delete
    void delete(DataUsageItem dataUsageItem);
}
