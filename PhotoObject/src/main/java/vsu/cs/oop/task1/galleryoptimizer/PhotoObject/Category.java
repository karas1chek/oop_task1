package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Category {
    public static final Category PEOPLE = new Category("Люди");
    public static final Category ANIMALS = new Category("Животные");
    public static final Category STILL_LIFE = new Category("Натюрморт");
    public static final Category LOCATIONS = new Category("Локации");
    public static final String OTHER_FOLDER_NAME = "Прочее";
    public static final List<Category> DEFAULT_ORDER = Collections.unmodifiableList(
            Arrays.asList(ANIMALS, STILL_LIFE, PEOPLE, LOCATIONS));

    private final String name;

    public Category(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название категории не может быть пустым");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return Objects.equals(name.toLowerCase(Locale.ROOT), category.name.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return name;
    }
}
