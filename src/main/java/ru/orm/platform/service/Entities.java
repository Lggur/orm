package ru.orm.platform.service;

import org.springframework.data.jpa.repository.JpaRepository;

final class Entities {
    private Entities() {}

    static <T> T require(JpaRepository<T, Long> repository, long id, String name) {
        return repository.findById(id)
                .orElseThrow(() -> PlatformException.missing("Объект «" + name + "» с ID " + id + " не найден"));
    }
}
