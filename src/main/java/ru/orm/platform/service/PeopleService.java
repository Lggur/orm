package ru.orm.platform.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.orm.platform.dto.CatalogData.*;
import ru.orm.platform.entity.*;
import ru.orm.platform.repository.UserRepository;

import java.util.List;
import java.util.Locale;

import static ru.orm.platform.service.Entities.require;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PeopleService {
    private final UserRepository users;

    public List<UserView> listUsers() {
        return users.findAll(Sort.by("id")).stream().map(PeopleService::view).toList();
    }

    public UserView getUser(long id) {
        return view(user(id));
    }

    @Transactional
    public UserView createUser(UserInput input) {
        User user = new User();
        user.setRole(input.role());
        apply(user, input);
        return view(users.save(user));
    }

    @Transactional
    public UserView updateUser(long id, UserInput input) {
        User user = user(id);
        if (user.getRole() != input.role()) {
            throw PlatformException.conflict("Роль задаётся при создании пользователя");
        }
        apply(user, input);
        return view(user);
    }

    @Transactional
    public void deleteUser(long id) {
        users.delete(user(id));
    }

    public ProfileInput getProfile(long userId) {
        Profile profile = user(userId).getProfile();
        if (profile == null) {
            throw PlatformException.missing("Профиль пользователя не найден");
        }
        return new ProfileInput(profile.getBio(), profile.getAvatarUrl());
    }

    @Transactional
    public ProfileInput putProfile(long userId, ProfileInput input) {
        User user = user(userId);
        Profile profile = user.getProfile();
        if (profile == null) {
            profile = new Profile();
            profile.setUser(user);
            user.setProfile(profile);
        }
        profile.setBio(input.bio());
        profile.setAvatarUrl(input.avatarUrl());
        return input;
    }

    @Transactional
    public void deleteProfile(long userId) {
        user(userId).setProfile(null);
    }

    User user(long id) {
        return require(users, id, "пользователь");
    }

    User withRole(long id, Role role, String message) {
        User user = user(id);
        if (user.getRole() != role) {
            throw PlatformException.invalid(message);
        }
        return user;
    }

    static UserView view(User user) {
        return new UserView(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    private void apply(User user, UserInput input) {
        String email = input.email().strip().toLowerCase(Locale.ROOT);
        users.findByEmail(email).filter(existing -> !existing.getId().equals(user.getId()))
                .ifPresent(existing -> {
                    throw PlatformException.conflict("Этот адрес электронной почты уже используется");
                });
        user.setName(input.name().strip());
        user.setEmail(email);
    }
}
