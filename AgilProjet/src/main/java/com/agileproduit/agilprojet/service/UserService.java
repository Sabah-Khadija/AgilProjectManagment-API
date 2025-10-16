package com.agileproduit.agilprojet.service;
import com.agileproduit.agilprojet.dto.UserDTO;
import com.agileproduit.agilprojet.dto.request.UserRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public interface UserService {

        List<UserDTO> getAllUsers();

        UserDTO getUserById(@NotNull Long id);

        UserDTO createUser(@Valid @NotNull UserRequest userRequest);

        UserDTO updateUser(@NotNull Long id, @Valid @NotNull UserDTO userDTO);

        void deleteUser(@NotNull Long id);

}
