//package com.example.practice4.adapter;
//
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.CheckBox;
//import android.widget.ImageButton;
//import android.widget.TextView;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.example.practice4.R;
//import com.example.practice4.model.Task;
//
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * Binds a list of Tasks into item_task.xml rows and reports
// * user actions (checkbox toggle, edit, delete).
// *
// * Superseded by PlaceAdapter.java for Practice 5; kept commented out
// * for reference rather than deleted.
// */
//public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
//
//    public interface TaskActionListener {
//        void onToggleDone(Task task, boolean isDone);
//
//        void onEditTask(Task task);
//
//        void onDeleteTask(Task task);
//    }
//
//    private final List<Task> tasks = new ArrayList<>();
//    private TaskActionListener listener;
//
//    public void setTaskActionListener(TaskActionListener listener) {
//        this.listener = listener;
//    }
//
//    public void submitList(List<Task> newTasks) {
//        tasks.clear();
//        tasks.addAll(newTasks);
//        notifyDataSetChanged();
//    }
//
//    @NonNull
//    @Override
//    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
//        return new TaskViewHolder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
//        holder.bind(tasks.get(position), listener);
//    }
//
//    @Override
//    public int getItemCount() {
//        return tasks.size();
//    }
//
//    static class TaskViewHolder extends RecyclerView.ViewHolder {
//
//        private final TextView titleText;
//        private final TextView descriptionText;
//        private final TextView priorityText;
//        private final CheckBox doneCheckBox;
//        private final ImageButton editButton;
//        private final ImageButton deleteButton;
//
//        TaskViewHolder(@NonNull View itemView) {
//            super(itemView);
//            titleText = itemView.findViewById(R.id.taskTitleText);
//            descriptionText = itemView.findViewById(R.id.taskDescriptionText);
//            priorityText = itemView.findViewById(R.id.taskPriorityText);
//            doneCheckBox = itemView.findViewById(R.id.taskDoneCheckBox);
//            editButton = itemView.findViewById(R.id.taskEditButton);
//            deleteButton = itemView.findViewById(R.id.taskDeleteButton);
//        }
//
//        void bind(Task task, TaskActionListener listener) {
//            titleText.setText(task.getTitle());
//            descriptionText.setText(task.getDescription());
//            priorityText.setText(task.getPriority());
//
//            // Clear the listener before setChecked so restoring state on a
//            // recycled row doesn't fire a onToggleDone callback.
//            doneCheckBox.setOnCheckedChangeListener(null);
//            doneCheckBox.setChecked(task.isDone());
//            doneCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
//                if (listener != null) {
//                    listener.onToggleDone(task, isChecked);
//                }
//            });
//
//            editButton.setOnClickListener(v -> {
//                if (listener != null) {
//                    listener.onEditTask(task);
//                }
//            });
//
//            deleteButton.setOnClickListener(v -> {
//                if (listener != null) {
//                    listener.onDeleteTask(task);
//                }
//            });
//        }
//    }
//}
