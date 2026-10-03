package taskmanager.ui;

import taskmanager.model.Priority;
import taskmanager.model.Task;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class TaskDialog extends JDialog {

    private final JTextField titleField =
            new JTextField();

    private final JTextArea descriptionArea =
            new JTextArea(6, 30);

    private final JComboBox<Priority> priorityCombo =
            new JComboBox<>(Priority.values());

    private final JTextField dueDateField =
            new JTextField();

    private final Task existingTask;

    private Task result;

    public TaskDialog(
            Window owner,
            Task existingTask) {

        super(
                owner,
                existingTask == null
                        ? "Add Task"
                        : "Edit Task",
                ModalityType.APPLICATION_MODAL
        );

        this.existingTask =
                existingTask;

        buildUi();

        fillExistingTask();

        pack();

        setMinimumSize(
                new Dimension(520, 390)
        );

        setLocationRelativeTo(owner);
    }

    private void buildUi() {

        setLayout(
                new BorderLayout(10, 10)
        );

        (
                (JPanel) getContentPane()
        ).setBorder(
                BorderFactory.createEmptyBorder(
                        15,
                        15,
                        15,
                        15
                )
        );

        descriptionArea.setLineWrap(true);

        descriptionArea.setWrapStyleWord(true);

        dueDateField.setToolTipText(
                "Optional. Format: yyyy-MM-dd, "
                        + "for example 2026-10-05"
        );

        JPanel form =
                new JPanel(
                        new GridBagLayout()
                );

        GridBagConstraints c =
                new GridBagConstraints();

        c.insets =
                new Insets(
                        6,
                        6,
                        6,
                        6
                );

        c.fill =
                GridBagConstraints.HORIZONTAL;

        addRow(
                form,
                c,
                0,
                "Task title *",
                titleField
        );

        addRow(
                form,
                c,
                1,
                "Priority",
                priorityCombo
        );

        addRow(
                form,
                c,
                2,
                "Due date",
                dueDateField
        );

        c.gridx = 0;
        c.gridy = 3;
        c.anchor =
                GridBagConstraints.NORTHWEST;

        c.fill =
                GridBagConstraints.NONE;

        c.weightx = 0;
        c.weighty = 0;

        form.add(
                new JLabel("Description"),
                c
        );

        c.gridx = 1;

        c.weightx = 1;
        c.weighty = 1;

        c.fill =
                GridBagConstraints.BOTH;

        form.add(
                new JScrollPane(
                        descriptionArea
                ),
                c
        );

        add(
                form,
                BorderLayout.CENTER
        );

        JButton cancelButton =
                new JButton("Cancel");

        JButton saveButton =
                new JButton(
                        existingTask == null
                                ? "Add Task"
                                : "Save Changes"
                );

        cancelButton.addActionListener(
                e -> {

                    result = null;

                    dispose();
                }
        );

        saveButton.addActionListener(
                e -> saveTask()
        );

        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT
                        )
                );

        buttons.add(cancelButton);

        buttons.add(saveButton);

        add(
                buttons,
                BorderLayout.SOUTH
        );

        getRootPane()
                .setDefaultButton(
                        saveButton
                );
    }

    private void addRow(
            JPanel panel,
            GridBagConstraints c,
            int row,
            String label,
            Component component) {

        c.gridy = row;

        c.gridx = 0;

        c.fill =
                GridBagConstraints.NONE;

        c.weightx = 0;

        c.anchor =
                GridBagConstraints.WEST;

        panel.add(
                new JLabel(label),
                c
        );

        c.gridx = 1;

        c.fill =
                GridBagConstraints.HORIZONTAL;

        c.weightx = 1;

        panel.add(
                component,
                c
        );
    }

    private void fillExistingTask() {

        if (existingTask == null) {

            priorityCombo.setSelectedItem(
                    Priority.MEDIUM
            );

            return;
        }

        titleField.setText(
                existingTask.getTitle()
        );

        descriptionArea.setText(
                existingTask.getDescription()
        );

        priorityCombo.setSelectedItem(
                existingTask.getPriority()
        );

        dueDateField.setText(
                existingTask.getDueDate()
                        == null
                        ? ""
                        : existingTask
                        .getDueDate()
                        .toString()
        );
    }

    private void saveTask() {

        String title =
                titleField.getText().trim();

        if (title.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a task title.",
                    "Missing title",
                    JOptionPane.WARNING_MESSAGE
            );

            titleField
                    .requestFocusInWindow();

            return;
        }

        String dueText =
                dueDateField
                        .getText()
                        .trim();

        LocalDate dueDate = null;

        if (!dueText.isEmpty()) {

            try {

                dueDate =
                        LocalDate.parse(
                                dueText
                        );

            } catch (DateTimeParseException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid date. "
                                + "Please use yyyy-MM-dd, "
                                + "for example 2026-10-05.",
                        "Invalid due date",
                        JOptionPane.WARNING_MESSAGE
                );

                dueDateField
                        .requestFocusInWindow();

                return;
            }
        }

        Priority priority =
                (Priority)
                        priorityCombo
                                .getSelectedItem();

        String description =
                descriptionArea
                        .getText()
                        .trim();

        if (existingTask == null) {

            result =
                    new Task(
                            title,
                            description,
                            priority,
                            dueDate
                    );

        } else {

            result =
                    new Task(
                            existingTask.getId(),
                            title,
                            description,
                            priority,
                            dueDate,
                            existingTask.isCompleted(),
                            existingTask.getCreatedAt()
                    );
        }

        dispose();
    }

    public Task showDialog() {

        setVisible(true);

        return result;
    }
}
