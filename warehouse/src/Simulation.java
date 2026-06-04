import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.Random;

public class Simulation extends Application { // Класс симуляции работы оптового склада
    private int dayNumber; // Текущий день моделирования
    private int totalSimulationDays; // Общее количество дней моделирования
    private int totalStores; // Количество торговых точек
    private Warehouse warehouse; // Объект склада
    private ArrayList<Store> storeList; // Список торговых точек
    private Random random; // Генератор случайных чисел
    private int totalProcessedOrders; // Счётчик обработанных заказов

    // Элементы интерфейса
    private TextArea statsArea; // Поле для вывода статистики
    private Label dayLabel; // Надпись с номером дня
    private Button nextDayButton; // Кнопка следующего дня
    private Button simulateAllButton; // Кнопка симуляции всех дней

    // Данные для первого графика - выручка
    private XYChart.Series<Number, Number> revenueData; // Линия выручки

    // Данные для второго графика - уценка и списание
    private XYChart.Series<Number, Number> discountLossData; // Линия потерь от уценки
    private XYChart.Series<Number, Number> writeOffLossData; // Линия потерь от списания

    @Override // Переопределение метода родителя
    public void start(Stage stage) { // Запуск оконного приложения
        totalSimulationDays = 15; // Дней моделирования задаём здесь
        totalStores = 5; // Количество магазинов задаём здесь
        dayNumber = 0; // Начальный день
        totalProcessedOrders = 0; // Счётчик заказов
        random = new Random(); // Создаём генератор
        warehouse = new Warehouse(); // Создаём склад
        storeList = new ArrayList<Store>(); // Создаём список магазинов

        initializeWarehouse(); // Наполняем склад
        initializeStores(); // Создаём магазины

        stage.setTitle("Симуляция оптового склада"); // Заголовок окна

        // Создание кнопок
        nextDayButton = new Button("Следующий день"); // Кнопка следующего дня
        simulateAllButton = new Button("Симуляция " + totalSimulationDays + " дней"); // Кнопка симуляции всех дней
        dayLabel = new Label("День: 0"); // Надпись с номером дня

        // Панель с кнопками
        HBox buttons = new HBox(10, nextDayButton, simulateAllButton, dayLabel); // Создаём панель
        buttons.setPadding(new Insets(10)); // Отступы

        // Поле для вывода статистики
        statsArea = new TextArea(); // Создаём поле
        statsArea.setEditable(false); // Только для чтения
        statsArea.setPrefRowCount(8); // Высота в строках

        // Создание данных для первого графика - выручка
        revenueData = new XYChart.Series<Number, Number>(); // Данные выручки
        revenueData.setName("Выручка"); // Название линии

        // Создание первого графика - выручка
        NumberAxis xAxis1 = new NumberAxis(); // Ось X
        xAxis1.setLabel("День"); // Подпись оси
        NumberAxis yAxis1 = new NumberAxis(); // Ось Y
        yAxis1.setLabel("Рубли"); // Подпись оси
        LineChart<Number, Number> revenueChart = new LineChart<Number, Number>(xAxis1, yAxis1); // Создаём график
        revenueChart.setTitle("Выручка"); // Заголовок графика
        revenueChart.getData().add(revenueData); // Добавляем линию
        revenueChart.setCreateSymbols(false); // Без точек на линиях
        revenueChart.setPrefHeight(250); // Высота графика

        // Создание данных для второго графика - уценка и списание
        discountLossData = new XYChart.Series<Number, Number>(); // Данные потерь от уценки
        discountLossData.setName("Потери от уценки"); // Название линии
        writeOffLossData = new XYChart.Series<Number, Number>(); // Данные потерь от списания
        writeOffLossData.setName("Потери от списания"); // Название линии

        // Создание второго графика - уценка и списание
        NumberAxis xAxis2 = new NumberAxis(); // Ось X
        xAxis2.setLabel("День"); // Подпись оси
        NumberAxis yAxis2 = new NumberAxis(); // Ось Y
        yAxis2.setLabel("Рубли"); // Подпись оси
        LineChart<Number, Number> lossesChart = new LineChart<Number, Number>(xAxis2, yAxis2); // Создаём график
        lossesChart.setTitle("Потери от уценки и списания"); // Заголовок графика
        lossesChart.getData().addAll(discountLossData, writeOffLossData); // Добавляем линии
        lossesChart.setCreateSymbols(false); // Без точек на линиях
        lossesChart.setPrefHeight(250); // Высота графика

        // Панель с двумя графиками
        VBox chartsPanel = new VBox(10, revenueChart, lossesChart); // Создаём панель с графиками
        chartsPanel.setPadding(new Insets(5)); // Отступы

        // Главная панель
        VBox root = new VBox(10, buttons, statsArea, chartsPanel); // Создаём главную панель
        root.setPadding(new Insets(10)); // Отступы

        updateStats(); // Показываем день 0

        // Обработчик кнопки следующего дня
        nextDayButton.setOnAction(event -> { // При нажатии на кнопку
            if (dayNumber < totalSimulationDays) { // Если не все дни пройдены
                dayNumber = dayNumber + 1; // Увеличиваем день
                processOneDay(); // Обрабатываем один день
                updateStats(); // Обновляем статистику
            }
            if (dayNumber >= totalSimulationDays) { // Если все дни пройдены
                showFinalSummary(); // Показываем итоги
            }
        });

        // Обработчик кнопки симуляции всех дней
        simulateAllButton.setOnAction(event -> { // При нажатии на кнопку
            revenueData.getData().clear(); // Очищаем данные выручки
            discountLossData.getData().clear(); // Очищаем данные потерь от уценки
            writeOffLossData.getData().clear(); // Очищаем данные потерь от списания

            // Создаём всё заново
            warehouse = new Warehouse(); // Создаём склад
            storeList = new ArrayList<Store>(); // Создаём список магазинов
            totalProcessedOrders = 0; // Обнуляем счётчик заказов
            dayNumber = 0; // Обнуляем день

            initializeWarehouse(); // Наполняем склад
            initializeStores(); // Создаём магазины

            StringBuilder allDaysText = new StringBuilder(); // Текст для вывода всех дней
            allDaysText.append("НАЧАЛО СИМУЛЯЦИИ\n"); // Заголовок
            allDaysText.append("Дней: " + totalSimulationDays + ", магазинов: " + totalStores + "\n"); // Параметры
            allDaysText.append("\n"); // Пустая строка

            updateStats(); // Показываем день 0
            allDaysText.append(statsArea.getText()); // Добавляем день 0
            allDaysText.append("\n"); // Пустая строка

            // Проходим все дни
            for (int day = 1; day <= totalSimulationDays; day = day + 1) { // Цикл по дням
                dayNumber = day; // Устанавливаем день
                allDaysText.append("День " + dayNumber + "\n"); // Заголовок дня
                processOneDay(); // Обрабатываем один день
                updateStats(); // Обновляем статистику
                allDaysText.append(statsArea.getText()); // Добавляем статистику дня
                allDaysText.append("\n"); // Пустая строка
            }
            allDaysText.append("\n"); // Пустая строка
            allDaysText.append("ИТОГИ МОДЕЛИРОВАНИЯ\n"); // Заголовок итогов
            allDaysText.append("Дней: " + totalSimulationDays + "\n"); // Количество дней
            allDaysText.append("Магазинов: " + totalStores + "\n"); // Количество магазинов
            allDaysText.append("Заказов обработано: " + totalProcessedOrders + "\n"); // Количество заказов
            allDaysText.append("Общая выручка: " + (int)warehouse.getTotalRevenue() + " руб.\n"); // Выручка
            allDaysText.append("Потери от уценки: " + (int)warehouse.getTotalDiscountLoss() + " руб.\n"); // Потери от уценки
            allDaysText.append("Потери от списания: " + (int)warehouse.getTotalWriteOffLoss() + " руб.\n"); // Потери от списания
            int totalLoss = (int)(warehouse.getTotalDiscountLoss() + warehouse.getTotalWriteOffLoss()); // Общие потери
            allDaysText.append("Итого потери: " + totalLoss + " руб.\n"); // Общие потери

            statsArea.setText(allDaysText.toString()); // Выводим весь текст
            dayLabel.setText("День: " + dayNumber + "/" + totalSimulationDays); // Обновляем день
        });

        Scene scene = new Scene(root, 850, 750); // Создаём сцену
        stage.setScene(scene); // Устанавливаем сцену
        stage.show(); // Показываем окно
    }

