/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package copernic.cat.gestiovehicles.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 *
 * @author orjon
 */
public class DniValidator implements ConstraintValidator<Dni, String> {

    private static final String LETTERS = "TRWAGMYFPDXBNJZSQVHLCKE";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // usa @NotBlank si quieres obligarlo
        }
        String dni = value.trim().toUpperCase();

        // Formato exacto: 8 dígitos + 1 letra
        if (!dni.matches("^\\d{8}[A-Z]$")) {
            return false;
        }

        int numero = Integer.parseInt(dni.substring(0, 8));
        char letra = dni.charAt(8);

        char letraCorrecta = LETTERS.charAt(numero % 23);
        return letra == letraCorrecta;
    }
}
