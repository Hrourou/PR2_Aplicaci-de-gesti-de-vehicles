/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 *
 * @author orjon
 */
@Documented
@Constraint(validatedBy = DataHoraNoPassadaValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface DataHoraNoPassada {
    String message() default "La data i hora no pot ser en el passat";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
