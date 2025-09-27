package ngandco.turbo.nr.only.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ngandco.turbo.nr.only.R;
import ngandco.turbo.nr.only.tools.netwokscanner.measure.DataUsageItem;

public class DataUsageAdapter extends RecyclerView.Adapter<DataUsageAdapter.ItemHolder> {
    private final Context context;
    private final List<DataUsageItem> dataUsageItems;

    public DataUsageAdapter(Context context, List<DataUsageItem> dataUsageItems) {
        this.context = context;
        this.dataUsageItems = dataUsageItems;
    }

    @NonNull
    @Override
    public ItemHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_data_usage_item, parent, false);
        return new ItemHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemHolder holder, int position) {
        DataUsageItem dataUsageItem = dataUsageItems.get(position);
        holder.date.setText(dataUsageItem.date);
        holder.wifiUsage.setText(dataUsageItem.wifiUsageFormatted);
        holder.mobileUsage.setText(dataUsageItem.mobileUsageFormatted);
        holder.totalUsage.setText(dataUsageItem.totalUsageFormatted);
    }

    @Override
    public int getItemCount() {
        return dataUsageItems.size();
    }

    public static class ItemHolder extends RecyclerView.ViewHolder {
        TextView date, wifiUsage, mobileUsage, totalUsage;

        public ItemHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.date);
            wifiUsage = itemView.findViewById(R.id.wifi_usage);
            mobileUsage = itemView.findViewById(R.id.mobile_usage);
            totalUsage = itemView.findViewById(R.id.total_data_usage);
        }
    }
}