    // Наполняет склад начальным набором товаров
    private void initializeWarehouse() {
        int nextId = 1; // Начальный идентификатор
        // Крупы и зерновые
        warehouse.addItem(new GrainItem(nextId, "Рис", 45.0, 12, 20, 4, 180, 20, "кг")); // Добавляем рис
        nextId = nextId + 1; // Увеличиваем идентификатор
        warehouse.addItem(new GrainItem(nextId, "Гречка", 55.0, 10, 20, 4, 200, 25, "кг")); // Добавляем гречку
        nextId = nextId + 1; // Увеличиваем идентификатор
        warehouse.addItem(new GrainItem(nextId, "Мука", 30.0, 15, 25, 5, 150, 50, "кг")); // Добавляем муку
        nextId = nextId + 1; // Увеличиваем идентификатор
        warehouse.addItem(new GrainItem(nextId, "Макароны", 40.0, 8, 18, 3, 120, 10, "кг")); // Добавляем макароны
        nextId = nextId + 1; // Увеличиваем идентификатор
        // Молочные продукты
        warehouse.addItem(new DairyItem(nextId, "Молоко", 80.0, 10, 15, 3, 7, 12, "л")); // Добавляем молоко
        nextId = nextId + 1; // Увеличиваем идентификатор
        warehouse.addItem(new DairyItem(nextId, "Кефир", 75.0, 6, 12, 2, 5, 10, "л")); // Добавляем кефир
        nextId = nextId + 1; // Увеличиваем идентификатор
        warehouse.addItem(new DairyItem(nextId, "Масло", 150.0, 8, 14, 3, 30, 10, "кг")); // Добавляем масло
        nextId = nextId + 1; // Увеличиваем идентификатор
        warehouse.addItem(new DairyItem(nextId, "Сметана", 90.0, 5, 10, 2, 10, 8, "кг")); // Добавляем сметану
        nextId = nextId + 1; // Увеличиваем идентификатор
        // Мясные продукты
        warehouse.addItem(new MeatItem(nextId, "Говядина", 250.0, 6, 12, 2, 14, 10, "кг", true)); // Добавляем говядину
        nextId = nextId + 1; // Увеличиваем идентификатор
        warehouse.addItem(new MeatItem(nextId, "Курица", 180.0, 8, 15, 3, 7, 12, "кг", false)); // Добавляем курицу
        nextId = nextId + 1; // Увеличиваем идентификатор
        warehouse.addItem(new MeatItem(nextId, "Свинина", 220.0, 5, 10, 2, 10, 10, "кг", true)); // Добавляем свинину
        nextId = nextId + 1; // Увеличиваем идентификатор
        warehouse.addItem(new MeatItem(nextId, "Рыба", 200.0, 4, 8, 2, 5, 8, "кг", false)); // Добавляем рыбу
    }

