package org.chumachou.hotelsservice.service.histogram;

import org.chumachou.hotelsservice.entity.Hotel;

import java.util.List;
import java.util.Map;

/**
 * Стратегия вычисления гистограммы отелей по конкретному полю.
 *
 * <p>Паттерн: Strategy. Каждая реализация отвечает за группировку
 * по одному параметру. Новая группировка добавляется без изменения
 * существующего кода — достаточно создать новую реализацию и зарегистрировать
 * её как Spring-бин.
 *
 * @see org.chumachou.hotelsservice.service.histogram.impl.HistogramStrategyRegistry
 */
public interface HistogramStrategy {

    /**
     * Возвращает имя параметра, за который отвечает данная стратегия.
     * Должно совпадать с одной из констант {@link HistogramParam}.
     */
    String getParam();

    /**
     * Вычисляет гистограмму — количество отелей по каждому значению параметра.
     *
     * @param hotels список всех отелей
     * @return карта: значение параметра → количество отелей
     */
    Map<String, Long> compute(List<Hotel> hotels);
}
