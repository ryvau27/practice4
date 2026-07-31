package com.example.practice4.ui;

import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.practice4.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;
import java.util.List;

/**
 * Full-screen map for visually choosing a location: tap anywhere to drop a
 * pin, or search an address/place name to jump there, then confirm to send
 * the picked coordinates back to the caller.
 */
public class LocationPickerDialogFragment extends DialogFragment implements OnMapReadyCallback {

    private static final String ARG_HAS_INITIAL = "arg_has_initial";
    private static final String ARG_LAT = "arg_lat";
    private static final String ARG_LNG = "arg_lng";
    private static final LatLng DEFAULT_CENTER = new LatLng(20, 0);
    private static final float PICKED_ZOOM = 14f;
    private static final float DEFAULT_ZOOM = 2f;

    public interface OnLocationPickedListener {
        void onLocationPicked(double latitude, double longitude);
    }

    private OnLocationPickedListener listener;
    private GoogleMap googleMap;
    private Marker selectedMarker;
    private LatLng selectedLatLng;

    public static LocationPickerDialogFragment newInstance() {
        LocationPickerDialogFragment fragment = new LocationPickerDialogFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_HAS_INITIAL, false);
        fragment.setArguments(args);
        return fragment;
    }

    public static LocationPickerDialogFragment newInstance(double latitude, double longitude) {
        LocationPickerDialogFragment fragment = new LocationPickerDialogFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_HAS_INITIAL, true);
        args.putDouble(ARG_LAT, latitude);
        args.putDouble(ARG_LNG, longitude);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnLocationPickedListener(OnLocationPickedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onStart() {
        super.onStart();
        // Dialog fragments default to a small wrap-content window; a location
        // picker needs the full screen to be usable.
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                              @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_location_picker, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.pickerMap);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        EditText searchEditText = view.findViewById(R.id.searchEditText);
        ImageButton searchButton = view.findViewById(R.id.searchButton);
        FloatingActionButton confirmButton = view.findViewById(R.id.confirmLocationFab);

        searchButton.setOnClickListener(v -> searchLocation(searchEditText.getText().toString()));
        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                searchLocation(searchEditText.getText().toString());
                return true;
            }
            return false;
        });

        confirmButton.setOnClickListener(v -> {
            if (selectedLatLng != null && listener != null) {
                listener.onLocationPicked(selectedLatLng.latitude, selectedLatLng.longitude);
            }
            dismiss();
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        googleMap.setOnMapClickListener(this::moveMarker);

        Bundle args = getArguments();
        boolean hasInitial = args != null && args.getBoolean(ARG_HAS_INITIAL, false);
        LatLng start = hasInitial ? new LatLng(args.getDouble(ARG_LAT), args.getDouble(ARG_LNG)) : DEFAULT_CENTER;

        moveMarker(start);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(start, hasInitial ? PICKED_ZOOM : DEFAULT_ZOOM));
    }

    private void moveMarker(LatLng latLng) {
        selectedLatLng = latLng;
        if (selectedMarker == null) {
            selectedMarker = googleMap.addMarker(new MarkerOptions().position(latLng));
        } else {
            selectedMarker.setPosition(latLng);
        }
    }

    private void searchLocation(String query) {
        if (TextUtils.isEmpty(query) || googleMap == null) {
            return;
        }
        new Thread(() -> {
            try {
                Geocoder geocoder = new Geocoder(requireContext());
                List<Address> results = geocoder.getFromLocationName(query, 1);
                runOnUiThreadIfAdded(() -> {
                    if (results == null || results.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.error_location_not_found, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Address address = results.get(0);
                    LatLng found = new LatLng(address.getLatitude(), address.getLongitude());
                    moveMarker(found);
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(found, PICKED_ZOOM));
                });
            } catch (IOException e) {
                runOnUiThreadIfAdded(() -> Toast.makeText(requireContext(),
                        getString(R.string.error_location_search_failed, e.getMessage()), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void runOnUiThreadIfAdded(Runnable action) {
        if (isAdded() && getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                if (isAdded()) {
                    action.run();
                }
            });
        }
    }
}
