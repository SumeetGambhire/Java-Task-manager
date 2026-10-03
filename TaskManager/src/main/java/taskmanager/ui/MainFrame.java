package taskmanager.ui;

import taskmanager.model.Task;
import taskmanager.service.TaskManager;
import taskmanager.storage.TaskStorage;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class MainFrame extends JFrame {

    private final TaskManager manager =
            new TaskManager();

    private final TaskStorage storage =
            new TaskStorage();

    private final TaskTableModel tableModel =
            new TaskTableModel();

    private final JTable taskTable =
            new JTable(tableModel);

    private final TableRowSorter<TaskTableModel> sorter =
            new TableRowSorter<>(tableModel);

    private final JTextField searchField =
            new JTextField(22);

    private final JComboBox<String> statusFilter =
            new JComboBox<>(
                    new String[]{
                            "All",
                            "Active",
                            "Completed"
                    }
            );

    private final JComboBox<String> priorityFilter =
            new JComboBox<>(
                    new String[]{
                            "All priorities",
                            "High",
                            "Medium",
                            "Low"
                    }
            );

    private final JLabel totalLabel =
            new JLabel("0");

    private final JLabel activeLabel =
            new JLabel("0");

    private final JLabel completedLabel =
            new JLabel("0");

    private final JLabel overdueLabel =
            new JLabel("0");

    private final JLabel statusBar =
            new JLabel("Ready");

    public MainFrame() {

        setTitle("Task Manager");

        setDefaultCloseOperation(
                DO_NOTHING_ON_CLOSE
        );

        setMinimumSize(
                new Dimension(950, 600)
        );

        setSize(
                1100,
                700
        );

        setLocationRelativeTo(null);

        buildUi();

        loadTasks();

        refreshTable();

        addWindowListener(
                new java.awt.event.WindowAdapter() {

                    @Override
                    public void windowClosing(
                            java.awt.event.WindowEvent e) {

                        saveTasks();

                        dispose();
                    }
                }
        );
    }

    private void buildUi() {

        JPanel root =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );

        root.setBorder(
                BorderFactory
                        .createEmptyBorder(
                                12,
                                12,
                                8,
                                12
                        )
        );

        setContentPane(root);

        root.add(
                createHeader(),
                BorderLayout.NORTH
        );

        root.add(
                createTablePanel(),
                BorderLayout.CENTER
        );

        root.add(
                createBottomPanel(),
                BorderLayout.SOUTH
        );

        statusFilter.addActionListener(
                e -> applyFilters()
        );

        priorityFilter.addActionListener(
                e -> applyFilters()
        );

        searchField
                .getDocument()
                .addDocumentListener(
                        new DocumentListener() {

                            @Override
                            public void insertUpdate(
                                    DocumentEvent e) {

                                applyFilters();
                            }

                            @Override
                            public void removeUpdate(
                                    DocumentEvent e) {

                                applyFilters();
                            }

                            @Override
                            public void changedUpdate(
                                    DocumentEvent e) {

                                applyFilters();
                            }
                        }
                );
    }

    private JPanel createHeader() {

        JPanel header =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );

        JPanel titlePanel =
                new JPanel(
                        new BorderLayout()
                );

        JLabel title =
                new JLabel(
                        "Task Manager"
                );

        title.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        26
                )
        );

        JLabel subtitle =
                new JLabel(
                        "Simple desktop task management"
                );

        subtitle.setForeground(
                new Color(
                        100,
                        100,
                        100
                )
        );

        titlePanel.add(
                title,
                BorderLayout.NORTH
        );

        titlePanel.add(
                subtitle,
                BorderLayout.SOUTH
        );

        JPanel stats =
                new JPanel(
                        new GridLayout(
                                1,
                                4,
                                8,
                                0
                        )
                );

        stats.add(
                statCard(
                        "Total",
                        totalLabel
                )
        );

        stats.add(
                statCard(
                        "Active",
                        activeLabel
                )
        );

        stats.add(
                statCard(
                        "Completed",
                        completedLabel
                )
        );

        stats.add(
                statCard(
                        "Overdue",
                        overdueLabel
                )
        );

        header.add(
                titlePanel,
                BorderLayout.WEST
        );

        header.add(
                stats,
                BorderLayout.CENTER
        );

        JPanel filters =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                8,
                                0
                        )
                );

        filters.add(
                new JLabel("Search:")
        );

        filters.add(
                searchField
        );

        filters.add(
                new JLabel("Status:")
        );

        filters.add(
                statusFilter
        );

        filters.add(
                new JLabel("Priority:")
        );

        filters.add(
                priorityFilter
        );

        JPanel wrapper =
                new JPanel(
                        new BorderLayout()
                );

        wrapper.add(
                header,
                BorderLayout.NORTH
        );

        wrapper.add(
                filters,
                BorderLayout.SOUTH
        );

        return wrapper;
    }

    private JPanel statCard(
            String name,
            JLabel valueLabel) {

        JPanel panel =
                new JPanel(
                        new BorderLayout()
                );

        panel.setBorder(
                BorderFactory
                        .createCompoundBorder(
                                BorderFactory
                                        .createLineBorder(
                                                new Color(
                                                        210,
                                                        210,
                                                        210
                                                )
                                        ),
                                BorderFactory
                                        .createEmptyBorder(
                                                7,
                                                10,
                                                7,
                                                10
                                        )
                        )
        );

        JLabel nameLabel =
                new JLabel(
                        name,
                        SwingConstants.CENTER
                );

        nameLabel.setForeground(
                new Color(
                        100,
                        100,
                        100
                )
        );

        valueLabel.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        20
                )
        );

        valueLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        panel.add(
                nameLabel,
                BorderLayout.NORTH
        );

        panel.add(
                valueLabel,
                BorderLayout.CENTER
        );

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout()
                );

        taskTable.setRowSorter(
                sorter
        );

        taskTable.setSelectionMode(
                ListSelectionModel
                        .SINGLE_SELECTION
        );

        taskTable.setRowHeight(
                28
        );

        taskTable.setFillsViewportHeight(
                true
        );

        taskTable.setShowGrid(
                true
        );

        taskTable
                .getTableHeader()
                .setReorderingAllowed(
                        false
                );

        configureColumns();

        taskTable.setDefaultRenderer(
                String.class,
                new TaskCellRenderer()
        );

        taskTable.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e) {

                        if (
                                e.getClickCount() == 2
                                        &&
                                        SwingUtilities
                                                .isLeftMouseButton(e)
                        ) {

                            editSelectedTask();
                        }
                    }
                }
        );

        panel.add(
                new JScrollPane(
                        taskTable
                ),
                BorderLayout.CENTER
        );

        return panel;
    }

    private void configureColumns() {

        TableColumnModel columns =
                taskTable.getColumnModel();

        columns.getColumn(0)
                .setPreferredWidth(55);

        columns.getColumn(0)
                .setMaxWidth(55);

        columns.getColumn(1)
                .setPreferredWidth(220);

        columns.getColumn(2)
                .setPreferredWidth(95);

        columns.getColumn(3)
                .setPreferredWidth(120);

        columns.getColumn(4)
                .setPreferredWidth(360);
    }

    private JPanel createBottomPanel() {

        JPanel bottom =
                new JPanel(
                        new BorderLayout(
                                8,
                                8
                        )
                );

        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                6,
                                0
                        )
                );

        JButton addButton =
                new JButton(
                        "+ Add Task"
                );

        JButton editButton =
                new JButton(
                        "Edit"
                );

        JButton completeButton =
                new JButton(
                        "Complete / Undo"
                );

        JButton deleteButton =
                new JButton(
                        "Delete"
                );

        addButton.addActionListener(
                e -> addTask()
        );

        editButton.addActionListener(
                e -> editSelectedTask()
        );

        completeButton.addActionListener(
                e -> toggleSelectedTask()
        );

        deleteButton.addActionListener(
                e -> deleteSelectedTask()
        );

        buttons.add(
                addButton
        );

        buttons.add(
                editButton
        );

        buttons.add(
                completeButton
        );

        buttons.add(
                deleteButton
        );

        statusBar.setForeground(
                new Color(
                        100,
                        100,
                        100
                )
        );

        bottom.add(
                buttons,
                BorderLayout.WEST
        );

        bottom.add(
                statusBar,
                BorderLayout.CENTER
        );

        return bottom;
    }

    private void addTask() {

        Task task =
                new TaskDialog(
                        this,
                        null
                ).showDialog();

        if (task == null) {
            return;
        }

        manager.addTask(task);

        saveTasks();

        refreshTable();

        selectTaskById(task);

        statusBar.setText(
                "Task added."
        );
    }

    private void editSelectedTask() {

        Task selected =
                getSelectedTask();

        if (selected == null) {

            showNoSelectionMessage(
                    "Please select a task to edit."
            );

            return;
        }

        Task updated =
                new TaskDialog(
                        this,
                        selected
                ).showDialog();

        if (updated == null) {
            return;
        }

        manager.updateTask(
                updated
        );

        saveTasks();

        refreshTable();

        selectTaskById(
                updated
        );

        statusBar.setText(
                "Task updated."
        );
    }

    private void toggleSelectedTask() {

        Task selected =
                getSelectedTask();

        if (selected == null) {

            showNoSelectionMessage(
                    "Please select a task first."
            );

            return;
        }

        manager.toggleCompleted(
                selected.getId()
        );

        saveTasks();

        refreshTable();

        Task changed =
                manager.findById(
                        selected.getId()
                );

        if (changed != null) {

            selectTaskById(
                    changed
            );

            statusBar.setText(
                    changed.isCompleted()
                            ? "Task marked completed."
                            : "Task marked active."
            );
        }
    }

    private void deleteSelectedTask() {

        Task selected =
                getSelectedTask();

        if (selected == null) {

            showNoSelectionMessage(
                    "Please select a task to delete."
            );

            return;
        }

        int answer =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete this task?\n\n"
                                + selected.getTitle(),
                        "Confirm delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

        if (
                answer
                        != JOptionPane.YES_OPTION
        ) {

            return;
        }

        manager.deleteTask(
                selected.getId()
        );

        saveTasks();

        refreshTable();

        statusBar.setText(
                "Task deleted."
        );
    }

    private Task getSelectedTask() {

        int viewRow =
                taskTable.getSelectedRow();

        if (viewRow < 0) {
            return null;
        }

        int modelRow =
                taskTable
                        .convertRowIndexToModel(
                                viewRow
                        );

        return tableModel.getTaskAt(
                modelRow
        );
    }

    private void selectTaskById(
            Task task) {

        if (task == null) {
            return;
        }

        for (
                int modelRow = 0;
                modelRow < tableModel.getRowCount();
                modelRow++
        ) {

            if (
                    tableModel
                            .getTaskAt(modelRow)
                            .getId()
                            .equals(task.getId())
            ) {

                int viewRow =
                        taskTable
                                .convertRowIndexToView(
                                        modelRow
                                );

                if (viewRow >= 0) {

                    taskTable
                            .setRowSelectionInterval(
                                    viewRow,
                                    viewRow
                            );

                    taskTable
                            .scrollRectToVisible(
                                    taskTable
                                            .getCellRect(
                                                    viewRow,
                                                    0,
                                                    true
                                            )
                            );
                }

                break;
            }
        }
    }

    private void refreshTable() {

        tableModel.setTasks(
                manager.getTasks()
        );

        applyFilters();

        updateStats();
    }

    private void updateStats() {

        totalLabel.setText(
                String.valueOf(
                        manager.getTotalCount()
                )
        );

        activeLabel.setText(
                String.valueOf(
                        manager.getActiveCount()
                )
        );

        completedLabel.setText(
                String.valueOf(
                        manager.getCompletedCount()
                )
        );

        overdueLabel.setText(
                String.valueOf(
                        manager.getOverdueCount()
                )
        );
    }

    private void applyFilters() {

        String search =
                searchField
                        .getText()
                        .trim();

        String status =
                (String)
                        statusFilter
                                .getSelectedItem();

        String priority =
                (String)
                        priorityFilter
                                .getSelectedItem();

        List<RowFilter<Object, Object>> filters =
                new ArrayList<>();

        if (!search.isEmpty()) {

            filters.add(
                    RowFilter.regexFilter(
                            "(?i)"
                                    + Pattern.quote(search),
                            1,
                            4
                    )
            );
        }

        if ("Active".equals(status)) {

            filters.add(
                    new RowFilter<>() {

                        @Override
                        public boolean include(
                                Entry<?, ?> entry) {

                            return !Boolean.TRUE.equals(
                                    entry.getValue(0)
                            );
                        }
                    }
            );

        } else if ("Completed".equals(status)) {

            filters.add(
                    new RowFilter<>() {

                        @Override
                        public boolean include(
                                Entry<?, ?> entry) {

                            return Boolean.TRUE.equals(
                                    entry.getValue(0)
                            );
                        }
                    }
            );
        }

        if (
                !"All priorities"
                        .equals(priority)
        ) {

            filters.add(
                    RowFilter.regexFilter(
                            "^"
                                    + Pattern.quote(priority)
                                    + "$",
                            2
                    )
            );
        }

        sorter.setRowFilter(
                filters.isEmpty()
                        ? null
                        : RowFilter.andFilter(
                        filters
                )
        );

        statusBar.setText(
                taskTable.getRowCount()
                        + " task(s) shown | Data file: "
                        + storage.getFilePath()
        );
    }

    private void loadTasks() {

        try {

            manager.replaceAll(
                    storage.load()
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "The task file could not be loaded.\n\n"
                            + e.getMessage()
                            + "\n\n"
                            + "The program will start "
                            + "with an empty task list.",
                    "Load warning",
                    JOptionPane.WARNING_MESSAGE
            );

            manager.replaceAll(
                    List.of()
            );
        }
    }

    private void saveTasks() {

        try {

            storage.save(
                    manager.getTasks()
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not save tasks.\n\n"
                            + e.getMessage(),
                    "Save error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showNoSelectionMessage(
            String message) {

        Toolkit
                .getDefaultToolkit()
                .beep();

        JOptionPane.showMessageDialog(
                this,
                message,
                "No task selected",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private class TaskCellRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component
        getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {

            Component component =
                    super.getTableCellRendererComponent(
                            table,
                            value,
                            isSelected,
                            hasFocus,
                            row,
                            column
                    );

            if (!isSelected) {

                Task task =
                        tableModel.getTaskAt(
                                table.convertRowIndexToModel(
                                        row
                                )
                        );

                if (task.isCompleted()) {

                    component.setForeground(
                            new Color(
                                    125,
                                    125,
                                    125
                            )
                    );

                } else if (
                        column == 3
                                && task.isOverdue()
                ) {

                    component.setForeground(
                            new Color(
                                    190,
                                    50,
                                    50
                            )
                    );

                } else {

                    component.setForeground(
                            Color.BLACK
                    );
                }
            }

            return component;
        }
    }
}