package com.example.practice4.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.example.practice4.MainActivity;
import com.example.practice4.R;
import com.example.practice4.adapter.PlaceAdapter;
import com.example.practice4.model.Place;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Drawer destination showing the signed-in user's saved places in a
 * RecyclerView of cards, with full CRUD against Firestore.
 */
public class PlacesListFragment extends Fragment {

    private static final String TAG = "PlacesListFragment";

    private PlaceAdapter adapter;
    private TextView emptyStateText;
    private ListenerRegistration placesListener;

    public PlacesListFragment() {
        super(R.layout.fragment_places_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.placesRecyclerView);
        emptyStateText = view.findViewById(R.id.emptyStateText);

        adapter = new PlaceAdapter();
        recyclerView.setAdapter(adapter);
        adapter.setPlaceActionListener(new PlaceAdapter.PlaceActionListener() {
            @Override
            public void onToggleVisited(Place place, boolean visited) {
                updatePlaceVisited(place, visited);
            }

            @Override
            public void onEditPlace(Place place) {
                showEditPlaceDialog(place);
            }

            @Override
            public void onDeletePlace(Place place) {
                deletePlace(place);
            }

            @Override
            public void onViewPlaceOnMap(Place place) {
                // Pushed as a detail screen on MainActivity's fragment back stack,
              
                ((MainActivity) requireActivity()).showDetailFragment(
                        PlaceMapFragment.newInstance(place.getTitle(), place.getLatitude(), place.getLongitude()));
            }
        });

        FloatingActionButton addPlaceFab = view.findViewById(R.id.addPlaceFab);
        addPlaceFab.setOnClickListener(v -> showAddPlaceDialog());

        attachPlacesListener();
    }

    private void showAddPlaceDialog() {
        AddEditPlaceDialogFragment dialog = AddEditPlaceDialogFragment.newInstance();
        dialog.setOnSaveListener(this::addPlace);
        dialog.show(getChildFragmentManager(), "AddEditPlaceDialogFragment");
    }

    private void showEditPlaceDialog(Place place) {
        AddEditPlaceDialogFragment dialog = AddEditPlaceDialogFragment.newInstance(place);
        dialog.setOnSaveListener((title, description, category, latitude, longitude) ->
                updatePlace(place.getId(), title, description, category, latitude, longitude));
        dialog.show(getChildFragmentManager(), "AddEditPlaceDialogFragment");
    }

    private void addPlace(String title, String description, String category, double latitude, double longitude) {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Place place = new Place(title, description, category, latitude, longitude, uid);

        FirebaseFirestore.getInstance().collection("places")
                .add(place)
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to add place: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void updatePlace(String placeId, String title, String description, String category,
                              double latitude, double longitude) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("title", title);
        updates.put("description", description);
        updates.put("category", category);
        updates.put("latitude", latitude);
        updates.put("longitude", longitude);

        FirebaseFirestore.getInstance().collection("places").document(placeId)
                .update(updates)
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to update place: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void updatePlaceVisited(Place place, boolean visited) {
        FirebaseFirestore.getInstance().collection("places").document(place.getId())
                .update("visited", visited)
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to update place: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void deletePlace(Place place) {
        FirebaseFirestore.getInstance().collection("places").document(place.getId())
                .delete()
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to delete place: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // Live query, scoped to the current user, so only their places are ever
    // fetched/rendered. No orderBy, so places added directly via the Firebase
    // console (which may lack createdAt) still show up.
    private void attachPlacesListener() {
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : null;
        if (uid == null) {
            return;
        }

        placesListener = FirebaseFirestore.getInstance()
                .collection("places")
                .whereEqualTo("userId", uid)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Listen failed", error);
                        Toast.makeText(getContext(), "Failed to load places: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (snapshots == null) {
                        return;
                    }

                    List<Place> places = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Place place = doc.toObject(Place.class);
                        place.setId(doc.getId());
                        places.add(place);
                    }
                    adapter.submitList(places);
                    emptyStateText.setVisibility(places.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (placesListener != null) {
            placesListener.remove();
            placesListener = null;
        }
    }
}
