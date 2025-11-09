package todolist;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

// ✅ Task model
class Task {
    private String title, description, priority, category;
    private boolean completed;

    public Task(String title, String description, String priority, String category) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.completed = false;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}

// ✅ Task manager
class TaskManager {
    private final java.util.List<Task> tasks = new ArrayList<>();
    public void addTask(Task t) { tasks.add(t); }
    public void deleteTask(int i) { if (i >= 0 && i < tasks.size()) tasks.remove(i); }
    public Task getTask(int i) { return tasks.get(i); }
    public java.util.List<Task> getAllTasks() { return tasks; }
}

// ✅ Main Application
public class TodoApp extends JFrame {
    private final TaskManager manager = new TaskManager();
    private JTable table;
    private JTextField titleField, descField;
    private JComboBox<String> priorityBox, categoryBox;
    private DefaultTableModel model;

    public TodoApp() {
        setTitle("📝 To-Do List Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 520);
        setLocationRelativeTo(null);

        // 🌈 Gradient background
        JPanel gradientPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(225, 235, 250),
                        0, getHeight(), new Color(250, 252, 255)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        gradientPanel.setLayout(new BorderLayout(10, 10));
        setContentPane(gradientPanel);

        JLabel header = new JLabel("To-Do List Application", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 26));
        header.setForeground(new Color(25, 60, 130));
        header.setBorder(new EmptyBorder(10, 10, 10, 10));
        gradientPanel.add(header, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(350);
        splitPane.setResizeWeight(0.3);
        gradientPanel.add(splitPane, BorderLayout.CENTER);

        // 🌤️ Left Panel
        JPanel formPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2d.setColor(new Color(220, 220, 230));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2d.dispose();
            }
        };
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel shadowWrapper = new JPanel(new BorderLayout());
        shadowWrapper.setBackground(new Color(0, 0, 0, 0));
        shadowWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10),
                BorderFactory.createMatteBorder(0, 0, 8, 8, new Color(0, 0, 0, 15))
        ));
        shadowWrapper.add(formPanel, BorderLayout.CENTER);
        splitPane.setLeftComponent(shadowWrapper);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel formTitle = new JLabel(" Add / Edit Task", SwingConstants.CENTER);
        formTitle.setFont(new Font("Segoe UI Semibold", Font.BOLD, 18));
        formTitle.setForeground(new Color(40, 70, 140));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(formTitle, gbc);

        // Inputs
        gbc.gridy++; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        titleField = new JTextField(20);
        styleTextField(titleField);
        formPanel.add(titleField, gbc);

        gbc.gridy++; gbc.gridx = 0;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        descField = new JTextField(20);
        styleTextField(descField);
        formPanel.add(descField, gbc);

        gbc.gridy++; gbc.gridx = 0;
        formPanel.add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1;
        priorityBox = new JComboBox<>(new String[]{"Low", "Medium", "High"});
        priorityBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(priorityBox, gbc);

        gbc.gridy++; gbc.gridx = 0;
        formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        categoryBox = new JComboBox<>(new String[]{"Work", "Personal", "Study", "Shopping", "Others"});
        categoryBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(categoryBox, gbc);

        gbc.gridy++;
        gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 0, 5, 0);
        formPanel.add(new JSeparator(), gbc);

        gbc.gridy++;
        gbc.insets = new Insets(10, 0, 0, 0);
        JPanel btnPanel = new JPanel(new GridLayout(1, 6, 8, 0));
        btnPanel.setBackground(Color.WHITE);

        JButton addBtn = createFancyButton(" Add", new Color(46, 125, 50));
        JButton editBtn = createFancyButton("️ Edit", new Color(25, 118, 210));
        JButton delBtn = createFancyButton(" Delete", new Color(211, 47, 47));
        JButton doneBtn = createFancyButton(" Done", new Color(33, 150, 243));
        JButton searchBtn = createFancyButton(" Search", new Color(76, 175, 80));
        JButton filterBtn = createFancyButton(" Filter", new Color(255, 143, 0));

        addBtn.addActionListener(this::addTask);
        editBtn.addActionListener(this::editTask);
        delBtn.addActionListener(this::deleteTask);
        doneBtn.addActionListener(this::markComplete);
        searchBtn.addActionListener(this::searchTask);
        filterBtn.addActionListener(this::filterByCategory);

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(delBtn);
        btnPanel.add(doneBtn);
        btnPanel.add(searchBtn);
        btnPanel.add(filterBtn);
        formPanel.add(btnPanel, gbc);

        // 📋 Right Panel
        String[] cols = {"#", "Title", "Description", "Priority", "Category", "Status", "View"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model) {
            public boolean isCellEditable(int row, int col) {
                return col == 6; // only "View" column is clickable
            }
        };
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // 🎨 Color renderer + selection border
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(tbl, value, false, false, row, col);
                String priority = (String) tbl.getModel().getValueAt(row, 3);
                String status = (String) tbl.getModel().getValueAt(row, 5);

                if (col == 6) {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setText("🔍");
                    label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
                    label.setOpaque(true);
                    label.setBackground(Color.WHITE);
                    return label;
                }

                if (status.contains("Done")) {
                    label.setBackground(new Color(100, 149, 237));
                    label.setForeground(Color.WHITE);
                } else {
                    switch (priority) {
                        case "High" -> { label.setBackground(new Color(255, 77, 77)); label.setForeground(Color.WHITE); }
                        case "Medium" -> { label.setBackground(new Color(255, 213, 79)); label.setForeground(Color.BLACK); }
                        case "Low" -> { label.setBackground(new Color(102, 187, 106)); label.setForeground(Color.WHITE); }
                    }
                }

                if (isSelected) {
                    label.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(25, 25, 112), 3),
                            BorderFactory.createEmptyBorder(2, 2, 2, 2)
                    ));
                } else {
                    label.setBorder(null);
                }

                return label;
            }
        });

        // Click listener for View button
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 6) {
                    Task task = manager.getTask(row);
                    showTaskDetails(task);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        splitPane.setRightComponent(scrollPane);
    }

    // 🎨 Helpers
    private void styleTextField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    private JButton createFancyButton(String text, Color base) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI Semibold", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(base);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return b;
    }

    // ⚙️ Logic
    private void addTask(ActionEvent e) {
        String t = titleField.getText().trim(), d = descField.getText().trim();
        String p = (String) priorityBox.getSelectedItem();
        String c = (String) categoryBox.getSelectedItem();
        if (t.isEmpty()) { JOptionPane.showMessageDialog(this, "Please enter a task title!"); return; }
        manager.addTask(new Task(t, d, p, c));
        titleField.setText(""); descField.setText("");
        categoryBox.setSelectedIndex(0);
        updateTable();
    }

    private void editTask(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a task to edit!"); return; }

        Task task = manager.getTask(row);
        String[] options = {"Title", "Description", "Priority", "Category"};
        String choice = (String) JOptionPane.showInputDialog(this, "What do you want to edit?", "Edit Task",
                JOptionPane.PLAIN_MESSAGE, null, options, "Title");
        if (choice == null) return;

        switch (choice) {
            case "Title" -> {
                String newTitle = JOptionPane.showInputDialog(this, "Enter new title:", task.getTitle());
                if (newTitle != null && !newTitle.trim().isEmpty()) task.setTitle(newTitle.trim());
            }
            case "Description" -> {
                String newDesc = JOptionPane.showInputDialog(this, "Enter new description:", task.getDescription());
                if (newDesc != null && !newDesc.trim().isEmpty()) task.setDescription(newDesc.trim());
            }
            case "Priority" -> {
                String newPriority = (String) JOptionPane.showInputDialog(this, "Select new priority:", "Priority",
                        JOptionPane.PLAIN_MESSAGE, null, new String[]{"Low", "Medium", "High"}, task.getPriority());
                if (newPriority != null) task.setPriority(newPriority);
            }
            case "Category" -> {
                String newCategory = (String) JOptionPane.showInputDialog(this, "Select new category:", "Category",
                        JOptionPane.PLAIN_MESSAGE, null, new String[]{"Work", "Personal", "Study", "Shopping", "Others"}, task.getCategory());
                if (newCategory != null) task.setCategory(newCategory);
            }
        }
        updateTable();
    }

    private void deleteTask(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a task to delete!"); return; }
        manager.deleteTask(row);
        updateTable();
    }

    private void markComplete(ActionEvent e) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a task to mark complete!"); return; }
        manager.getTask(row).setCompleted(true);
        updateTable();
    }

    private void updateTable() {
        model.setRowCount(0);
        int i = 1;
        for (Task t : manager.getAllTasks()) {
            model.addRow(new Object[]{i++, t.getTitle(), t.getDescription(),
                    t.getPriority(), t.getCategory(),
                    t.isCompleted() ? " Done" : " Pending", "🔍"});
        }
    }

    private void searchTask(ActionEvent e) {
        String query = JOptionPane.showInputDialog(this, "Enter task title or category to search:");
        if (query == null || query.trim().isEmpty()) return;
        for (int i = 0; i < manager.getAllTasks().size(); i++) {
            Task t = manager.getAllTasks().get(i);
            if (t.getTitle().equalsIgnoreCase(query.trim()) ||
                    t.getCategory().equalsIgnoreCase(query.trim())) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "No matching task found!");
    }

    private void filterByCategory(ActionEvent e) {
        String category = JOptionPane.showInputDialog(this, "Enter category to filter (Work/Personal/etc):");
        if (category == null || category.trim().isEmpty()) return;
        model.setRowCount(0);
        int i = 1;
        for (Task t : manager.getAllTasks()) {
            if (t.getCategory().equalsIgnoreCase(category.trim())) {
                model.addRow(new Object[]{i++, t.getTitle(), t.getDescription(),
                        t.getPriority(), t.getCategory(),
                        t.isCompleted() ? " Done" : " Pending", "🔍"});
            }
        }
    }

    private void showTaskDetails(Task task) {
        JDialog dialog = new JDialog(this, "Task Details", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(15, 15));

        JLabel titleLabel = new JLabel("📋 " + task.getTitle(), SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 20));
        titleLabel.setForeground(new Color(25, 50, 110));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        dialog.add(titleLabel, BorderLayout.NORTH);

        JTextArea descArea = new JTextArea(task.getDescription());
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        dialog.add(new JScrollPane(descArea), BorderLayout.CENTER);

        JLabel category = new JLabel("Category: " + task.getCategory());
        JLabel priority = new JLabel("Priority: " + task.getPriority());
        JLabel status = new JLabel("Status: " + (task.isCompleted() ? " Done" : " Pending"));

        JPanel footer = new JPanel(new GridLayout(3, 1));
        footer.add(category);
        footer.add(priority);
        footer.add(status);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TodoApp().setVisible(true));
    }
}
