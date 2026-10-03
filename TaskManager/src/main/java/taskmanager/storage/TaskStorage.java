package taskmanager.storage;

import taskmanager.model.Priority;
import taskmanager.model.Task;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TaskStorage {

    private static final int FILE_VERSION = 1;

    private final Path filePath;

    public TaskStorage() {

        filePath =
                Paths.get(
                        System.getProperty("user.home"),
                        ".taskmanager",
                        "tasks.dat"
                );
    }

    public List<Task> load()
            throws IOException {

        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        try (
                DataInputStream data =
                        new DataInputStream(
                                Files.newInputStream(filePath)
                        )
        ) {

            int version =
                    data.readInt();

            if (version != FILE_VERSION) {

                throw new IOException(
                        "Unsupported task file version: "
                                + version
                );
            }

            int count =
                    data.readInt();

            List<Task> tasks =
                    new ArrayList<>();

            for (int i = 0; i < count; i++) {

                UUID id =
                        UUID.fromString(
                                data.readUTF()
                        );

                String title =
                        data.readUTF();

                String description =
                        data.readUTF();

                LocalDate dueDate =
                        data.readBoolean()
                                ? LocalDate.parse(
                                data.readUTF()
                        )
                                : null;

                Priority priority =
                        Priority.valueOf(
                                data.readUTF()
                        );

                boolean completed =
                        data.readBoolean();

                LocalDateTime createdAt =
                        LocalDateTime.parse(
                                data.readUTF()
                        );

                tasks.add(
                        new Task(
                                id,
                                title,
                                description,
                                priority,
                                dueDate,
                                completed,
                                createdAt
                        )
                );
            }

            return tasks;

        } catch (EOFException e) {

            throw new IOException(
                    "The saved task file is incomplete or corrupted.",
                    e
            );

        } catch (IllegalArgumentException e) {

            throw new IOException(
                    "The saved task file contains invalid data.",
                    e
            );
        }
    }

    public void save(List<Task> tasks)
            throws IOException {

        Files.createDirectories(
                filePath.getParent()
        );

        try (
                DataOutputStream data =
                        new DataOutputStream(
                                Files.newOutputStream(filePath)
                        )
        ) {

            data.writeInt(FILE_VERSION);

            data.writeInt(tasks.size());

            for (Task task : tasks) {

                data.writeUTF(
                        task.getId().toString()
                );

                data.writeUTF(
                        nullToEmpty(
                                task.getTitle()
                        )
                );

                data.writeUTF(
                        nullToEmpty(
                                task.getDescription()
                        )
                );

                data.writeBoolean(
                        task.getDueDate() != null
                );

                if (task.getDueDate() != null) {

                    data.writeUTF(
                            task.getDueDate().toString()
                    );
                }

                data.writeUTF(
                        task.getPriority().name()
                );

                data.writeBoolean(
                        task.isCompleted()
                );

                data.writeUTF(
                        task.getCreatedAt().toString()
                );
            }
        }
    }

    public Path getFilePath() {

        return filePath;
    }

    private String nullToEmpty(
            String value) {

        return value == null
                ? ""
                : value;
    }
}
