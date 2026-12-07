import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TaskManager {
    private static final List<Task> tasks = new ArrayList<>();
    private static int nextId = 1;

    private static class Task {
        private final int id;
        private final String text;
        private boolean done;

        private Task(int id, String text) {
            this.id = id;
            this.text = text;
            this.done = false;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addTask(scanner);
                    break;
                case "2":
                    listTasks();
                    break;
                case "3":
                    finishTask(scanner);
                    break;
                case "4":
                    removeTask(scanner);
                    break;
                case "0":
                    System.out.println("Программа завершена.");
                    running = false;
                    break;
                default:
                    System.out.println("Некорректный ввод.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n=== TaskManager ===");
        System.out.println("1. Добавить задачу");
        System.out.println("2. Показать список");
        System.out.println("3. Завершить задачу");
        System.out.println("4. Удалить задачу");
        System.out.println("0. Выход");
        System.out.print("Выберите пункт: ");
    }

    private static void addTask(Scanner scanner) {
        System.out.print("Введите название задачи: ");
        String text = scanner.nextLine();
        if (text.trim().isEmpty()) {
            System.out.println("Название задачи не может быть пустым.");
            return;
        }
        int reusedId = tasks.size() + 1;
        tasks.add(new Task(reusedId, text));
        System.out.println("Задача добавлена. ID: " + reusedId);
    }

    private static void listTasks() {
        if (tasks.isEmpty()) {
            System.out.println("Список задач пуст.");
            return;
        }
        for (Task task : tasks) {
            String status = task.done ? "Выполнена" : "В работе";
            System.out.println(task.id + " | " + task.text + " | " + status);
        }
    }

    private static void finishTask(Scanner scanner) {
        System.out.print("Введите ID задачи: ");
        Integer id = readId(scanner);
        if (id == null) return;
        Task task = findTask(id);
        if (task == null) {
            System.out.println("Задача не найдена.");
        } else if (task.done) {
            System.out.println("Задача уже выполнена.");
        } else {
            task.done = true;
            System.out.println("Задача завершена.");
        }
    }

    private static void removeTask(Scanner scanner) {
        System.out.print("Введите ID задачи: ");
        Integer id = readId(scanner);
        if (id == null) return;
        Task task = findTask(id);
        if (task == null) {
            System.out.println("Задача не найдена.");
        } else {
            tasks.remove(task);
            System.out.println("Задача удалена.");
        }
    }

    private static Integer readId(Scanner scanner) {
        String value = scanner.nextLine().trim();
        try {
            int id = Integer.parseInt(value);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException exception) {
            System.out.println("Некорректный ввод.");
            return null;
        }
    }

    private static Task findTask(int id) {
        for (Task task : tasks) {
            if (task.id == id) return task;
        }
        return null;
    }
}
