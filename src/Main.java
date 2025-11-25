import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

class FenwickTree<T extends Number> {


    public interface NumberAdapter<E extends Number> {
        int toInt(E value);
        E fromInt(int value);
    }

    public static class IntAdapter implements NumberAdapter<Integer> {
        @Override
        public int toInt(Integer value) {
            return value == null ? 0 : value.intValue();
        }

        @Override
        public Integer fromInt(int value) {
            return value;
        }
    }

    private int n;
    private int[] tree;
    private final NumberAdapter<T> adapter;

    public FenwickTree(int n, NumberAdapter<T> adapter) {
        if (n < 0) {
            throw new IllegalArgumentException("Размер не может быть отрицательным: " + n);
        }
        if (adapter == null) {
            throw new IllegalArgumentException("Адаптер не должен быть null");
        }
        this.n = n;
        this.adapter = adapter;
        this.tree = new int[n + 1];
    }

    public void build(int[] arr) {
        if (arr == null) {
            throw new IllegalArgumentException("Массив не должен быть null");
        }
        this.n = arr.length;
        this.tree = new int[n + 1];
        for (int i = 0; i < n; i++) {
            internalAdd(i + 1, arr[i]);
        }
    }


    public void update(int index, int delta) {
        ensureNotEmpty();
        ensureIndex(index);
        internalAdd(index + 1, delta);
    }

    public int prefixSum(int index) {
        ensureNotEmpty();
        ensureIndex(index);
        return internalPrefixSum(index + 1);
    }


    public int rangeSum(int left, int right) {
        ensureNotEmpty();
        ensureIndex(left);
        ensureIndex(right);
        if (left > right) {
            throw new IllegalArgumentException("left > right: " + left + " > " + right);
        }
        int sumRight = internalPrefixSum(right + 1);
        int sumLeft = (left > 0) ? internalPrefixSum(left) : 0;
        return sumRight - sumLeft;
    }

    private void internalAdd(int pos, int delta) {
        while (pos <= n) {
            tree[pos] += delta;
            pos += (pos & -pos);
        }
    }

    private int internalPrefixSum(int pos) {
        int res = 0;
        while (pos > 0) {
            res += tree[pos];
            pos -= (pos & -pos);
        }
        return res;
    }

    private void ensureIndex(int index) {
        if (index < 0 || index >= n) {
            throw new IndexOutOfBoundsException(
                    "Индекс вне диапазона: " + index + ", допустимо 0.." + (n - 1)
            );
        }
    }

