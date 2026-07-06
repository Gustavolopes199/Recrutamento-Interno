package Rh.recrutamentointerno.dto.login;

import Rh.recrutamentointerno.model.enums.Roles;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponse {

    private String token;

    private String email;

    private Roles role;

    private String nome;

}
