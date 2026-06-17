package com.epam.edp.demo.service;

import com.epam.edp.demo.domain.EmailVerificationToken;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.profile.EmailChangeRequest;
import com.epam.edp.demo.dto.profile.EmailVerifyRequest;
import com.epam.edp.demo.dto.profile.ProfileResponse;
import com.epam.edp.demo.dto.profile.UpdatePasswordRequest;
import com.epam.edp.demo.dto.profile.UpdateProfileRequest;
import com.epam.edp.demo.exception.EmailAlreadyInUseException;
import com.epam.edp.demo.exception.EmailVerificationTokenNotFoundException;
import com.epam.edp.demo.exception.InvalidCurrentPasswordException;
import com.epam.edp.demo.exception.ResourceNotFoundException;
import com.epam.edp.demo.repository.EmailVerificationTokenRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.EmailService;
import com.epam.edp.demo.service.S3DocumentService;
import com.epam.edp.demo.service.impl.UserProfileServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailVerificationTokenRepository tokenRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private S3DocumentService s3DocumentService;

    private UserProfileServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new UserProfileServiceImpl(userRepository, passwordEncoder, tokenRepository, emailService, s3DocumentService);
    }

    @Test
    void getProfile_validUser_returnsProfileResponse() {
        String userId = UUID.randomUUID().toString();
        User user = new User("alice@test.com", "hash", "Alice", "Smith", Role.CUSTOMER);
        user.setPhotoUrl("https://example.com/photo.jpg");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        ProfileResponse result = service.getProfile(userId);

        assertThat(result.email()).isEqualTo("alice@test.com");
        assertThat(result.firstName()).isEqualTo("Alice");
        assertThat(result.lastName()).isEqualTo("Smith");
        assertThat(result.role()).isEqualTo("CUSTOMER");
        assertThat(result.photoUrl()).isEqualTo("https://example.com/photo.jpg");
    }

    @Test
    void getProfile_noPhotoUrl_returnsNullPhotoUrl() {
        String userId = UUID.randomUUID().toString();
        User user = new User("bob@test.com", "hash", "Bob", "Jones", Role.TRAVEL_AGENT);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        ProfileResponse result = service.getProfile(userId);

        assertThat(result.photoUrl()).isNull();
    }

    @Test
    void getProfile_userNotFound_throwsResourceNotFoundException() {
        String userId = UUID.randomUUID().toString();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getProfile(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(userId);
    }

    @Test
    void updateProfile_allFieldsProvided_updatesAndReturnsResponse() {
        String userId = UUID.randomUUID().toString();
        User user = new User("alice@test.com", "hash", "Alice", "Smith", Role.CUSTOMER);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest("Bob", "Jones", "https://example.com/new.jpg");
        ProfileResponse result = service.updateProfile(userId, request);

        assertThat(result.firstName()).isEqualTo("Bob");
        assertThat(result.lastName()).isEqualTo("Jones");
        assertThat(result.photoUrl()).isEqualTo("https://example.com/new.jpg");
    }

    @Test
    void updateProfile_nullFields_keepsExistingValues() {
        String userId = UUID.randomUUID().toString();
        User user = new User("alice@test.com", "hash", "Alice", "Smith", Role.CUSTOMER);
        user.setPhotoUrl("https://example.com/old.jpg");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest(null, null, null);
        ProfileResponse result = service.updateProfile(userId, request);

        assertThat(result.firstName()).isEqualTo("Alice");
        assertThat(result.lastName()).isEqualTo("Smith");
        assertThat(result.photoUrl()).isEqualTo("https://example.com/old.jpg");
    }

    @Test
    void updateProfile_trimsWhitespaceFromNames() {
        String userId = UUID.randomUUID().toString();
        User user = new User("alice@test.com", "hash", "Alice", "Smith", Role.CUSTOMER);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateProfileRequest request = new UpdateProfileRequest("  Bob  ", "  Jones  ", null);
        ProfileResponse result = service.updateProfile(userId, request);

        assertThat(result.firstName()).isEqualTo("Bob");
        assertThat(result.lastName()).isEqualTo("Jones");
    }

    @Test
    void updateProfile_userNotFound_throwsResourceNotFoundException() {
        String userId = UUID.randomUUID().toString();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        UpdateProfileRequest request = new UpdateProfileRequest("Bob", null, null);

        assertThatThrownBy(() -> service.updateProfile(userId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(userId);
    }

    @Test
    void changePassword_correctCurrentPassword_savesEncodedNewPassword() {
        String userId = UUID.randomUUID().toString();
        User user = new User("alice@test.com", "hashed-old", "Alice", "Smith", Role.CUSTOMER);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPass123", "hashed-old")).thenReturn(true);
        when(passwordEncoder.encode("newPass456!")).thenReturn("hashed-new");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        service.changePassword(userId, new UpdatePasswordRequest("oldPass123", "newPass456!"));

        verify(userRepository).save(any(User.class));
    }

    @Test
    void changePassword_wrongCurrentPassword_throwsInvalidCurrentPasswordException() {
        String userId = UUID.randomUUID().toString();
        User user = new User("alice@test.com", "hashed-old", "Alice", "Smith", Role.CUSTOMER);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPass", "hashed-old")).thenReturn(false);

        assertThatThrownBy(() -> service.changePassword(userId, new UpdatePasswordRequest("wrongPass", "newPass456!")))
                .isInstanceOf(InvalidCurrentPasswordException.class);
    }

    @Test
    void changePassword_userNotFound_throwsResourceNotFoundException() {
        String userId = UUID.randomUUID().toString();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changePassword(userId, new UpdatePasswordRequest("old", "newPass456!")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(userId);
    }

    @Test
    void requestEmailChange_newEmail_savesTokenAndSendsEmail() {
        String userId = UUID.randomUUID().toString();
        when(userRepository.existsByEmailIgnoreCase("new@test.com")).thenReturn(false);
        when(tokenRepository.save(any(EmailVerificationToken.class))).thenAnswer(inv -> inv.getArgument(0));

        service.requestEmailChange(userId, new EmailChangeRequest("new@test.com"));

        verify(tokenRepository).deleteByUserId(userId);
        verify(tokenRepository).save(any(EmailVerificationToken.class));
        verify(emailService).sendEmailVerificationEmail(eq("new@test.com"), any(String.class));
    }

    @Test
    void requestEmailChange_emailAlreadyInUse_throwsEmailAlreadyInUseException() {
        String userId = UUID.randomUUID().toString();
        when(userRepository.existsByEmailIgnoreCase("taken@test.com")).thenReturn(true);

        assertThatThrownBy(() -> service.requestEmailChange(userId, new EmailChangeRequest("taken@test.com")))
                .isInstanceOf(EmailAlreadyInUseException.class);
    }

    @Test
    void verifyEmailChange_validToken_updatesEmailAndDeletesToken() {
        String userId = UUID.randomUUID().toString();
        User user = new User("old@test.com", "hash", "Alice", "Smith", Role.CUSTOMER);
        EmailVerificationToken token = new EmailVerificationToken(userId, "new@test.com", 86400L);
        when(tokenRepository.findByToken(token.getToken())).thenReturn(Optional.of(token));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        service.verifyEmailChange(userId, new EmailVerifyRequest(token.getToken()));

        verify(userRepository).save(any(User.class));
        verify(tokenRepository).delete(token);
        assertThat(user.getEmail()).isEqualTo("new@test.com");
    }

    @Test
    void verifyEmailChange_tokenNotFound_throwsEmailVerificationTokenNotFoundException() {
        String userId = UUID.randomUUID().toString();
        when(tokenRepository.findByToken("bad-token")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.verifyEmailChange(userId, new EmailVerifyRequest("bad-token")))
                .isInstanceOf(EmailVerificationTokenNotFoundException.class);
    }

    @Test
    void verifyEmailChange_expiredToken_throwsEmailVerificationTokenNotFoundException() {
        String userId = UUID.randomUUID().toString();
        EmailVerificationToken token = new EmailVerificationToken(userId, "new@test.com", 86400L);
        setField(token, "expiresAt", Instant.now().minusSeconds(1));
        when(tokenRepository.findByToken(token.getToken())).thenReturn(Optional.of(token));

        assertThatThrownBy(() -> service.verifyEmailChange(userId, new EmailVerifyRequest(token.getToken())))
                .isInstanceOf(EmailVerificationTokenNotFoundException.class);
    }

    @Test
    void verifyEmailChange_wrongUserId_throwsEmailVerificationTokenNotFoundException() {
        String userId = UUID.randomUUID().toString();
        String differentUserId = UUID.randomUUID().toString();
        EmailVerificationToken token = new EmailVerificationToken(differentUserId, "new@test.com", 86400L);
        when(tokenRepository.findByToken(token.getToken())).thenReturn(Optional.of(token));

        assertThatThrownBy(() -> service.verifyEmailChange(userId, new EmailVerifyRequest(token.getToken())))
                .isInstanceOf(EmailVerificationTokenNotFoundException.class);
    }
}
