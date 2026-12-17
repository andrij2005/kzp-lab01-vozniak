# Автопарк і поїздки

Java-проєкт для лабораторних робіт з варіанта №7 — «Автопарк і поїздки».
Реалізації попередніх лабораторних збережені: запуск без аргументів обробляє
`data/input.csv`, виконує запити Stream API та формує `out/report.txt`.

## Лабораторна робота №5

ЛР5 додає модель CSV-запису `TripRecord`, параметризоване сховище
`Repository<T>`, анотацію `@CsvColumn`, універсальний рефлексивний експортер,
CSV-парсер із підтримкою лапок і багаторядкових полів та файлові операції UTF-8.
CSV має заголовки `авто`, `водій`, `дата`, `кілометраж`, `пальне`; записи можна
знаходити за складеним ключем `vehicle + date`.

Демонстраційний сценарій ЛР5 запускається окремо, не змінюючи типову поведінку
ЛР4:

```powershell
.\mvnw.cmd package
java -jar target\lab01-1.0.0-all.jar --lab5
```

Сценарій експортує п'ять записів у `data/lab05-trips.csv`, зчитує файл назад і
перевіряє рівність списків до та після round-trip. Один із записів містить кому,
лапки й перенесення рядка.

## Перевірка

Потрібна Java 21. Команди для Windows:

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
.\mvnw.cmd package
```

`verify` запускає весь набір JUnit 5 тестів і SpotBugs. GitHub Actions має матрицю
Ubuntu, Windows і macOS, виконує перевірку та пакування JAR і завантажує артефакт.

## Лабораторна робота №6

ЛР6 є окремим Python-пакетом для того самого варіанта №7. Він читає CSV через
`csv.DictReader`, перетворює числові поля й дату на типізовані значення, відбирає
поїздки з кілометражем понад 100 км, сумує кілометри за автомобілем, знаходить
унікальних водіїв і записує детермінований текстовий звіт.

Структура Python-коду:

```text
src/kzp_lab06/
├── errors.py
├── loader.py
├── analysis.py
├── reporting.py
└── cli.py
tests/
data/trips.csv
reports/
```

### Локальний запуск

Потрібен Python 3.11 або новіший:

```powershell
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -e ".[dev]"
.\.venv\Scripts\python.exe -m kzp_lab06.cli data\trips.csv reports\trip-report.txt
```

Перевірка і пакетування:

```powershell
.\.venv\Scripts\python.exe -m pytest
.\.venv\Scripts\ruff.exe check .
.\.venv\Scripts\ruff.exe format --check .
.\.venv\Scripts\python.exe -m build
```

Приклад перевірки wheel у окремому середовищі:

```powershell
python -m venv .venv-wheel
.\.venv-wheel\Scripts\python.exe -m pip install --no-deps dist\<wheel-файл>.whl
.\.venv-wheel\Scripts\python.exe -m kzp_lab06.cli data\trips.csv reports\wheel-report.txt
```

## Лабораторна робота №7

ЛР7 додає окремий Python-пакет `kzp_lab07` з об'єктною моделлю поїздок.
Пакет ЛР6, його п'ятиколонковий CSV і звіт залишаються без змін. Для ЛР7
використовується окремий файл `data/trips-lab07.csv` із полями:

```text
vehicle,driver,date,kilometers,fuel_liters,type,extra_value
```

`type` має значення `PASSENGER` або `CARGO`; `extra_value` означає кількість
пасажирів або вагу вантажу в тоннах. Чотири коректні записи взято з наявного
Java-файлу `data/input.csv`; ще два позначені як демонстраційні, щоб у прикладі
були щонайменше шість поїздок і обидва підтипи.

`PassengerTrip.fuel_need()` застосовує поправку 0,2% за пасажира,
а `CargoTrip.fuel_need()` — 3% за тонну. Ці формули не задані методичкою:
вони перенесені з попередньої Java-моделі проєкту. Результат — скоригована
витрата на 100 км; для нульового кілометражу повертається `0`, як і в Java.
Аналіз зберігає відбір поїздок понад 100 км і рахує середню скориговану
витрату за автомобілем.

Запуск CLI ЛР7 у Windows:

```powershell
.\.venv\Scripts\python.exe -m kzp_lab07.cli data\trips-lab07.csv reports\trip-report-lab07.txt
```

Структура нового пакета: `models.py` (класи, протокол і незмінний підсумок),
`loader.py` (CSV у об'єкти), `analysis.py` (обчислення), `reporting.py` (окремий
звіт), `errors.py` і `cli.py`. Перевірки виконуйте тими самими командами pytest
і Ruff, що й для ЛР6. Entry point `kzp-report-lab07` також додається до wheel;
`kzp-report` залишається CLI ЛР6.
