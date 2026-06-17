package com.epam.edp.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Pavlo_Yemelianov
 */
@RestController
@Tag(name = "Hello", description = "Greeting endpoints")
public class HelloEdpController {

    @Operation(summary = "Returns a greeting message")
    @GetMapping(value = "/hello")
    public String hello() {
        return "Hello, EDP!";
    }
}
