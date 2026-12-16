package com.example.myfirstapps; // Change this to your app's package

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private final ArrayList<Task> tasks = new ArrayList<>();
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText taskInput = findViewById(R.id.taskInput);
        Button addButton = findViewById(R.id.addButton);
        ListView taskList = findViewById(R.id.taskList);
        TextView emptyMessage = findViewById(R.id.emptyMessage);

        if (savedInstanceState != null) {
            ArrayList<String> titles =
                    savedInstanceState.getStringArrayList("task_titles");
            boolean[] completed =
                    savedInstanceState.getBooleanArray("task_completed");

            if (titles != null && completed != null) {
                for (int i = 0; i < titles.size(); i++) {
                    boolean isCompleted = i < completed.length && completed[i];
                    tasks.add(new Task(titles.get(i), isCompleted));
                }
            }
        }

        adapter = new TaskAdapter();
        taskList.setAdapter(adapter);
        taskList.setEmptyView(emptyMessage);

        addButton.setOnClickListener(view -> {
            String title = taskInput.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this, "Type a task first", Toast.LENGTH_SHORT).show();
                return;
            }

            tasks.add(new Task(title, false));
            adapter.notifyDataSetChanged();
            taskInput.setText("");
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        ArrayList<String> titles = new ArrayList<>();
        boolean[] completed = new boolean[tasks.size()];

        for (int i = 0; i < tasks.size(); i++) {
            titles.add(tasks.get(i).title);
            completed[i] = tasks.get(i).completed;
        }

        outState.putStringArrayList("task_titles", titles);
        outState.putBooleanArray("task_completed", completed);

        super.onSaveInstanceState(outState);
    }

    private static class Task {
        String title;
        boolean completed;

        Task(String title, boolean completed) {
            this.title = title;
            this.completed = completed;
        }
    }

    private class TaskAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return tasks.size();
        }

        @Override
        public Object getItem(int position) {
            return tasks.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View row, ViewGroup parent) {
            if (row == null) {
                row = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.row_task, parent, false);
            }

            Task task = tasks.get(position);
            CheckBox checkBox = row.findViewById(R.id.taskCheckBox);
            Button deleteButton = row.findViewById(R.id.deleteButton);

            // Clear the old listener before updating a recycled row.
            checkBox.setOnCheckedChangeListener(null);
            checkBox.setText(task.title);
            checkBox.setChecked(task.completed);

            checkBox.setOnCheckedChangeListener((button, checked) ->
                    task.completed = checked
            );

            deleteButton.setOnClickListener(view -> {
                tasks.remove(position);
                notifyDataSetChanged();
            });

            return row;
        }
    }
}