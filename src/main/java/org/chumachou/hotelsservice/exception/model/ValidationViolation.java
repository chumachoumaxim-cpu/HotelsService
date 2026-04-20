package org.chumachou.hotelsservice.exception.model;

/**
 * Представляет одно нарушение валидации на уровне поля.
 *
 * <p>Включается в виде списка в ответ об ошибке валидации,
 * позволяет клиенту подсветить конкретные поля формы без разбора текстового сообщения.
 *
 * @param field   имя поля, в котором обнаружено нарушение
 * @param message описание нарушения
 *
 */
public record ValidationViolation(String field, String message) {
}
