public class MeatItem extends Item { // Класс для мясных товаров, наследует Item
    private boolean isFrozen; // Флаг заморозки товара

    // Конструктор вызывает конструктор родителя с категорией "meat" и задаёт заморозку
    public MeatItem(int itemId, String itemName, double pricePerPackage,
                    int currentPackageCount, int maximumPackageCount, int minimumPackageCount,
                    int daysUntilExpiry, int unitsPerPackage, String unitName, boolean isFrozen) {
        super(itemId, itemName, "meat", pricePerPackage,
                currentPackageCount, maximumPackageCount, minimumPackageCount,
                daysUntilExpiry, unitsPerPackage, unitName);
        this.isFrozen = isFrozen; // Устанавливаем флаг заморозки
    }

    @Override // Переопределение метода родителя
    public boolean canBeExtended() { // Замороженное мясо можно продлить
        if (isFrozen == true) {
            return true;
        }
        return false;
    }
}