public class SupplierDelivery { // Заявка на поставку товара от поставщика
    private int itemId; // Идентификатор товара
    private String itemName; // Название товара
    private int orderedPackageCount; // Заказанное количество упаковок
    private int daysUntilArrival; // Дней до прибытия поставки

    // Конструктор создаёт заявку на поставку
    public SupplierDelivery(int itemId, String itemName, int orderedPackageCount, int daysUntilArrival) {
        this.itemId = itemId; // Присваиваем идентификатор
        this.itemName = itemName; // Присваиваем название
        this.orderedPackageCount = orderedPackageCount; // Присваиваем количество упаковок
        this.daysUntilArrival = daysUntilArrival; // Присваиваем дни до прибытия
    }

    // Геттер для идентификатора товара
    public int getItemId() {
        return itemId;
    }

    // Геттер для названия товара
    public String getItemName() {
        return itemName;
    }

    // Геттер для заказанного количества
    public int getOrderedPackageCount() {
        return orderedPackageCount;
    }

    // Геттер для дней до прибытия
    public int getDaysUntilArrival() {
        return daysUntilArrival;
    }

    // Уменьшает счётчик оставшихся дней на один
    public void passOneDay() {
        daysUntilArrival = daysUntilArrival - 1; // Уменьшаем дни на один
    }

    // Проверяет прибыла ли поставка
    public boolean hasArrived() {
        if (daysUntilArrival <= 0) { // Если дней не осталось
            return true; // Поставка прибыла
        }
        return false; // Поставка ещё в пути
    }

    // Формирует строку описания поставки
    public String getDescription() {
        return "Поставка: " + itemName + " " + orderedPackageCount
                + " уп. (через " + daysUntilArrival + " дн.)"; // Возвращаем описание
    }
}