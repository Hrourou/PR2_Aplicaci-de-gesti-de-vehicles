package copernic.cat.gestiovehicles.dto;

/**
 *
 * @author bharr
 */
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordChangeDto {

    @NotBlank(message = "La contrasenya actual és obligatòria")
    private String currentPassword;

    @NotBlank(message = "La nova contrasenya és obligatòria")
    @Size(min = 6, message = "La nova contrasenya ha de tenir almenys 6 caràcters")
    private String newPassword;

    @NotBlank(message = "La confirmació de la contrasenya és obligatòria")
    private String confirmPassword;

    // Getters i Setters
    public String getCurrentPassword() { return currentPassword; }
    public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
