package ngandco.turbo.nr.only.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ngandco.turbo.nr.only.R;
import ngandco.turbo.nr.only.tools.devicedetails.DeviceDetail;
import ngandco.turbo.nr.only.tools.devicedetails.OnDeviceDetailClickListener;

public class DeviceDetailsAdapter extends RecyclerView.Adapter<DeviceDetailsAdapter.DeviceDetailViewHolder> {

    private final Context context;
    private final List<DeviceDetail> details;
    private final OnDeviceDetailClickListener onDeviceDetailClickListener;

    public DeviceDetailsAdapter(Context context, List<DeviceDetail> details, OnDeviceDetailClickListener onDeviceDetailClickListener) {
        this.context = context;
        this.details = details;
        this.onDeviceDetailClickListener = onDeviceDetailClickListener;
    }

    @NonNull
    @Override
    public DeviceDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_device_detail_item, parent, false);
        return new DeviceDetailViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceDetailViewHolder holder, int position) {
        DeviceDetail deviceDetail = details.get(position);
        holder.detailName.setText(deviceDetail.getName());
        holder.detailValue.setText(deviceDetail.getValue());
    }

    @Override
    public int getItemCount() {
        return details.size();
    }

    public static class DeviceDetailViewHolder extends RecyclerView.ViewHolder {
        LinearLayout layout;
        TextView detailName, detailValue;

        public DeviceDetailViewHolder(@NonNull View itemView) {
            super(itemView);
            layout = itemView.findViewById(R.id.device_details_layout);
            detailName = itemView.findViewById(R.id.detail_name);
            detailValue = itemView.findViewById(R.id.detail_value);
        }
    }
}
