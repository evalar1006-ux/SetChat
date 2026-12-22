# Chat Application (Maven)

Консольное приложение для обмена текстовыми сообщениями по сети: сервер + клиент на Java 17.

## Требования
- JDK 17+
- Maven 3.8+

## Структура проекта
src/main/java/netology/ru/
ChatServer.java — сервер
ChatClient.java — клиент
Protocol.java — протокол обмена сообщениями
Settings.java — чтение settings.txt
ChatLogger.java — запись в file.log (append)
src/test/java/netology/ru/
ProtocolTest.java
SettingsTest.java
ChatLoggerTest.java
ServerClientIntegrationTest.java

## Схема приложений
+-------------------+ TCP (settings.txt: host, port) +-------------------+
| ChatClient | <-------------------------------------------> | ChatServer |
|-------------------| |-------------------|
| main thread | JOIN:<username> | accept-loop thread|
| reader thread | MSG:<text> | ClientHandler #1 |
| console input | EXIT | ClientHandler #2 |
| | <--- MSG:<user>:<text> | ... |
| | <--- SERVER:<event> | ChatLogger |
+-------------------+ +-------------------+
| |
v v
file.log (append) file.log (append)

text

## Архитектура и потоки

### Сервер
- **main thread** — читает `settings.txt`, создаёт `ServerSocket`, запускает `accept-loop` и блокируется.
- **accept-loop thread** — бесконечно принимает `Socket`, для каждого создаёт `ClientHandler` и запускает его в новом потоке.
- **ClientHandler (по потоку на клиента)** — читает строки от клиента, логирует, рассылает сообщения остальным через `CopyOnWriteArrayList<ClientHandler>`.
- **ChatLogger** — синхронизированная запись в `file.log` в режиме append.

### Клиент
- **main thread** — читает `settings.txt`, подключается к серверу, спрашивает имя, шлёт `JOIN`, затем читает ввод из консоли и отправляет `MSG` / `EXIT`.
- **reader thread (daemon)** — читает строки от сервера, выводит в консоль и пишет в `file.log`.

## Протокол обмена

Текстовый, построчный, UTF-8. Каждое сообщение — одна строка.

| Направление | Формат | Описание |
|---|---|---|
| Клиент → Сервер | `JOIN:<username>` | Регистрация имени при подключении |
| Клиент → Сервер | `MSG:<text>` | Обычное сообщение |
| Клиент → Сервер | `EXIT` | Выход из чата (клиент шлёт по `/exit`) |
| Сервер → Клиент | `MSG:<username>: <text>` | Пересылка сообщения |
| Сервер → Клиент | `SERVER:<text>` | Системное уведомление (вход/выход) |

## Настройки

Файл `settings.txt` в корне проекта:
port=12345
host=localhost

## Запуск

Сервер:
```bash
mvn compile exec:java -Dexec.mainClass=netology.ru.ChatServer
Клиент (в отдельном терминале):

bash
mvn compile exec:java -Dexec.mainClass=netology.ru.ChatClient
Команда выхода
text
/exit
Логирование
Все события пишутся в file.log (режим append — файл дополняется при каждом запуске и каждом сообщении).

Покрыты:

ProtocolTest — формат сообщений протокола;

SettingsTest — чтение settings.txt и значения по умолчанию;

ChatLoggerTest — запись и дополнение file.log;

ServerClientIntegrationTest — реальные сокеты: подключение, обмен сообщениями между двумя клиентами, запись в лог.


