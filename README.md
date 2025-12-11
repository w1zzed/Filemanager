# FileManager

Консольный менеджер файлов на Java с анализом занимаемого объёма.

## 🔹 Функционал
- Копирование файлов и директорий (рекурсивно)
- Вывод размера **каждого файла** в папке (в байтах)
- Логирование в консоль и файл (`logs/app.log`)
- Валидация входных путей
- Unit-тесты (JUnit 5)

## 🔹 Технологии
- Java 21
- Gradle 8.8
- Apache Log4j 2
- JUnit 5

## 🔹 Запуск
```bash
./gradlew clean build
java -jar build/libs/filemanager-1.0.jar "C:\src" "C:\dest"

## 🔹 Запуск javadoc
```bash
./gradlew javadoc
