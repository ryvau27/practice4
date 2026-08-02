package com.example.practice4.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.practice4.R;
import com.example.practice4.model.Place;

import java.util.ArrayList;
import java.util.List;

/**
 * Binds a list of Places into item_place.xml cards and reports
 * user actions (visited toggle, edit, delete).
 */
public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder> {

    public interface PlaceActionListener {
        void onToggleVisited(Place place, boolean visited);

        void onEditPlace(Place place);

        void onDeletePlace(Place place);

        void onViewPlaceOnMap(Place place);
    }

    private final List<Place> places = new ArrayList<>();
    private PlaceActionListener listener;

    public void setPlaceActionListener(PlaceActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Place> newPlaces) {
        places.clear();
        places.addAll(newPlaces);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_place, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        holder.bind(places.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return places.size();
    }

    static class PlaceViewHolder extends RecyclerView.ViewHolder {

        private final TextView titleText;
        private final TextView descriptionText;
        private final TextView categoryText;
        private final CheckBox visitedCheckBox;
        private final ImageButton editButton;
        private final ImageButton deleteButton;

        PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.placeTitleText);
            descriptionText = itemView.findViewById(R.id.placeDescriptionText);
            categoryText = itemView.findViewById(R.id.placeCategoryText);
            visitedCheckBox = itemView.findViewById(R.id.placeVisitedCheckBox);
            editButton = itemView.findViewById(R.id.placeEditButton);
            deleteButton = itemView.findViewById(R.id.placeDeleteButton);
        }

        void bind(Place place, PlaceActionListener listener) {
            titleText.setText(place.getTitle());
            descriptionText.setText(place.getDescription());
            categoryText.setText(place.getCategory());

            // Clear the listener before setChecked so restoring state on a
            // recycled row doesn't fire a spurious onToggleVisited callback.
            visitedCheckBox.setOnCheckedChangeListener(null);
            visitedCheckBox.setChecked(place.isVisited());
            visitedCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onToggleVisited(place, isChecked);
                }
            });

            editButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditPlace(place);
                }
            });

            deleteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeletePlace(place);
                }
            });

            // Card-level tap (checkbox/edit/delete intercept their own touches first).
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onViewPlaceOnMap(place);
                }
            });
        }
    }
}
