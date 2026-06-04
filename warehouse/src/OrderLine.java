public class OrderLine { // Одна позиция в заказе торговой точки
    private int itemId; // Идентификатор товара
    private String itemName; // Название товара
    private int requestedUnits; // Запрошенное количество единиц
    private int allocatedPackages; // Выделенное количество упаковок
    private boolean isFulfilled; // Флаг полного выполнения позиции

    // Конструктор создаёт позицию заказа
    public OrderLine(int itemId, String itemName, int requestedUnits) {
        this.itemId = itemId; // Присваиваем идентификатор
        this.itemName = itemName; // Присваиваем название
        this.requestedUnits = requestedUnits; // Присваиваем запрошенное количество
        this.allocatedPackages = 0; // Изначально ничего не выделено
        this.isFulfilled = false; // Позиция не выполнена
    }

    // Геттер для идентификатора товара
    public int getItemId() {
        return itemId;
    }

    // Геттер для названия товара
    public String getItemName() {
        return itemName;
    }

    // Геттер для запрошенного количества
    public int getRequestedUnits() {
        return requestedUnits;
    }

    // Геттер для выделенного количества
    public int getAllocatedPackages() {
        return allocatedPackages;
    }

    // Сеттер для выделенного количества
    public void setAllocatedPackages(int packages) {
        this.allocatedPackages = packages;
    }

    // Геттер для флага выполнения
    public boolean isFulfilled() {
        return isFulfilled;
    }

    // Сеттер для флага выполнения
    public void setFulfilled(boolean fulfilled) {
        this.isFulfilled = fulfilled;
    }

    // Формирует строку описания позиции заказа
    public String getDescription() {
        String fulfillmentStatus = "частично"; // Статус выполнения
        if (isFulfilled == true) { // Если позиция выполнена полностью
            fulfillmentStatus = "полностью"; // Меняем статус
        }
        return "  " + itemName + ": заказано " + requestedUnits
                + " ед. -> выделено " + allocatedPackages
                + " уп. [" + fulfillmentStatus + "]"; // Возвращаем описание
    }
}