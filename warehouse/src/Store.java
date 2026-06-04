import java.util.ArrayList;

public class Store { // Торговая точка — магазин или палатка
    private int storeId; // Идентификатор магазина
    private String storeName; // Название магазина
    private ArrayList<OrderLine> currentDayOrderLines; // Список позиций заказа на текущий день

    // Конструктор создаёт торговую точку с пустым списком заказов
    public Store(int storeId, String storeName) {
        this.storeId = storeId; // Присваиваем идентификатор
        this.storeName = storeName; // Присваиваем название
        this.currentDayOrderLines = new ArrayList<OrderLine>(); // Создаём пустой список заказов
    }

    // Геттер для идентификатора магазина
    public int getStoreId() {
        return storeId;
    }

    // Геттер для названия магазина
    public String getStoreName() {
        return storeName;
    }

    // Геттер для списка позиций заказа
    public ArrayList<OrderLine> getCurrentDayOrderLines() {
        return currentDayOrderLines;
    }

    // Добавляет одну позицию в текущий заказ
    public void addOrderLine(int itemId, String itemName, int requestedUnits) {
        OrderLine orderLine = new OrderLine(itemId, itemName, requestedUnits); // Создаём новую позицию
        currentDayOrderLines.add(orderLine); // Добавляем позицию в список
    }

    // Очищает список заказов в начале нового дня
    public void clearDayOrder() {
        currentDayOrderLines.clear(); // Очищаем список заказов
    }

    // Проверяет есть ли заказы сегодня
    public boolean hasOrderToday() {
        if (currentDayOrderLines.size() > 0) { // Если в списке есть позиции
            return true; // Заказы есть
        }
        return false; // Заказов нет
    }
}