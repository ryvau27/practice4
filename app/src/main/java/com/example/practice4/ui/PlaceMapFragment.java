package com.example.practice4.ui;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.practice4.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

/**
 * Shows a single place as a marker on a Google Map, centered on its coordinates.
 */
public class PlaceMapFragment extends Fragment implements OnMapReadyCallback {

    private static final String ARG_TITLE = "arg_title";
    private static final String ARG_LAT = "arg_lat";
    private static final String ARG_LNG = "arg_lng";
    private static final float DEFAULT_ZOOM = 14f;

    public static PlaceMapFragment newInstance(String title, double latitude, double longitude) {
        PlaceMapFragment fragment = new PlaceMapFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, title);
        args.putDouble(ARG_LAT, latitude);
        args.putDouble(ARG_LNG, longitude);
        fragment.setArguments(args);
        return fragment;
    }

    public PlaceMapFragment() {
        super(R.layout.fragment_place_map);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        Bundle args = getArguments();
        if (args == null) {
            return;
        }
        String title = args.getString(ARG_TITLE, "");
        LatLng position = new LatLng(args.getDouble(ARG_LAT), args.getDouble(ARG_LNG));

        googleMap.addMarker(new MarkerOptions().position(position).title(title));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, DEFAULT_ZOOM));
    }
}
