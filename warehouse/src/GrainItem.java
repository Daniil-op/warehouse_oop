public class GrainItem extends Item { // Класс для круп и зерновых, наследует Item

    // Конструктор вызывает конструктор родителя с категорией "grain"
    public GrainItem(int itemId, String itemName, double pricePerPackage,
                     int currentPackageCount, int maximumPackageCount, int minimumPackageCount,
                     int daysUntilExpiry, int unitsPerPackage, String unitName) {
        super(itemId, itemName, "grain", pricePerPackage,
                currentPackageCount, maximumPackageCount, minimumPackageCount,
                daysUntilExpiry, unitsPerPackage, unitName);
    }

    @Override // Переопределение метода родителя
    public boolean canBeExtended() { // Крупы можно продлить если срок 5 дней или меньше
        if (getDaysUntilExpiry() <= 5) {
            return true;
        }
        return false;
    }
}