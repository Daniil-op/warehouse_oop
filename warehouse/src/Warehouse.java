import java.util.ArrayList;
import java.util.Random;

public class Warehouse { // Склад хранит товары и обрабатывает заказы
    private ArrayList<Item> itemList; // Список всех товаров на складе
    private ArrayList<SupplierDelivery> pendingDeliveryList; // Список активных заявок поставщикам
    private double totalWriteOffLoss; // Суммарные потери от списания
    private double totalDiscountLoss; // Суммарные потери от уценки
    private double totalRevenue; // Суммарная выручка
    private Random randomGenerator; // Генератор случайных чисел

    // Конструктор создаёт пустой склад
    public Warehouse() {
        this.itemList = new ArrayList<Item>(); // Создаём пустой список товаров
        this.pendingDeliveryList = new ArrayList<SupplierDelivery>(); // Создаём пустой список поставок
        this.totalWriteOffLoss = 0.0; // Потери от списания равны нулю
        this.totalDiscountLoss = 0.0; // Потери от уценки равны нулю
        this.totalRevenue = 0.0; // Выручка равна нулю
        this.randomGenerator = new Random(); // Создаём генератор случайных чисел
    }

    // Геттер для списка товаров
    public ArrayList<Item> getItemList() {
        return itemList;
    }

    // Геттер для выручки
    public double getTotalRevenue() {
        return totalRevenue;
    }

    // Геттер для потерь от уценки
    public double getTotalDiscountLoss() {
        return totalDiscountLoss;
    }

    // Геттер для потерь от списания
    public double getTotalWriteOffLoss() {
        return totalWriteOffLoss;
    }

    // Добавляет товар в список товаров склада
    public void addItem(Item item) {
        itemList.add(item); // Добавляем товар в список
    }

    // Ищет товар по идентификатору
    public Item findItemById(int searchId) {
        for (int i = 0; i < itemList.size(); i = i + 1) { // Перебираем все товары
            Item currentItem = itemList.get(i); // Получаем текущий товар
            if (currentItem.getItemId() == searchId && currentItem.isWrittenOff() == false) { // Если нашли и не списан
                return currentItem; // Возвращаем товар
            }
        }
        return null; // Товар не найден
    }

    // Обрабатывает заказ торговой точки
    public void processStoreOrder(Store store) {
        ArrayList<OrderLine> orderLines = store.getCurrentDayOrderLines(); // Получаем список позиций заказа
        for (int i = 0; i < orderLines.size(); i = i + 1) { // Перебираем все позиции
            OrderLine orderLine = orderLines.get(i); // Получаем текущую позицию
            Item item = findItemById(orderLine.getItemId()); // Ищем товар на складе
            if (item == null || item.getCurrentPackageCount() == 0) { // Если товара нет
                continue; // Переходим к следующей позиции
            }
            int packagesNeeded = (int) Math.ceil((double) orderLine.getRequestedUnits() / item.getUnitsPerPackage()); // Вычисляем сколько нужно упаковок
            if (item.getCurrentPackageCount() >= packagesNeeded) { // Если товара достаточно
                item.setCurrentPackageCount(item.getCurrentPackageCount() - packagesNeeded); // Уменьшаем количество на складе
                orderLine.setAllocatedPackages(packagesNeeded); // Записываем выделенное количество
                orderLine.setFulfilled(true); // Позиция выполнена полностью
                totalRevenue = totalRevenue + packagesNeeded * item.getPricePerPackage(); // Увеличиваем выручку
            } else { // Если товара не хватает
                orderLine.setAllocatedPackages(item.getCurrentPackageCount()); // Выделяем сколько есть
                totalRevenue = totalRevenue + item.getCurrentPackageCount() * item.getPricePerPackage(); // Увеличиваем выручку
                item.setCurrentPackageCount(0); // Обнуляем количество на складе
                orderLine.setFulfilled(false); // Позиция выполнена частично
            }
        }
    }

