import java.util.Random;

public abstract class Item { // Абстрактный класс — общий шаблон для всех товаров на складе
    private int itemId; // Идентификатор товара
    private String itemName; // Название товара
    private String itemCategory; // Категория товара
    private double pricePerPackage; // Цена за одну упаковку
    private int currentPackageCount; // Текущее количество упаковок
    private int maximumPackageCount; // Максимальное количество упаковок
    private int minimumPackageCount; // Минимальное количество упаковок
    private int daysUntilExpiry; // Дней до истечения срока годности
    private int unitsPerPackage; // Количество единиц товара в одной упаковке
    private String unitName; // Название единицы измерения
    private boolean isDiscounted; // Флаг наличия уценки
    private double discountPercent; // Процент уценки
    private boolean isExpired; // Флаг истечения срока годности
    private boolean isWrittenOff; // Флаг списания товара
    private Random randomGenerator; // Генератор случайных чисел

    // Конструктор — задаёт начальные значения всех полей товара
    public Item(int itemId, String itemName, String itemCategory, double pricePerPackage,
                int currentPackageCount, int maximumPackageCount, int minimumPackageCount,
                int daysUntilExpiry, int unitsPerPackage, String unitName) {
        this.itemId = itemId; // Присваиваем идентификатор
        this.itemName = itemName; // Присваиваем название
        this.itemCategory = itemCategory; // Присваиваем категорию
        this.pricePerPackage = pricePerPackage; // Присваиваем цену упаковки
        this.currentPackageCount = currentPackageCount; // Присваиваем текущее количество
        this.maximumPackageCount = maximumPackageCount; // Присваиваем максимум
        this.minimumPackageCount = minimumPackageCount; // Присваиваем минимум
        this.daysUntilExpiry = daysUntilExpiry; // Присваиваем срок годности
        this.unitsPerPackage = unitsPerPackage; // Присваиваем количество единиц в упаковке
        this.unitName = unitName; // Присваиваем название единицы измерения
        this.isDiscounted = false; // Изначально уценки нет
        this.discountPercent = 0.0; // Процент уценки равен нулю
        this.isExpired = false; // Срок годности не истёк
        this.isWrittenOff = false; // Товар не списан
        this.randomGenerator = new Random(); // Создаём генератор случайных чисел
    }

    // Геттер для идентификатора товара
    public int getItemId() {
        return itemId;
    }

    // Геттер для названия товара
    public String getItemName() {
        return itemName;
    }

    // Геттер для категории товара
    public String getItemCategory() {
        return itemCategory;
    }

    // Геттер для цены упаковки
    public double getPricePerPackage() {
        return pricePerPackage;
    }

    // Геттер для текущего количества упаковок
    public int getCurrentPackageCount() {
        return currentPackageCount;
    }

    // Сеттер для текущего количества упаковок
    public void setCurrentPackageCount(int count) {
        this.currentPackageCount = count;
    }

    // Геттер для максимального количества упаковок
    public int getMaximumPackageCount() {
        return maximumPackageCount;
    }

    // Геттер для минимального количества упаковок
    public int getMinimumPackageCount() {
        return minimumPackageCount;
    }

    // Геттер для дней до истечения срока
    public int getDaysUntilExpiry() {
        return daysUntilExpiry;
    }

    // Геттер для количества единиц в упаковке
    public int getUnitsPerPackage() {
        return unitsPerPackage;
    }

    // Геттер для названия единицы измерения
    public String getUnitName() {
        return unitName;
    }

    // Геттер для флага уценки
    public boolean isDiscounted() {
        return isDiscounted;
    }

    // Сеттер для флага уценки
    public void setDiscounted(boolean discounted) {
        this.isDiscounted = discounted;
    }

    // Геттер для процента уценки
    public double getDiscountPercent() {
        return discountPercent;
    }

    // Геттер для флага истечения срока
    public boolean isExpired() {
        return isExpired;
    }

    // Геттер для флага списания
    public boolean isWrittenOff() {
        return isWrittenOff;
    }

    // Уменьшает срок годности на один день, если товар не списан
    public void agePassed() {
        if (isWrittenOff == false) { // Если товар не списан
            daysUntilExpiry = daysUntilExpiry - 1; // Уменьшаем срок на один день
            if (daysUntilExpiry <= 0) { // Если срок истёк
                isExpired = true; // Помечаем товар как просроченный
            }
        }
    }

    // Проверяет необходимость уценки товара
    public void checkForDiscount() {
        if (isWrittenOff == false && isExpired == false && isDiscounted == false
                && daysUntilExpiry <= 3 && daysUntilExpiry > 0) { // Если товар не списан, не просрочен, не уценён и срок 3 дня или меньше
            isDiscounted = true; // Помечаем товар на уценку
        }
    }

    // Применяет уценку с указанным процентом
    public void applyDiscount(double percent) {
        this.discountPercent = percent; // Запоминаем процент уценки
        this.isDiscounted = true; // Устанавливаем флаг уценки
        this.pricePerPackage = pricePerPackage * (1.0 - percent / 100.0); // Пересчитываем цену
    }

    // Списывает товар и обнуляет количество упаковок
    public void writeOff() {
        this.isWrittenOff = true; // Помечаем товар как списанный
        this.currentPackageCount = 0; // Обнуляем количество упаковок
    }

    // Проверяет необходимость пополнения товара
    public boolean needsRestock() {
        if (isWrittenOff == true) { // Если товар списан
            return false; // Пополнение не требуется
        }
        if (currentPackageCount < minimumPackageCount) { // Если текущее количество меньше минимума
            return true; // Пополнение требуется
        }
        return false; // Иначе не требуется
    }

    // Возвращает количество упаковок для дозаказа
    public int getRestockAmount() {
        return maximumPackageCount - currentPackageCount; // Разница между максимумом и текущим
    }

    // Абстрактный метод — проверяет возможность продления срока хранения
    public abstract boolean canBeExtended();

    // Формирует строку описания товара для вывода
    public String getDescription() {
        String discountInfo = ""; // Строка с информацией об уценке
        if (isDiscounted == true) { // Если товар уценён
            discountInfo = " [УЦЕНКА " + (int)discountPercent + "%]"; // Формируем строку уценки
        }
        return itemId + ". " + itemName + " | " + currentPackageCount + " уп. по "
                + unitsPerPackage + " " + unitName + " | цена: " + (int)pricePerPackage
                + " руб/уп | срок: " + daysUntilExpiry + " дн." + discountInfo; // Возвращаем описание
    }
}