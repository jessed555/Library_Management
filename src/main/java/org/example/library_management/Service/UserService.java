package org.example.library_management.Service;

import lombok.extern.slf4j.Slf4j;
import org.example.library_management.Config.Role;


import org.example.library_management.DTO.UpdateProfilePatchDTO;
import org.example.library_management.DTO.UserResponseDTO;
import org.example.library_management.Entity.User;
import org.example.library_management.Exception.DuplicateEmailException;
import org.example.library_management.Exception.HasLoansException;
import org.example.library_management.Exception.InvalidCurrentPasswordException;
import org.example.library_management.Exception.UserNotFoundException;
import org.example.library_management.Repository.LoanRepository;
import org.example.library_management.Repository.UserRepository;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class UserService {

    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, LoanRepository loanRepository, CurrentUserService currentUserService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
        this.currentUserService = currentUserService;
        this.passwordEncoder = passwordEncoder;
    }
    private UserResponseDTO mapUserToUserResponseDTO(User user){
        return new UserResponseDTO(user.getId(),user.getName(),user.getEmail(),user.getRole(),user.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getUser(long id) {
        User currentUser = currentUserService.getCurrentUser();
        log.debug("user with id:{} is requesting user with id:{}",currentUser.getId(),id);
        if (!currentUser.getId().equals(id)
                && currentUser.getRole() != Role.ADMIN) {
            log.warn("User is trying to access another users account");
            throw new AccessDeniedException(
                    "You cannot access another user's account"
            );
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        log.info("User found id:{}",user.getId());
        return mapUserToUserResponseDTO(user);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public Page<UserResponseDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::mapUserToUserResponseDTO);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteUser(long id) {
        log.debug("deleting user with id:{}",id);
        if(!userRepository.existsById(id)){
            log.warn("no user found with id:{}",id);
            throw new UserNotFoundException(id);
        }
        // Loans point at the user, so deleting them would break the loan history
        if(loanRepository.existsByUserId(id)){
            log.warn("delete rejected: user with id:{} has loans",id);
            throw new HasLoansException("User with id " + id + " cannot be deleted because they have loans");
        }
        userRepository.deleteById(id);
        log.debug("user successfully deleted");
    }
    /** Only changes the fields that were sent. Null means "leave it as it is". */
    @Transactional
    public UserResponseDTO updateMyProfile(UpdateProfilePatchDTO patch) {
        Long userId = currentUserService.getCurrentUser().getId();
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

        if(patch.getPassword()!=null){
            if(patch.getCurrentPassword()==null
                    || !passwordEncoder.matches(patch.getCurrentPassword(),user.getPassword())){
                log.warn("password change rejected for user id:{}",userId);
                throw new InvalidCurrentPasswordException();
            }
            user.setPassword(passwordEncoder.encode(patch.getPassword()));
        }
        if(patch.getEmail()!=null){
            if (userRepository.existsByEmailAndIdNot(User.normalizeEmail(patch.getEmail()), userId)) {
                log.warn("profile update rejected for user id:{}: email already in use",userId);
                throw new DuplicateEmailException(patch.getEmail());
            }
            user.setEmail(patch.getEmail());
        }
        if(patch.getName()!=null){
            user.setName(patch.getName());
        }
        userRepository.save(user);
        log.debug("user successfully updated id:{}",userId);
        return mapUserToUserResponseDTO(user);
    }
}
