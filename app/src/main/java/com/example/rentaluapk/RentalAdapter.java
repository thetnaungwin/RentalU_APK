package com.example.rentaluapk;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RentalAdapter extends RecyclerView.Adapter<RentalAdapter.ViewHolder> implements Filterable {

    private Context context;
    private List<Rental> rentalList;
    private List<Rental> rentalListFull;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Rental rental);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public RentalAdapter(Context context, List<Rental> rentalList) {
        this.context = context;
        this.rentalList = rentalList;
        this.rentalListFull = new ArrayList<>(rentalList);
    }

    @NonNull
    @Override
    public RentalAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_rental, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RentalAdapter.ViewHolder holder, int position) {
        Rental rental = rentalList.get(position);
        holder.RefNumber.setText(rental.getReferenceNumber());
        holder.propertyType.setText(rental.getPropertyType());
        holder.reporterName.setText(rental.getReporterName());
        holder.houseImage.setImageBitmap(rental.getImageBitmap());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(rental);
            }
        });
    }

    @Override
    public int getItemCount() {
        return rentalList.size();
    }

    @Override
    public Filter getFilter() {
        return rentalFilter;
    }

    private final Filter rentalFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Rental> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(rentalListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (Rental item : rentalListFull) {
                    if (item.getReferenceNumber().toLowerCase().contains(filterPattern) ||
                            item.getPropertyType().toLowerCase().contains(filterPattern) ||
                            item.getReporterName().toLowerCase().contains(filterPattern)) {
                        filteredList.add(item);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            rentalList.clear();
            rentalList.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView RefNumber, propertyType, reporterName;
        ImageView houseImage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            RefNumber = itemView.findViewById(R.id.RefNumber);
            propertyType = itemView.findViewById(R.id.propertyType);
            reporterName = itemView.findViewById(R.id.reporterName);
            houseImage = itemView.findViewById(R.id.houseImage);
        }
    }
}