package com.agileproduit.agilprojet.service;

import com.agileproduit.agilprojet.dto.UserDTO;
import com.agileproduit.agilprojet.dto.request.UserRequest;
import com.agileproduit.agilprojet.exception.UserExceptions;
import com.agileproduit.agilprojet.model.User;
import com.agileproduit.agilprojet.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // Injection du PasswordEncoder

    // Constructeur avec injection des dépendances
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Fonction de conversion de l'entité User en DTO User
    private UserDTO convertToDTO(User user) {
        return UserDTO.builder()
                .username(user.getUsername())
                .password(user.getPassword())  // Ne pas exposer le mot de passe, peut être omis dans certains cas
                .email(user.getEmail())
                .active(user.getActive())
                .role(user.getRole())
                .build();
    }

    // Fonction de conversion du DTO User en entité User
    private User convertToEntity(UserDTO userDTO) {
        return User.builder()
                .username(userDTO.getUsername())
                .password(userDTO.getPassword())  // Vous pouvez également choisir de hacher le mot de passe ici si nécessaire
                .email(userDTO.getEmail())
                .active(userDTO.getActive())
                .role(userDTO.getRole())
                .build();
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)  // Utilisation de la conversion manuelle
                .collect(Collectors.toList());
    }

    @Override
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserExceptions.UserNotFoundException("User not found with id: " + id));
        return convertToDTO(user);  // Utilisation de la conversion manuelle
    }

    @Transactional
    @Override
    public UserDTO createUser(UserRequest userRequest) {
        // Vérification du rôle ADMIN

        User user = new User();
        user.setUsername(userRequest.getUsername());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));  // Hachage du mot de passe
        user.setEmail(userRequest.getEmail());
        user.setActive(userRequest.getActive());
        user.setRole(userRequest.getRole());

        userRepository.save(user);

        return convertToDTO(user);  // Utilisation de la conversion manuelle
    }

    @Override
    @Transactional
    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserExceptions.UserNotFoundException("User not found with id: " + id));

        // Mise à jour manuelle des champs au lieu de remplacer complètement l'entité
        user.setUsername(userDTO.getUsername()); // Exemple de mise à jour d'un champ
        user.setEmail(userDTO.getEmail()); // Exemple pour l'email
        user.setPassword(passwordEncoder.encode(userDTO.getPassword())); // Hachage du mot de passe

        userRepository.save(user);
        return convertToDTO(user);
    }


    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserExceptions.UserNotFoundException("User not found with id: " + id));
        userRepository.delete(user);
    }
}
