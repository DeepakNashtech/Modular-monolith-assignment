package com.example.bookstore;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

public class ModularityTests {
    static ApplicationModules modules = ApplicationModules.of(BookstoreApplication.class);

    @Test
    void varifiesModularStructure() {
        modules.verify();
    }
}
