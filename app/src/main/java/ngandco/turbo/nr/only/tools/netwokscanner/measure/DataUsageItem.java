package ngandco.turbo.nr.only.tools.netwokscanner.measure;


import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class DataUsageItem {
    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo()
    public String date;

    @ColumnInfo()
    public long wifiBytesUsage;

    @ColumnInfo()
    public long mobileBytesUsage;

    public String wifiUsageFormatted;

    public String mobileUsageFormatted;

    public String totalUsageFormatted;
}