    // Создаёт заданное количество торговых точек
    private void initializeStores() {
        String[] storeNames = {"Продукты у дома", "Свежий уголок", "Три пятёрки",
                "Палатка на рынке", "Мини маркет Огонёк", "Хлеб и соль",
                "Магазин 24 часа", "Уголок вкуса", "Продуктовый рай"}; // Названия магазинов
        for (int i = 0; i < totalStores; i = i + 1) { // Создаём нужное количество
            Store store = new Store(i + 1, storeNames[i]); // Создаём магазин
            storeList.add(store); // Добавляем в список
        }
    }

    // Обрабатывает один день моделирования
    private void processOneDay() {
        warehouse.processIncomingDeliveries(); // Обрабатываем прибывшие поставки
        for (int i = 0; i < storeList.size(); i = i + 1) { // Перебираем все магазины
            Store store = storeList.get(i); // Получаем текущий магазин
            generateOrderForStore(store); // Генерируем заказ
            if (store.hasOrderToday() == true) { // Если заказ есть
                totalProcessedOrders = totalProcessedOrders + 1; // Увеличиваем счётчик
                warehouse.processStoreOrder(store); // Обрабатываем заказ
            }
        }
        warehouse.processEndOfDay(); // Обрабатываем конец дня
        warehouse.checkAndCreateRestockRequests(); // Проверяем необходимость пополнения
    }

    // Генерирует случайный заказ для магазина
    private void generateOrderForStore(Store store) {
        store.clearDayOrder(); // Очищаем старый заказ
        double noOrderChance = random.nextDouble(); // Случайное число
        if (noOrderChance > 0.8) { // 20% шанс что заказа нет
            return; // Выходим
        }
        int numberOfItemsToOrder = 2 + random.nextInt(4); // От 2 до 5 видов товаров
        ArrayList<Integer> alreadyOrderedIds = new ArrayList<Integer>(); // Список уже заказанных идентификаторов
        for (int i = 0; i < numberOfItemsToOrder; i = i + 1) { // Формируем позиции
            Item selectedItem = pickRandomAvailableItem(alreadyOrderedIds); // Выбираем случайный товар
            if (selectedItem == null) { // Если товаров нет
                break; // Выходим из цикла
            }
            alreadyOrderedIds.add(selectedItem.getItemId()); // Добавляем идентификатор в список
            int baseUnits = (1 + random.nextInt(5)) * selectedItem.getUnitsPerPackage(); // Случайное количество единиц
            if (selectedItem.isDiscounted() == true && selectedItem.getDiscountPercent() > 0) { // Если товар уценён
                double increaseCoefficient = 1.0 + selectedItem.getDiscountPercent() / 50.0; // Коэффициент увеличения
                baseUnits = (int)(baseUnits * increaseCoefficient); // Увеличиваем заказ
            }
            store.addOrderLine(selectedItem.getItemId(), selectedItem.getItemName(), baseUnits); // Добавляем позицию
        }
    }

