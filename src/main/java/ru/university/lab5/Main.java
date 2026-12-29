// Лабораторная работа № 5

package ru.university.lab5;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ru.university.lab5.model.Book;
import ru.university.lab5.model.SmsMessage;
import ru.university.lab5.model.Visitor;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        List<Visitor> visitors = loadVisitors("src/main/resources/books.json");
        if (visitors == null || visitors.isEmpty()) {
            System.out.println("Список посетителей пуст или файл не прочитан.");
            return;
        }

        // Задание № 1: Посетители библиотеки и их количество
        System.out.println("=== Задание 1 ===");
        visitors.stream().forEach(System.out::println);
        long visitorsCount = visitors.stream().count();
        System.out.println("Количество посетителей: " + visitorsCount);

        // Задание № 2: Список и количество всех книг без повторений
        System.out.println("\n=== Задание 2 ===");
        List<Book> uniqueBooks = visitors.stream()
                .flatMap(visitor -> visitor.getFavoriteBooks().stream())
                .distinct()
                .collect(Collectors.toList());
        uniqueBooks.forEach(System.out::println);
        long uniqueBooksCount = uniqueBooks.stream().count();
        System.out.println("Количество уникальных книг: " + uniqueBooksCount);

        // Задание № 3: Сортировка книг по году издания
        System.out.println("\n=== Задание 3 ===");
        List<Book> sortedBooks = visitors.stream()
                .flatMap(visitor -> visitor.getFavoriteBooks().stream())
                .distinct()
                .sorted(Comparator.comparingInt(Book::getPublishingYear))
                .collect(Collectors.toList());
        sortedBooks.forEach(System.out::println);

        // Задание № 4: Проверка наличия книги автора "Михаил Булгаков"
        System.out.println("\n=== Задание 4 ===");
        boolean hasBulgakov = visitors.stream()
                .flatMap(visitor -> visitor.getFavoriteBooks().stream())
                .anyMatch(book -> "Михаил Булгаков".equalsIgnoreCase(book.getAuthor()));
        System.out.println("Есть ли книги Михаила Булгакова в избранном: " + hasBulgakov);

        // Задание № 5: Максимальное число книг у одного посетителя
        System.out.println("\n=== Задание 5 ===");
        int maxBooks = visitors.stream()
                .mapToInt(visitor -> visitor.getFavoriteBooks().size())
                .max()
                .orElse(0);
        System.out.println("Максимальное число книг у одного посетителя: " + maxBooks);

        // Задание № 6: SMS-сообщения подписчикам с группировкой по категориям
        System.out.println("\n=== Задание 6 ===");
        double averageBooks = visitors.stream()
                .mapToInt(visitor -> visitor.getFavoriteBooks().size())
                .average()
                .orElse(0.0);
        System.out.printf("Среднее количество книг по всем посетителям: %.2f%n", averageBooks);

        Map<String, List<Visitor>> groupedSubscribers = visitors.stream()
                .filter(Visitor::isSubscribed)
                .collect(Collectors.groupingBy(visitor -> {
                    int count = visitor.getFavoriteBooks().size();
                    if (count > averageBooks) {
                        return "you are a bookworm";
                    } else if (count < averageBooks) {
                        return "read more";
                    } else {
                        return "fine";
                    }
                }));

        List<SmsMessage> smsMessages = groupedSubscribers.entrySet().stream()
                .flatMap(entry -> entry.getValue().stream()
                        .map(visitor -> new SmsMessage(visitor.getPhone(), entry.getKey())))
                .collect(Collectors.toList());

        smsMessages.forEach(System.out::println);
    }

    private static List<Visitor> loadVisitors(String filePath) {
        Gson gson = new Gson();
        Type visitorListType = new TypeToken<List<Visitor>>() {}.getType();
        try (Reader reader = new FileReader(filePath, StandardCharsets.UTF_8)) {
            return gson.fromJson(reader, visitorListType);
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла JSON: " + e.getMessage());
            return List.of();
        }
    }
}

