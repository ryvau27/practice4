package com.example.practice4.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.practice4.R;
import com.example.practice4.model.Place;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Drawer destination showing every saved place as a marker on one map
 */
public class AllPlacesMapFragment extends Fragment implements OnMapReadyCallback {

    private static final String TAG = "AllPlacesMapFragment";
    private static final LatLng DEFAULT_CENTER = new LatLng(20, 0);
    private static final float DEFAULT_ZOOM = 2f;
    private static final int BOUNDS_PADDING_PX = 120;

    private GoogleMap googleMap;
    private TextView emptyStateText;
    private ListenerRegistration placesListener;

    public AllPlacesMapFragment() {
        super(R.layout.fragment_all_places_map);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        emptyStateText = view.findViewById(R.id.emptyStateText);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.allPlacesMap);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(DEFAULT_CENTER, DEFAULT_ZOOM));
        attachPlacesListener();
    }

    // markers are fully
    // redrawn on every update.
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
                    if (snapshots == null || googleMap == null) {
                        return;
                    }

                    List<Place> places = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        places.add(doc.toObject(Place.class));
                    }
                    renderMarkers(places);
                });
    }

    private void renderMarkers(List<Place> places) {
        googleMap.clear();
        emptyStateText.setVisibility(places.isEmpty() ? View.VISIBLE : View.GONE);
        if (places.isEmpty()) {
            return;
        }

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        for (Place place : places) {
            LatLng position = new LatLng(place.getLatitude(), place.getLongitude());
            googleMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(place.getTitle())
                    .snippet(place.getCategory()));
            boundsBuilder.include(position);
        }

        // newLatLngBounds needs at least two distinct points.
        if (places.size() == 1) {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(places.get(0).getLatitude(), places.get(0).getLongitude()), 10f));
        } else {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), BOUNDS_PADDING_PX));
        }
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
