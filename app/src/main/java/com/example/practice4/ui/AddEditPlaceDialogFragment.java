package com.example.practice4.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.practice4.R;
import com.example.practice4.model.Place;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Dialog for adding a new place or editing an existing one (pre-filled from
 * its arguments). Only collects and validates field values; the caller
 * decides whether to insert or update.
 */
public class AddEditPlaceDialogFragment extends DialogFragment {

    private static final String ARG_TITLE = "arg_title";
    private static final String ARG_DESCRIPTION = "arg_description";
    private static final String ARG_CATEGORY = "arg_category";
    private static final String ARG_LATITUDE = "arg_latitude";
    private static final String ARG_LONGITUDE = "arg_longitude";

    public interface OnSaveListener {
        void onSave(String title, String description, String category, double latitude, double longitude);
    }

    private OnSaveListener listener;

    public static AddEditPlaceDialogFragment newInstance() {
        return new AddEditPlaceDialogFragment();
    }

    public static AddEditPlaceDialogFragment newInstance(Place place) {
        AddEditPlaceDialogFragment fragment = new AddEditPlaceDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITLE, place.getTitle());
        args.putString(ARG_DESCRIPTION, place.getDescription());
        args.putString(ARG_CATEGORY, place.getCategory());
        args.putDouble(ARG_LATITUDE, place.getLatitude());
        args.putDouble(ARG_LONGITUDE, place.getLongitude());
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnSaveListener(OnSaveListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_edit_place, null);

        TextInputLayout titleInputLayout = view.findViewById(R.id.placeTitleInputLayout);
        TextInputEditText titleEditText = view.findViewById(R.id.placeTitleEditText);
        TextInputEditText descriptionEditText = view.findViewById(R.id.placeDescriptionEditText);
        AutoCompleteTextView categoryDropdown = view.findViewById(R.id.placeCategoryDropdown);
        TextInputLayout latitudeInputLayout = view.findViewById(R.id.placeLatitudeInputLayout);
        TextInputEditText latitudeEditText = view.findViewById(R.id.placeLatitudeEditText);
        TextInputLayout longitudeInputLayout = view.findViewById(R.id.placeLongitudeInputLayout);
        TextInputEditText longitudeEditText = view.findViewById(R.id.placeLongitudeEditText);
        MaterialButton pickOnMapButton = view.findViewById(R.id.pickOnMapButton);

        String[] categories = getResources().getStringArray(R.array.place_categories);
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, categories);
        categoryDropdown.setAdapter(categoryAdapter);

        Bundle args = getArguments();
        boolean isEditMode = args != null;
        if (isEditMode) {
            titleEditText.setText(args.getString(ARG_TITLE));
            descriptionEditText.setText(args.getString(ARG_DESCRIPTION));
            categoryDropdown.setText(args.getString(ARG_CATEGORY), false);
            latitudeEditText.setText(String.valueOf(args.getDouble(ARG_LATITUDE)));
            longitudeEditText.setText(String.valueOf(args.getDouble(ARG_LONGITUDE)));
        } else {
            categoryDropdown.setText(categories[0], false);
        }

        pickOnMapButton.setOnClickListener(v -> {
            Double currentLat = parseCoordinate(currentText(latitudeEditText), -90, 90);
            Double currentLng = parseCoordinate(currentText(longitudeEditText), -180, 180);

            LocationPickerDialogFragment picker = (currentLat != null && currentLng != null)
                    ? LocationPickerDialogFragment.newInstance(currentLat, currentLng)
                    : LocationPickerDialogFragment.newInstance();
            picker.setOnLocationPickedListener((latitude, longitude) -> {
                latitudeEditText.setText(String.valueOf(latitude));
                longitudeEditText.setText(String.valueOf(longitude));
                latitudeInputLayout.setError(null);
                longitudeInputLayout.setError(null);
            });
            picker.show(getChildFragmentManager(), "LocationPickerDialogFragment");
        });

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(isEditMode ? R.string.title_edit_place : R.string.title_add_place)
                .setView(view)
                .setPositiveButton(R.string.btn_save, null)
                .setNegativeButton(R.string.btn_cancel, (d, which) -> dismiss())
                .create();

        // Positive button listener is set here (not via setPositiveButton) so an
        // invalid title/coordinates can show an error without auto-dismissing.
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String title = titleEditText.getText() == null ? "" : titleEditText.getText().toString().trim();
            String description = descriptionEditText.getText() == null ? "" : descriptionEditText.getText().toString().trim();
            String category = categoryDropdown.getText() == null ? categories[0] : categoryDropdown.getText().toString();
            String latitudeText = latitudeEditText.getText() == null ? "" : latitudeEditText.getText().toString().trim();
            String longitudeText = longitudeEditText.getText() == null ? "" : longitudeEditText.getText().toString().trim();

            if (TextUtils.isEmpty(title)) {
                titleInputLayout.setError(getString(R.string.error_place_title_required));
                return;
            }
            titleInputLayout.setError(null);

            Double latitude = parseCoordinate(latitudeText, -90, 90);
            Double longitude = parseCoordinate(longitudeText, -180, 180);
            if (latitude == null || longitude == null) {
                latitudeInputLayout.setError(getString(R.string.error_invalid_coordinates));
                longitudeInputLayout.setError(getString(R.string.error_invalid_coordinates));
                return;
            }
            latitudeInputLayout.setError(null);
            longitudeInputLayout.setError(null);

            if (listener != null) {
                listener.onSave(title, description, category, latitude, longitude);
            }
            dismiss();
        }));

        return dialog;
    }

    @Nullable
    private Double parseCoordinate(String text, double min, double max) {
        try {
            double value = Double.parseDouble(text);
            return (value >= min && value <= max) ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String currentText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
