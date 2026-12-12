
package dev.pulsefx.friends;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public final class FriendsManager {

    // ФУНКЦИЯ FRIENDS: общий список друзей.
    // LinkedHashSet не допускает дубликаты и сохраняет порядок добавления.
    private static final Set<String> FRIENDS = new LinkedHashSet<>();

    // ФУНКЦИЯ FRIENDS: запрет создания экземпляров менеджера.
    private FriendsManager() {}

    // ФУНКЦИЯ FRIENDS: добавление игрока в список друзей.
    public static boolean add(String name) {
        // Проверяем, что имя существует и не состоит из пробелов.
        if (name == null || name.isBlank()) return false;

        // Убираем лишние пробелы и приводим имя к нижнему регистру.
        // Благодаря этому один игрок не сможет добавиться дважды
        // из-за разницы между заглавными и строчными буквами.
        return FRIENDS.add(name.trim().toLowerCase(Locale.ROOT));
    }

    // ФУНКЦИЯ FRIENDS: удаление игрока из списка друзей.
    public static boolean remove(String name) {
        if (name == null) return false;

        // Удаляем имя без учёта регистра.
        return FRIENDS.remove(name.trim().toLowerCase(Locale.ROOT));
    }

    // ФУНКЦИЯ FRIENDS: проверка, находится ли игрок в списке друзей.
    public static boolean isFriend(String name) {
        if (name == null) return false;

        // Проверяем имя без учёта регистра и лишних пробелов.
        return FRIENDS.contains(name.trim().toLowerCase(Locale.ROOT));
    }

    // ФУНКЦИЯ FRIENDS: получение списка всех друзей.
    // Возвращается только для чтения, чтобы другие классы
    // не могли напрямую изменять внутренний список.
    public static Set<String> all() {
        return Collections.unmodifiableSet(FRIENDS);
    }

    // ФУНКЦИЯ FRIENDS: полная замена списка друзей.
    // Используется ConfigManager при загрузке сохранённой конфигурации.
    public static void replaceWith(Iterable<String> names) {
        // Очищаем старый список.
        FRIENDS.clear();

        // Добавляем все имена из нового списка.
        // Метод add сам проверяет имена и убирает дубликаты.
        for (String name : names) {
            add(name);
        }
    }
}
