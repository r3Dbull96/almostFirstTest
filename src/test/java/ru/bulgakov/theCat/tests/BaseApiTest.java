package ru.bulgakov.theCat.tests;

import org.junit.jupiter.api.BeforeAll;

import static ru.bulgakov.theCat.util.RestAssuredSpec.setupRestAssured;


public class BaseApiTest {
    @BeforeAll
    static void setUp() {
        setupRestAssured();
    }
}
