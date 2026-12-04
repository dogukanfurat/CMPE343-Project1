package com.shop.service;

import java.util.Locale;
import java.text.Collator;
import com.shop.model.Product;
import java.util.Comparator;

/**
 * The fields products can be sorted by. Each field knows its ascending order;
 * ties are broken by name and then by id so the order is always the same.
 */
public enum ProductSort {

    /** Sort by the price with VAT, which is the price the customer sees and pays. */
    PRICE("Price", Comparator.comparing(Product::getPriceWithVat)),

    /** Sort by average rating. */
    RATING("Rating", Comparator.comparing(Product::getAvgRating)),

    /** Sort by name, ignoring upper and lower case. */
    NAME("Name", Comparator.comparing(Product::getName, ProductSort::compareNames));

    /** Name shown in menus. */
    private final String displayName;
    /** Ascending order for this field. */
    private final Comparator<Product> ascending;

    /**
     * Creates a sort field.
     *
     * @param displayName the name shown in menus
     * @param ascending   the ascending order for this field
     */
    ProductSort(String displayName, Comparator<Product> ascending) {
        this.displayName = displayName;
        this.ascending = ascending;
    }

    /**
     * Returns the comparator for this field.
     *
     * @param ascendingOrder {@code true} for ascending, {@code false} for descending
     * @return a comparator that also breaks ties by name and id
     */
    public Comparator<Product> comparator(boolean ascendingOrder) {
        Comparator<Product> main = ascendingOrder ? ascending : ascending.reversed();
        return main.thenComparing(Product::getName, ProductSort::compareNames)
                .thenComparingInt(Product::getProductId);
    }

    /**
     * Compares two names in Turkish alphabetical order, ignoring upper and lower case.
     *
     * @param first  one name
     * @param second the other name
     * @return a negative number, zero or a positive number, as in {@link Comparator}
     */
    private static int compareNames(String first, String second) {
        Collator collator = Collator.getInstance(Locale.forLanguageTag("tr-TR"));
        collator.setStrength(Collator.SECONDARY);
        return collator.compare(first, second);
    }

    /**
     * Returns the name shown in menus.
     *
     * @return the display name
     */
    public String getDisplayName() {
        return displayName;
    }
}
