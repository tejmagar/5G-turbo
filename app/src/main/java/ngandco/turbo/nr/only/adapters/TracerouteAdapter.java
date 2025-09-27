package ngandco.turbo.nr.only.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import ngandco.turbo.nr.only.R;
import ngandco.turbo.nr.only.tools.traceroute.OnTracerouteItemClickListener;
import ngandco.turbo.nr.only.tools.traceroute.Route;

public class TracerouteAdapter extends RecyclerView.Adapter<TracerouteAdapter.TracerouteItemHolder> {
    private final Context context;
    private final List<Route> routes;
    private final OnTracerouteItemClickListener onTracerouteItemClickListener;

    public TracerouteAdapter(Context context, List<Route> routes, OnTracerouteItemClickListener onTracerouteItemClickListener) {
        this.context = context;
        this.routes = routes;
        this.onTracerouteItemClickListener = onTracerouteItemClickListener;
    }

    @NonNull
    @Override
    public TracerouteItemHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_traceroute_item, parent, false);
        return new TracerouteItemHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TracerouteItemHolder holder, int position) {
        Route route = routes.get(position);

        if (route.organization == null) {
            holder.ipOrganization.setVisibility(View.GONE);
        } else {
            holder.ipOrganization.setVisibility(View.VISIBLE);
            holder.ipOrganization.setText(route.organization);
        }
        String ipAddress =  ">> " + route.ipAddress;
        holder.ipAddress.setText(ipAddress);
        holder.countryCode.setText(route.countryCode);

        RequestOptions options = new RequestOptions()
                .centerCrop()
                .placeholder(R.drawable.traceroute)
                .error(R.drawable.traceroute);

        if (route.countryCode.equals("L")) {
            Glide.with(context).load(R.drawable.location).apply(options).into(holder.icon);
        } else {
            String flagUrl = "https://countryflagsapi.com/png/"
                    + route.countryCode;

            Glide.with(context).load(flagUrl).apply(options).into(holder.icon);
        }

        holder.layout.setOnClickListener(v -> onTracerouteItemClickListener.onClick(route));
    }

    @Override
    public int getItemCount() {
        return routes.size();
    }

    static class TracerouteItemHolder extends RecyclerView.ViewHolder {
        LinearLayout layout;
        ImageView icon;
        TextView ipOrganization, ipAddress, countryCode;

        public TracerouteItemHolder(@NonNull View itemView) {
            super(itemView);

            layout = itemView.findViewById(R.id.traceroute_item_layout);
            icon = itemView.findViewById(R.id.traceroute_icon);
            ipOrganization = itemView.findViewById(R.id.ip_org);
            ipAddress = itemView.findViewById(R.id.traceroute_ip_address);
            countryCode = itemView.findViewById(R.id.country_code);
        }
    }
}
