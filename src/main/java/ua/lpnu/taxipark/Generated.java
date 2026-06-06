package ua.lpnu.taxipark;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Маркерна анотація для виключення класів із генерації звітів JaCoCo (покриття кодом).
 * JaCoCo автоматично ігнорує класи/методи, які мають анотацію з назвою "Generated".
 */
@Documented
@Retention(RUNTIME)
@Target({TYPE, METHOD, CONSTRUCTOR})
public @interface Generated {
}
