//package com.example.practice4.ui;
//
//import android.os.Bundle;
//import android.util.Log;
//import android.view.View;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.fragment.app.Fragment;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.example.practice4.R;
//import com.example.practice4.adapter.TaskAdapter;
//import com.example.practice4.model.Task;
//import com.google.android.material.floatingactionbutton.FloatingActionButton;
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.firestore.FirebaseFirestore;
//import com.google.firebase.firestore.ListenerRegistration;
//import com.google.firebase.firestore.QueryDocumentSnapshot;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
///**
// * Drawer destination showing the signed-in user's tasks in a RecyclerView
// *
// * Superseded by PlacesListFragment.java for Practice 5; kept commented out
// * for reference rather than deleted.
// */
//public class TasksListFragment extends Fragment {
//
//    private static final String TAG = "TasksListFragment";
//
//    private TaskAdapter adapter;
//    private TextView emptyStateText;
//    private ListenerRegistration tasksListener;
//
//    public TasksListFragment() {
//        super(R.layout.fragment_tasks_list);
//    }
//
//    @Override
//    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
//        super.onViewCreated(view, savedInstanceState);
//
//        RecyclerView recyclerView = view.findViewById(R.id.tasksRecyclerView);
//        emptyStateText = view.findViewById(R.id.emptyStateText);
//
//        adapter = new TaskAdapter();
//        recyclerView.setAdapter(adapter);
//        adapter.setTaskActionListener(new TaskAdapter.TaskActionListener() {
//            @Override
//            public void onToggleDone(Task task, boolean isDone) {
//                updateTaskDone(task, isDone);
//            }
//
//            @Override
//            public void onEditTask(Task task) {
//                showEditTaskDialog(task);
//            }
//
//            @Override
//            public void onDeleteTask(Task task) {
//                deleteTask(task);
//            }
//        });
//
//        FloatingActionButton addTaskFab = view.findViewById(R.id.addTaskFab);
//        addTaskFab.setOnClickListener(v -> showAddTaskDialog());
//
//        attachTasksListener();
//    }
//
//    private void showAddTaskDialog() {
//        AddEditTaskDialogFragment dialog = AddEditTaskDialogFragment.newInstance();
//        dialog.setOnSaveListener(this::addTask);
//        dialog.show(getChildFragmentManager(), "AddEditTaskDialogFragment");
//    }
//
//    private void showEditTaskDialog(Task task) {
//        AddEditTaskDialogFragment dialog = AddEditTaskDialogFragment.newInstance(task);
//        dialog.setOnSaveListener((title, description, priority) ->
//                updateTask(task.getId(), title, description, priority));
//        dialog.show(getChildFragmentManager(), "AddEditTaskDialogFragment");
//    }
//
//    private void addTask(String title, String description, String priority) {
//        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
//            return;
//        }
//        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
//        Task task = new Task(title, description, priority, uid);
//
//        FirebaseFirestore.getInstance().collection("tasks")
//                .add(task)
//                .addOnFailureListener(e ->
//                        Toast.makeText(getContext(), "Failed to add task: " + e.getMessage(), Toast.LENGTH_LONG).show());
//    }
//
//    private void updateTask(String taskId, String title, String description, String priority) {
//        Map<String, Object> updates = new HashMap<>();
//        updates.put("title", title);
//        updates.put("description", description);
//        updates.put("priority", priority);
//
//        FirebaseFirestore.getInstance().collection("tasks").document(taskId)
//                .update(updates)
//                .addOnFailureListener(e ->
//                        Toast.makeText(getContext(), "Failed to update task: " + e.getMessage(), Toast.LENGTH_LONG).show());
//    }
//
//    private void updateTaskDone(Task task, boolean isDone) {
//        FirebaseFirestore.getInstance().collection("tasks").document(task.getId())
//                .update("done", isDone)
//                .addOnFailureListener(e ->
//                        Toast.makeText(getContext(), "Failed to update task: " + e.getMessage(), Toast.LENGTH_LONG).show());
//    }
//
//    private void deleteTask(Task task) {
//        FirebaseFirestore.getInstance().collection("tasks").document(task.getId())
//                .delete()
//                .addOnFailureListener(e ->
//                        Toast.makeText(getContext(), "Failed to delete task: " + e.getMessage(), Toast.LENGTH_LONG).show());
//    }
//
//    // Query, scoped to the current user.
//    private void attachTasksListener() {
//        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
//                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
//                : null;
//        if (uid == null) {
//            return;
//        }
//
//        tasksListener = FirebaseFirestore.getInstance()
//                .collection("tasks")
//                .whereEqualTo("userId", uid)
//                .addSnapshotListener((snapshots, error) -> {
//                    if (error != null) {
//                        Log.w(TAG, "Listen failed", error);
//                        Toast.makeText(getContext(), "Failed to load tasks: " + error.getMessage(), Toast.LENGTH_LONG).show();
//                        return;
//                    }
//                    if (snapshots == null) {
//                        return;
//                    }
//
//                    List<Task> tasks = new ArrayList<>();
//                    for (QueryDocumentSnapshot doc : snapshots) {
//                        Task task = doc.toObject(Task.class);
//                        task.setId(doc.getId());
//                        tasks.add(task);
//                    }
//                    adapter.submitList(tasks);
//                    emptyStateText.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
//                });
//    }
//
//    @Override
//    public void onDestroyView() {
//        super.onDestroyView();
//        if (tasksListener != null) {
//            tasksListener.remove();
//            tasksListener = null;
//        }
//    }
//}
