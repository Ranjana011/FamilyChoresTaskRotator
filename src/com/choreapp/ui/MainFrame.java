package com.choreapp.ui;

import com.choreapp.models.Chore;
import com.choreapp.models.User;
import com.choreapp.services.TaskRotator;
import com.choreapp.services.DatabaseHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private DefaultTableModel choreModel;
    private DefaultTableModel scoreModel;
    private JTable choreTable;
    private JTable scoreTable;

    private List<User> users = new ArrayList<>();
    private List<Chore> chores = new ArrayList<>();
    private TaskRotator taskRotator = new TaskRotator(users, chores);

    public interface OnMemberAddedListener {
        void onMemberAdded(String memberName);
    }

    private OnMemberAddedListener onMemberAddedListener;

    public void setOnMemberAddedListener(OnMemberAddedListener listener) {
        this.onMemberAddedListener = listener;
    }

    public MainFrame() {
        setTitle("🌟 Family Chores & Task Rotator 🌟");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // === Chores Table ===
        String[] columnNames = {"📝 Chore", "👤 Assigned To"};
        choreModel = new DefaultTableModel(columnNames, 0);
        choreTable = new JTable(choreModel);

        // === Scoreboard Table ===
        String[] scoreColumnNames = {"👤 Member", "🏆 Score"};
        scoreModel = new DefaultTableModel(scoreColumnNames, 0);
        scoreTable = new JTable(scoreModel);

        JPanel scorePanel = new JPanel(new BorderLayout());
        scorePanel.add(new JScrollPane(scoreTable), BorderLayout.CENTER);
        scorePanel.setBorder(BorderFactory.createTitledBorder("⭐ Scoreboard"));

        // === Split Pane ===
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(choreTable), scorePanel);
        splitPane.setDividerLocation(600);

        // === Buttons ===
        JButton addMemberButton = new JButton("➕ Add Member");
        addMemberButton.setBackground(Color.GREEN);

        JButton addChoreButton = new JButton("🛠 Add Chore");
        addChoreButton.setBackground(Color.ORANGE);

        JButton markDoneButton = new JButton("🏅 Mark Done");
        markDoneButton.setBackground(Color.BLUE);
        markDoneButton.setForeground(Color.WHITE);

        JButton rotateTasksButton = new JButton("🔄 Rotate Tasks");
        rotateTasksButton.setBackground(Color.MAGENTA);
        rotateTasksButton.setForeground(Color.WHITE);

        JButton deleteButton = new JButton("🗑 Delete");
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);

        JButton finalButton = new JButton("🏁 Final");
        finalButton.setBackground(Color.DARK_GRAY);
        finalButton.setForeground(Color.WHITE);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addMemberButton);
        buttonPanel.add(addChoreButton);
        buttonPanel.add(markDoneButton);
        buttonPanel.add(rotateTasksButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(finalButton);

        // === Layout ===
        setLayout(new BorderLayout());
        add(splitPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // === Button Actions ===

        // Add Member
        addMemberButton.addActionListener(e -> {
            String member = JOptionPane.showInputDialog(this, "Enter member name:");
            if (member != null && !member.trim().isEmpty()) {
                User newUser = new User(member.trim());
                users.add(newUser);
                scoreModel.addRow(new Object[]{member.trim(), 0});
                taskRotator = new TaskRotator(users, chores);

                // Update in database
                DatabaseHelper.addUser(member.trim());

                // Notify listener (for MainApp)
                if (onMemberAddedListener != null) {
                    onMemberAddedListener.onMemberAdded(member.trim());
                }
            }
        });

        // Add Chore (UPDATED to store in DB)
        addChoreButton.addActionListener(e -> {
            String chore = JOptionPane.showInputDialog(this, "Enter chore:");
            if (chore != null && !chore.trim().isEmpty()) {
                if (users.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "⚠ No members available! Add members first.");
                } else {
                    int index = chores.size();
                    User assigned = taskRotator.getAssignedUser(index);
                    Chore newChore = new Chore(chore.trim(), assigned);
                    chores.add(newChore);
                    choreModel.addRow(new Object[]{chore.trim(), assigned.getName()});

                    // ✅ Store chore in database
                    int assignedId = DatabaseHelper.getUserIdByName(assigned.getName());
                    if (assignedId != -1) {
                        DatabaseHelper.addChore(chore.trim(), assignedId);
                    }
                }
            }
        });

        // Mark Done
        markDoneButton.addActionListener(e -> {
            int selectedRow = choreTable.getSelectedRow();
            if (selectedRow >= 0) {
                String member = (String) choreModel.getValueAt(selectedRow, 1);
                updateScore(member);

                JOptionPane.showMessageDialog(this,
                        "🎉 Great job " + member + "! You earned 10 points!",
                        "Task Completed",
                        JOptionPane.INFORMATION_MESSAGE);

                chores.remove(selectedRow);
                choreModel.removeRow(selectedRow);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a task first!");
            }
        });

        // Delete
        deleteButton.addActionListener(e -> {
            String[] options = {"Delete Member", "Delete Chore"};
            int choice = JOptionPane.showOptionDialog(this,
                    "What do you want to delete?",
                    "Delete Option",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                    null, options, options[0]);

            if (choice == 0) { // Delete Member
                int selectedRow = scoreTable.getSelectedRow();
                if (selectedRow >= 0) {
                    users.remove(selectedRow);
                    scoreModel.removeRow(selectedRow);
                } else {
                    JOptionPane.showMessageDialog(this, "Select a member to delete!");
                }
            } else if (choice == 1) { // Delete Chore
                int selectedRow = choreTable.getSelectedRow();
                if (selectedRow >= 0) {
                    chores.remove(selectedRow);
                    choreModel.removeRow(selectedRow);
                } else {
                    JOptionPane.showMessageDialog(this, "Select a chore to delete!");
                }
            }
        });

        // Rotate Tasks
        rotateTasksButton.addActionListener(e -> {
            if (!users.isEmpty() && !chores.isEmpty()) {
                taskRotator.rotateTasks();
                for (int i = 0; i < chores.size(); i++) {
                    User reassigned = taskRotator.getAssignedUser(i);
                    chores.get(i).setAssignedTo(reassigned);
                    choreModel.setValueAt(reassigned.getName(), i, 1);
                }
                JOptionPane.showMessageDialog(this, "🔄 Tasks rotated using TaskRotator!");
            } else {
                JOptionPane.showMessageDialog(this, "⚠ Add members and chores first!");
            }
        });

        // Final Button
        finalButton.addActionListener(e -> {
            if (scoreModel.getRowCount() > 1) {
                int highestIndex = 0, lowestIndex = 0;
                int highestScore = (int) scoreModel.getValueAt(0, 1);
                int lowestScore = highestScore;

                for (int i = 1; i < scoreModel.getRowCount(); i++) {
                    int score = (int) scoreModel.getValueAt(i, 1);
                    if (score > highestScore) {
                        highestScore = score;
                        highestIndex = i;
                    }
                    if (score < lowestScore) {
                        lowestScore = score;
                        lowestIndex = i;
                    }
                }

                String highestMember = (String) scoreModel.getValueAt(highestIndex, 0);
                String lowestMember = (String) scoreModel.getValueAt(lowestIndex, 0);

                JOptionPane.showMessageDialog(this,
                        "🏆 Final Results 🏆\n\nHighest Scorer: " + highestMember + " (" + highestScore + " pts)" +
                                "\nLowest Scorer: " + lowestMember + " (" + lowestScore + " pts)" +
                                "\n\n👉 Rule: " + lowestMember + " must do their own work + " + highestMember + "'s work!",
                        "Final Results", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Need at least 2 members to calculate final results!");
            }
        });
    }

    // Update scoreboard
    private void updateScore(String member) {
        for (int i = 0; i < scoreModel.getRowCount(); i++) {
            String existingMember = (String) scoreModel.getValueAt(i, 0);
            if (existingMember.equals(member)) {
                Object val = scoreModel.getValueAt(i, 1);
                int currentScore = val instanceof Integer ? (Integer) val : Integer.parseInt(val.toString());
                scoreModel.setValueAt(currentScore + 10, i, 1);
                break;
            }
        }
    }
}