    // Выбирает случайный доступный товар
    private Item pickRandomAvailableItem(ArrayList<Integer> alreadyOrderedIds) {
        ArrayList<Item> candidateList = new ArrayList<Item>(); // Список кандидатов
        ArrayList<Item> warehouseItems = warehouse.getItemList(); // Получаем список товаров
        for (int i = 0; i < warehouseItems.size(); i = i + 1) { // Перебираем все товары
            Item item = warehouseItems.get(i); // Получаем текущий товар
            if (item.isWrittenOff() == true || item.isExpired() == true || item.getCurrentPackageCount() == 0) { // Если недоступен
                continue; // Пропускаем
            }
            if (alreadyOrderedIds.contains(item.getItemId())) { // Если уже заказан
                continue; // Пропускаем
            }
            candidateList.add(item); // Добавляем в кандидаты
            if (item.isDiscounted() == true && item.getDiscountPercent() > 0) { // Если уценён
                candidateList.add(item); // Добавляем повторно для повышения шанса
            }
        }
        if (candidateList.size() == 0) { // Если кандидатов нет
            return null; // Возвращаем пусто
        }
        int randomIndex = random.nextInt(candidateList.size()); // Случайный индекс
        return candidateList.get(randomIndex); // Возвращаем товар
    }

    // Обновляет статистику на экране
    private void updateStats() {
        StringBuilder textBuilder = new StringBuilder(); // Строка для статистики
        textBuilder.append("Выручка: " + (int)warehouse.getTotalRevenue() + " руб.\n"); // Выручка
        textBuilder.append("Потери от уценки: " + (int)warehouse.getTotalDiscountLoss() + " руб.\n"); // Потери от уценки
        textBuilder.append("Потери от списания: " + (int)warehouse.getTotalWriteOffLoss() + " руб.\n"); // Потери от списания
        textBuilder.append("Обработано заказов: " + totalProcessedOrders + "\n"); // Количество заказов
        textBuilder.append("Товары на складе:\n"); // Заголовок списка
        ArrayList<Item> items = warehouse.getItemList(); // Получаем список товаров
        for (int i = 0; i < items.size(); i = i + 1) { // Перебираем товары
            Item item = items.get(i); // Получаем товар
            if (item.isWrittenOff() == false) { // Если не списан
                textBuilder.append("  " + item.getDescription() + "\n"); // Добавляем описание
            }
        }
        statsArea.setText(textBuilder.toString()); // Выводим статистику
        dayLabel.setText("День: " + dayNumber + "/" + totalSimulationDays); // Обновляем день

        // Добавляем данные на первый график - выручка
        revenueData.getData().add(new XYChart.Data<Number, Number>(dayNumber, warehouse.getTotalRevenue())); // Точка выручки

        // Добавляем данные на второй график - уценка и списание
        discountLossData.getData().add(new XYChart.Data<Number, Number>(dayNumber, warehouse.getTotalDiscountLoss())); // Точка потерь от уценки
        writeOffLossData.getData().add(new XYChart.Data<Number, Number>(dayNumber, warehouse.getTotalWriteOffLoss())); // Точка потерь от списания
    }

    // Показывает итоговую статистику после симуляции
    private void showFinalSummary() {
        StringBuilder textBuilder = new StringBuilder(); // Строка для итогов
        textBuilder.append("ИТОГИ МОДЕЛИРОВАНИЯ\n"); // Заголовок
        textBuilder.append("Дней: " + totalSimulationDays + "\n"); // Количество дней
        textBuilder.append("Магазинов: " + totalStores + "\n"); // Количество магазинов
        textBuilder.append("Заказов обработано: " + totalProcessedOrders + "\n"); // Количество заказов
        textBuilder.append("Общая выручка: " + (int)warehouse.getTotalRevenue() + " руб.\n"); // Выручка
        textBuilder.append("Потери от уценки: " + (int)warehouse.getTotalDiscountLoss() + " руб.\n"); // Потери от уценки
        textBuilder.append("Потери от списания: " + (int)warehouse.getTotalWriteOffLoss() + " руб.\n"); // Потери от списания
        int totalLoss = (int)(warehouse.getTotalDiscountLoss() + warehouse.getTotalWriteOffLoss()); // Общие потери
        textBuilder.append("Итого потери: " + totalLoss + " руб.\n"); // Общие потери
        statsArea.setText(textBuilder.toString()); // Выводим итоги
    }
}