    private void ensureNotEmpty() {
        if (n == 0) {
            throw new IllegalStateException("Дерево пусто. Сначала выполните build().");
        }
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("FenwickTree{n=");
        sb.append(n).append(", arr=[");
        for (int i = 0; i < n; i++) {
            int val = rangeSum(i, i);
            T v = adapter.fromInt(val);
            sb.append(v);
            if (i + 1 < n) sb.append(", ");
        }
        sb.append("]}");
        return sb.toString();
    }
}

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        FenwickTree<Integer> fenwick = null;

        System.out.println("--- Дерево Фенвика ---");
        printHelp();

        while (fenwick == null) {
            System.out.println("\nДля начала работы введите:");
            System.out.println("  build      - ввести массив с консоли");
            System.out.println("  buildfile  - загрузить массив из файла");
            System.out.print("> ");
            String startCmd = "";
            try {
                startCmd = scanner.nextLine().trim().toLowerCase();
            } catch (Exception e) {
                System.out.println("Ошибка чтения команды: " + e.getMessage());
                continue;
            }

            if ("build".equals(startCmd)) {
                fenwick = buildFromUser(scanner);
            } else if ("buildfile".equals(startCmd)) {
                fenwick = buildFromFile(scanner);
            } else {
                System.out.println("Неизвестная команда");
            }
        }

        while (true) {
            System.out.print("\n> ");
            String line;
            try {
                line = scanner.nextLine().trim();
            } catch (Exception e) {
                System.out.println("Ошибка чтения строки: " + e.getMessage());
                continue;
            }
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");
            String cmd = parts[0].toLowerCase();

            try {
                switch (cmd) {
                    case "help":
                        printHelp();
                        break;

                    case "build":
                        fenwick = buildFromUser(scanner);
                        break;

                    case "buildfile":
                        fenwick = buildFromFile(scanner);
                        break;

                    case "update":

                        if (fenwick == null) {
                            System.out.println("Ошибка: дерево ещё не создано");
                            break;
                        }
                        if (parts.length != 3) {
                            System.out.println("Использование: update index delta");
                            break;
                        }
                        int updIndex = parseInt(parts[1], "index");
                        int delta = parseInt(parts[2], "delta");
                        fenwick.update(updIndex, delta);
                        System.out.println("OK. " + fenwick);
                        break;

                    case "prefix":
                        if (fenwick == null) {
                            System.out.println("Ошибка: дерево ещё не создано");
                            break;
                        }
                        if (parts.length != 2) {
                            System.out.println("Использование: prefix index");
                            break;
                        }
                        int pIndex = parseInt(parts[1], "index");
                        int pref = fenwick.prefixSum(pIndex);
                        System.out.println("prefixSum(" + pIndex + ") = " + pref);
                        break;

                    case "range":
                        if (fenwick == null) {
                            System.out.println("Ошибка: дерево ещё не создано");
                            break;
                        }
                        if (parts.length != 3) {
                            System.out.println("Использование: range left right");
                            break;
                        }
                        int left = parseInt(parts[1], "left");
                        int right = parseInt(parts[2], "right");
                        int range = fenwick.rangeSum(left, right);
                        System.out.println("rangeSum(" + left + ", " + right + ") = " + range);
                        break;

                    case "show":
                        if (fenwick == null) {
                            System.out.println("Дерево ещё не создано");
                        } else {
                            System.out.println(fenwick);
                        }
                        break;

                    case "reset":
                        fenwick = null;
                        System.out.println("Данные сброшены");
                        break;

                    case "exit":
                        System.out.println("Выход из программы");
                        return;

                    default:
                        System.out.println("Неизвестная команда: " + cmd);
                        System.out.println("Введите help для списка команд");
                }

            } catch (NumberFormatException e) {
                System.out.println("Ошибка: ожидалось целое число. " + e.getMessage());
            } catch (IndexOutOfBoundsException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Непредвиденная ошибка: " + e.getMessage());
            }
        }
    }

    private static void printHelp() {
        System.out.println("Команды:");
        System.out.println("  build          — ввести новый массив ");
        System.out.println("  buildfile      — загрузить массив из файла");
        System.out.println("  update i d     — прибавить d к элементу с индексом i");
        System.out.println("  prefix i       — сумма от 0 до i включительно");
        System.out.println("  range l r      — сумма на отрезке [l..r]");
        System.out.println("  show           — показать восстановленный массив");
        System.out.println("  reset          — сбросить данные ");
        System.out.println("  help           — показать подсказку");
        System.out.println("  exit           — выход");
    }


    private static FenwickTree<Integer> buildFromUser(Scanner scanner) {
        FenwickTree<Integer> fenwick = new FenwickTree<>(0, new FenwickTree.IntAdapter());
        while (true) {
            try {
                System.out.print("Введите размер массива n: ");
                String sizeLine = scanner.nextLine().trim();
                int n = parseInt(sizeLine, "n");
                if (n < 0) {
                    System.out.println("Размер не может быть отрицательным");
                    continue;
                }

                int[] arr = new int[n];
                if (n > 0) {
                    System.out.println("Введите " + n + " целых чисел через пробел:");
                    while (true) {
                        String line = scanner.nextLine().trim();
                        if (line.isEmpty()) {
                            System.out.println("Пустая строка");
                            continue;
                        }
                        String[] parts = line.split("\\s+");
                        if (parts.length != n) {
                            System.out.println("Ожидалось " + n + " чисел, а получено " + parts.length );
                            continue;
                        }
                        boolean ok = true;
                        for (int i = 0; i < n; i++) {
                            try {
                                arr[i] = Integer.parseInt(parts[i]);
                            } catch (NumberFormatException e) {
                                System.out.println("Ошибка: \"" + parts[i] + "\" не целое числом");
                                ok = false;
                                break;
                            }
                        }
                        if (ok) break;
                    }
                }

                fenwick = new FenwickTree<>(n, new FenwickTree.IntAdapter());
                fenwick.build(arr);
                System.out.println("Дерево построено: " + fenwick);
                return fenwick;

            } catch (NumberFormatException e) {
                System.out.println("Ошибка:  " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }


    private static FenwickTree<Integer> buildFromFile(Scanner scanner) {
        while (true) {
            System.out.print("Введите путь: ");
            String path;
            try {
                path = scanner.nextLine().trim();
            } catch (Exception e) {
                System.out.println("Ошибка чтения пути: " + e.getMessage());
                continue;
            }

            if (path.isEmpty()) {
                System.out.println("Путь не должен быть пустым");
                continue;
            }

            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                String lineN = br.readLine();
                if (lineN == null) {
                    throw new IllegalArgumentException("Файл пуст");
                }

                int n;
                try {
                    n = Integer.parseInt(lineN.trim());
                } catch (NumberFormatException e) {
                    throw new NumberFormatException("Первая строка должна быть целым числом n. " + e.getMessage());
                }

                if (n < 0) {
                    throw new IllegalArgumentException("Размер n не может быть отрицательным");
                }

                int[] arr = new int[n];
                if (n > 0) {
                    String lineArr = br.readLine();
                    if (lineArr == null) {
                        throw new IllegalArgumentException("Не найдена строка");
                    }
                    String[] parts = lineArr.trim().split("\\s+");
                    if (parts.length != n) {
                        throw new IllegalArgumentException(
                                "Ожидалось " + n + " чисел, а найдено " + parts.length + "."
                        );
                    }
                    for (int i = 0; i < n; i++) {
                        try {
                            arr[i] = Integer.parseInt(parts[i]);
                        } catch (NumberFormatException e) {
                            throw new NumberFormatException(
                                    "Элемент \"" + parts[i] + "\" не целый. " + e.getMessage()
                            );
                        }
                    }
                }

                FenwickTree<Integer> fenwick = new FenwickTree<>(n, new FenwickTree.IntAdapter());
                fenwick.build(arr);
                System.out.println("Дерево из: " + fenwick);
                return fenwick;

            } catch (FileNotFoundException e) {
                System.out.println("Файла нет: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Ошибка при работе с файлом: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка формата: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }

            System.out.println("Не удалось построить дерево из файла");
        }
    }

    private static int parseInt(String s, String name) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Некорректное значение для " + name + ": \"" + s + "\"");
        }
    }
}