    // Выполняет действия конца дня
    public void processEndOfDay() {
        for (int i = 0; i < itemList.size(); i = i + 1) { // Перебираем все товары
            Item item = itemList.get(i); // Получаем текущий товар
            if (item.isWrittenOff() == true) { // Если товар списан
                continue; // Пропускаем
            }
            item.agePassed(); // Уменьшаем срок годности

            // Проверяем нужна ли уценка до истечения срока
            if (item.isExpired() == false && item.isWrittenOff() == false) { // Если товар не просрочен и не списан
                int daysLeft = item.getDaysUntilExpiry(); // Получаем оставшиеся дни
                // Уценка происходит когда осталось 5 дней или меньше (а не 3)
                if (daysLeft <= 5 && daysLeft > 0 && item.isDiscounted() == false) { // Если срок подходит и уценки ещё нет
                    int[] percents = {15, 20, 25, 30, 35, 40}; // Возможные проценты уценки
                    int randomIndex = randomGenerator.nextInt(percents.length); // Случайный индекс
                    double percent = percents[randomIndex]; // Случайный процент уценки
                    double priceBeforeDiscount = item.getPricePerPackage(); // Запоминаем цену до уценки
                    item.applyDiscount(percent); // Применяем уценку
                    double lossAmount = (priceBeforeDiscount - item.getPricePerPackage()) * item.getCurrentPackageCount(); // Считаем потери
                    totalDiscountLoss = totalDiscountLoss + lossAmount; // Увеличиваем потери от уценки
                }
            }

            // Проверяем истечение срока
            if (item.isExpired() == true && item.isWrittenOff() == false) { // Если товар просрочен, но ещё не списан
                double lossAmount = item.getCurrentPackageCount() * item.getPricePerPackage(); // Считаем потери
                totalWriteOffLoss = totalWriteOffLoss + lossAmount; // Увеличиваем потери от списания
                item.writeOff(); // Списываем товар
            }
        }
    }

    // Проверяет все товары и создаёт заявки поставщикам
    public void checkAndCreateRestockRequests() {
        for (int i = 0; i < itemList.size(); i = i + 1) { // Перебираем все товары
            Item item = itemList.get(i); // Получаем текущий товар
            if (item.isWrittenOff() == true || item.isExpired() == true) { // Если товар списан или просрочен
                continue; // Пропускаем
            }
            if (item.needsRestock() == false) { // Если пополнение не требуется
                continue; // Пропускаем
            }
            boolean alreadyOrdered = false; // Флаг существующей заявки
            for (int j = 0; j < pendingDeliveryList.size(); j = j + 1) { // Перебираем все заявки
                if (pendingDeliveryList.get(j).getItemId() == item.getItemId()) { // Если заявка на этот товар уже есть
                    alreadyOrdered = true; // Ставим флаг
                    break; // Выходим из цикла
                }
            }
            if (alreadyOrdered == false) { // Если заявки ещё нет
                int deliveryDays = 1 + randomGenerator.nextInt(5); // Случайный срок доставки от 1 до 5 дней
                int packagesToOrder = item.getRestockAmount(); // Количество упаковок для заказа
                SupplierDelivery delivery = new SupplierDelivery(item.getItemId(), item.getItemName(), packagesToOrder, deliveryDays); // Создаём заявку
                pendingDeliveryList.add(delivery); // Добавляем заявку в список
            }
        }
    }

    // Уменьшает счётчик дней у всех заявок и принимает прибывшие
    public void processIncomingDeliveries() {
        ArrayList<SupplierDelivery> arrivedDeliveries = new ArrayList<SupplierDelivery>(); // Список прибывших поставок
        for (int i = 0; i < pendingDeliveryList.size(); i = i + 1) { // Перебираем все заявки
            SupplierDelivery delivery = pendingDeliveryList.get(i); // Получаем текущую заявку
            delivery.passOneDay(); // Уменьшаем счётчик дней
            if (delivery.hasArrived() == true) { // Если поставка прибыла
                arrivedDeliveries.add(delivery); // Добавляем в список прибывших
                Item item = findItemById(delivery.getItemId()); // Ищем товар на складе
                if (item != null) { // Если товар найден
                    int newCount = item.getCurrentPackageCount() + delivery.getOrderedPackageCount(); // Вычисляем новое количество
                    if (newCount > item.getMaximumPackageCount()) { // Если превышает максимум
                        newCount = item.getMaximumPackageCount(); // Ограничиваем максимумом
                    }
                    item.setCurrentPackageCount(newCount); // Устанавливаем новое количество
                }
            }
        }
        for (int i = 0; i < arrivedDeliveries.size(); i = i + 1) { // Перебираем прибывшие поставки
            pendingDeliveryList.remove(arrivedDeliveries.get(i)); // Удаляем из списка активных заявок
        }
    }
}