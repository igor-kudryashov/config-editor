# Config Editor

![Java](https://img.shields.io/badge/Java-8-orange)
![Maven](https://img.shields.io/badge/Maven-3.x-blue)
![UI](https://img.shields.io/badge/UI-FlatLaf-6C5CE7)
![Platform](https://img.shields.io/badge/platform-Windows%20%7C%20macOS%20%7C%20Linux-lightgrey)

> [Русский](#русский) · [English](#english)

|               Configuration               |                  Fields                   |
|:-----------------------------------------:|:-----------------------------------------:|
| ![Configuration tab](docs/screenshot.png) | ![Fields tab](docs/screenshot-fields.png) |

---

## English

[Переключиться на русский](#russian)

A desktop GUI for editing the `config.xml` file used by the Notes → Excel exporter.
The application allows you to configure export settings via a user-friendly graphical interface and save them as an XML
file, eliminating the need for manual editing.

### Features

- Edit the main export parameters: server, database, view, search formula, and output file name.
- Manage view keys (`<keys>`): add, delete, reorder, and choose the data type.
- Manage export fields (`<fields>`): column position, title, value (field name or `@formula`), and comment.
- Automatic position numbering when rows are added, removed, or moved.
- Mutually exclusive **View** and **Search formula** inputs with automatic UI state handling.
- Configuration validation before running.
- Unsaved-changes prompt when closing the application or opening another file.
- Automatic light/dark theme selection based on the operating system.
- Logging to the `logs/` directory.
- Cross-platform: Windows, macOS, and Linux (with Java 8).

### Warning

On high-resolution monitors, font scaling may appear distorted. I was unable to configure proper font rendering using
Java 1.8.0_321, which comes with the Notes Client 10.0.1 package. However, there are no such font issues when using
Eclipse OpenJ9 Java 1.8.0_512. If the fonts in the GUI appear too large with your current version of Java, try using a
different one. This bug is definitely resolved in version 9 and later.<br>

Also, in some versions of Java 8 on macOS, you may receive a message `Warning: the fonts "Times" and "Lucida Bright" 
are not available for the Java logical font "Serif", which may have unexpected appearance or behavior. Re-enable the 
"Times" font to remove this warning.`

### Requirements

- **JDK 8** — is the preferred option, as the project uses JAXB (`javax.xml.bind`), which was marked as deprecated in Java
  9 and subsequently removed from the JDK entirely in Java 11. If you wish to use a newer version of Java, Maven will
  download the necessary additional dependencies; a special profile named `jaxb-for-java9-plus` has been included in the
  `pom.xml` file for this purpose.
- **Maven 3.x** — for building.
- **[notes-data-to-excel](https://github.com/igor-kudryashov/notes-data-to-excel)** — the tool that performs the actual
  export using the generated `config.xml`.

### Build

```bash
mvn clean package
```

The build produces:

- `target/config-editor-1.0-SNAPSHOT.jar` — an executable jar with all dependencies (Maven Shade Plugin);
- `target/lib/` — runtime dependencies copied by Maven Dependency Plugin.

### Run

```bash
java -jar target/config-editor-1.0-SNAPSHOT.jar
```

Open a configuration file at startup:

```bash
java -jar target/config-editor-1.0-SNAPSHOT.jar config.xml
```

Windows:

```bat
"%JAVA_HOME%\bin\java.exe" -jar target\config-editor-1.0-SNAPSHOT.jar config.xml
```

Run the application from the project directory so that `logging.properties` is used. If the file is missing, it is
created automatically with default settings.

### Usage

1. Open an existing `config.xml` (**File → Open**, `Ctrl+O`) or create a new one (**File → New**, `Ctrl+N`).
2. On the **Configuration** tab, fill in **Server**, **Database**, **View** or **Search formula**, and **Output filename
   **.
3. When using a view, add keys to the **Keys** table.
4. On the **Fields** tab, describe the future Excel columns.
5. Save the file (**File → Save**, `Ctrl+S`) and pass it to the exporter.

#### Keyboard shortcuts

| Action    | Shortcut       |
|-----------|----------------|
| New file  | `Ctrl+N`       |
| Open file | `Ctrl+O`       |
| Save file | `Ctrl+S`       |
| Run now   | `Ctrl+Shift+R` |

#### Behavior notes

- **View** and **Search formula** are mutually exclusive. If a view is specified, documents are selected by the view and
  its keys; otherwise the search formula is used.
- The **Keys** table is enabled only when **View** is filled in. If there are no keys, all documents from the view are
  exported.
- Row positions are assigned automatically and renumbered when rows are moved or deleted.
- XML escaping (`&`, `<`) is handled automatically on save, so formulas can be entered as-is.
- The output file name supports a date/time pattern, for example `export-{date:ddMMyyyyHHmmss}.xlsx`.

### `config.xml` reference

| Element    | Description                                                                                                                                                          |
|------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `server`   | Lotus Notes server name.                                                                                                                                             |
| `filename` | Lotus Notes database file name. Case-sensitive on Unix/Linux; always use a forward slash `/` as the separator.                                                       |
| `view`     | Name of the view used to search for documents. If empty, the `search` formula is used.                                                                               |
| `search`   | Document search formula. The syntax is described in the IBM Domino Designer Help.                                                                                    |
| `keys`     | Container for view keys. If empty, all documents from the view are used.                                                                                             |
| `key`      | A key with a `position` attribute (its position in a multivalue key). Contains `type` (`Integer`, `Double`, `String`, `DateTime`, `DateRange`) and `value`.          |
| `output`   | Microsoft Excel output file name. Supports a date/time pattern.                                                                                                      |
| `fields`   | Container for export fields.                                                                                                                                         |
| `field`    | A field with a `position` attribute (column number in Excel). Contains `title` (column header), `value` (Notes field name or `@formula`), and an optional `comment`. |

Example:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <server>LotusNotes/Server</server>
    <filename>apps/example.nsf</filename>
    <view>ByDate</view>
    <search></search>
    <keys>
        <key position="1">
            <type>DateTime</type>
            <value>01.01.2026</value>
            <comment>Period start</comment>
        </key>
    </keys>
    <output>export-{date:ddMMyyyyHHmmss}.xlsx</output>
    <fields>
        <field position="1">
            <title>UNID</title>
            <value>@DocumentUniqueID</value>
            <comment>Unique document identifier</comment>
        </field>
        <field position="2">
            <title>Full name</title>
            <value>@Trim(LName + " " + FName + " " + MName)</value>
            <comment></comment>
        </field>
        <field position="3">
            <title>Organization</title>
            <value>PARENTNAME_SHORT</value>
            <comment></comment>
        </field>
    </fields>
</configuration>
```

### Logging

Logging is configured in `logging.properties`. By default, logs are written to `logs/config-editor-%g.log` with 5 MB
rotation (up to 5 files). If the configuration file is missing, the application creates it automatically.

### Limitations

- Editing existing table rows is not supported yet: remove the row and add it again.
- The **Run now** button validates and saves the configuration, then launches the process in a separate terminal window.
  The actual export is performed by [notes-data-to-excel](https://github.com/igor-kudryashov/notes-data-to-excel); direct integration is not implemented yet.

### Project structure

```text
src/main/java/com/github/ik/notes/export/
├── ConfigEditor.java              # entry point, look and feel
├── ConfigurationWriter.java       # writes config.xml (JAXB)
├── SimpleConfigurationReader.java # reads config.xml
├── ExportLogManager.java          # logging setup
├── gui/                           # main window, dialogs, table models
├── models/                        # Configuration, Field, Key
src/main/resources/icons/          # UI SVG icons
logging.properties                 # logging configuration
pom.xml                            # Maven build
```

### Related projects

- **[notes-data-to-excel](https://github.com/igor-kudryashov/notes-data-to-excel)** — exports data from Lotus Notes to
  Microsoft Excel.

## Russian

GUI-редактор файла `config.xml` для проекта *
*[Exporting data from Lotus Notes to Microsoft Excel](https://github.com/igor-kudryashov/notes-data-to-excel)**.

Приложение позволяет настраивать параметры выгрузки в удобном графическом интерфейсе и сохранять их в XML без ручного
редактирования.

## Русский

[Switch to English](#english)

### Возможности

- Редактирование основных параметров выгрузки: сервер, база данных, представление (`view`), формула поиска (`search`),
  имя выходного файла (`output`).
- Работа с ключами представления (`<keys>`): добавление, удаление и изменение порядка, выбор типа данных.
- Работа с полями выгрузки (`<fields>`): колонка, заголовок, значение (имя поля или `@формула`), комментарий.
- Автоматическая нумерация позиций при добавлении, удалении и перемещении строк.
- Взаимоисключающие поля **View** и **Search formula**: редактор сам блокирует недоступные элементы.
- Проверка конфигурации перед запуском.
- Предупреждение о несохранённых изменениях при закрытии или открытии файла.
- Автоматический выбор светлой или тёмной темы в зависимости от настроек ОС.
- Журналирование в каталог `logs/`.
- Кроссплатформенность: Windows, macOS, Linux (при наличии Java 8).

### Предупреждение

На мониторах с большим разрешением может быть искажено масштабирование шрифтов. Мне не удалось настроить нормальное
отображение шрифта в Java 1.8.0_321 из комплекта Notes Client 10.0.1. С Eclipse OpenJ9 Java 1.8.0_512 проблем со
шрифтами нет. Если с вашей версией Java шрифт в GUI интерфейсе пожается слишком большим, попробуйте другую версию Java.
Совершенно точно этот баг исправлен в версии 9+.

### Требования

- **JDK 8** — предпочтительный вариант, т.к. проект использует JAXB (`javax.xml.bind`), который в Java 9 был объявлен
  устаревшим, а в Java 11 был окончательно удалён из JDK. Если вы захотите использовать более новую версию Java, то
  Maven загрузит дополнительные зависимости, для этого в файле pom.xml добавлен специальный профиль jaxb-for-java9-plus.<br>

  Так же в некоторых версиях Java 8 в macOS вы можете получить сообщение `Warning: the fonts "Times" and "Lucida Bright" 
  are not available for the Java logical font "Serif", which may have unexpected appearance or behavior. Re-enable the 
  "Times" font to remove this warning."`  
- **Maven 3.x** — для сборки.
- **[notes-data-to-excel](https://github.com/igor-kudryashov/notes-data-to-excel)** — утилита, которая выполняет сам
  экспорт по созданному `config.xml`.

### Сборка

```bash
mvn clean package
```

После сборки в каталоге `target` появятся:

- `config-editor-1.0-SNAPSHOT.jar` — исполняемый jar со всеми зависимостями (Maven Shade Plugin);
- `lib/` — runtime-зависимости, скопированные Maven Dependency Plugin.

### Запуск

```bash
java -jar target/config-editor-1.0-SNAPSHOT.jar
```

Сразу с загрузкой конфигурации:

```bash
java -jar target/config-editor-1.0-SNAPSHOT.jar config.xml
```

Windows:

```bat
"%JAVA_HOME%\bin\java.exe" -jar target\config-editor-1.0-SNAPSHOT.jar config.xml
```

Запускайте приложение из каталога проекта, чтобы использовался файл `logging.properties`. Если его нет, он будет создан
автоматически с настройками по умолчанию.

### Использование

1. Откройте существующий `config.xml` (**File → Open**, `Ctrl+O`) или создайте новый (**File → New**, `Ctrl+N`).
2. На вкладке **Configuration** заполните **Server**, **Database**, **View** или **Search formula**, **Output filename
   **.
3. При выборке через представление добавьте ключи в таблицу **Keys**.
4. На вкладке **Fields** опишите колонки будущего Excel-файла.
5. Сохраните файл (**File → Save**, `Ctrl+S`) и передайте его утилите экспорта.

#### Горячие клавиши

| Действие         | Сочетание      |
|------------------|----------------|
| Новый файл       | `Ctrl+N`       |
| Открыть файл     | `Ctrl+O`       |
| Сохранить файл   | `Ctrl+S`       |
| Запустить сейчас | `Ctrl+Shift+R` |

#### Особенности работы

- **View** и **Search formula** взаимоисключающие. Если задано представление, используется выборка по представлению и
  ключам; если представление пустое — формула поиска.
- Таблица **Keys** доступна только при заполненном **View**. Если ключей нет, выгружаются все документы представления.
- Позиции строк нумеруются автоматически и пересчитываются при перемещении и удалении.
- XML-экранирование (`&`, `<`) выполняется автоматически при сохранении — формулу можно вводить как есть.
- В имени выходного файла можно использовать шаблон даты, например `export-{date:ddMMyyyyHHmmss}.xlsx`.

### Параметры `config.xml`

| Элемент    | Описание                                                                                                                                                         |
|------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `server`   | Имя сервера Lotus Notes.                                                                                                                                         |
| `filename` | Имя файла базы данных Lotus Notes. Для Unix/Linux регистрозависимо; в качестве разделителя используйте прямой слэш `/`.                                          |
| `view`     | Имя представления для поиска документов. Если пусто, используется формула `search`.                                                                              |
| `search`   | Формула для поиска документов. Синтаксис описан в IBM Domino Designer Help.                                                                                      |
| `keys`     | Контейнер ключей представления. Если пуст, используются все документы представления.                                                                             |
| `key`      | Ключ с атрибутом `position` — позицией ключа в multivalue-ключе. Содержит `type` (`Integer`, `Double`, `String`, `DateTime`, `DateRange`) и `value`.             |
| `output`   | Имя файла Microsoft Excel для сохранения результата. Поддерживает шаблон даты и времени.                                                                         |
| `fields`   | Контейнер полей выгрузки.                                                                                                                                        |
| `field`    | Поле с атрибутом `position` — номером колонки в Excel. Содержит `title` (заголовок колонки), `value` (имя поля Notes или `@формула`) и необязательный `comment`. |

Пример:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <server>LotusNotes/Server</server>
    <filename>apps/example.nsf</filename>
    <view>ByDate</view>
    <search></search>
    <keys>
        <key position="1">
            <type>DateTime</type>
            <value>01.01.2026</value>
            <comment>Начало периода</comment>
        </key>
    </keys>
    <output>export-{date:ddMMyyyyHHmmss}.xlsx</output>
    <fields>
        <field position="1">
            <title>UNID</title>
            <value>@DocumentUniqueID</value>
            <comment>Уникальный идентификатор документа</comment>
        </field>
        <field position="2">
            <title>ФИО</title>
            <value>@Trim(LName + " " + FName + " " + MName)</value>
            <comment></comment>
        </field>
        <field position="3">
            <title>Организация</title>
            <value>PARENTNAME_SHORT</value>
            <comment></comment>
        </field>
    </fields>
</configuration>
```

### Журналирование

Настройки логирования находятся в `logging.properties`. По умолчанию журналы пишутся в `logs/config-editor-%g.log` с
ротацией после 5 МБ (хранится до 5 файлов). Если файл настроек отсутствует, приложение создаёт его автоматически.

### Ограничения

- Изменение существующих строк таблиц пока не поддерживается: строку нужно удалить и добавить заново.
- Кнопка **Run now** проверяет и сохраняет конфигурацию, после чего запускает процесс в отдельном окне терминала. 
  Фактический экспорт выполняет [notes-data-to-excel](https://github.com/igor-kudryashov/notes-data-to-excel); прямая интеграция с ним пока не реализована.

### Структура проекта

```text
src/main/java/com/github/ik/notes/export/
├── ConfigEditor.java              # точка входа, тема оформления
├── ConfigurationWriter.java       # запись config.xml (JAXB)
├── SimpleConfigurationReader.java # чтение config.xml
├── ExportLogManager.java          # настройка журналирования
├── gui/                           # главное окно, диалоги, таблицы
├── models/                        # Configuration, Field, Key
src/main/resources/icons/          # SVG-иконки интерфейса
logging.properties                 # настройки журналирования
pom.xml                            # сборка Maven
```

### Связанные проекты

- **[notes-data-to-excel](https://github.com/igor-kudryashov/notes-data-to-excel)** — экспорт данных из Lotus Notes в
  Microsoft Excel.

---
