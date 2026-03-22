package lk.ijse.eca.userservice.service;

import lk.ijse.eca.userservice.dto.UserDTO;

import java.util.List;

public interface UserService {
    UserDTO.Response createUser(UserDTO.Request request);
    UserDTO.Response getUserById(Long id);
    UserDTO.Response getUserByEmail(String email);
    List<UserDTO.Response> getAllUsers();
    UserDTO.Response updateUser(Long id, UserDTO.UpdateRequest request);
    void deleteUser(Long id);
}
