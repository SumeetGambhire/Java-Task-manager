package taskmanager.ui;

import taskmanager.model.Task;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TaskTableModel
        extends AbstractTableModel {

    private static final String[] COLUMNS = {
            "Done",
            "Task",
            "Priority",
            "Due Date",
            "Description"
    };

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy"
            );

    private List<Task> tasks =
            new ArrayList<>();

    public void setTasks(List<Task> tasks) {

        this.tasks =
                new ArrayList<>(tasks);

        fireTableDataChanged();
    }

    public Task getTaskAt(int row) {

        return tasks.get(row);
    }

    @Override
    public int getRowCount() {

        return tasks.size();
    }

    @Override
    public int getColumnCount() {

        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {

        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(
            int columnIndex) {

        return columnIndex == 0
                ? Boolean.class
                : String.class;
    }

    @Override
    public Object getValueAt(
            int rowIndex,
            int columnIndex) {

        Task task =
                tasks.get(rowIndex);

        return switch (columnIndex) {

            case 0 ->
                    task.isCompleted();

            case 1 ->
                    task.getTitle();

            case 2 ->
                    task.getPriority()
                            .getDisplayName();

            case 3 ->
                    formatDate(
                            task.getDueDate()
                    );

            case 4 ->
                    task.getDescription();

            default ->
                    "";
        };
    }

    private String formatDate(
            LocalDate date) {

        return date == null
                ? "No due date"
                : DATE_FORMAT.format(date);
    }
}