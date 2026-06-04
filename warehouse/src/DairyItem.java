public class DairyItem extends Item { // Класс для молочных товаров, наследует Item

    // Конструктор вызывает конструктор родителя с категорией "dairy"
    public DairyItem(int itemId, String itemName, double pricePerPackage,
                     int currentPackageCount, int maximumPackageCount, int minimumPackageCount,
                     int daysUntilExpiry, int unitsPerPackage, String unitName) {
        super(itemId, itemName, "dairy", pricePerPackage,
                currentPackageCount, maximumPackageCount, minimumPackageCount,
                daysUntilExpiry, unitsPerPackage, unitName);
    }

    @Override // Переопределение метода родителя
    public boolean canBeExtended() { // Молочные продукты нельзя продлить
        return false;
    }
}