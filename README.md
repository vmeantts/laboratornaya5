# Лабораторная работа № 5. Stream API, Gson и Lombok

**Выполнила:** Иванова Варвара Михайловна  
**Группа:** КБ-251

## Описание
Программа парсит данные о посетителях библиотеки и их любимых книгах из файла `src/main/resources/books.json` с использованием библиотеки **Gson**, моделей на базе **Lombok** и обрабатывает коллекции с помощью **Java Stream API** (JDK 25).

## Сборка и запуск
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="ru.university.lab5.Main"
```
