package com.example.goaltracker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // UI elements
    private EditText goalEditText;
    private Button addButton;
    private RecyclerView goalsRecyclerView;
    private GoalAdapter goalAdapter;
    private List<String> goalsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI elements
        goalEditText = findViewById(R.id.goalEditText);
        addButton = findViewById(R.id.addButton);
        goalsRecyclerView = findViewById(R.id.goalsRecyclerView);

        // Initialize the list and adapter
        goalsList = new ArrayList<>();
        goalAdapter = new GoalAdapter(goalsList);
        goalsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        goalsRecyclerView.setAdapter(goalAdapter);

        // Set up the click listener for the "Add" button
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newGoal = goalEditText.getText().toString().trim();
                if (!TextUtils.isEmpty(newGoal)) {
                    // Add the new goal to the list and notify the adapter
                    goalsList.add(newGoal);
                    goalAdapter.notifyItemInserted(goalsList.size() - 1);
                    goalEditText.setText(""); // Clear the input field
                } else {
                    Toast.makeText(MainActivity.this, "Please enter a goal", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // RecyclerView Adapter for the goals
    private class GoalAdapter extends RecyclerView.Adapter<GoalAdapter.GoalViewHolder> {

        private List<String> goals;

        public GoalAdapter(List<String> goals) {
            this.goals = goals;
        }

        @Override
        public GoalViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.list_item_goal, parent, false);
            return new GoalViewHolder(view);
        }

        @Override
        public void onBindViewHolder(GoalViewHolder holder, int position) {
            String goal = goals.get(position);
            holder.goalTextView.setText(goal);
            // The checkbox state is not persistent and is reset on view recycling
            holder.goalCheckBox.setChecked(false);
            // Item click listener to toggle completion and remove
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Use getAdapterPosition() to get the correct current position
                    int currentPosition = holder.getAdapterPosition();

                    // Check if the position is valid
                    if (currentPosition != RecyclerView.NO_POSITION) {
                        // Toggle the checkbox state
                        holder.goalCheckBox.setChecked(!holder.goalCheckBox.isChecked());

                        // Remove the goal from the list after it's checked
                        if (holder.goalCheckBox.isChecked()) {
                            goals.remove(currentPosition);
                            notifyItemRemoved(currentPosition);
                            Toast.makeText(MainActivity.this, "Goal completed!", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return goals.size();
        }

        class GoalViewHolder extends RecyclerView.ViewHolder {
            TextView goalTextView;
            CheckBox goalCheckBox;

            GoalViewHolder(View itemView) {
                super(itemView);
                goalTextView = itemView.findViewById(R.id.goalTextView);
                goalCheckBox = itemView.findViewById(R.id.goalCheckBox);
            }
        }
    }
}
