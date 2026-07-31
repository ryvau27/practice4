//package com.example.practice4.ui;
//
//import android.app.Dialog;
//import android.os.Bundle;
//import android.text.TextUtils;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.widget.ArrayAdapter;
//import android.widget.AutoCompleteTextView;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.appcompat.app.AlertDialog;
//import androidx.fragment.app.DialogFragment;
//
//import com.example.practice4.R;
//import com.example.practice4.model.Task;
//import com.google.android.material.textfield.TextInputEditText;
//import com.google.android.material.textfield.TextInputLayout;
//
///**
// * Dialog for adding a new task or editing an existing
// * one, (pre-filled from its arguments). Only collects
// * and validates field values, the caller decides whether to insert or update.
// *
// * Superseded by AddEditPlaceDialogFragment.java for Practice 5; kept
// * commented out for reference rather than deleted.
// */
//public class AddEditTaskDialogFragment extends DialogFragment {
//
//    private static final String ARG_TITLE = "arg_title";
//    private static final String ARG_DESCRIPTION = "arg_description";
//    private static final String ARG_PRIORITY = "arg_priority";
//
//    public interface OnSaveListener {
//        void onSave(String title, String description, String priority);
//    }
//
//    private OnSaveListener listener;
//
//    public static AddEditTaskDialogFragment newInstance() {
//        return new AddEditTaskDialogFragment();
//    }
//
//    public static AddEditTaskDialogFragment newInstance(Task task) {
//        AddEditTaskDialogFragment fragment = new AddEditTaskDialogFragment();
//        Bundle args = new Bundle();
//        args.putString(ARG_TITLE, task.getTitle());
//        args.putString(ARG_DESCRIPTION, task.getDescription());
//        args.putString(ARG_PRIORITY, task.getPriority());
//        fragment.setArguments(args);
//        return fragment;
//    }
//
//    public void setOnSaveListener(OnSaveListener listener) {
//        this.listener = listener;
//    }
//
//    @NonNull
//    @Override
//    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
//        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_edit_task, null);
//
//        TextInputLayout titleInputLayout = view.findViewById(R.id.taskTitleInputLayout);
//        TextInputEditText titleEditText = view.findViewById(R.id.taskTitleEditText);
//        TextInputEditText descriptionEditText = view.findViewById(R.id.taskDescriptionEditText);
//        AutoCompleteTextView priorityDropdown = view.findViewById(R.id.taskPriorityDropdown);
//
//        String[] priorities = getResources().getStringArray(R.array.task_priorities);
//        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(
//                requireContext(), android.R.layout.simple_dropdown_item_1line, priorities);
//        priorityDropdown.setAdapter(priorityAdapter);
//
//        Bundle args = getArguments();
//        boolean isEditMode = args != null;
//        if (isEditMode) {
//            titleEditText.setText(args.getString(ARG_TITLE));
//            descriptionEditText.setText(args.getString(ARG_DESCRIPTION));
//            priorityDropdown.setText(args.getString(ARG_PRIORITY), false);
//        } else {
//            priorityDropdown.setText(priorities[1], false);
//        }
//
//        AlertDialog dialog = new AlertDialog.Builder(requireContext())
//                .setTitle(isEditMode ? R.string.title_edit_task : R.string.title_add_task)
//                .setView(view)
//                .setPositiveButton(R.string.btn_save, null)
//                .setNegativeButton(R.string.btn_cancel, (d, which) -> dismiss())
//                .create();
//
//        // Positive button listener is set here so an
//        // invalid title can show an error without auto-dismissing the dialog.
//        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
//            String title = titleEditText.getText() == null ? "" : titleEditText.getText().toString().trim();
//            String description = descriptionEditText.getText() == null ? "" : descriptionEditText.getText().toString().trim();
//            String priority = priorityDropdown.getText() == null ? priorities[1] : priorityDropdown.getText().toString();
//
//            if (TextUtils.isEmpty(title)) {
//                titleInputLayout.setError(getString(R.string.error_task_title_required));
//                return;
//            }
//            titleInputLayout.setError(null);
//
//            if (listener != null) {
//                listener.onSave(title, description, priority);
//            }
//            dismiss();
//        }));
//
//        return dialog;
//    }
//}
